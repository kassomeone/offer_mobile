package camera_view

interface CameraController {
    fun openCamera(
        context: Any,onImageCaptured: (ByteArray) -> Unit, onError: (Throwable) -> Unit)
}
