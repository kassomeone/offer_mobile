package models.seq_list_for_tickets

import kotlinx.serialization.Serializable

@Serializable
data class SeqNajm(
    val date: String? = null,
    val refNo: String? = null,
    val seq: String? = null
)