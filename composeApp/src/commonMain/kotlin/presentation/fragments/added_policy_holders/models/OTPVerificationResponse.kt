package presentation.fragments.added_policy_holders.models

import kotlinx.serialization.Serializable

@Serializable
data class OTPVerificationResponse(
    val `data`: String? = "",
    val message: String? = "",
    val success: Boolean = false,
    val registeredUser: Boolean? = false,
    val otpVerified: Boolean? = false,

)