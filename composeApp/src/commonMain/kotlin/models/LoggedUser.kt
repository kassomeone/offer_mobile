package models


import kotlinx.serialization.Serializable

@Serializable
data class LoggedUser(
    val lastTwoDigitMob: String? = null,
    val errorMessage: String? = null,
    val errorCode: Int? = null,
    val message: String? = "",
    val otpExpiryInSec: Int? = null,
    val otpType: String? = null,
    var token: String? = "",
    var refreshToken: String? = "",
    var user: User? = User()
)