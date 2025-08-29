package com.example.vknewsclient.presentation.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vknewsclient.domain.entity.FeedPost
import com.example.vknewsclient.domain.usecase.ChangeLikeStatusUseCase
import com.example.vknewsclient.domain.usecase.DeletePostUseCase
import com.example.vknewsclient.domain.usecase.GetRecommendationsUseCase
import com.example.vknewsclient.domain.usecase.LoadNextDataUseCase
import jakarta.inject.Inject
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NewsFeedViewModel @Inject constructor(
    private val getRecommendationsUseCase: GetRecommendationsUseCase,
    private val loadNextDataUseCase: LoadNextDataUseCase,
    private val changeLikeStatusUseCase: ChangeLikeStatusUseCase,
    private val deletePostUseCase: DeletePostUseCase
) : ViewModel() {

    private val _screenState = MutableStateFlow<NewsFeedScreenState>(NewsFeedScreenState.Loading)
    val screenState = _screenState.asStateFlow()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable->
        _screenState.value = NewsFeedScreenState.Error(throwable.message)
    }

    init {
        startObservingRepository()
    }

    fun startObservingRepository() {
        viewModelScope.launch(exceptionHandler) {
            getRecommendationsUseCase()
                .filter { it.isNotEmpty() }
                .collect {
                    _screenState.value = NewsFeedScreenState.Posts(it)
                }
        }
    }

    fun loadNextRecommendations() {
        _screenState.update {
            NewsFeedScreenState.Posts(
                posts = getRecommendationsUseCase().value,
                nextDataIsLoading = true
            )
        }
        viewModelScope.launch {
            loadNextDataUseCase()
        }
    }

    fun changeLikeStatus(feedPost: FeedPost) {
        viewModelScope.launch(exceptionHandler) {
            changeLikeStatusUseCase(feedPost)
        }
    }

    fun removePost(feedPost: FeedPost) {
        viewModelScope.launch(exceptionHandler) {
            deletePostUseCase(feedPost)
        }
    }
}