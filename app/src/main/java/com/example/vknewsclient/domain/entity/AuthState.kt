package com.example.vknewsclient.domain.entity

sealed class AuthState {

    object Loading : AuthState()

    object Authorized: AuthState()

    object NotAuthorized: AuthState()
}