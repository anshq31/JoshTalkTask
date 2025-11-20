package com.ansh.joshtask.ui.screens.imageDescription

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.ansh.joshtask.data.TaskRepository
import com.ansh.joshtask.domain.TaskType
import com.ansh.joshtask.platform.AudioPlayer
import com.ansh.joshtask.platform.AudioRecorder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.TimeMark
import kotlin.time.TimeSource

class ImageDescriptionModel : ScreenModel {

    private val repository = TaskRepository()
    private val _uiState = MutableStateFlow(ImageDescUiState())
    val uiState = _uiState.asStateFlow()

    private var timerJob : Job? = null
    private var startTime : TimeMark? = null
    private var playbackJob: Job? = null

    fun startRecording(recorder : AudioRecorder, path : String){
        if (_uiState.value.isRecording) return

        _uiState.update { it.copy(isRecording =  true , error = null, audioPath = path) }

        try {
            recorder.startRecording(path)
            startTime = TimeSource.Monotonic.markNow()

            timerJob = screenModelScope.launch {
                while (true){
                    delay(100)
                    val duration = startTime?.elapsedNow()?.inWholeSeconds?.toInt() ?: 0
                    _uiState.update { it.copy(recordedDuration = duration) }
                }
            }
        }catch (e: Exception){
            _uiState.update { it.copy(isRecording = false, error = "Failed to Start Recording") }
        }
    }

    fun stopRecording(recorder: AudioRecorder){
        if (!_uiState.value.isRecording) return

        recorder.stopRecording()
        timerJob?.cancel()

        val duration = startTime?.elapsedNow()?.inWholeSeconds?.toInt() ?:0
        _uiState.update { it.copy(isRecording = false, recordedDuration = duration) }
    }

    fun togglePlayback(player: AudioPlayer) {
        val state = _uiState.value
        if (state.audioPath == null) return

        if (state.isPlaying) {
            // Stop
            player.stop()
            playbackJob?.cancel()
            _uiState.update { it.copy(isPlaying = false, playbackProgress = 0f) }
        } else {
            // Play
            _uiState.update { it.copy(isPlaying = true, playbackProgress = 0f) }
            player.play(state.audioPath) {
                // On Completion
                playbackJob?.cancel()
                _uiState.update { it.copy(isPlaying = false, playbackProgress = 1f) }
            }

            val totalMs = state.recordedDuration * 1000L
            if (totalMs > 0) {
                playbackJob = screenModelScope.launch {
                    val start = TimeSource.Monotonic.markNow()
                    while (true) {
                        delay(50)
                        val elapsed = start.elapsedNow().inWholeMilliseconds
                        val progress = (elapsed.toFloat() / totalMs).coerceIn(0f, 1f)
                        _uiState.update { it.copy(playbackProgress = progress) }
                        if (progress >= 1f) break
                    }
                }
            }
        }
    }

    fun reset() {
        _uiState.update { it.copy(
            isRecording = false,
            recordedDuration = 0,
            audioPath = null,
            error = null,
            isPlaying = false,
            playbackProgress = 0f
        )}
    }

    fun submitTask(){
        val state = _uiState.value
        if (state.recordedDuration <10){
            _uiState.update { it.copy(error = "Recording too short (min 10s).") }
            return
        }
        if (state.recordedDuration > 20) {
            _uiState.update { it.copy(error = "Recording too long (max 20s).") }
            return
        }

        if (state.audioPath != null) {
            repository.saveTask(
                taskType = TaskType.IMAGE_DESCRIPTION,
                durationSec = state.recordedDuration,
                audioPath = state.audioPath,
                imagePathOrUrl = state.imageUrl
            )
            _uiState.update { it.copy(isSubmitted = true) }
        }
    }
}