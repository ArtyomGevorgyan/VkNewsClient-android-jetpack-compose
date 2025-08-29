package com.example.vknewsclient.presentation.comments

import androidx.lifecycle.ViewModel
import com.example.vknewsclient.domain.entity.FeedPost
import com.example.vknewsclient.domain.usecase.GetCommentsUseCase
import jakarta.inject.Inject
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map

class CommentsViewModel @Inject constructor(
    getCommentsUseCase: GetCommentsUseCase,
    feedPost: FeedPost
) : ViewModel() {

    val screenState = getCommentsUseCase(feedPost)
        .filter { it.isNotEmpty() }
        .map { CommentsScreenState.Comments(comments = it) as CommentsScreenState }
}