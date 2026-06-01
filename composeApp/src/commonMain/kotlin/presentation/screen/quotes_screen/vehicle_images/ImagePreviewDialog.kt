package presentation.screen.quotes_screen.vehicle_images

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import camera_view.toImageBitmap
import network.getVehicleImage
import network.handleApiCall
import presentation.components.InActivityDetector.interactionModifier
import presentation.components.LoadingScreen
import presentation.screen.quotes_screen.vehicle_images.models.Images
import presentation.screen.quotes_screen.vehicle_images.models.SingleImage
import utils.Utils.base64ToByteArray
import utils.Utils.fromJson
import utils.language.language_manager.LanguageManager


@Composable
fun ImagePreviewDialog(
    ref: String,
    image: Images,
    onReUpload: () -> Unit,
    onDelete: (image: Images) -> Unit,
    onClose: () -> Unit
) {

    var apiInProgress by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (image.byteArray == null){
            getImageThumbnail(
                refNo = ref,
                imageType = image.type,
                onStart = { apiInProgress = true },
                onFinish = { apiInProgress = false },
                onSuccess = { image.url = it }
            )
        }
    }


    Dialog(onDismissRequest = onClose) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFF5F5F5),
            modifier = interactionModifier.padding(6.dp)
        ) {

            Column(
                modifier = Modifier.padding(6.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = image.label, color = Color.Black)

                Spacer(modifier = Modifier.height(16.dp))

                if (apiInProgress && image.byteArray == null) {
                    LoadingScreen(modifier = Modifier.aspectRatio(1f).padding(8.dp))
                } else {

                    val convertedImage = if (image.byteArray != null) {
                        image.byteArray?.toImageBitmap()
                    } else if (image.url.toString() != "null") {
                        base64ToByteArray(image.url)?.toImageBitmap()
                    } else null

                    convertedImage?.let {
                        Image(
                            bitmap = it,
                            contentDescription = "Preview Image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.aspectRatio(1f).padding(8.dp)
                        )
                    }
                }



                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(onClick = onReUpload) {
                        Text(
                            LanguageManager.currentStrings.reUpload,
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                    Button(onClick = { onDelete(image) }) {
                        Text(
                            LanguageManager.currentStrings.delete,
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                    Button(onClick = onClose) {
                        Text(
                            LanguageManager.currentStrings.close,
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}


suspend fun getImageThumbnail(
    refNo: String,
    imageType: String,
    onStart: () -> Unit,
    onFinish: () -> Unit,
    onSuccess: (String?) -> Unit
) {

    handleApiCall(
        request = {
            onStart()
            getVehicleImage(refNo, imageType)
        },
        onSuccess = {
            val singleImage = it.fromJson<SingleImage>()
            onSuccess(singleImage.data?.content)
        },
        onError = {},
        handleErrorLocally = true,
        finally = { onFinish() }
    )

}