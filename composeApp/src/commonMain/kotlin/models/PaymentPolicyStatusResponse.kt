package models

import kotlinx.serialization.Serializable

@Serializable
data class PaymentPolicyStatusResponse(
    val companyName: String? = null,
    val invoiceStatus: String? = null,
    val issuePolicyStatus: String? = "",
    val issuePolicyUrl: String? = null,
    val message: String? = "",
    val paymentStatus: String? = "",
    val purchaseStatus: String? = "",
    val referenceNo: String? = "",
    val pg: String? = null,
    val amount: Double? = null,
    val validUntil: String? = null

)