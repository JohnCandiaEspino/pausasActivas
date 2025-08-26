package com.example.pausasactivas.ui

import android.os.Environment
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.rememberAsyncImagePainter
import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

fun borrarFotosMesAnterior(context: Context) {
    val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: return
    val calendario = Calendar.getInstance()
    calendario.add(Calendar.MONTH, -1) // Mes anterior
    val mesAnterior = calendario.get(Calendar.MONTH) + 1 // 1-based
    val añoAnterior = calendario.get(Calendar.YEAR)

    val archivos = storageDir.listFiles() ?: return
    for (archivo in archivos) {
        val nombre = archivo.name
        if (nombre.startsWith("PAUSA_") && nombre.endsWith(".jpg")) {
            val fechaTexto = nombre.removePrefix("PAUSA_").removeSuffix(".jpg")
            if (fechaTexto.length == 8) {
                val añoArchivo = fechaTexto.substring(0, 4).toIntOrNull()
                val mesArchivo = fechaTexto.substring(4, 6).toIntOrNull()
                if (añoArchivo == añoAnterior && mesArchivo == mesAnterior) {
                    archivo.delete()
                }
            }
        }
    }
}

@Composable
fun CalendarioScreen(onVolver: () -> Unit) {
    val context = LocalContext.current
    val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)

    val hoy = Calendar.getInstance()
    val nombreMes = SimpleDateFormat("MMMM", Locale("es", "ES"))
        .format(hoy.time)
        .replaceFirstChar { it.uppercase() }
    val año = hoy.get(Calendar.YEAR)
    val mes = hoy.get(Calendar.MONTH)
    val diasEnMes = hoy.getActualMaximum(Calendar.DAY_OF_MONTH)

    var imagenSeleccionada by remember { mutableStateOf<File?>(null) }

    LaunchedEffect(Unit) {
        borrarFotosMesAnterior(context)
    }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            "PAUSAS ACTIVAS $nombreMes".uppercase(),
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(16.dp))

        for (dia in 1..diasEnMes) {
            val fecha = String.format("%04d%02d%02d", año, mes + 1, dia)
            val archivo = File(storageDir, "PAUSA_${fecha}.jpg")
            val fechaFormateada = SimpleDateFormat("dd/MM/yy", Locale.US).format(
                GregorianCalendar(año, mes, dia).time
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("DÍA $fechaFormateada", style = MaterialTheme.typography.bodyLarge)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (archivo.exists()) {
                        Text("✅", modifier = Modifier.padding(end = 8.dp))
                        Image(
                            painter = rememberAsyncImagePainter(archivo),
                            contentDescription = "Evidencia día $dia",
                            modifier = Modifier
                                .size(64.dp)
                                .clickable { imagenSeleccionada = archivo }
                        )
                    } else {
                        Text("Sin evidencia", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onVolver) {
            Text("Volver")
        }
    }

    // Diálogo para imagen ampliada
    imagenSeleccionada?.let { file ->
        Dialog(onDismissRequest = { imagenSeleccionada = null }) {
            Surface {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(file),
                        contentDescription = "Imagen ampliada",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { imagenSeleccionada = null }) {
                        Text("Cerrar")
                    }
                }
            }
        }
    }
}
