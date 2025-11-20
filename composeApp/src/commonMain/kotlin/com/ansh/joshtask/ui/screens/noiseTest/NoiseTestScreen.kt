package com.ansh.joshtask.ui.screens.noiseTest

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.ScreenKey
import cafe.adriel.voyager.core.screen.uniqueScreenKey
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.ansh.joshtask.platform.rememberAudioRecorder
import com.ansh.joshtask.theme.Dimens
import com.ansh.joshtask.theme.NeoBackground
import com.ansh.joshtask.theme.NeoError
import com.ansh.joshtask.theme.NeoPrimary
import com.ansh.joshtask.theme.NeoSuccess
import com.ansh.joshtask.theme.NeoTextDark
import com.ansh.joshtask.theme.NeoTextMedium
import com.ansh.joshtask.ui.screens.components.CircularAudioWave
import com.ansh.joshtask.ui.screens.components.NeoButton
import com.ansh.joshtask.ui.screens.components.NeoCard
import com.ansh.joshtask.ui.screens.selection.TaskSelectionScreen

object NoiseTestScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow

        val screenModel = rememberScreenModel { NoiseTestScreenModel() }
        val uiState by screenModel.uiState.collectAsState()

        val audioRecorder = rememberAudioRecorder()

        Box(modifier = Modifier
            .fillMaxSize()
            .background(NeoBackground)){

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Dimens.paddingLarge),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "Environment Check",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeoTextMedium,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(Dimens.paddingSmall))

                Text(
                    text = "Noise Level",
                    style = MaterialTheme.typography.headlineMedium,
                    color = NeoTextDark,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(48.dp))

                NeoCard {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(Dimens.paddingMedium)
                    ) {
                        Box(contentAlignment = Alignment.Center){
                            val normalizedAmp = (uiState.currentDb / 60f).coerceIn(0f,1f)

                            val waveColour = when(uiState.state){
                                NoiseTestState.Pass -> NeoSuccess
                                NoiseTestState.Fail -> NeoError
                                else -> NeoPrimary
                            }

                            CircularAudioWave(
                                amplitude = normalizedAmp,
                                modifier = Modifier.size(200.dp),
                                activeColor = waveColour
                            )

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${uiState.currentDb.toInt()}",
                                    style = MaterialTheme.typography.displayLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NeoTextDark
                                )
                                Text(
                                    text = "dB",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NeoTextMedium
                                )
                            }
                        }

                        Spacer(Modifier.height(Dimens.paddingLarge))

                        val statusText = when (uiState.state) {
                            NoiseTestState.Idle -> "Ready to test"
                            NoiseTestState.Testing -> "Listening..."
                            NoiseTestState.Pass -> "Great! It's quiet here."
                            NoiseTestState.Fail -> "Too loud. Move somewhere quieter."
                        }

                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            color = when (uiState.state) {
                                NoiseTestState.Pass -> NeoSuccess
                                NoiseTestState.Fail -> NeoError
                                else -> NeoTextMedium
                            }
                        )
                    }
                }

                Spacer(Modifier.height(48.dp))

                when (uiState.state) {
                    NoiseTestState.Idle -> {
                        NeoButton(
                            text = "Start Noise Test",
                            onClick = {
                            // We need a dummy path. The file won't be saved,
                            // but the recorder needs it.
                            // In a real app, this would come from a file utility.
                            screenModel.startTest(audioRecorder, "temp_noise_test.mp3")
                        })
                    }
                    NoiseTestState.Testing -> {
                        NeoButton(
                            text = "Testing...",
                            onClick = {},
                            enabled = false
                        )
                    }
                    NoiseTestState.Pass -> {
                        NeoButton(
                            text = "Continue to Tasks",
                            onClick = { navigator.replace(TaskSelectionScreen) },
                            containerColor = NeoSuccess
                        )
                    }
                    NoiseTestState.Fail -> {
                        NeoButton(
                            text = "Try Again",
                            onClick = { screenModel.reset() },
                            containerColor = NeoError
                        )
                    }
                }
            }
        }
    }
}