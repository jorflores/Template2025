package com.example.template2025.screens

import android.app.Activity
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.template2025.SignInScreen
import com.example.template2025.viewModel.AppViewModel
import com.example.template2025.viewModel.AuthState

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun LoginScreen(activity: Activity, viewModel: AppViewModel) {

    val uiState by viewModel.auth.collectAsState()



    Column (modifier = Modifier.padding(vertical = 400.dp)) {

        SignInScreen(
            activity = activity,
            onSignedIn = { token ->
                viewModel.exchangeToken(token)
            },
            onError = { uiState.error })

        if (uiState.error != null){
            Column {
                Text(uiState.error.toString())

            }
        }

    }


    }
