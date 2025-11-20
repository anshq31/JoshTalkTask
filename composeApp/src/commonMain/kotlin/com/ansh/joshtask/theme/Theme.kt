package com.ansh.joshtask.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NeoColourScheme = darkColorScheme(
    primary = NeoPrimary,
    onPrimary = Color.White,
    primaryContainer = NeoPrimaryLight,
    onPrimaryContainer = Color.White,
    background = NeoBackground,
    onBackground = NeoTextDark,
    surface = NeoSurface,
    onSurface = NeoTextDark,
    error = NeoError,
    onError = Color.White
)



@Composable
fun AppTheme(
    content : @Composable ()-> Unit
){

    MaterialTheme(
        colorScheme = NeoColourScheme,
        typography = Typography,
        content = content
    )
}