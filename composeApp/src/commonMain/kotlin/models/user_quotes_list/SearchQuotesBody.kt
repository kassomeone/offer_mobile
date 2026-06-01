package models.user_quotes_list

@kotlinx.serialization.Serializable
data class SearchQuotesBody(
    val activeOnly: Boolean = true
)