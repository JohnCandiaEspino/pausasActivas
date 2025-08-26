package com.example.pausasactivas.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun PausaActivaScreen(
    onIniciarPausa: () -> Unit,
    onVerCalendario: () -> Unit
) {
    val context = LocalContext.current
    val dataStore = DataStoreManager(context)
    val area by dataStore.areaName.collectAsState(initial = "")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Área: $area", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onIniciarPausa) {
            Text("Iniciar pausa activa")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onVerCalendario) {
            Text("Ver calendario")
        }
    }
}
