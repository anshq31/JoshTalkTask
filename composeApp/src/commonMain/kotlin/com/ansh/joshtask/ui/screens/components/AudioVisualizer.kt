package com.ansh.joshtask.ui.screens.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.ansh.joshtask.theme.NeoPrimary
import com.ansh.joshtask.theme.NeoPrimaryLight

@Composable
fun CircularAudioWave(
    amplitude : Float,
    modifier: Modifier = Modifier,
    activeColor : Color = NeoPrimary
) {
    val animatedAmplitude by animateFloatAsState(
        targetValue = amplitude,
        animationSpec = tween(durationMillis = 100, easing = LinearEasing)
    )

    val infiniteTransition = rememberInfiniteTransition()
    val pulsePhase by infiniteTransition.animateFloat(
        0.8f,
        1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center){
        Canvas(modifier = Modifier.fillMaxSize()){
            val center = Offset(size.width/2, size.height/2)
            val baseRadius = size.width/4

            val dynamicRadius = baseRadius + (baseRadius * 0.8f * animatedAmplitude)

            drawCircle(
                color = activeColor.copy(alpha = 0.1f),
                radius = dynamicRadius * 1.2f * pulsePhase,
                center = center
            )

            drawCircle(
                color = activeColor.copy(alpha = 0.3f),
                radius = dynamicRadius,
                center = center
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(activeColor, NeoPrimaryLight),
                    center = center,
                    radius = baseRadius * 0.8f
                ),
                radius = baseRadius * 0.8f,
                center = center
            )

            drawCircle(
                color = activeColor,
                radius = dynamicRadius,
                center = center,
                style = Stroke(width = 4f)
            )
        }
    }
}