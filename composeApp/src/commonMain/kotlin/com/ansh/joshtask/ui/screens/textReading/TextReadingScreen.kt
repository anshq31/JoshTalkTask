package com.ansh.joshtask.ui.screens.textReading


import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import cafe.adriel.voyager.core.screen.Screen

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.ansh.joshtask.platform.rememberAudioPlayer
import com.ansh.joshtask.platform.rememberAudioRecorder
import com.ansh.joshtask.theme.Dimens
import com.ansh.joshtask.theme.NeoBackground
import com.ansh.joshtask.theme.NeoError
import com.ansh.joshtask.theme.NeoPrimary
import com.ansh.joshtask.theme.NeoSuccess
import com.ansh.joshtask.theme.NeoTextDark
import com.ansh.joshtask.theme.NeoTextMedium
import com.ansh.joshtask.theme.NeoWhite
import com.ansh.joshtask.ui.screens.components.NeoButton
import com.ansh.joshtask.ui.screens.components.NeoCard
import com.ansh.joshtask.ui.screens.components.NeoCheckBox

object TextReadingScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = rememberScreenModel { TextReadingScreenModel() }
        val uiState by screenModel.uiState.collectAsState()
        val recorder = rememberAudioRecorder()
        val player = rememberAudioPlayer()



        if (uiState.isSubmitted) {
            LaunchedEffect(Unit) {
                navigator.pop()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NeoBackground)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Dimens.paddingLarge)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Reading",
                    style = MaterialTheme.typography.headlineMedium,
                    color = NeoTextDark,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 9.dp)
                )

                Spacer(Modifier.height(Dimens.paddingLarge))

                // Content Card
                NeoCard {
                    Column(modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 13.dp)
                    ) {
                        Text(
                            text = "INSTRUCTION",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeoPrimary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Read the passage aloud clearly in your native language.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeoTextMedium
                        )
                        Spacer(Modifier.height(Dimens.paddingSmall))

                        // The Passage
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NeoBackground, shape = MaterialTheme.shapes.medium)
                                .padding(Dimens.paddingMedium)
                        ) {
                            Text(
                                text = uiState.textToRead,
                                style = MaterialTheme.typography.titleMedium,
                                color = NeoTextDark,
                                lineHeight = 24.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(32.dp))

                // Timer & Status
                if (uiState.error != null) {
                    Text(
                        text = uiState.error!!,
                        color = NeoError,
                        style = MaterialTheme.typography.labelLarge
                    )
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
                Text(
                    text = "Target: 10-20s",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeoTextMedium
                )

                Spacer(Modifier.height(32.dp))

                if (!uiState.showCheckboxes) {
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()
                    val scale by animateFloatAsState(if (isPressed) 0.9f else 1f)

                    LaunchedEffect(isPressed) {
                        if (isPressed) screenModel.startRecording(recorder, "reading_task.mp3")
                        else screenModel.stopRecording(recorder)
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(100.dp)
                            .scale(scale)
                            .shadow(
                                elevation = if (isPressed) 4.dp else 12.dp,
                                shape = CircleShape,
                                spotColor = NeoPrimary.copy(alpha = 0.5f)
                            )
                            .background(NeoPrimary, CircleShape)
                    ) {
                        // Invisible button to capture touch
                        Button(
                            onClick = {},
                            interactionSource = interactionSource,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            modifier = Modifier.fillMaxSize(),
                            shape = CircleShape
                        ) {}

                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Record",
                            tint = NeoWhite,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Press and Hold to Record",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeoTextMedium
                    )

                } else {

                    NeoCard {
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
                            ){
                                Icon(
                                    imageVector = if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play",
                                    tint = NeoWhite
                                )
                            }
                            Spacer(Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (uiState.isPlaying) "Playing..." else "Listen Preview",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeoTextMedium
                                )
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { uiState.playbackProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = NeoPrimary,
                                    trackColor = NeoBackground
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    NeoCard(
                        modifier = Modifier.wrapContentSize()
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(top = 12.dp)
                        ) {
                            Text(
                                "Self Check",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 5.dp)
                            )
                            NeoCheckBox(
                                "No background noise",
                                uiState.checkNoBackgroundNoise
                            ) { screenModel.updateCheck(0, it) }
                            NeoCheckBox(
                                "No mistakes while reading",
                                uiState.checkNoMistakes
                            ) { screenModel.updateCheck(1, it) }
                            NeoCheckBox(
                                "Fluent speech",
                                uiState.checkFluent
                            ) { screenModel.updateCheck(2, it) }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        NeoButton(
                            text = "Retry",
                            onClick = { screenModel.reset() },
                            containerColor = NeoError.copy(alpha = 0.1f),
                            modifier = Modifier.weight(1f)
                        )

                        val allChecked =
                            uiState.checkNoBackgroundNoise && uiState.checkNoMistakes && uiState.checkFluent
                        NeoButton(
                            text = "Submit",
                            onClick = { screenModel.submitTask() },
                            enabled = allChecked,
                            containerColor = if (allChecked) NeoSuccess else Color.Gray,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}