package com.example.pausasactivas.ui

import android.media.MediaPlayer
import android.net.Uri
import android.os.Environment
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import com.example.pausasactivas.R
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun EjercicioScreen(
    onFotoTomada: (Uri) -> Unit,
    onSalirSinRegistrar: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var mostrarBotonFoto by remember { mutableStateOf(false) }
    var fotoUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && fotoUri != null) onFotoTomada(fotoUri!!)
    }

    // Iniciar audio
    LaunchedEffect(Unit) {
        val player = MediaPlayer.create(context, R.raw.instrucciones)
        mediaPlayer = player
        player.start()

        // Calcular cuando mostrar el botón
        val duracionMs = player.duration
        val tiempoMostrar = (duracionMs - 15_000).coerceAtLeast(0)

        // Delay seguro
        kotlinx.coroutines.delay(tiempoMostrar.toLong())
        mostrarBotonFoto = true

        // Escuchar finalización
        player.setOnCompletionListener {
            mostrarBotonFoto = true
        }
    }

    // Liberar recursos al salir
    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Ejercicio en curso...", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    setVideoURI(Uri.parse("android.resource://${ctx.packageName}/${R.raw.pausa_video}"))
                    setOnPreparedListener { mp -> mp.isLooping = true; start() }
                }
            },
            modifier = Modifier.fillMaxWidth().height(300.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            onSalirSinRegistrar()
        }) { Text("❌ Salir sin registrar pausa") }

        Spacer(modifier = Modifier.height(16.dp))

        if (mostrarBotonFoto) {
            Button(onClick = {
                val timeStamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                val storageDir = activity?.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
                val file = File(storageDir, "PAUSA_${timeStamp}.jpg")
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                fotoUri = uri
                launcher.launch(uri)
            }) {
                Text("📸 Tomar foto como evidencia")
            }
        } else {
            Text("Reproduciendo indicaciones...", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
