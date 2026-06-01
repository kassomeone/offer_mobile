package models


import kotlinx.serialization.Serializable

@Serializable
data class DataXXXXXXXX(
    val paymentId: String = "",
    val integrity: String? = "",
    val paymentType: String? = null
)