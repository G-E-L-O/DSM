package com.illareklab.demodata.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.illareklab.demodata.data.local.entity.AudioEntity
import com.illareklab.demodata.ui.viewmodel.AudioViewModel
import java.util.Locale

@Composable
fun AudioScreen(vm: AudioViewModel) {
    val isRecording    by vm.isRecording.collectAsStateWithLifecycle()
    val elapsedSeconds by vm.elapsedSeconds.collectAsStateWithLifecycle()
    val audios         by vm.audios.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isRecording) MaterialTheme.colorScheme.errorContainer
                                 else MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp).fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isRecording) {
                        Icon(Icons.Default.FiberManualRecord, null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(if (isRecording) "Grabando…" else "Detenido")
                }
                Text(
                    text = String.format(Locale.US, "%02d:%02d",
                        elapsedSeconds / 60, elapsedSeconds % 60),
                    style = MaterialTheme.typography.displayMedium,
                    fontFamily = FontFamily.Monospace,
                    color = if (isRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Button(
            onClick = { if (isRecording) vm.stopRecording() else vm.startRecording() },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Icon(if (isRecording) Icons.Default.Stop else Icons.Default.Mic, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isRecording) "Detener grabación" else "Iniciar grabación")
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items = audios, key = { it.id }) { audio ->
                AudioItemRow(audio = audio, onDelete = { vm.delete(audio) })
            }
        }
    }
}

@Composable
fun AudioItemRow(audio: AudioEntity, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Audio: ${audio.format}", style = MaterialTheme.typography.titleMedium)
                Text("Duración: ${audio.durationMs / 1000}s", style = MaterialTheme.typography.bodySmall)
                Text("Tamaño: ${audio.sizeBytes / 1024} KB", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Borrar", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
