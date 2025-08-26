package com.example.pausasactivas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch


@Composable
fun AreaRegistroScreen(onAreaSaved: () -> Unit) {
    val context = LocalContext.current
    val dataStore = DataStoreManager(context)

    val scope = rememberCoroutineScope()

    var areaName by remember { mutableStateOf(TextFieldValue("")) }
    var isAreaSaved by remember { mutableStateOf(false) }

    val savedAreaNameFlow = dataStore.areaName
    val savedAreaName by savedAreaNameFlow.collectAsState(initial = "")

    LaunchedEffect(key1 = savedAreaName) {
        if (!savedAreaName.isNullOrEmpty()) {
            isAreaSaved = true
            onAreaSaved()
        }
    }


    if (!isAreaSaved) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Ingrese su área", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = areaName,
                onValueChange = { areaName = it },
                label = { Text("Área") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    scope.launch {
                        dataStore.saveArea(areaName.text)
                        onAreaSaved()
                    }
                },
                enabled = areaName.text.isNotBlank()
            ) {
                Text("Guardar y continuar")
            }
        }
    }
}
