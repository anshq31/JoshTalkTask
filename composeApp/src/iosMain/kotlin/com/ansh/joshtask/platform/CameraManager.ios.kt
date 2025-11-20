package com.ansh.joshtask.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSString
import platform.Foundation.NSUUID
import platform.Foundation.NSUserDomainMask
import platform.Foundation.stringByAppendingPathComponent
import platform.Foundation.writeToFile
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.darwin.NSObject


private class IosCameraManager(
    private val onImageCaptured: (imagePath: String?) -> Unit
): CameraManager{

    override fun launch() {
        val rootController = UIApplication.sharedApplication.keyWindow?.rootViewController
        if (rootController == null){
            onImageCaptured(null)
            return
        }

        if (UIImagePickerController.isSourceTypeAvailable(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera))
        {
            val picker = UIImagePickerController()
            picker.setSourceType(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera)
            picker.setAllowsEditing(false)

            val delegate = object : NSObject(), UIImagePickerControllerDelegateProtocol,
            UINavigationControllerDelegateProtocol{

                override fun imagePickerController(
                    picker: UIImagePickerController,
                    didFinishPickingMediaWithInfo: Map<Any?, *>
                ) {
                    val  image = didFinishPickingMediaWithInfo["UIImagePickerControllerOriginalImage"] as? UIImage
                    if (image != null){
                        val path = createTempImagePath()

                        val data = UIImageJPEGRepresentation(image,0.8)

                        data?.writeToFile(path,true)
                    }else{
                        onImageCaptured(null)
                    }

                    picker.dismissViewControllerAnimated(true,null)
                }

                override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
                    onImageCaptured(null)
                    picker.dismissViewControllerAnimated(true,null)
                }
            }

            picker.delegate = delegate
            rootController.presentViewController(picker,true){
                picker.delegate = delegate
            }
        }else{
            onImageCaptured(null)
        }
    }

    private fun createTempImagePath(): String{
        val fileManager = NSFileManager.defaultManager
        val docDir = NSSearchPathForDirectoriesInDomains(
            NSDocumentDirectory, NSUserDomainMask,true
        ).first() as NSString
        val fileName = "${NSUUID().UUIDString()}.jpg"
        return docDir.stringByAppendingPathComponent(fileName)
    }

}

@Composable
actual fun rememberCameraManager(onImageCaptured: (imagePath: String?) -> Unit): CameraManager {
    return remember {
        IosCameraManager(onImageCaptured)
    }
}

actual interface CameraManager {
    actual fun launch()
}