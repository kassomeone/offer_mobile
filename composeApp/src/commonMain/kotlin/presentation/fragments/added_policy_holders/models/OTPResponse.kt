package presentation.fragments.added_policy_holders.models

import kotlinx.serialization.Serializable

@Serializable
data class OTPResponse(
    val message: String = "",
    val otpExpiryInSec: Int? = 0,
    val otpReference: String? = "",
)