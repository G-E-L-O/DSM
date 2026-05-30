package com.illareklab.demodata.ui.viewmodel

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.illareklab.demodata.data.local.FileStorageManager
import com.illareklab.demodata.data.repository.AudioRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class AudioViewModel(
    private val context: Context,
    private val audioRepository: AudioRepository,
    private val fileStorage: FileStorageManager
) : ViewModel() {

    val audios  = audioRepository.allAudios.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val count   = audioRepository.count.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private val _isRecording   = MutableStateFlow(false)
    val isRecording = _isRecording.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0)
    val elapsedSeconds = _elapsedSeconds.asStateFlow()

    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null
    private var startTimeMs = 0L
    private var timerJob: Job? = null

    fun startRecording(): Boolean {
        return try {
            val file = fileStorage.newAudioFile("m4a")
            currentFile = file

            val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context)
                      else @Suppress("DEPRECATION") MediaRecorder()

            rec.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }

            recorder = rec
            startTimeMs = System.currentTimeMillis()
            _isRecording.value = true
            _elapsedSeconds.value = 0

            timerJob = viewModelScope.launch {
                while (_isRecording.value) {
                    delay(1_000)
                    _elapsedSeconds.value++
                }
            }
            true
        } catch (e: Exception) { cleanup(); false }
    }

    fun stopRecording() {
        val file = currentFile
        val durationMs = System.currentTimeMillis() - startTimeMs

        try {
            recorder?.apply { stop(); release() }

            if (file != null && file.exists() && durationMs >= 1_000L) {
                viewModelScope.launch {
                    audioRepository.registerAudio(file.absolutePath, durationMs, "AAC")
                }
            } else {
                file?.takeIf { it.exists() }?.delete()
            }
        } catch (e: Exception) {
            file?.takeIf { it.exists() }?.delete()
        } finally {
            cleanup()
        }
    }

    private fun cleanup() {
        timerJob?.cancel(); timerJob = null
        recorder = null; currentFile = null
        _isRecording.value = false; _elapsedSeconds.value = 0
    }

    override fun onCleared() {
        super.onCleared()
        if (_isRecording.value) {
            try { recorder?.apply { stop(); release() } } catch (_: Exception) {}
            currentFile?.takeIf { it.exists() }?.delete()
        }
    }
}
