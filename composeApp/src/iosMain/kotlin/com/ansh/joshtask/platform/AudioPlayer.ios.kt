package com.ansh.joshtask.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioPlayerDelegateProtocol
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.Foundation.NSString
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.stringByAppendingPathComponent
import platform.darwin.NSObject

actual interface AudioPlayer {
    actual fun play(filePath: String, onCompletion: () -> Unit)
    actual fun stop()
    actual fun isPlaying(): Boolean
    actual fun release()
}

@OptIn(ExperimentalForeignApi::class)
private class IOSAudioPlayer : NSObject(), AudioPlayer, AVAudioPlayerDelegateProtocol {
    private var audioPlayer: AVAudioPlayer? = null
    private var onCompletionCallback: (() -> Unit)? = null

    override fun play(filePath: String, onCompletion: () -> Unit) {
        stop()

        val session = AVAudioSession.sharedInstance()

        try {
            session.setCategory(AVAudioSessionCategoryPlayback, null)
            session.setActive(true, null)
        }catch (e: Exception) {
            println("AudioPlayer: Failed to set session category. ${e.message}")
        }

        val finalPath = if (filePath.startsWith("/")) {
            filePath
        } else {
            val tempDir = NSTemporaryDirectory() as NSString
            tempDir.stringByAppendingPathComponent(filePath)
        }

        val url = NSURL.fileURLWithPath(finalPath)
        try {
            val player = AVAudioPlayer(contentsOfURL = url, error = null)
            player.delegate = this
            if (player.prepareToPlay()){
                player.play()
                audioPlayer = player
                onCompletionCallback = onCompletion
            }else {
                println("AudioPlayer: prepareToPlay failed for $finalPath")
                onCompletion()
            }
        } catch (e: Exception) {
            onCompletion()
        }
    }

    override fun stop() {
        if (audioPlayer?.isPlaying() == true) {
            audioPlayer?.stop()
        }
        audioPlayer = null
        onCompletionCallback = null
    }

    override fun isPlaying(): Boolean {
        return audioPlayer?.isPlaying() ?: false
    }

    override fun release() {
        stop()
    }

    override fun audioPlayerDidFinishPlaying(player: AVAudioPlayer, successfully: Boolean) {
        onCompletionCallback?.invoke()
    }
}

@Composable
actual fun rememberAudioPlayer(): AudioPlayer {
    val player = remember { IOSAudioPlayer() }
    DisposableEffect(Unit) {
        onDispose { player.release() }
    }
    return player
}