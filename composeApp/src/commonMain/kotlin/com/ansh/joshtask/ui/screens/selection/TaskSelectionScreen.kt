package com.ansh.joshtask.ui.screens.selection

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import cafe.adriel.voyager.core.screen.Screen
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.ansh.joshtask.theme.Dimens
import com.ansh.joshtask.theme.NeoBackground
import com.ansh.joshtask.theme.NeoPrimary
import com.ansh.joshtask.theme.NeoTextDark
import com.ansh.joshtask.theme.NeoTextMedium
import com.ansh.joshtask.ui.screens.components.NeoCard
import com.ansh.joshtask.ui.screens.components.TaskOptionCard
import com.ansh.joshtask.ui.screens.imageDescription.ImageDescriptionScreen
import com.ansh.joshtask.ui.screens.photoCapture.PhotoCaptureScreen
import com.ansh.joshtask.ui.screens.taskHistory.TaskHistoryScreen
import com.ansh.joshtask.ui.screens.textReading.TextReadingScreen

object TaskSelectionScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NeoBackground)
        ){
            Canvas(
                modifier = Modifier
                    .size(300.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 100.dp, y = (-50).dp)
            ){
                drawCircle(color = NeoPrimary.copy(alpha = 0.05f))
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
            ){
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.paddingLarge, vertical = Dimens.paddingLarge)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {

                            Spacer(Modifier.height(23.dp))
                            Text(
                                text = "My Dashboard",
                                style = MaterialTheme.typography.headlineMedium,
                                color = NeoTextDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        NeoCard(
                            modifier = Modifier
                                .size(52.dp) // Fixed size for a perfect circle button
                                .clickable { navigator.push(TaskHistoryScreen) },
                            shape = androidx.compose.foundation.shape.CircleShape
                        ) {
                            // We use Box to center because NeoCard has default padding
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = "History",
                                    tint = NeoPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
                Text(
                    text = "Available Tasks",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeoTextDark,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = Dimens.paddingLarge)
                )

                LazyColumn (
                    modifier = Modifier
                        .fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = Dimens.paddingLarge,
                        end = Dimens.paddingLarge,
                        top = Dimens.paddingMedium,
                        bottom = Dimens.paddingLarge
                    ),
                    verticalArrangement = Arrangement.spacedBy(Dimens.paddingMedium)
                ){
                    item { Spacer(Modifier.height(Dimens.paddingSmall)) }

                    item {
                        TaskOptionCard(
                            title = "Text Reading",
                            description = "Read a short passage aloud to test your fluency.",
                            icon = Icons.AutoMirrored.Filled.Article,
                            onClick = { navigator.push(TextReadingScreen) }
                        )
                    }

                    item {
                        TaskOptionCard(
                            title = "Image Description",
                            description = "View an image and describe what you see.",
                            icon = Icons.Default.Image,
                            onClick = { navigator.push(ImageDescriptionScreen) }
                        )
                    }


                    item {
                        TaskOptionCard(
                            title = "Photo Capture",
                            description = "Take a photo of your surroundings and describe it.",
                            icon = Icons.Default.CameraAlt,
                            onClick = { navigator.push(PhotoCaptureScreen) }
                        )
                    }

                    item { Spacer(Modifier.height(Dimens.paddingLarge)) }
                }
            }
        }
    }
}