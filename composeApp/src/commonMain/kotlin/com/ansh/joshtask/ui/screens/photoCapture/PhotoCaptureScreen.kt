package com.ansh.joshtask.ui.screens.photoCapture

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import cafe.adriel.voyager.core.screen.Screen
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import coil3.compose.AsyncImage
import com.ansh.joshtask.platform.rememberAudioRecorder
import com.ansh.joshtask.platform.rememberCameraManager
import com.ansh.joshtask.theme.Dimens
import com.ansh.joshtask.theme.NeoBackground
import com.ansh.joshtask.theme.NeoError
import com.ansh.joshtask.theme.NeoPrimary
import com.ansh.joshtask.theme.NeoSuccess
import com.ansh.joshtask.theme.NeoTextDark
import com.ansh.joshtask.theme.NeoTextMedium
import com.ansh.joshtask.theme.NeoWhite
import com.ansh.joshtask.ui.screens.components.NeoButton


object PhotoCaptureScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = rememberScreenModel { PhotoCaptureModel() }
        val uiState by screenModel.uiState.collectAsState()

        val recorder = rememberAudioRecorder()
        val cameraManager = rememberCameraManager { path ->
            screenModel.onImageCaptured(path)
        }

        if (uiState.isSubmitted) {
            LaunchedEffect(Unit) { navigator.pop() }
        }

        Box(modifier = Modifier.fillMaxSize().background(NeoBackground)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Dimens.paddingLarge)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Task 3", style = MaterialTheme.typography.labelMedium, color = NeoTextMedium, letterSpacing = 2.sp)
                Text("Photo Capture", style = MaterialTheme.typography.headlineMedium, color = NeoTextDark, fontWeight = FontWeight.Bold)

                Spacer(Modifier.height(Dimens.paddingLarge))

                if (uiState.imagePath == null) {
                    // Placeholder State
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .background(Color.White, RoundedCornerShape(Dimens.cornerRadiusLarge))
                            .border(2.dp, NeoPrimary.copy(alpha = 0.2f), RoundedCornerShape(Dimens.cornerRadiusLarge))
                            .clip(RoundedCornerShape(Dimens.cornerRadiusLarge)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.CameraAlt, null, tint = NeoPrimary, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("No image captured", color = NeoTextMedium)
                        }
                    }
                    Spacer(Modifier.height(Dimens.paddingLarge))
                    NeoButton(text = "Open Camera", onClick = { cameraManager.launch() })
                } else {
                    // Image Preview State
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .shadow(Dimens.elevationMedium, RoundedCornerShape(Dimens.cornerRadiusLarge))
                            .clip(RoundedCornerShape(Dimens.cornerRadiusLarge))
                    ) {
                        AsyncImage(
                            model = uiState.imagePath,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    NeoButton(
                        text = "Retake",
                        onClick = { screenModel.retakePhoto() },
                        containerColor = NeoPrimary,
                    ) // We'd need to update NeoButton text color logic for white backgrounds, but this works for now.
                }

                Spacer(Modifier.height(32.dp))

                // Recording Section
                Text("Describe the photo", style = MaterialTheme.typography.titleSmall, color = NeoTextDark, fontWeight = FontWeight.Bold)

                val timerColor by animateColorAsState(if (uiState.recorderDuration in 10..20) NeoSuccess else NeoTextDark)
                Text("${uiState.recorderDuration}s", style = MaterialTheme.typography.displayMedium, color = timerColor, fontWeight = FontWeight.Bold)

                if (uiState.error != null) Text(uiState.error!!, color = NeoError)

                Spacer(Modifier.height(16.dp))

                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val scale by animateFloatAsState(if (isPressed) 0.9f else 1f)

                LaunchedEffect(isPressed) {
                    if (isPressed) screenModel.startRecording(recorder, "photo_desc.mp3")
                    else screenModel.stopRecording(recorder)
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(80.dp)
                        .scale(scale)
                        .shadow(if (isPressed) 4.dp else 8.dp, CircleShape, spotColor = NeoPrimary.copy(alpha = 0.5f))
                        .background(NeoPrimary, CircleShape)
                ) {
                    Button(
                        onClick = {},
                        interactionSource = interactionSource,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier.fillMaxSize()
                    ) {}
                    Icon(Icons.Default.Mic, null, tint = NeoWhite)
                }

                Spacer(Modifier.height(32.dp))

                NeoButton(text = "Submit Task", onClick = { screenModel.submitTask() })
            }
        }

    }
}