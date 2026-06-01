package presentation.screen.quotes_screen.vehicle_images

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.ic_baseline_photo_camera_24
import offer.composeapp.generated.resources.ic_image_placeholder
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import presentation.components.InActivityDetector.interactionModifier
import utils.language.language_manager.LanguageManager

@OptIn(ExperimentalResourceApi::class)
@Composable
fun ImagePickOptionsDialog(
    onDismissRequest: () -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
) {

    Dialog(onDismissRequest = { onDismissRequest() }) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = interactionModifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp).clickable {
                        onCameraClick()
                    }.weight(1f).padding(10.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Image(
                        modifier = Modifier.size(70.dp).padding(10.dp),
                        painter = painterResource(Res.drawable.ic_baseline_photo_camera_24),
                        contentDescription = "camera"
                    )

                    Text(LanguageManager.currentStrings.camera)
                }

                Column(
                    modifier = Modifier.padding(16.dp).clickable {
                        onGalleryClick()
                    }.weight(1f).padding(10.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Image(
                        modifier = Modifier.size(70.dp).padding(10.dp),
                        painter = painterResource(Res.drawable.ic_image_placeholder),
                        contentDescription = "gallery"
                    )

                    Text(LanguageManager.currentStrings.gallery)
                }
            }
        }
    }
}