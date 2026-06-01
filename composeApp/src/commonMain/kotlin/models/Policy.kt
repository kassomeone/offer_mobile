package models

import kotlinx.serialization.Serializable

@Serializable
data class Policy(
    val effectiveDate: String? = "",
    val expiryDate: String? = "",
    val expiryPercentage: Int? = 0,
    val policyNo: String? = "",
    val refNo: String? = "",
    val sequence: String? = null
)