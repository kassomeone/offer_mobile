package presentation.fragments.agent_quotes.models

import kotlinx.serialization.Serializable

@Serializable
data class Quotes(
    val content: List<Content>? = null,
    val totalElements: Int? = null
)