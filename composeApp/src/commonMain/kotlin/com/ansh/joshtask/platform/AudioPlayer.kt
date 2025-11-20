package com.ansh.joshtask.platform

import androidx.compose.runtime.Composable

expect interface AudioPlayer{
    fun play(filePath: String, onCompletion: ()-> Unit)
    fun stop()
    fun isPlaying(): Boolean
    fun release()
}

@Composable
expect fun rememberAudioPlayer(): AudioPlayer