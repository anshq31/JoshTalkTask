package com.ansh.joshtask.ui.screens.start

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.ansh.joshtask.theme.Dimens
import com.ansh.joshtask.theme.NeoBackground
import com.ansh.joshtask.theme.NeoTextDark
import com.ansh.joshtask.theme.NeoTextMedium
import com.ansh.joshtask.ui.screens.components.NeoButton
import com.ansh.joshtask.ui.screens.components.NeoCard
import com.ansh.joshtask.ui.screens.noiseTest.NoiseTestScreen


object StartScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NeoBackground)
        ){
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Dimens.paddingLarge),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Practice Mode",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeoTextMedium,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.padding(Dimens.paddingSmall))
                Text(
                    text = "Let’s start with a Sample Task for practice.",
                    style = MaterialTheme.typography.displaySmall, // Bigger, bolder
                    fontWeight = FontWeight.ExtraBold,
                    color = NeoTextDark,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(48.dp))

                // The "Card" content
                NeoCard {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(Dimens.paddingMedium)
                    ) {
                        Text(
                            text = "👋",
                            style = MaterialTheme.typography.displayMedium
                        )
                        Spacer(Modifier.height(Dimens.paddingMedium))
                        Text(
                            text = "Pehele hum ek sample task karte hain.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = NeoTextMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(Dimens.paddingLarge))

                        NeoButton(
                            text = "Start Sample Task",
                            onClick = { navigator.push(NoiseTestScreen) }
                        )
                    }
                }
            }
        }
    }
}