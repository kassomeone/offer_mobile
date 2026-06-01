package presentation.fragments.agent_quotes.models

import kotlinx.serialization.Serializable

@Serializable
data class PendingQuotes(
    val offerAgent: Boolean? = null,
    val quotes: Quotes? = null
)