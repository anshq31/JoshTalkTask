package com.ansh.joshtask.ui.screens.textReading

data class TextReadingUiState(
    val textToRead: String = "Loading...",
    val isRecording: Boolean = false,
    val recordedDuration: Int = 0,
    val audioPath: String? = null,
    val isPlaying: Boolean = false,
    val playbackProgress : Float = 0f,
    val error: String? = null,
    val showCheckboxes: Boolean = false,
    val checkNoBackgroundNoise: Boolean = false,
    val checkNoMistakes: Boolean = false,
    val checkFluent: Boolean = false,

    val isSubmitted: Boolean = false
)
