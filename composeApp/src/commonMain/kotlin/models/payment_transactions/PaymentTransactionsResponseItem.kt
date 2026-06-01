package models.payment_transactions

import kotlinx.serialization.Serializable

@Serializable
data class PaymentTransactionsResponseItem(
    val amount: String? = null,
    val nationalId: String? = null,
    val paymentStatus: Int? = null,
    val policyStatus: Int? = null,
    val referenceNo: String? = null
)