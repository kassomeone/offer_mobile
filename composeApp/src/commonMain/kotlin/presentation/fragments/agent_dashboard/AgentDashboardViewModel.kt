package presentation.fragments.agent_dashboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import network.Ktor
import network.getPurchasedPolicyByFilter
import network.handleApiCall
import presentation.components.UiState
import presentation.components.UiStates
import presentation.components.paginatedList.PaginationState
import presentation.fragments.agent_dashboard.models.DashboardDataModel
import presentation.fragments.agent_dashboard.models.Policy

@Serializable
data class CountDataResponse(
    val countData: Map<String, Int>,
    val desc: String
)

data class PolicyData(val month: String, val count: Int)

class AgentDashboardViewModel : ScreenModel {


    var dashboardChartData: List<PolicyData> by mutableStateOf(emptyList())
    var dashboardChartDataResponse by mutableStateOf<CountDataResponse?>(null)
    var dashboardData by mutableStateOf(DashboardDataModel())

    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    private val _chartDataUiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val chartDataUiState: StateFlow<UiState> = _chartDataUiState

    private val _paginationState = PaginationState<Policy>(
        initialPage = 1
    )
    val paginationState: PaginationState<Policy> = _paginationState


    init {
        getDashboard(0)
        getDashboardChartData("current-month")
    }

    fun getDashboardChartData(selection: String) {
        screenModelScope.launch {


            _uiState.value = UiState(apiStatus = UiStates.Loading)
            handleApiCall(
                request = {
                    Ktor.client.get(network.getDashboardChartData(selection))
                },
                onSuccess = {
                    dashboardChartDataResponse = json.decodeFromString<CountDataResponse>(it.bodyAsText())
                    dashboardChartDataResponse?.let {data->
                        dashboardChartData = data.countData.entries.mapIndexed { index, entry ->
                            PolicyData(entry.key, entry.value)
                        }
                    }

                    _uiState.value = UiState(apiStatus = UiStates.Success)

                },
                onError = {
                    _uiState.value = UiState(apiStatus = UiStates.Error)
                },
                onException = {
                    _uiState.value = UiState(apiStatus = UiStates.Error)
                }
            )


        }
    }

    fun getDashboard(pageIndex : Int) {
        screenModelScope.launch {

            if (pageIndex == 0)
                _uiState.value = UiState(apiStatus = UiStates.Loading)
            else
                _paginationState.isLoading = true

            handleApiCall(
                request = {
                    Ktor.client.post(getPurchasedPolicyByFilter(pageIndex)) {
                        setBody(
                            mapOf(
                                "companyId" to null,
                                "product" to null,
                                "referenceNo" to null,
                                "startDate" to null,
                                "endDate" to null
                            )
                        )
                    }
                },
                onSuccess = {
                    val data = json.decodeFromString(
                        DashboardDataModel.serializer(),
                        it.bodyAsText()
                    )
                    _uiState.value = UiState(apiStatus = UiStates.Success)

                    if (pageIndex == 0) {
                        dashboardData = data
                        _uiState.value = UiState(apiStatus = UiStates.Success)
                    } else {
                        val mergedList = dashboardData.policies?.plus(data.policies ?: emptyList())
                        dashboardData = dashboardData.copy(policies = mergedList)
                    }

                    _paginationState.totalItems = data.totalElements ?: 0
                    _paginationState.isLoading = false

                },
                onError = {
                    _uiState.value = UiState(apiStatus = UiStates.Error)
                },
                onException = {
                    _uiState.value = UiState(apiStatus = UiStates.Error)
                }
            )
        }
    }

    fun retry() {
        getDashboard(0)
    }

}