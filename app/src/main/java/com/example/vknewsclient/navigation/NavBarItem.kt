package com.example.vknewsclient.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.vknewsclient.R

enum class NavBarItem(
    val screenRoute: String,
    val titleResId: Int,
    val icon: ImageVector
) {
    HOME(
        screenRoute = Screen.Home.route,
        titleResId = R.string.navigation_item_home,
        icon = Icons.Outlined.Home
    ),
    FAVOURITE(
        screenRoute = Screen.Favourite.route,
        titleResId = R.string.navigation_item_favourite,
        icon = Icons.Outlined.Favorite
    ),
    PROFILE(
        screenRoute = Screen.Profile.route,
        titleResId = R.string.navigation_item_profile,
        icon = Icons.Outlined.Person
    )
}