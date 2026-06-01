package camera_view

actual fun getCameraController(): CameraController {
    return AndroidCameraController()
}
