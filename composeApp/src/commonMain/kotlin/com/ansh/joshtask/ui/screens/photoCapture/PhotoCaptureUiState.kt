package com.ansh.joshtask.ui.screens.photoCapture

data class PhotoCaptureUiState(
    val imagePath : String? = null,
    val isRecording : Boolean = false,
    val recorderDuration : Int =0,
    val audioPath : String? = null,
    val error : String? = null,
    val isSubmitted : Boolean = false
)
