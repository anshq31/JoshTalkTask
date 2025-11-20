package com.ansh.joshtask.platform

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.io.File

actual interface AudioPlayer {
    actual fun play(filePath: String, onCompletion: () -> Unit)
    actual fun stop()
    actual fun isPlaying(): Boolean
    actual fun release()
}

private class AndroidAudioPlayer(private val context: Context) : AudioPlayer{
    private var mediaPlayer : MediaPlayer? = null
    private val TAG = "AudioPlayer"
    override fun play(filePath: String, onCompletion: () -> Unit) {
        stop()

        val file = File(filePath)
        val targetFile = if (file.isAbsolute){
            file
        }else{
            File(context.cacheDir,filePath)
        }
        if (!targetFile.exists()){
            Log.e(TAG, "File not found: ${targetFile.absolutePath}")
            onCompletion()
            return
        }

        mediaPlayer = MediaPlayer().apply {
            try {
                setDataSource(targetFile.absolutePath)
                prepare()
                start()
                setOnCompletionListener {
                    onCompletion()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Playback failed: ${e.message}")
                e.printStackTrace()
                stop()
                onCompletion()
            }
        }
    }

    override fun stop() {
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.stop()
            }
            mediaPlayer?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        mediaPlayer = null
    }

    override fun isPlaying(): Boolean {
        return mediaPlayer?.isPlaying ?: false
    }

    override fun release() {
        stop()
    }
}

@Composable
actual fun rememberAudioPlayer(): AudioPlayer {
    val context = LocalContext.current
    val player = remember { AndroidAudioPlayer(context.applicationContext) }
    DisposableEffect(Unit) {
        onDispose { player.release() }
    }
    return player
}