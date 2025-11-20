package com.ansh.joshtask.ui.screens.imageDescription

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import coil3.compose.AsyncImage
import com.ansh.joshtask.platform.rememberAudioPlayer
import com.ansh.joshtask.platform.rememberAudioRecorder
import com.ansh.joshtask.theme.Dimens
import com.ansh.joshtask.theme.NeoBackground
import com.ansh.joshtask.theme.NeoError
import com.ansh.joshtask.theme.NeoPrimary
import com.ansh.joshtask.theme.NeoSuccess
import com.ansh.joshtask.theme.NeoSurface
import com.ansh.joshtask.theme.NeoTextDark
import com.ansh.joshtask.theme.NeoTextMedium
import com.ansh.joshtask.theme.NeoWhite
import com.ansh.joshtask.ui.screens.components.NeoButton
import com.ansh.joshtask.ui.screens.components.NeoCard

object ImageDescriptionScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = rememberScreenModel { ImageDescriptionModel() }
        val uiState by screenModel.uiState.collectAsState()
        val recorder = rememberAudioRecorder()
        val player = rememberAudioPlayer()

        if (uiState.isSubmitted) {
            LaunchedEffect(Unit) { navigator.pop() }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NeoBackground)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Dimens.paddingLarge),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Describe Image",
                    style = MaterialTheme.typography.headlineMedium,
                    color = NeoTextDark,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 9.dp)
                )

                Spacer(Modifier.height(Dimens.paddingMedium))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp) // Reduced from 280dp
                        .shadow(Dimens.elevationMedium, RoundedCornerShape(Dimens.cornerRadiusLarge))
                        .background(NeoSurface, RoundedCornerShape(Dimens.cornerRadiusLarge))
                        .clip(RoundedCornerShape(Dimens.cornerRadiusLarge))
                ) {
                    AsyncImage(
                        model = uiState.imageUrl,
                        contentDescription = "Task Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(Modifier.height(Dimens.paddingMedium))

                Text(
                    text = "Describe what you see in your native language.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeoTextMedium,
                    textAlign = TextAlign.Center
                )
                // Timer
                if (uiState.error != null) {
                    Text(uiState.error!!, color = NeoError, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(8.dp))
                }

                val timerColor by animateColorAsState(
                    if (uiState.recordedDuration in 10..20) NeoSuccess else NeoTextDark
                )
                Text(
                    text = "${uiState.recordedDuration}s",
                    style = MaterialTheme.typography.displayMedium,
                    color = timerColor,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(24.dp))

                // Logic Switch
                val showReviewMode = uiState.audioPath != null && uiState.recordedDuration > 0 && !uiState.isRecording && uiState.error == null

                if (!showReviewMode) {


                    var isPressed by remember { mutableStateOf(false) }
                    val scale by animateFloatAsState(if (isPressed) 0.9f else 1f)

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(100.dp)
                            .scale(scale)
                            .shadow(if (isPressed) 4.dp else 12.dp, CircleShape, spotColor = NeoPrimary.copy(alpha = 0.5f))
                            .background(NeoPrimary, CircleShape)
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    down.consume()

                                    try {
                                        isPressed = true
                                        screenModel.startRecording(recorder, "image_desc.mp3")
                                        waitForUpOrCancellation()
                                    } finally {
                                        isPressed = false
                                        screenModel.stopRecording(recorder)
                                    }
                                }
                            }
                    ) {
                        Icon(Icons.Default.Mic, null, tint = NeoWhite, modifier = Modifier.size(48.dp))
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Press and Hold to Record",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeoTextMedium
                    )
                } else {

                    NeoCard{
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(NeoPrimary)
                                    .clickable { screenModel.togglePlayback(player) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play",
                                    tint = NeoWhite
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (uiState.isPlaying) "Playing..." else "Review Recording",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeoTextMedium
                                )
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { uiState.playbackProgress },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                                    color = NeoPrimary,
                                    trackColor = NeoBackground
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(32.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        NeoButton(
                            text = "Retry",
                            onClick = { screenModel.reset() },
                            containerColor = NeoError.copy(alpha = 0.1f),
                            modifier = Modifier.weight(1f)
                        )
                        NeoButton(
                            text = "Submit",
                            onClick = { screenModel.submitTask() },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.weight(1f)) // Bottom spacing
            }
        }
    }
}