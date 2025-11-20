package com.ansh.joshtask.platform

import android.content.Context
import android.net.Uri
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File
import kotlin.io.path.createTempFile


private class AndroidCameraManager(
    private val onImageCaptured : (imagePath : String?) -> Unit,
    private val takePictureLauncher : ManagedActivityResultLauncher<Uri, Boolean>,
    private val context: Context
) : CameraManager{

    private var tempImageUri : Uri? =null

    override fun launch() {

        val file = createTempImageFile()
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )
        tempImageUri = uri
        takePictureLauncher.launch(uri)
    }

     private fun createTempImageFile(): File{
        val storageDir = context.cacheDir
        return File.createTempFile("JPEG_${System.currentTimeMillis()}_",".jpg",storageDir)
    }

    fun orResult(success : Boolean){
        if (success){
            val file = context.cacheDir.listFiles()
                ?.firstOrNull{"content://${context.packageName}.provider/cache/${it.name}" == tempImageUri.toString()}
            onImageCaptured(file?.absolutePath)
        }else{
            onImageCaptured(null)
        }
        tempImageUri = null
    }

}

@Composable
actual fun rememberCameraManager(onImageCaptured: (imagePath: String?) -> Unit): CameraManager {
    val context = LocalContext.current

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = {success->

        }
    )

    val manager = remember {
        object {
            var onResult :((Boolean)-> Unit)? = null
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) {success->
        manager.onResult?.invoke(success)
    }

    return  remember {
        object :CameraManager{
            private var tempImageUri : Uri? = null

            override fun launch() {
                val file = createTempImageFile(context)
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    file
                )

                tempImageUri = uri
                manager.onResult = {success->
                    if (success){
                        onImageCaptured(file.absolutePath)
                    }else{
                        onImageCaptured(null)

                    }
                }
                launcher.launch(uri)
            }

            private fun createTempImageFile(context: Context): File{
                val storageDir = context.cacheDir
                return File.createTempFile("JPEG_${System.currentTimeMillis()}_", ".jpg", storageDir)
            }
        }
    }
}

actual interface CameraManager {
    actual fun launch()
}