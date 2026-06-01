package models

import kotlinx.serialization.Serializable


@Serializable
data class DashBoardResponse(
    val nationalId : String? = "",
    val name : String? = "",
    val expiryDate : String? = "",
    val issueDate : String? = "",
    val referenceNo : String? = "",
    val company : String? = "",
    val amount : Double? = null,
    val type : String? = null,

    val activePolicies: Int? = 0,
    val expiredPolicies: Int? = 0,
    val success: Boolean? = null,
    val policies: List<Policy> = listOf()
)