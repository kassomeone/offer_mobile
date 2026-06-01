package models


import kotlinx.serialization.Serializable

@Serializable
data class VerifyPaymentOTPResponse(
    val errorCode: Int? = null,
    val code: Int? = null,
    val `data`: DataXXXXXXXX? = DataXXXXXXXX(),
    val message: String? = "",
    val success: Boolean? = false,
)