package presentation.fragments.dashboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import models.DashBoardResponse
import presentation.components.UiState
import presentation.components.UiStates

class DashboardViewModel(val dashboardRepo: DashboardRepo) : ScreenModel {

    var dashboardData by mutableStateOf(DashBoardResponse())

    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    init { getDashboard() }

    private fun getDashboard() {
        screenModelScope.launch {
            _uiState.value = UiState(apiStatus = UiStates.Loading)

            dashboardRepo.getDashboard(
                onSuccess = { dashBoard ->
                    dashboardData = dashBoard
                    _uiState.value = UiState(apiStatus = UiStates.Success)
                },
                onError = {
                    _uiState.value = UiState(apiStatus = UiStates.Error)
                }
            )
        }
    }

    fun retry() {
        getDashboard()
    }

}