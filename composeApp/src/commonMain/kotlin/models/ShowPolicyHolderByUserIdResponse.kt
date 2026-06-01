package models


import kotlinx.serialization.Serializable

@Serializable
data class ShowPolicyHolderByUserIdResponse(
    val code: Int? = null,
    val data: List<DataXXXXXXXXX>? = listOf(),
    val flag: Boolean? = false,
    val message: String? = "",
    val success: Boolean? = null
)