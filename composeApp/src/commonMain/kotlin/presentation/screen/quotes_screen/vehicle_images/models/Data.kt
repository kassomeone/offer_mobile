package presentation.screen.quotes_screen.vehicle_images.models


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Data(
    @SerialName("content")
    val content: String? = null,
    @SerialName("fileId")
    val fileId: String? = null,
    @SerialName("fileName")
    val fileName: String? = null,
    @SerialName("fileURI")
    val fileURI: String? = null,
    @SerialName("imageSource")
    val imageSource: String? = null
)