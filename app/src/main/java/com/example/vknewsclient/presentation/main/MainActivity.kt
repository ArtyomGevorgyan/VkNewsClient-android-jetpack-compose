package com.example.vknewsclient.presentation.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.vknewsclient.App
import com.example.vknewsclient.domain.entity.AuthState
import com.example.vknewsclient.presentation.common.LoadingScreen
import com.example.vknewsclient.ui.theme.VKNewsClientTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val component = (LocalContext.current.applicationContext as App).component
            val viewModel: MainViewModel = viewModel(factory = component.getViewModelFactory())
            val authState by viewModel.authState.collectAsStateWithLifecycle()

            VKNewsClientTheme {
                when (authState) {
                    is AuthState.Loading -> {
                        LoadingScreen()
                    }
                    is AuthState.Authorized -> {
                        MainScreen()
                    }
                    is AuthState.NotAuthorized -> {
                        LoginScreen {
                            viewModel.authorize()
                        }
                    }
                }
            }
        }
    }
}