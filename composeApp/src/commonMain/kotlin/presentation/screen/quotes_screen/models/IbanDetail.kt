package presentation.screen.quotes_screen.models


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class IbanDetail(
    @SerialName("accountId")
    val accountId: String? = null,
    @SerialName("accountName")
    val accountName: String? = null,
    @SerialName("bankName")
    val bankName: String? = null,
    @SerialName("iban")
    val iban: String? = null,
    @SerialName("message")
    val message: String? = null,
    @SerialName("status")
    val status: String? = null
)