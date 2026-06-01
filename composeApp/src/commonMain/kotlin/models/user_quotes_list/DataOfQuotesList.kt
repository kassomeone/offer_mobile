package models.user_quotes_list

import kotlinx.serialization.Serializable

@Serializable
data class DataOfQuotesList(
    val requestReferenceNo: String = "",
    val quoteExpiry: String = ""
)