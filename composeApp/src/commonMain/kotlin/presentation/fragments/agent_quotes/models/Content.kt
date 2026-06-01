package presentation.fragments.agent_quotes.models

import kotlinx.serialization.Serializable

@Serializable
data class Content(
    val createdAt: String? = null,
    val effectiveDate: String? = null,
    val id: Int? = null,
    val mobile: String? = null,
    val nationalId: String? = null,
    val referenceNo: String? = null,
    val sequenceNo: String? = null,
    val type: String? = null
)