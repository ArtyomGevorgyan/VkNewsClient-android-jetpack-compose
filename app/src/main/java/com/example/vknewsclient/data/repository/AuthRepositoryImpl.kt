package com.example.vknewsclient.data.repository

import com.example.vknewsclient.extensions.isExpired
import com.example.vknewsclient.domain.entity.AuthState
import com.example.vknewsclient.domain.repositoryclass.AuthRepository
import com.example.vknewsclient.extensions.mergeWith
import com.vk.id.AccessToken
import com.vk.id.VKID
import com.vk.id.VKIDAuthFail
import com.vk.id.auth.VKIDAuthCallback
import com.vk.id.auth.VKIDAuthParams
import com.vk.id.refresh.VKIDRefreshTokenCallback
import com.vk.id.refresh.VKIDRefreshTokenFail
import jakarta.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.stateIn

class AuthRepositoryImpl @Inject constructor() : AuthRepository {

    private val coroutineScope = CoroutineScope(Dispatchers.Default)
    private val updatedAuthStateFlow = MutableSharedFlow<AuthState>()

    private val authStateFlow = callbackFlow {
        val token = VKID.instance.accessToken
        when {
            token == null -> {
                send(AuthState.NotAuthorized)
            }

            token.isExpired() -> {
                refreshToken()
            }

            else -> {
                send(AuthState.Authorized)
            }
        }
        awaitClose {}
    }
        .mergeWith(updatedAuthStateFlow)
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.Lazily,
            initialValue = AuthState.Loading
        )

    override fun getAuthStateFlow(): StateFlow<AuthState> = authStateFlow

    private suspend fun ProducerScope<AuthState>.refreshToken() {
        VKID.instance.refreshToken(
            callback = object : VKIDRefreshTokenCallback {
                override fun onSuccess(token: AccessToken) {
                    trySend(AuthState.Authorized)
                }

                override fun onFail(fail: VKIDRefreshTokenFail) {
                    trySend(AuthState.NotAuthorized)
                }
            }
        )
    }

    override suspend fun authorize() {
        VKID.instance.authorize(
            callback = object : VKIDAuthCallback {
                override fun onAuth(accessToken: AccessToken) {
                    updatedAuthStateFlow.tryEmit(AuthState.Authorized)
                }

                override fun onFail(fail: VKIDAuthFail) {
                    updatedAuthStateFlow.tryEmit(AuthState.NotAuthorized)
                }
            },
            params = VKIDAuthParams {
                scopes = setOf("wall", "friends")
            }
        )
    }
}