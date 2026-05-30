package com.illareklab.demodata.ui.screens

import android.Manifest
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState
import com.illareklab.demodata.workers.DelayedNotificationWorker
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun NotificationsScreen() {
    val context = LocalContext.current
    var mensaje by remember { mutableStateOf("") }
    var ultimoEnvio by remember { mutableStateOf<String?>(null) }
    var contadorProgramadas by remember { mutableStateOf(0) }

    val notifPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        rememberPermissionState(Manifest.permission.POST_NOTIFICATIONS) else null

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (notifPermission != null && !notifPermission.status.isGranted) {
            Button(onClick = { notifPermission.launchPermissionRequest() }) {
                Text("Permitir Notificaciones")
            }
        }

        OutlinedTextField(
            value = mensaje, onValueChange = { mensaje = it },
            label = { Text("Mensaje de la notificación") },
            minLines = 2, maxLines = 4,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val request = OneTimeWorkRequestBuilder<DelayedNotificationWorker>()
                    .setInitialDelay(10, TimeUnit.SECONDS)
                    .setInputData(workDataOf(DelayedNotificationWorker.INPUT_MESSAGE to mensaje))
                    .build()
                WorkManager.getInstance(context).enqueue(request)
                ultimoEnvio = mensaje
                contadorProgramadas++
                mensaje = ""
            },
            enabled = mensaje.isNotBlank() && contadorProgramadas < 5,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.NotificationAdd, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Programar notificación (10 s)")
        }

        if (contadorProgramadas >= 5) {
            Text("Límite de notificaciones (5) alcanzado.", color = MaterialTheme.colorScheme.error)
        }
        
        if (ultimoEnvio != null) {
            Text("Última programada: $ultimoEnvio", style = MaterialTheme.typography.bodySmall)
        }
    }
}
