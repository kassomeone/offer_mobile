package presentation.fragments.agent_quotes.models

import kotlinx.serialization.Serializable
import models.user_quotes_list.DataOfQuotesList

@Serializable
data class AgentSearchQuotesResponse(
    val content: List<DataOfQuotesList>? = listOf(),
    val empty: Boolean? = false,
    val first: Boolean? = false,
    val last: Boolean? = false,
    val number: Int? = 0,
    val numberOfElements: Int? = 0,
    val pageable: Pageable? = Pageable(),
    val size: Int? = 0,
    val sort: SortX? = SortX(),
    val totalElements: Int? = 0,
    val totalPages: Int? = 0
)