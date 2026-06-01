package models.ticket_by_userid

import kotlinx.serialization.Serializable

@Serializable
data class CreateTicketResponse(
    val status: String? = null,
    val ticketId: String? = null
)