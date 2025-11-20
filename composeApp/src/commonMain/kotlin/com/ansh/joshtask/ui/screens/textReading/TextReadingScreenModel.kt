package com.ansh.joshtask.ui.screens.textReading

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.ansh.joshtask.data.TaskRepository
import com.ansh.joshtask.di.DependencyContainer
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


class TextReadingScreenModel: ScreenModel {
    private val repository = TaskRepository()
    private val apiClient = DependencyContainer.apiClient

    private val _uiState = MutableStateFlow(TextReadingUiState())
    val uiState = _uiState.asStateFlow()

    private var recordingJob : Job? = null
    private var timerJob : Job? = null

    private var playbackJob : Job? = null
    private var startTime : TimeMark? = null

    init {
        fetchText()
    }

    private fun fetchText(){
        screenModelScope.launch {
            val text = apiClient.getTextForReadingTask()
            _uiState.update { it.copy(textToRead = text) }
        }
    }

    fun startRecording(recorder : AudioRecorder, path : String){
        if (_uiState.value.isRecording)return
        _uiState.update { it.copy(isRecording = true, error = null, audioPath = path, showCheckboxes = false) }

        try {
            recorder.startRecording(path)
            startTime = TimeSource.Monotonic.markNow()

            timerJob = screenModelScope.launch {
                while (true){
                    delay(100)
                    val duration = startTime?.elapsedNow()?.inWholeSeconds?.toInt() ?:0
                    _uiState.update { it.copy(recordedDuration = duration) }
                }
            }
        }catch (e : Exception){
            _uiState.update { it.copy(isRecording = false, error = "Failed to start recording") }
        }
    }

    fun stopRecording(recorder: AudioRecorder){
        if (!_uiState.value.isRecording)return

        recorder.stopRecording()
        timerJob?.cancel()

        val duration = startTime?.elapsedNow()?.inWholeSeconds?.toInt() ?: 0

        if (duration<10){
            _uiState.update {it.copy(
                isRecording = false,
                error = "Recording too short (min 10s). You recorded $duration s."
            )
            }
        }else if (duration> 20){
           _uiState.update { it.copy(
               isRecording = false,
               error = "Recording too long (max 20s). You recorded $duration s."
           ) }
        }else{
            _uiState.update { it.copy(
                isRecording = false,
                recordedDuration = duration,
                showCheckboxes = true,
                error = null
            ) }
        }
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

    fun updateCheck(index : Int, isChecked: Boolean){
        _uiState.update {
            when (index){
                0-> it.copy(checkNoBackgroundNoise = isChecked)
                1-> it.copy(checkNoMistakes = isChecked)
                2-> it.copy(checkFluent = isChecked)
                else -> it
            }
        }
    }

    fun reset(){
        _uiState.update { it.copy(
            isRecording = false,
            recordedDuration = 0,
            showCheckboxes = false,
            error = null,
            checkNoBackgroundNoise = false,
            checkFluent = false,
            checkNoMistakes = false
        ) }
    }

    fun submitTask(){
        val state = _uiState.value
        if (state.audioPath != null && state.recordedDuration in 10..20){
            repository.saveTask(
                taskType = TaskType.TEXT_READING,
                durationSec = state.recordedDuration,
                audioPath = state.audioPath,
                textContent = state.textToRead
            )
            _uiState.update { it.copy(isSubmitted = true) }
        }
    }
}