package presentation.fragments.agent_dashboard.models

import kotlinx.serialization.Serializable

@Serializable
data class DashboardDataModel(
    var policies: List<Policy>? = null,
    val totalElements: Int? = null
)