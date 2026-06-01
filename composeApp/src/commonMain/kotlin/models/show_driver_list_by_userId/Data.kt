package models.show_driver_list_by_userId

import kotlinx.serialization.Serializable

@Serializable
data class Data(
    val dob: String? = null,
    val driverId: Long? = null,
    val fullName: String? = null,
    val type: String? = null
)