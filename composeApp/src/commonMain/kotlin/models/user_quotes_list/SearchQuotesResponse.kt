package models.user_quotes_list

import kotlinx.serialization.Serializable

@Serializable
data class SearchQuotesResponse(
    val content: ArrayList<DataOfQuotesList> = arrayListOf(),
    val totalPages: Int = 0,
    val size: Int = 0,
    val totalElements: Int = 0,
    val last: Boolean = false,
    val numberOfElements: Int = 0,
    var isLoading: Boolean = true
)
