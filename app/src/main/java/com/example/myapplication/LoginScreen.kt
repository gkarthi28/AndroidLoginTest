package com.example.myapplication

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun LoginScreen(navController: NavController, viewModel: LoginViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is LoginUiState.CredentialsLoaded -> {
                username = state.username
                password = state.password
                rememberMe = true
            }
            is LoginUiState.Success -> {
                navController.navigate("success")
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        TextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") } ,
            modifier = Modifier.testTag("usernameField")
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.testTag("passwordField")
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = rememberMe,
                onCheckedChange = { rememberMe = it },
                modifier = Modifier.testTag("rememberMeCheckbox")

            )
            Text("Remember Me")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.login(username, password, rememberMe) },
            enabled = uiState != LoginUiState.Loading,
            modifier = Modifier.testTag("loginButton")
        ) {
            Text("Login")
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (uiState) {
            is LoginUiState.Loading -> CircularProgressIndicator(modifier = Modifier.testTag("loadingIndicator"))
            is LoginUiState.Error -> Text(
                text = (uiState as LoginUiState.Error).message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("errorText")
            )
            is LoginUiState.Locked -> Text(
                text = "Account locked after 3 failed attempts",
                color = MaterialTheme.colorScheme.error ,
               modifier = Modifier.testTag("lockedText")
            )
            is LoginUiState.Offline -> Text(
                text = "No internet connection",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("offlineText")
            )
            else -> {}
        }
    }
}
