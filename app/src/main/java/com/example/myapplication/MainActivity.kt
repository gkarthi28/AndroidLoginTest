package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    private val loginViewModel by viewModels<LoginViewModel> { 
        LoginViewModelFactory(applicationContext, this) 
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = "login") {
                composable("login") {
                    LoginScreen(navController = navController, viewModel = loginViewModel)
                }
                composable("success") {
                    SuccessScreen(navController = navController, viewModel = loginViewModel)
                }
            }
        }
    }
}
