package com.example.vknewsclient.presentation.comments

import com.example.vknewsclient.domain.entity.PostComment

sealed class CommentsScreenState {

    object Loading: CommentsScreenState()

    data class Comments(val comments: List<PostComment>): CommentsScreenState()
}