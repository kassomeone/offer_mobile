package models.purchased_policies_by_userId

import kotlinx.serialization.Serializable

@Serializable
data class Data(
    val nationalId: String? = null,
    val name: String? = null,
    val expiryDate: String? = null,
    val issueDate: String? = null,
    val referenceNo: String? = null,
    val company: String? = null,
    val type: String? = null,
    val expired: Boolean? = null,

    var downloadingPolicy : Boolean = false,
    var downloadingReceipt : Boolean = false
)