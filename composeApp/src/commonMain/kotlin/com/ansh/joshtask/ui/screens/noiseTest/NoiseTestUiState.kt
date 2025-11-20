package com.ansh.joshtask.ui.screens.noiseTest

data class NoiseTestUiState(
    val state: NoiseTestState = NoiseTestState.Idle,
    val currentDb: Float = 0f
)
