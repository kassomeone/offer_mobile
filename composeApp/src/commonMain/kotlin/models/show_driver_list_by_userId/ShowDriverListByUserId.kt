package models.show_driver_list_by_userId

import kotlinx.serialization.Serializable

@Serializable
data class ShowDriverListByUserId(
    val code: Int? = null,
    val `data`: List<Data>? = null,
    val flag: Boolean? = null,
    val message: String? = null,
    val success: Boolean? = null,
)