package com.example.template2025.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.template2025.viewModel.AppViewModel

@Composable
fun HomeScreen(viewModel: AppViewModel) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        //Text("Pantalla de Inicio")

        val uiState by viewModel.auth.collectAsState()

        Column(modifier = Modifier.padding(16.dp)) {
            Text("Hello ${uiState.user!!.email}, isAdmin=${uiState.user!!.isAdmin}")
        }

    }
}