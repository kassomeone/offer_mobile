package presentation.fragments.agent_quotes.models

import kotlinx.serialization.Serializable

@Serializable
data class Pageable(
    val offset: Int? = 0,
    val pageNumber: Int? = 0,
    val pageSize: Int? = 0,
    val paged: Boolean? = false,
    val sort: SortX? = SortX(),
    val unpaged: Boolean? = false
)