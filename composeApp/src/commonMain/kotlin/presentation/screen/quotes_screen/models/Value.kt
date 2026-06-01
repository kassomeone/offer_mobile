package presentation.screen.quotes_screen.models


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Value(
    @SerialName("InquiryId")
    val inquiryId: String? = null,
    @SerialName("OwnerId")
    val ownerId: String? = null,
    @SerialName("SurplusAmount")
    val surplusAmount: Double? = null,
    @SerialName("SurplusAmountStatus")
    val surplusAmountStatus: String? = null
)