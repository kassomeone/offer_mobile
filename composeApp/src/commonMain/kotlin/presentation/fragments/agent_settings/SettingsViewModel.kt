package presentation.fragments.agent_settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import network.Ktor
import network.getAgentGeneralSettingsByAgent
import network.handleApiCall
import presentation.components.UiState
import presentation.components.UiStates

class AgentSettingsViewModel : ScreenModel {

    var paymentTransactions by mutableStateOf(AgentSettingsModel())

    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    init {
        getSettings()
    }

    private fun getSettings() {

        screenModelScope.launch {

            _uiState.value = UiState(apiStatus = UiStates.Loading)

            handleApiCall(
                request = { Ktor.client.get(getAgentGeneralSettingsByAgent) },
                onSuccess = {
                    paymentTransactions = json.decodeFromString(
                        AgentSettingsModel.serializer(),
                        it.bodyAsText()
                    )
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

    fun retry() {
        getSettings()
    }

}