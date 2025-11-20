package com.ansh.joshtask.platform

import androidx.compose.runtime.Composable

@Composable
expect fun rememberCameraManager(
    onImageCaptured: (imagePath : String?) -> Unit
): CameraManager

expect interface CameraManager {

    fun launch()
}