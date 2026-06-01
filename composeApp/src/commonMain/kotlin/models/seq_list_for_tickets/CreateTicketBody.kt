package models.seq_list_for_tickets

import kotlinx.serialization.Serializable

@Serializable
data class CreateTicketBody(
    val query: String? = null,
    val refNo: String? = null,
    val type: String? = null
)