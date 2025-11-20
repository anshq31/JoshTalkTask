package com.ansh.joshtask.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFAudio.AVAudioQualityMedium
import platform.AVFAudio.AVAudioRecorder
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayAndRecord
import platform.AVFAudio.AVEncoderAudioQualityKey
import platform.AVFAudio.AVFormatIDKey
import platform.AVFAudio.AVNumberOfChannelsKey
import platform.AVFAudio.AVSampleRateKey
import platform.AVFAudio.setActive
import platform.Foundation.NSString
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.stringByAppendingPathComponent
import platform.posix.pow

@OptIn(ExperimentalForeignApi::class)
private class IosAudioRecorder : AudioRecorder{
    private var recorder : AVAudioRecorder? = null

    init {
        val session = AVAudioSession.sharedInstance()

        try {
            session.setCategory(AVAudioSessionCategoryPlayAndRecord,null)
            session.setActive(true,null)
        }catch (e: Exception){
            println("IOSAudioRecorder: Failed to setup audio session. ${e.message}")
            e.printStackTrace()
        }
    }

    override fun startRecording(outputFilePath: String) {
        if (recorder != null){
            stopRecording()
        }

        val finalPath =if (outputFilePath.startsWith("/")){
            outputFilePath
        }else{
            val tempDir = NSTemporaryDirectory() as NSString
            tempDir.stringByAppendingPathComponent(outputFilePath)
        }

        val url = NSURL.fileURLWithPath(outputFilePath)
        val settings = mapOf<Any?,Any>(
            AVFormatIDKey to 1,
            AVSampleRateKey to 44100.0,
            AVNumberOfChannelsKey to 1,
            AVEncoderAudioQualityKey to AVAudioQualityMedium
        )

        try {
            val newRecorder = AVAudioRecorder(url,settings,null)
            newRecorder.setMeteringEnabled(true)
            newRecorder.prepareToRecord()
            newRecorder.record()
            recorder = newRecorder
        }catch (e: Exception){
            println("IOSAudioRecorder: Failed to start recording. ${e.message}")
            e.printStackTrace()
        }

    }


    override fun stopRecording() {
        recorder?.stop()
        recorder = null
    }

    override fun getAmplitude(): Double {
        recorder?.updateMeters()
        val power = recorder?.averagePowerForChannel(0u)?:-160.0f

        val linearAmplitude = pow(10.0, power.toDouble()/20.0)
        return (linearAmplitude * 32767).coerceAtLeast(0.0)
    }

    override fun isRecording(): Boolean {
        return  recorder?.isRecording()?:false
    }

    override fun release() {
        if (isRecording()){
            stopRecording()
        }
    }

}

actual interface AudioRecorder {
    actual fun startRecording(outputFilePath: String)
    actual fun stopRecording()
    actual fun getAmplitude(): Double
    actual fun isRecording(): Boolean
    actual fun release()
}

@Composable
actual fun rememberAudioRecorder(): AudioRecorder {
    val recorder = remember { IosAudioRecorder() }
    DisposableEffect(Unit){
        onDispose {
            recorder.release()
        }
    }
    return recorder
}