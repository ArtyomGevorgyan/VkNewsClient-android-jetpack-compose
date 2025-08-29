package com.example.vknewsclient.domain.usecase

import com.example.vknewsclient.domain.repositoryclass.AuthRepository
import jakarta.inject.Inject

class AuthorizeUseCase @Inject constructor(
    private val repository: AuthRepository
) {

    suspend operator fun invoke() {
        repository.authorize()
    }
}