package camera_view

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.offer.sa.MainActivity
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.EncodedImageFormat
import java.io.ByteArrayOutputStream
import java.io.File

// Android-specific camera implementation
class AndroidCameraController : CameraController {

    override fun openCamera(
        context: Any,
        onImageCaptured: (ByteArray) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        try {
            val localContext = context as MainActivity

            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            val photoFile = File(localContext.cacheDir, "photo.png")
            val photoURI: Uri = FileProvider.getUriForFile(
                localContext,
                "${localContext.packageName}.fileprovider",
                photoFile
            )
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
            localContext.launchCamera(intent){
                onImageCaptured(compressImage(photoFile.readBytes()))
                println()
            }
        } catch (e: Exception) {
            onError(e)
        }
    }
}

fun compressImage(imageBytes: ByteArray, maxSizeKB: Int = 1020): ByteArray {
    var quality = 90
    var result = imageBytes.copyOf()

    while (result.size > maxSizeKB * 1024 && quality > 10) {
        val bitmap = BitmapFactory.decodeByteArray(result, 0, result.size)
        val outputStream = ByteArrayOutputStream()

        bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, quality, outputStream)
        result = outputStream.toByteArray()
        quality -= 15 // Reduce quality in steps

        bitmap.recycle()
    }
    return result
}
