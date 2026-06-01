package presentation.screen.quotes_screen.models


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class IBANVerificationData(
    @SerialName("ibanDetails")
    val ibanDetails: List<IbanDetail?>? = null
)