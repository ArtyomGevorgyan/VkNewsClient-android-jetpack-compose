package com.example.vknewsclient.domain.repositoryclass

import com.example.vknewsclient.domain.entity.AuthState
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {

    fun getAuthStateFlow(): StateFlow<AuthState>

    suspend fun authorize()
}