package models


import kotlinx.serialization.Serializable

@Serializable
data class ShowVehicleListByUserIdResponse(
    val code: Int? = null,
    val `data`: List<SequenceResponse>? = listOf(),
    val flag: Boolean? = false,
    val message: String? = "",
    val success: Boolean? = null,
)