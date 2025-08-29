package com.example.vknewsclient.presentation.main

import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.example.vknewsclient.navigation.AppNavGraph
import com.example.vknewsclient.navigation.BottomNavBar
import com.example.vknewsclient.navigation.Screen
import com.example.vknewsclient.presentation.comments.CommentsScreen
import com.example.vknewsclient.presentation.news.NewsFeedScreen

@Composable
fun MainScreen() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { BottomNavBar(navController) }
    ) { paddingValues ->
        AppNavGraph(
            navHostController = navController,
            newsFeedScreenContent = {
                NewsFeedScreen(
                    paddingValues = paddingValues,
                    onCommentClickListener = { feedPost ->
                        navController.navigate(Screen.Comments.buildSendRoute(feedPost))
                    }
                )
            },
            commentsScreenContent = { feedPost ->
                CommentsScreen(
                    upperScaffoldPaddingValues = paddingValues,
                    onBackPressed = {
                        navController.popBackStack()
                    },
                    feedPost = feedPost
                )
            },
            favouriteScreenContent = { Text(text = "Favourite Screen") },
            profileScreenContent = { Text(text = "Profile Screen") }
        )
    }
}