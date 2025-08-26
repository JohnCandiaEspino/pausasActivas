package com.example.pausasactivas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import com.example.pausasactivas.ui.theme.PausasActivasTheme
import com.example.pausasactivas.ui.AreaRegistroScreen
import com.example.pausasactivas.ui.PausaActivaScreen // <-- esta la crearemos luego
import com.example.pausasactivas.ui.CalendarioScreen
import com.example.pausasactivas.ui.DataStoreManager
import kotlinx.coroutines.runBlocking
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.first
import com.example.pausasactivas.ui.EjercicioScreen
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat






class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Solicita permiso de cámara al iniciar
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 100)
        }

        // Verificamos si ya hay un área guardada
        val areaGuardada = runBlocking {
            val dataStore = DataStoreManager(applicationContext)
            dataStore.areaName.first()
        }

        setContent {
            PausasActivasTheme {
                val areaRegistrada = remember { mutableStateOf(!areaGuardada.isNullOrEmpty()) }
                var pantallaActual by remember { mutableStateOf("menu") }

                when {
                    !areaRegistrada.value -> {
                        AreaRegistroScreen {
                            areaRegistrada.value = true
                        }
                    }
                    pantallaActual == "menu" -> {
                        PausaActivaScreen(
                            onIniciarPausa = { pantallaActual = "ejercicio" },
                            onVerCalendario = { pantallaActual = "calendario" }
                        )

                    }
                    pantallaActual == "ejercicio" -> {
                        EjercicioScreen(
                            onFotoTomada = { pantallaActual = "menu" },
                            onSalirSinRegistrar = { pantallaActual = "menu" } // <- nuevo callback
                        )

                    }
                    pantallaActual == "calendario" -> {
                        CalendarioScreen(
                            onVolver = { pantallaActual = "menu" }
                        )
                    }

                }
            }
        }

    }
}





