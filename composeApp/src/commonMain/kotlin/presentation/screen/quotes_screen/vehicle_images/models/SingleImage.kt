package presentation.screen.quotes_screen.vehicle_images.models


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SingleImage(
    @SerialName("code")
    val code: String? = null,
    @SerialName("data")
    val `data`: Data? = null,
    @SerialName("message")
    val message: String? = null,
    @SerialName("success")
    val success: Boolean? = null
)