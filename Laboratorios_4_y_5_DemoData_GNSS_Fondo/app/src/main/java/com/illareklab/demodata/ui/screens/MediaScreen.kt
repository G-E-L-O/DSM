package com.illareklab.demodata.ui.screens

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.illareklab.demodata.data.local.entity.MediaEntity
import com.illareklab.demodata.ui.viewmodel.MediaViewModel
import java.io.File

@Composable
fun MediaScreen(vm: MediaViewModel) {
    val context = LocalContext.current
    var pendingFile by remember { mutableStateOf<File?>(null) }
    var videoStartTimeMs by remember { mutableStateOf(0L) }
    val mediaList by vm.mediaList.collectAsStateWithLifecycle()

    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingFile
        if (success && file != null && file.exists()) {
            vm.onPhotoCaptured(file.absolutePath, widthPx = 0, heightPx = 0)
        } else {
            file?.takeIf { it.exists() }?.delete()
        }
        pendingFile = null
    }

    val videoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        val file = pendingFile
        if (success && file != null && file.exists()) {
            val durationMs = System.currentTimeMillis() - videoStartTimeMs
            vm.onVideoCaptured(file.absolutePath, durationMs)
        } else {
            file?.takeIf { it.exists() }?.delete()
        }
        pendingFile = null
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val file = vm.newPhotoFile()
                    val uri  = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                    pendingFile = file
                    photoLauncher.launch(uri)
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.PhotoCamera, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Foto")
            }

            Button(
                onClick = {
                    val file = vm.newVideoFile()
                    val uri  = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                    pendingFile = file
                    videoStartTimeMs = System.currentTimeMillis()
                    videoLauncher.launch(uri)
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Videocam, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Video")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items = mediaList, key = { it.id }) { media ->
                MediaItemRow(media = media, onDelete = { vm.delete(media) })
            }
        }
    }
}

@Composable
fun MediaItemRow(media: MediaEntity, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = File(media.filePath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Tipo: ${media.type}", style = MaterialTheme.typography.titleSmall)
                Text("Tamaño: ${media.sizeBytes / 1024} KB", style = MaterialTheme.typography.bodySmall)
                if (media.durationMs != null) {
                    Text("Duración: ${media.durationMs / 1000}s", style = MaterialTheme.typography.bodySmall)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Borrar", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
