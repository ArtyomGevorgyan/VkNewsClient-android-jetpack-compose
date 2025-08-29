package com.example.vknewsclient.presentation.comments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.vknewsclient.App
import com.example.vknewsclient.R
import com.example.vknewsclient.domain.entity.FeedPost
import com.example.vknewsclient.domain.entity.PostComment
import com.example.vknewsclient.navigation.TopNavBar
import com.example.vknewsclient.presentation.common.LoadingScreen

@Composable
fun CommentsScreen(
    upperScaffoldPaddingValues: PaddingValues,
    onBackPressed: () -> Unit,
    feedPost: FeedPost
) {
    val component = (LocalContext.current.applicationContext as App)
        .component
        .getCommentsScreenComponentFactory()
        .create(feedPost)

    val viewModel: CommentsViewModel = viewModel(factory = component.getViewModelFactory())
    val screenState by viewModel.screenState.collectAsStateWithLifecycle(CommentsScreenState.Loading)

    Scaffold(
        modifier = Modifier.padding(upperScaffoldPaddingValues),
        topBar = {
            TopNavBar(
                headerText = stringResource(R.string.comments),
                onBackPressed = {
                    onBackPressed()
                }
            )
        }
    ) { paddingValues ->
        when (val currentState = screenState) {
            is CommentsScreenState.Comments -> {
                Comments(
                    comments = currentState.comments,
                    paddingValues = paddingValues
                )
            }
            CommentsScreenState.Loading -> {
                LoadingScreen()
            }
        }
    }
}

@Composable
private fun Comments(
    comments: List<PostComment>,
    paddingValues: PaddingValues
) {
    LazyColumn(
        contentPadding = paddingValues,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(
            items = comments,
            key = { it.id }
        ) { comment ->
            Comment(
                comment = comment
            )
        }
    }
}