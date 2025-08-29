package com.example.vknewsclient.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vknewsclient.domain.usecase.AuthorizeUseCase
import com.example.vknewsclient.domain.usecase.GetAuthStateUseCase
import jakarta.inject.Inject
import kotlinx.coroutines.launch

class MainViewModel @Inject constructor(
    getAuthStateUseCase: GetAuthStateUseCase,
    private val authorizeUseCase: AuthorizeUseCase
): ViewModel() {

    var authState = getAuthStateUseCase()

    fun authorize() {
        viewModelScope.launch {
            authorizeUseCase()
        }
    }
}