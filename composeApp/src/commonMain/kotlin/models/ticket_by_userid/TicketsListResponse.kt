package models.ticket_by_userid

import kotlinx.serialization.Serializable

@Serializable
data class TicketsListResponse(
    val tickets: List<Ticket>? = null,
    val totalTickets: Int? = null,
    var success : Boolean? = null
)