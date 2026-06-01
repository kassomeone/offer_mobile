package presentation.fragments.agent_dashboard.models

import kotlinx.serialization.Serializable

@Serializable
data class Policy(
    val age: Int? = null,
    val agentCommissionReport: AgentCommissionReport? = null,
    val amount: Double? = null,
    val cardType: String? = null,
    val company: String? = null,
    val expired: Boolean? = null,
    val expiryDate: String? = null,
    val issueDate: String? = null,
    val name: String? = null,
    val nationalId: String? = null,
    val paymentGateway: String? = null,
    val referenceNo: String? = null,
    val type: String? = null,

    var downloadingPolicy : Boolean = false,
    var downloadingReceipt : Boolean = false
)