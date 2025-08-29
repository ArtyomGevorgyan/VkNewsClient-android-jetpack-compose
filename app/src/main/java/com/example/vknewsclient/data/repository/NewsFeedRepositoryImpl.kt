package com.example.vknewsclient.data.repository

import com.example.vknewsclient.data.mapper.NewsFeedMapper
import com.example.vknewsclient.data.network.ApiService
import com.example.vknewsclient.domain.entity.FeedPost
import com.example.vknewsclient.domain.entity.PostComment
import com.example.vknewsclient.domain.entity.StatisticsType
import com.example.vknewsclient.domain.repository.NewsFeedRepository
import com.example.vknewsclient.extensions.mergeWith
import com.vk.id.VKID
import jakarta.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.retry
import kotlinx.coroutines.flow.stateIn

class NewsFeedRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val mapper: NewsFeedMapper
) : NewsFeedRepository {

    private val coroutineScope = CoroutineScope(Dispatchers.Default)
    private val accessToken
        get() = VKID.instance.accessToken

    private val posts = mutableListOf<FeedPost>()
    private val loadNextDataEvents = MutableSharedFlow<Unit>(replay = 1)
    private val refreshedDataFlow = MutableSharedFlow<List<FeedPost>>()

    private var nextFrom: String? = null
    private val loadDataFlow = flow {
        loadNextDataEvents.emit(Unit)
        loadNextDataEvents.collect {
            val startFrom = nextFrom
            if (startFrom == null && posts.isNotEmpty()) {
                return@collect
            }
            val response = if (startFrom == null) {
                apiService.loadRecommendations(getAccessToken())
            } else {
                apiService.loadRecommendations(getAccessToken(), startFrom)
            }
            nextFrom = response.newsFeedContent.nextFrom
            val feedPosts = mapper.mapResponseToPosts(response)
            posts.addAll(feedPosts)
            emit(posts.toList())
        }
    }.retry(2) {
        delay(RETRY_TIMEOUT_MILLIS)
        true
    }

    private val recommendations: StateFlow<List<FeedPost>> = loadDataFlow
        .mergeWith(refreshedDataFlow)
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.Lazily,
            initialValue = posts.toList()
        )

    override fun getRecommendations(): StateFlow<List<FeedPost>> = recommendations

    override suspend fun loadNextData() {
        loadNextDataEvents.emit(Unit)
    }

    override suspend fun changeLikeStatus(feedPost: FeedPost) {
        val response = if (feedPost.isLiked) {
            apiService.deleteLike(
                token = getAccessToken(),
                ownerId = feedPost.groupId,
                postId = feedPost.id
            )
        } else {
            apiService.addLike(
                token = getAccessToken(),
                ownerId = feedPost.groupId,
                postId = feedPost.id
            )
        }
        val newLikesCount = response.likes.count
        val newStatistics = feedPost.statistics.toMutableMap().apply {
            put(StatisticsType.LIKES, newLikesCount)
        }
        val newFeedPost = feedPost.copy(
            statistics = newStatistics,
            isLiked = !feedPost.isLiked
        )
        val indexToReplace = posts.indexOf(feedPost)
        posts[indexToReplace] = newFeedPost
        refreshedDataFlow.emit(posts.toList())
    }

    override suspend fun deletePost(feedPost: FeedPost) {
        apiService.ignorePost(
            token = getAccessToken(),
            ownerId = feedPost.groupId,
            postId = feedPost.id
        )
        posts.remove(feedPost)
        refreshedDataFlow.emit(posts.toList())
    }

    override fun getComments(feedPost: FeedPost): StateFlow<List<PostComment>> = flow {
        val comments = apiService.getComments(
            token = getAccessToken(),
            ownerId = feedPost.groupId,
            postId = feedPost.id
        )
        emit(mapper.mapResponseToComments(comments))
    }.retry {
        delay(RETRY_TIMEOUT_MILLIS)
        true
    }.stateIn(
        scope = coroutineScope,
        started = SharingStarted.Lazily,
        initialValue = listOf()
    )

    private fun getAccessToken(): String {
        return accessToken?.token ?: throw IllegalStateException("Token is null")
    }

    companion object {
        private const val RETRY_TIMEOUT_MILLIS = 3000L
    }
}