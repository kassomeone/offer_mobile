package presentation.fragments.agent_quotes.models

import kotlinx.serialization.Serializable

@Serializable
data class SortX(
    val empty: Boolean? = null,
    val sorted: Boolean? = null,
    val unsorted: Boolean? = null
)