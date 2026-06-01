package models.user_quotes_list

import kotlinx.serialization.Serializable

@Serializable
data class Data(
    val insuranceType: String? = null,
    val nationalId: String? = null,
    val referenceNo: String? = null,
    var expiresIn: String? = null,
    val vehicle: String? = null
)