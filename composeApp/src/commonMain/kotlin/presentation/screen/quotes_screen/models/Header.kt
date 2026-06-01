package presentation.screen.quotes_screen.models


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Header(
    @SerialName("clientId")
    val clientId: String? = null,
    @SerialName("msgReference")
    val msgReference: String? = null
)