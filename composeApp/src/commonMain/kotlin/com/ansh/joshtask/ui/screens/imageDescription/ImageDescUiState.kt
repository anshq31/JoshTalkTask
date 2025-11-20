package com.ansh.joshtask.ui.screens.imageDescription

data class ImageDescUiState(
    val imageUrl: String = "https://picsum.photos/id/28/1000/600",
    val isRecording: Boolean = false,
    val recordedDuration: Int = 0,
    val audioPath: String? = null,
    val isPlaying: Boolean = false,
    val playbackProgress: Float = 0f,
    val error: String? = null,
    val isSubmitted: Boolean = false
)
