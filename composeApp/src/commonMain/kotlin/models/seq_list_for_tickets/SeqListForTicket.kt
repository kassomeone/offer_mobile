package models.seq_list_for_tickets

import kotlinx.serialization.Serializable

@Serializable
data class SeqListForTicket(
    val seqNajm: List<SeqNajm?>? = null,
    val seqPayment: List<SeqNajm?>? = null,
    val healthPolicies: List<SeqNajm?>? = null,
    val healthCrPayment: List<SeqNajm?>? = null,
    val malPractice: List<SeqNajm?>? = null,
    val malPracticePayment: List<SeqNajm?>? = null
)