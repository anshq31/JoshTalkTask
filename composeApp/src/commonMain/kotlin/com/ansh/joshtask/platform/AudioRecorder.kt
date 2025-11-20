package com.ansh.joshtask.platform

import androidx.compose.runtime.Composable

expect interface AudioRecorder {
    fun startRecording(outputFilePath : String)

    fun stopRecording()

    fun getAmplitude(): Double

    fun isRecording(): Boolean

    fun release()
}

@Composable
expect fun rememberAudioRecorder(): AudioRecorder
