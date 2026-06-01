package expect_actual// androidMain
import android.content.Context
import android.location.Location
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.core.content.ContextCompat
import com.offer.sa.MainActivity
import kotlinx.coroutines.suspendCancellableCoroutine
import localContext

actual fun captureImageWithMetadata(
    latitude: Double,
    longitude: Double,
    onResult: (ByteArray) -> Unit,
    onError: (Throwable) -> Unit
) {
    val context = localContext as MainActivity

    val imageCapture = ImageCapture.Builder()
        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
        .build()

    val location = Location("camera").apply {
        this.latitude = latitude
        this.longitude = longitude
        this.time = System.currentTimeMillis()
    }

    val metadata = ImageCapture.Metadata().apply {
        this.location = location // 🔥 GPS embedded
    }

    imageCapture.takePicture(
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageCapturedCallback() {

            override fun onCaptureSuccess(image: ImageProxy) {
                try {
                    val buffer = image.planes[0].buffer
                    val bytes = ByteArray(buffer.remaining())
                    buffer.get(bytes)

                    image.close()
                    onResult(bytes)
                } catch (e: Exception) {
                    onError(e)
                }
            }

            override fun onError(exception: ImageCaptureException) {
                onError(exception)
            }
        }
    )
}

suspend fun getCurrentLocation(context: Context): Pair<Double, Double>? =
    suspendCancellableCoroutine { cont ->
        /*val client = LocationServices.getFusedLocationProviderClient(context)

        client.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    cont.resume(location.latitude to location.longitude)
                } else {
                    cont.resume(null)
                }
            }
            .addOnFailureListener {
                cont.resume(null)
            }*/
    }
