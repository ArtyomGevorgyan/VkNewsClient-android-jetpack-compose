package com.example.vknewsclient.extensions

import com.vk.id.AccessToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.merge

fun <T> Flow<T>.mergeWith(another: Flow<T>): Flow<T> {
    return merge(this, another)
}

fun AccessToken.isExpired(): Boolean {
    return expireTime != -1L && System.currentTimeMillis() >= expireTime
}