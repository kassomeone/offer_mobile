package presentation.fragments.added_policy_holders.models

import kotlinx.serialization.Serializable

@Serializable
data class PolicyHolderResponseItem(
    val clientMobile: String? = "",
    val clientNationalId: String? = "",
    val createdDate: String? = "",
    val id: Int? = 0,
    val userId: Int? = 0,
    val validUntil: String? = "",
    val expired: Boolean? = null,
)