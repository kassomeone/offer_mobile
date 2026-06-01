package models

import kotlinx.serialization.Serializable

@Serializable
class SignUpResponse(
    val success: Boolean?,
    val code: String?,
    val message: String?,
    val errorMessage: String?
)