package presentation.screen.quotes_screen.models

import kotlinx.serialization.Serializable

@Serializable
data class PolicyHolderData(
    val data: Data? = Data(),
    val message: String? = null,
    val code: String? = null,
    val success: Boolean = false,
    val objectData : List<Address>? = null
)

@Serializable
data class Address(
    val city: String? = null,
    val district: String? = null,
)