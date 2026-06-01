package presentation.fragments.vehicles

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
import models.ShowVehicleListByUserIdResponse
import network.Ktor
import network.getVehicleListByUserId
import network.handleApiCall
import presentation.components.UiState
import presentation.components.UiStates

class ShowVehiclesViewModel : ScreenModel {

    var vehicleList by mutableStateOf(ShowVehicleListByUserIdResponse())

    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    init {
        getVehicles()
    }

    private fun getVehicles() {

        screenModelScope.launch {

            _uiState.value = UiState(apiStatus = UiStates.Loading)
            handleApiCall(
                request = {
                    Ktor.client.get(getVehicleListByUserId)
                },
                onSuccess = { response ->
                    vehicleList = json.decodeFromString(
                        ShowVehicleListByUserIdResponse.serializer(),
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