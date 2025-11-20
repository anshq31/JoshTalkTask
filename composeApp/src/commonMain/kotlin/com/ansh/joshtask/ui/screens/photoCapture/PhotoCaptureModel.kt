package com.ansh.joshtask.ui.screens.photoCapture

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.ansh.joshtask.data.TaskRepository
import com.ansh.joshtask.domain.TaskType
import com.ansh.joshtask.platform.AudioRecorder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlin.time.TimeMark
import kotlin.time.TimeSource

class PhotoCaptureModel : ScreenModel {
    private val repository = TaskRepository()
    private val _uiState = MutableStateFlow(PhotoCaptureUiState())
    val uiState = _uiState.asStateFlow()

    private var timerJob : Job? = null
    private var startTime: TimeMark? = null

    fun onImageCaptured(path: String?){
        _uiState.update { it.copy(imagePath = path) }
    }

    fun startRecording(recorder: AudioRecorder, path: String){
        if(_uiState.value.isRecording)return

        _uiState.update { it.copy(isRecording = true, error = null, audioPath = path) }

        try {
            recorder.startRecording(path)
            startTime = TimeSource.Monotonic.markNow()
            timerJob = screenModelScope.launch {
                while (true){
                    delay(100)
                    val duration = startTime?.elapsedNow()?.inWholeSeconds?.toInt() ?: 0
                    _uiState.update { it.copy(recorderDuration = duration) }
                }
            }
        }catch (e: Exception){
            _uiState.update { it.copy(isRecording = false, error = "Failed to Start Recording") }
        }
    }

    fun stopRecording(recorder: AudioRecorder){
        if (!_uiState.value.isRecording)return
        recorder.stopRecording()
        timerJob?.cancel()

        val duration = startTime?.elapsedNow()?.inWholeSeconds?.toInt() ?: 0
        _uiState.update { it.copy(isRecording = false, recorderDuration = duration) }
    }

    fun retakePhoto(){
        _uiState.update { it.copy(imagePath = null, recorderDuration = 0, audioPath = null) }
    }

    fun submitTask(){
        val state = _uiState.value
        if (state.imagePath == null){
            _uiState.update { it.copy(error = "Please capture a photo first") }
            return
        }
        if (state.recorderDuration > 0 && state.recorderDuration !in 10..20) {
            _uiState.update { it.copy(error = "Recording must be between 10-20s") }
            return
        }

        repository.saveTask(
            taskType = TaskType.PHOTO_CAPTURE,
            durationSec = state.recorderDuration,
            audioPath = state.audioPath,
            imagePathOrUrl = state.imagePath
        )
        _uiState.update { it.copy(isSubmitted = true) }
    }
}