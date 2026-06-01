package models.user

import kotlinx.serialization.Serializable

@Serializable
data class ProfileResponse(
    val data: Data? = null,
    val flag: Boolean? = null,
    val message: String? = null,
    val success: Boolean? = null,
)