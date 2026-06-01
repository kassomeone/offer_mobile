package models.user_quotes_list

import kotlinx.serialization.Serializable

@Serializable
data class UserQuotesList(
    val `data`: List<Data>? = null,
    val flag: Boolean? = null,
    val message: String? = null,
    val success: Boolean? = null,
)