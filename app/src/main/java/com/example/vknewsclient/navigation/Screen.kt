package com.example.vknewsclient.navigation

import android.net.Uri
import com.example.vknewsclient.domain.entity.FeedPost
import com.google.gson.Gson

sealed class Screen(val route: String) {

    object Home: Screen("home")
    object NewsFeed: Screen("news_feed")
    object Comments: Screen("comments") {
        const val NAV_ARG_KEY = "feed_post"

        fun buildSendRoute(feedPost: FeedPost): String {
            val feedPostJson = Gson().toJson(feedPost)
            return "$route/${Uri.encode(feedPostJson)}"
        }

        fun buildReceiveRoute(): String {
            return "$route/{$NAV_ARG_KEY}"
        }
    }
    object Favourite: Screen("favourite")
    object Profile: Screen("profile")
}