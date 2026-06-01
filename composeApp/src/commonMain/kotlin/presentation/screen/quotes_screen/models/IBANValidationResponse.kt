package presentation.screen.quotes_screen.models


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class IBANValidationResponse(
    @SerialName("Data")
    val `data`: IBANVerificationData? = IBANVerificationData(),
    @SerialName("Error")
    val error: String? = "",
    @SerialName("Header")
    val header: Header? = Header()
)