package com.illareklab.demodata.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.illareklab.demodata.data.local.FileStorageManager
import com.illareklab.demodata.data.local.entity.MediaEntity
import com.illareklab.demodata.data.repository.MediaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class MediaViewModel(
    private val mediaRepository: MediaRepository,
    private val fileStorage: FileStorageManager
) : ViewModel() {

    val mediaList = mediaRepository.allMedia.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun newPhotoFile(): File = fileStorage.newPhotoFile()
    fun newVideoFile(): File = fileStorage.newVideoFile()

    fun onPhotoCaptured(filePath: String, widthPx: Int, heightPx: Int) {
        viewModelScope.launch {
            mediaRepository.registerPhoto(filePath, widthPx, heightPx)
        }
    }

    fun onVideoCaptured(filePath: String, durationMs: Long) {
        viewModelScope.launch {
            mediaRepository.registerVideo(filePath, durationMs)
        }
    }

    fun delete(media: MediaEntity) {
        viewModelScope.launch {
            mediaRepository.delete(media)
        }
    }
}
