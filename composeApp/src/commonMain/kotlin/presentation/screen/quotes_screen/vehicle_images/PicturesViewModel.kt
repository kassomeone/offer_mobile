package presentation.screen.quotes_screen.vehicle_images

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import dev.icerock.moko.permissions.DeniedAlwaysException
import dev.icerock.moko.permissions.DeniedException
import dev.icerock.moko.permissions.Permission
import dev.icerock.moko.permissions.PermissionState
import dev.icerock.moko.permissions.PermissionsController
import dev.icerock.moko.permissions.RequestCanceledException
import dev.icerock.moko.permissions.camera.CAMERA
import hideLoading
import io.ktor.client.plugins.onUpload
import io.ktor.client.request.delete
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import models.GeneralResponse
import models.ImagesThumbnailsModel
import network.Ktor
import network.deleteImage
import network.getVehicleThumbnailsEndPoint
import network.handleApiCall
import network.uploadVehicleImage
import presentation.screen.quotes_screen.vehicle_images.models.Images
import showLoading
import showSuccessMessage
import utils.AppConstants
import utils.Utils.fromJson
import utils.Utils.getNewToken
import utils.language.language_manager.LanguageManager


class PicturesViewModel(
    private val controller: PermissionsController,
    private val refNo: String
) : ScreenModel {

    init {
        getThumbnails(refNo)
    }

    private var thumbnailList by mutableStateOf(ImagesThumbnailsModel())

    var isOptionsVisible by mutableStateOf(false)
    var showPreviewImageDialog by mutableStateOf(false)

    var state by mutableStateOf(PermissionState.NotDetermined)
        private set

/*
    var stateLocation by mutableStateOf(PermissionState.NotDetermined)
        private set
*/

    private val _gridItems = MutableStateFlow(createInitialImageList())
    val gridItems: StateFlow<List<Images>> = _gridItems

    var selectedImageType = _gridItems.value[0]

    private fun createInitialImageList(): List<Images> {
        return listOf(
            Images(
                label = LanguageManager.currentStrings.front,
                type = "front",
                url = null,
                selected = false,
                byteArray = null
            ),
            Images(
                label = LanguageManager.currentStrings.rear,
                type = "rear",
                url = null,
                selected = false,
                byteArray = null
            ),
            Images(
                label = LanguageManager.currentStrings.rightSide,
                type = "right",
                url = null,
                selected = false,
                byteArray = null
            ),
            Images(
                label = LanguageManager.currentStrings.leftSide,
                type = "left",
                url = null,
                selected = false,
                byteArray = null
            ),
            Images(
                label = LanguageManager.currentStrings.vin,
                type = "vin",
                url = null,
                selected = false,
                byteArray = null
            )
        )
    }

    init {
        screenModelScope.launch { state = controller.getPermissionState(Permission.CAMERA) }
    }

    fun provideOrRequestCameraPermission() {
        screenModelScope.launch {
            try {
                controller.providePermission(Permission.CAMERA)
                state = PermissionState.Granted
            } catch (_: DeniedAlwaysException) {
                state = PermissionState.DeniedAlways
            } catch (_: DeniedException) {
                state = PermissionState.Denied
            } catch (e: RequestCanceledException) {
                e.printStackTrace()
            }
        }
    }

    /*fun provideOrRequestLocationPermission() {
        screenModelScope.launch {
            try {
                controller.providePermission(Permission.LOCATION)
                stateLocation = PermissionState.Granted
            } catch (_: DeniedAlwaysException) {
                stateLocation = PermissionState.DeniedAlways
            } catch (_: DeniedException) {
                stateLocation = PermissionState.Denied
            } catch (e: RequestCanceledException) {
                e.printStackTrace()
            }
        }
    }*/


    fun uploadImage(
        isMobileOnly: Boolean,
        type: String,
        byteArray: ByteArray?,
        onProgress: (progress: Float, type: String) -> Unit
    ) {
        screenModelScope.launch {

            val uploadPictureTag = "uploadPictureTag"

            byteArray?.let {
                //val compressedBytes = Utils.compressImage(it,100)

                try {
                    //showLoading()
                    setUploadProgress(type = type, isUploading = true, progress = 0f)
                    val response: HttpResponse =
                        Ktor.multiPartClient.submitFormWithBinaryData(
                            url = if (isMobileOnly) network.uploadVehicleLiveImage else uploadVehicleImage,
                            formData = formData {
                                append("imgType", selectedImageType.type)
                                append("refNo", refNo)
                                append("file", byteArray, Headers.build {
                                    append(HttpHeaders.ContentType, "image/png")
                                    append(HttpHeaders.ContentDisposition, "filename=photo.png")
                                })
                            }
                        ) {
                            onUpload { bytesSentTotal, contentLength ->
                                contentLength?.let {
                                    val progress = ((bytesSentTotal) / contentLength.toFloat())
                                    setUploadProgress(
                                        type = type,
                                        isUploading = true,
                                        progress = progress
                                    )
                                    onProgress(progress, type)
                                    println(" $uploadPictureTag Sent $bytesSentTotal($progress%) bytes from $contentLength")
                                }

                            }
                        }


                    if (response.status.isSuccess()) {

                        val responseBody = response.bodyAsText()
                        println("$uploadPictureTag Upload successful: $responseBody")

                        val responseBodyJson =
                            json.decodeFromString(
                                GeneralResponse.serializer(),
                                response.bodyAsText()
                            )
                        println("$uploadPictureTag response ${response.bodyAsText()}")

                        //if (responseBodyJson.success){
                        showSuccessMessage(responseBodyJson.message.toString())
                        //}else
                        // showError(responseBodyJson.message.toString())

                    } else {
                        if (response.status.value == 401) {
                            getNewToken { uploadImage(isMobileOnly, type, byteArray, onProgress) }
                        } else
                            AppConstants.onError(response)

                        println("$uploadPictureTag error ${response.bodyAsText()}")
                    }

                    hideLoading()

                    setUploadProgress(type = type, isUploading = false, progress = 0f)

                } catch (e: Exception) {
                    setUploadProgress(type = type, isUploading = false, progress = 0f)
                    hideLoading()
                    e.printStackTrace()
                    println("$uploadPictureTag Error uploading image: ${e.message}")
                }
            }
        }
    }

    private fun getThumbnails(refNo: String) {
        screenModelScope.launch {
            handleApiCall(
                request = { Ktor.client.get(getVehicleThumbnailsEndPoint(refNo)) },
                onSuccess = { response ->
                    thumbnailList = response.fromJson()

                    val imageList = thumbnailList.data?.images

                        val urls = listOf(
                            imageList?.FRONT?.content,
                            imageList?.REAR?.content,
                            imageList?.RIGHT?.content,
                            imageList?.LEFT?.content,
                            imageList?.VIN?.content
                        )

                        // Create a new list with updated values
                        _gridItems.value = _gridItems.value.mapIndexed { index, image ->
                            image.copy(
                                url = urls[index],
                                byteArray = null
                            )
                        }

                },
                onError = { hideLoading() },
                onException = { hideLoading() }
            )
        }
    }

    fun deleteImageCall(refNo: String, imageType: String) {
        screenModelScope.launch {
            try {
                showLoading()
                handleApiCall(
                    request = { Ktor.client.delete(deleteImage(refNo, imageType)) },
                    onSuccess = { getThumbnails(refNo) },
                    onError = { hideLoading() }
                )
            } catch (_: Exception) {
                println()
            } finally {
                hideLoading()
            }
        }
    }

    private fun setUploadProgress(type: String, isUploading: Boolean, progress: Float) {
        _gridItems.value = _gridItems.value.map { image ->
            if (image.type == type) {
                image.copy(uploading = isUploading, progress = progress)
            } else {
                image
            }
        }.toList() // Ensure new list instance
    }

    fun updateImage(type: String, newByteArray: ByteArray?) {
        _gridItems.value = _gridItems.value.map { image ->
            if (image.type == type) {
                image.copy(
                    byteArray = newByteArray,
                    selected = true,
                    uploading = false,
                    progress = 0f
                )
            } else {
                image.copy(selected = false)
            }
        }.toList() // Ensure new list instance
    }
}