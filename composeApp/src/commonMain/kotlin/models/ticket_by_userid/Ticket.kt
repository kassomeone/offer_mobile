package models.ticket_by_userid

import kotlinx.serialization.Serializable

@Serializable
data class Ticket(
    val assigneeId: String? = null,
    val channel: String? = null,
    val contactId: String? = null,
    val createdBy: String? = null,
    val createdDate: String? = null,
    val departmentId: String? = null,
    val description: String? = null,
    val firstName: String? = null,
    val id: Int? = null,
    val lastModifiedBy: String? = null,
    val lastModifiedDate: String? = null,
    val layoutId: String? = null,
    val referenceNo: String? = null,
    val status: String? = null,
    val subject: String? = null,
    val ticketNumber: String? = null,
    val userId: Int? = null,
    val zohoId: String? = null
)