package camera_view

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.getBytes
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UIViewController
import platform.darwin.NSObject

// iosMain
actual fun getCameraController(): CameraController {
    return IOSCameraController()
}

class IOSCameraController : CameraController {
    override fun openCamera(context: Any, onImageCaptured: (ByteArray) -> Unit, onError: (Throwable) -> Unit) {

        try {
            val viewController = context as UIViewController
            val picker = UIImagePickerController().apply {
                if (UIImagePickerController.isSourceTypeAvailable(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera)) {
                    sourceType = UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
                    delegate = ImagePickerDelegate(
                        onImageCaptured = { imageData ->
                            onImageCaptured(imageData)
                        },
                        onError = { error ->
                            onError(error)
                        }
                    )
                }else
                    onError(Throwable("Camera is not available"))
            }
            viewController.presentViewController(picker, animated = true, completion = null)
        } catch (e: Exception) {
            onError(e)
        }

    }
}
class ImagePickerDelegate(
    private val onImageCaptured: (ByteArray) -> Unit,
    private val onError: (Throwable) -> Unit
) : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {

    override fun imagePickerController(
        picker: UIImagePickerController,
        didFinishPickingMediaWithInfo: Map<Any?, *>
    ) {
        try {
            val image = didFinishPickingMediaWithInfo.get(UIImagePickerControllerOriginalImage) as? UIImage
            val imageData = image?.toByteArray()
            if (imageData != null) {
                onImageCaptured(imageData)
            } else {
                throw IllegalArgumentException("Failed to capture image")
            }
        } catch (e: Throwable) {
            onError(e)
        } finally {
            picker.dismissViewControllerAnimated(true, completion = null)
        }
    }

    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        onError(Throwable("Image capture canceled"))
        picker.dismissViewControllerAnimated(true, completion = null)
    }
}

fun UIImage.toByteArray(): ByteArray? {
    // Convert UIImage to NSData in JPEG format with default compression quality
    val nsData = UIImageJPEGRepresentation(this, 1.0)
    return nsData?.toByteArray()
}

@OptIn(ExperimentalForeignApi::class)
fun NSData.toByteArray(): ByteArray {
    val size = this.length.toInt() // Get the size of the paymentStatusCheckResponse
    val byteArray = ByteArray(size) // Create a ByteArray of the same size
    byteArray.usePinned { pinned -> // Pin the ByteArray to get a CPointer
        this.getBytes(pinned.addressOf(0), length = size.toULong()) // Copy paymentStatusCheckResponse into the ByteArray
    }
    return byteArray
}



