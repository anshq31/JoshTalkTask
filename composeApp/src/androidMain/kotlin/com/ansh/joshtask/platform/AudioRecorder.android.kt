package com.ansh.joshtask.platform

import android.content.ContentValues.TAG
import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.io.File

private class AndroidAudioRecorder(
    private val context: Context
) : AudioRecorder {

    private var recorder: MediaRecorder? = null
    private val TAG = "AudioRecorder"

    private fun createRecorder(): MediaRecorder {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
    }

    // 3. --- This 'override' now matches the 'expect interface' ---
    override fun startRecording(outputFilePath: String) {
        if (recorder != null) {
            stopRecording() // Stop previous one if any
        }



        val file = File(outputFilePath)
        val finalPath = if (file.isAbsolute){
            outputFilePath
        }else{
            File(context.cacheDir,outputFilePath).absolutePath
        }

        // We create the recorder first
        val newRecorder = createRecorder()

        try {
            // We configure it in an 'apply' block
            newRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(finalPath)

                // prepare() and start() are methods of 'this' (the MediaRecorder)
                // They do not need to be imported.
                prepare()
                start()
            }
            // Only assign the recorder to our class property if it successfully starts
            recorder = newRecorder
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start recording: ${e.message}")
            e.printStackTrace()
            newRecorder.release() // Clean up the failed recorder
            recorder = null
        }
    }

    override fun stopRecording() {
        try {
            recorder?.stop()
        } catch (e: Exception) {
//            e.printStackTrace()
            Log.w(TAG, "Failed to stop recording (was it too short?): ${e.message}")
            // This can fail if stop() is called too quickly after start()
        }
        recorder?.reset()
        recorder?.release()
        recorder = null
    }

    override fun getAmplitude(): Double {
        return try {
            recorder?.maxAmplitude?.toDouble() ?: 0.0
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get amplitude: ${e.message}")
            0.0
        }
    }

    override fun isRecording(): Boolean {
        return recorder != null
    }

    override fun release() {
        if (isRecording()) {
            stopRecording()
        }
    }
}

@Composable
actual fun rememberAudioRecorder(): AudioRecorder {
    val context = LocalContext.current
    val recorder = remember {
        AndroidAudioRecorder(context.applicationContext)
    }

    // This stops the recording if the composable is destroyed
    DisposableEffect(Unit) {
        onDispose {
            recorder.release()
        }
    }

    return recorder
}

actual interface AudioRecorder {
    actual fun startRecording(outputFilePath: String)
    actual fun stopRecording()
    actual fun getAmplitude(): Double
    actual fun isRecording(): Boolean
    actual fun release()
}