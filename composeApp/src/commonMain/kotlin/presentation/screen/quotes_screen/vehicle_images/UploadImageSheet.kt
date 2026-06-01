package presentation.screen.quotes_screen.vehicle_images

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import camera_view.toImageBitmap
import dev.icerock.moko.permissions.PermissionState
import dev.icerock.moko.permissions.PermissionsController
import dev.icerock.moko.permissions.compose.BindEffect
import dev.icerock.moko.permissions.compose.PermissionsControllerFactory
import dev.icerock.moko.permissions.compose.rememberPermissionsControllerFactory
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitCameraType
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openCameraPicker
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.back
import offer.composeapp.generated.resources.front
import offer.composeapp.generated.resources.left
import offer.composeapp.generated.resources.right
import offer.composeapp.generated.resources.vin
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import presentation.components.InActivityDetector.interactionModifier
import presentation.screen.quotes_screen.spaceBwFields
import presentation.screen.quotes_screen.vehicle_images.models.Images
import utils.Utils.base64ToByteArray
import utils.language.language_manager.LanguageManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadImageSheet(
    refNo: String,
    isMobileOnly: Boolean = false,
    onNext: () -> Unit,
    onDismiss: () -> Unit
) {

    val factory: PermissionsControllerFactory = rememberPermissionsControllerFactory()
    val controller: PermissionsController =
        remember(factory) { factory.createPermissionsController() }
    val coroutineScope: CoroutineScope = rememberCoroutineScope()
    val picturesViewModel by remember { mutableStateOf(PicturesViewModel(controller, refNo)) }
    //val cameraController = remember { getCameraController() }
    val gridItems by picturesViewModel.gridItems.collectAsState()

    BindEffect(controller)

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    ModalBottomSheet(
        modifier = interactionModifier.wrapContentSize(),
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            UploadVehicleImagesScreen(
                isMobileOnly,
                controller,
                gridItems,
                onNext,
                picturesViewModel
            )
        }

        if (picturesViewModel.showPreviewImageDialog) {
            ImagePreviewDialog(
                ref = refNo,
                image = picturesViewModel.selectedImageType,
                onReUpload = {
                    picturesViewModel.showPreviewImageDialog = false
                    requestPermissionOrPickImage(isMobileOnly, picturesViewModel, controller)
                },
                onDelete = {
                    picturesViewModel.showPreviewImageDialog = false
                    picturesViewModel.deleteImageCall(
                        refNo = refNo,
                        imageType = it.type
                    )
                },
                onClose = { picturesViewModel.showPreviewImageDialog = false })
        }
        if (picturesViewModel.isOptionsVisible) {
            if (isMobileOnly) {
                coroutineScope.launch {
                    val file = FileKit.openCameraPicker(FileKitCameraType.Photo)
                    uploadImage(isMobileOnly, picturesViewModel, file?.readBytes())
                }
            } else {
                ImagePickOptionsDialog(onDismissRequest = {
                    picturesViewModel.isOptionsVisible = false
                }, onCameraClick = {
                    coroutineScope.launch {
                        val file = FileKit.openCameraPicker(FileKitCameraType.Photo)
                        uploadImage(isMobileOnly, picturesViewModel, file?.readBytes())
                    }
                }, onGalleryClick = {
                    coroutineScope.launch {

                        val file = FileKit.openFilePicker(
                            type = FileKitType.Image,
                            mode = FileKitMode.Single,
                            title = "Pick an image"
                        )

                        uploadImage(isMobileOnly, picturesViewModel, file?.readBytes())
                    }
                })
            }
        }
    }
}

@Composable
fun UploadVehicleImagesScreen(
    isMobileOnly: Boolean,
    controller: PermissionsController,
    gridItems: List<Images>,
    onNext: () -> Unit,
    picturesViewModel: PicturesViewModel
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    ) {

        Text(
            text = LanguageManager.currentStrings.uploadVehicleImages,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(spaceBwFields),
            verticalArrangement = Arrangement.spacedBy(spaceBwFields),
            modifier = Modifier.fillMaxWidth()
        ) {

            items(gridItems) { image ->
                UploadBox(image, onClicked = { it ->
                    picturesViewModel.selectedImageType = it
                    picturesViewModel.gridItems.value.forEach { it.selected = false }
                    it.selected = true

                    if (!it.url.isNullOrEmpty() || it.byteArray != null) {
                        picturesViewModel.showPreviewImageDialog = true
                    } else {
                        requestPermissionOrPickImage(isMobileOnly, picturesViewModel, controller)
                    }

                })
            }
        }

        Spacer(modifier = Modifier.height(spaceBwFields * 3))
        Button(
            onClick = { onNext() },
            modifier = Modifier.align(Alignment.End)
                .fillMaxWidth().padding(16.dp)
        ) {
            Text(LanguageManager.currentStrings.next, color = Color.White, fontSize = 12.sp)
        }
    }
}

fun requestPermissionOrPickImage(
    isMobileOnly: Boolean, picturesViewModel: PicturesViewModel, controller: PermissionsController
) {
    when (picturesViewModel.state) {
        PermissionState.Granted -> {
            /*if (isMobileOnly) {
                requestLocationPermission(picturesViewModel, controller)
            } else*/
                picturesViewModel.isOptionsVisible = true
        }

        PermissionState.DeniedAlways -> {
            controller.openAppSettings()
        }

        else -> {
            picturesViewModel.provideOrRequestCameraPermission()
        }
    }
}

/*
fun requestLocationPermission(
    picturesViewModel: PicturesViewModel,
    controller: PermissionsController
) {
    when (picturesViewModel.stateLocation) {
        PermissionState.Granted -> {
            picturesViewModel.isOptionsVisible = true
        }

        PermissionState.DeniedAlways -> {
            controller.openAppSettings()
        }

        else -> {
            picturesViewModel.provideOrRequestLocationPermission()
        }
    }
}*/

@Composable
fun UploadBox(
    image: Images,
    onClicked: (image: Images) -> Unit = {}
) {
    Box(
        modifier = Modifier.aspectRatio(1f) // Make it square
            .clip(RoundedCornerShape(8.dp)).background(Color(0xFFF0F0F0)) // Light gray background
            .clickable {
                onClicked(image)
            }, contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            val convertedImage = if (image.byteArray != null) {
                image.byteArray?.toImageBitmap()
            } else if (image.url.toString() != "null") {
                base64ToByteArray(image.url)?.toImageBitmap()
            } else null

            when (convertedImage) {
                null -> {
                    Icon(
                        painter = painterResource(getPlaceholderIcon(image.type)), // Replace with your icon resource
                        contentDescription = null, // Blue color for the icon
                        modifier = Modifier.size(
                            when (image.type) {
                                "right", "left" -> 60.dp
                                else -> 40.dp
                            }
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = image.label, style = MaterialTheme.typography.bodyMedium
                    )
                }

                else -> {
                    Image(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .background(if (image.uploading) Color.Red.copy(alpha = 0.8f) else Color.Transparent),
                        bitmap = convertedImage,
                        contentScale = ContentScale.Crop,
                        contentDescription = ""
                    )
                }
            }

        }

        if (image.uploading) {

            val animatedProgress by animateFloatAsState(
                targetValue = image.progress,
                animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec
            )

            CircularProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.size(50.dp),
                strokeWidth = 4.dp
            )
        }
    }
}


private fun getPlaceholderIcon(type: String): DrawableResource {

    return when (type) {
        "front" -> Res.drawable.front
        "rear" -> Res.drawable.back
        "right" -> Res.drawable.right
        "left" -> Res.drawable.left
        else -> Res.drawable.vin
    }

}

fun uploadImage(
    isMobileOnly: Boolean,
    picturesViewModel: PicturesViewModel,
    byteArray: ByteArray?
) {
    picturesViewModel.isOptionsVisible = false

    picturesViewModel.updateImage(
        picturesViewModel.selectedImageType.type,
        byteArray
    )

    picturesViewModel.uploadImage(
        isMobileOnly = isMobileOnly,
        type = picturesViewModel.selectedImageType.type,
        byteArray = byteArray,
        onProgress = { progress, type -> })
}








