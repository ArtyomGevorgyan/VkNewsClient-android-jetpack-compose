package com.example.vknewsclient.data.mapper

import com.example.vknewsclient.data.model.NewsFeedResponseDto
import com.example.vknewsclient.domain.entity.FeedPost
import com.example.vknewsclient.domain.entity.PostComment
import com.example.vknewsclient.domain.entity.StatisticsType
import com.example.vknewsclient.util.mapTimestampToDate
import com.sumin.vknewsclient.data.model.CommentsResponseDto
import jakarta.inject.Inject
import kotlin.math.absoluteValue

class NewsFeedMapper @Inject constructor() {

    fun mapResponseToPosts(responseDto: NewsFeedResponseDto): List<FeedPost> {
        val result = mutableListOf<FeedPost>()

        val posts = responseDto.newsFeedContent.posts
        val groups = responseDto.newsFeedContent.groups

        for (post in posts) {
            val group = groups.find { it.id == post.groupId.absoluteValue } ?: continue
            val feedPost = FeedPost(
                id = post.id,
                groupId = post.groupId,
                groupName = group.name,
                publishDate = mapTimestampToDate(post.date * 1000),
                groupImageUrl = group.imageUrl,
                contentText = post.text,
                contentImageUrl = post.attachments?.firstOrNull()?.photo?.photoUrls?.lastOrNull()?.url,
                statistics = mapOf(
                    StatisticsType.VIEWS to post.views.count,
                    StatisticsType.SHARES to post.reposts.count,
                    StatisticsType.COMMENTS to post.comments.count,
                    StatisticsType.LIKES to post.likes.count,
                ),
                isLiked = post.likes.userLikes > 0
            )
            result.add(feedPost)
        }

        return result
    }

    fun mapResponseToComments(response: CommentsResponseDto): List<PostComment> {
        val result = mutableListOf<PostComment>()

        val comments = response.content.comments
        val profiles = response.content.profiles

        for (comment in comments) {
            if (comment.text.isBlank()) continue
            val author = profiles.firstOrNull { it.id == comment.authorId } ?: continue
            val postComment = PostComment(
                id = comment.id,
                authorName = "${author.firstName} ${author.lastName}",
                authorAvatarUrl = author.avatarUrl,
                commentText = comment.text,
                publishDate = mapTimestampToDate(comment.date * 1000)
            )
            result.add(postComment)
        }
        return result
    }
}