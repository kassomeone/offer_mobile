package expect_actual// iosMain
import platform.AVFoundation.*
import platform.Foundation.*
import platform.CoreGraphics.*
import kotlinx.cinterop.*

actual fun captureImageWithMetadata(
    latitude: Double,
    longitude: Double,
    onResult: (ByteArray) -> Unit,
    onError: (Throwable) -> Unit
) {
    val output = AVCapturePhotoOutput()

    val settings = AVCapturePhotoSettings()
    settings.flashMode = AVCaptureFlashModeOff

    /*output.capturePhotoWithSettings(
        settings,
        object : NSObject(), AVCapturePhotoCaptureDelegateProtocol {

            override fun captureOutput(
                output: AVCapturePhotoOutput,
                didFinishProcessingPhoto: AVCapturePhoto,
                error: NSError?
            ) {
                if (error != null) {
                    onError(Throwable(error.localizedDescription))
                    return
                }

                val data = didFinishProcessingPhoto.fileDataRepresentation()
                    ?: run {
                        onError(Throwable("No image data"))
                        return
                    }

                val source = CGImageSourceCreateWithData(data, null)!!
                val uti = CGImageSourceGetType(source)!!

                val metadata =
                    didFinishProcessingPhoto.metadata.mutableCopy() as NSMutableDictionary

                // 🔥 GPS metadata
                metadata[kCGImagePropertyGPSDictionary as String] = mapOf(
                    kCGImagePropertyGPSLatitude as String to kotlin.math.abs(latitude),
                    kCGImagePropertyGPSLatitudeRef as String to if (latitude >= 0) "N" else "S",
                    kCGImagePropertyGPSLongitude as String to kotlin.math.abs(longitude),
                    kCGImagePropertyGPSLongitudeRef as String to if (longitude >= 0) "E" else "W",
                    kCGImagePropertyGPSTimeStamp as String to NSDate()
                )

                val outputData = NSMutableData()
                val destination =
                    CGImageDestinationCreateWithData(outputData, uti, 1, null)!!

                CGImageDestinationAddImageFromSource(
                    destination,
                    source,
                    0,
                    metadata
                )

                CGImageDestinationFinalize(destination)

                val bytes = outputData.toByteArray()
                onResult(bytes)
            }
        }
    )*/
}


/*

class IOSLocationProvider : NSObject(), CLLocationManagerDelegate {

    private val manager = CLLocationManager()
    private var callback: ((Double, Double) -> Unit)? = null

    fun getLocation(onResult: (Double, Double) -> Unit) {
        callback = onResult
        manager.delegate = this
        manager.desiredAccuracy = kCLLocationAccuracyBest
        manager.requestLocation()
    }

    override fun locationManager(
        manager: CLLocationManager,
        didUpdateLocations: List<*>
    ) {
        val location = didUpdateLocations.firstOrNull() as? CLLocation ?: return
        callback?.invoke(
            location.coordinate.latitude,
            location.coordinate.longitude
        )
    }
}
*/

