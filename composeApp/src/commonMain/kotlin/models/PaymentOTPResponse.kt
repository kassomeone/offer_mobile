package models


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PaymentOTPResponse(
    @SerialName("message")
    val message: String? = null,

    @SerialName("otpTimeRemaining")
    val otpTimeRemaining: Int? = 180,

    @SerialName("lastTwoDigitMob")
    val lastTwoDigitMob: String? = null,

    @SerialName("desc")
    val desc: String? = null
)