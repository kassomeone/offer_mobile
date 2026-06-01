package presentation.fragments.agent_settings

import kotlinx.serialization.Serializable

@Serializable
data class AgentCommissionSetting(
    val commission: Double? = 0.0,
    val id: Int? = 0,
    val product: String? = "",
    val type: String? = ""
)