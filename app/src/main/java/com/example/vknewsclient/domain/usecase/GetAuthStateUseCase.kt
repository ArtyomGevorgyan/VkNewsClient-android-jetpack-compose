package com.example.vknewsclient.domain.usecase

import com.example.vknewsclient.domain.entity.AuthState
import com.example.vknewsclient.domain.repositoryclass.AuthRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.StateFlow

class GetAuthStateUseCase @Inject constructor(
    private val repository: AuthRepository
) {

    operator fun invoke(): StateFlow<AuthState> {
        return repository.getAuthStateFlow()
    }
}