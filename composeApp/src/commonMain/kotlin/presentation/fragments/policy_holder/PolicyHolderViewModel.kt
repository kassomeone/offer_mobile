package presentation.fragments.policy_holder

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
import models.ShowPolicyHolderByUserIdResponse
import network.Ktor
import network.getPolicyHolderByUserId
import network.handleApiCall
import presentation.components.UiState
import presentation.components.UiStates


class PolicyHolderViewModel : ScreenModel {

    var policyHolder by mutableStateOf(ShowPolicyHolderByUserIdResponse())

    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    init {
        getPolicyHolder()
    }

    private fun getPolicyHolder() {

        screenModelScope.launch {
            _uiState.value = UiState(apiStatus = UiStates.Loading)
            handleApiCall(
                request = {
                    Ktor.client.get(getPolicyHolderByUserId)
                },
                onSuccess = { response ->
                    policyHolder = json.decodeFromString(
                        ShowPolicyHolderByUserIdResponse.serializer(),
                        response.bodyAsText()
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
        _uiState.value = UiState(apiStatus = UiStates.Loading)
    }

}