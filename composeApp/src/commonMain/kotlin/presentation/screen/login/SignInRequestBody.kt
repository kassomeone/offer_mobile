package presentation.screen.login

import kotlinx.serialization.Serializable
import utils.AppConstants

@Serializable
data class SignInRequestBody(
    val username: String,
    val password: String ,
    val otpMethod : String,
    val roleType : String = AppConstants.RoleType.CLIENT.toString().lowercase()
)
