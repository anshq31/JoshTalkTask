package com.ansh.joshtask

import androidx.compose.runtime.*
import cafe.adriel.voyager.navigator.Navigator
import com.ansh.joshtask.theme.AppTheme
import com.ansh.joshtask.ui.screens.start.StartScreen
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    AppTheme {
        Navigator(StartScreen)
    }
}