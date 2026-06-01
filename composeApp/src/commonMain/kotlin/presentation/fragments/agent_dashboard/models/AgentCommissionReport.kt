package presentation.fragments.agent_dashboard.models

import kotlinx.serialization.Serializable

@Serializable
data class AgentCommissionReport(
    val commission: Double? = null,
    val commissionAmount: Double? = null,
    val type: String? = null
)