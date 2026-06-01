package presentation.screen.login

import kotlinx.serialization.Serializable
import utils.AppConstants

@Serializable
data class VerifyEmailOTPRequestBody(
    val username: String,
    val password: String? = null,
    val dobMonth: String? = null,
    val dobYear: String? = null,
    val type: String,
    val otp: String,
    val roleType : String = AppConstants.RoleType.CLIENT.toString().lowercase()
)
