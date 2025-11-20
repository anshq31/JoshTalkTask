package com.ansh.joshtask.ui.screens.noiseTest

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.ansh.joshtask.platform.AudioRecorder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.log10

class NoiseTestScreenModel : ScreenModel {

    private val _uiState = MutableStateFlow(NoiseTestUiState())
    val uiState = _uiState.asStateFlow()

    private var testJob: Job? = null
    private val dbReadings = mutableListOf<Double>()

    fun startTest(audioRecorder: AudioRecorder, outputFilePath : String){
        if (_uiState.value.state == NoiseTestState.Testing)return
        testJob?.cancel()
        dbReadings.clear()

        _uiState.update { it.copy(state = NoiseTestState.Testing, currentDb = 0f) }

        testJob = screenModelScope.launch {
            try{
                audioRecorder.startRecording(outputFilePath)

                delay(500)

                repeat(25){
                    delay(200)
                    val amplitude = audioRecorder.getAmplitude()

                    val rawDb = (20 * log10(amplitude.coerceAtLeast(1.0)))

                    val calibrateDb = (rawDb - 45.0).coerceIn(0.0,90.0)

                    if (calibrateDb > 0){
                        dbReadings.add(calibrateDb)
                    }

                    println("AudioTest : Amp = $amplitude , Raw =$rawDb , Final = $calibrateDb")

                    _uiState.update { it.copy(currentDb = calibrateDb.toFloat()) }

                }
                audioRecorder.stopRecording()
                processResults()
            }catch (e : Exception){
                audioRecorder.stopRecording()
                _uiState.update { it.copy(state = NoiseTestState.Fail) }
            }
        }
    }

    private fun processResults() {
        if (dbReadings.isEmpty()){
            _uiState.update { it.copy(state = NoiseTestState.Fail) }
            return
        }

        val averageDb = dbReadings.average()

        if (averageDb < 40.0){
            _uiState.update { it.copy(state = NoiseTestState.Pass) }
        }else{
            _uiState.update { it.copy(state = NoiseTestState.Fail) }
        }
    }

    fun reset(){
        testJob?.cancel()
        _uiState.value = NoiseTestUiState()
    }
}
