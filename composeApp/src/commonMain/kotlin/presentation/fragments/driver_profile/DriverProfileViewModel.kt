package presentation.fragments.driver_profile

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
import models.show_driver_list_by_userId.ShowDriverListByUserId
import network.Ktor
import network.getDriverListByUserIdEndPoint
import network.handleApiCall
import presentation.components.UiState
import presentation.components.UiStates

class DriverProfileViewModel : ScreenModel {

    var driverList by mutableStateOf(ShowDriverListByUserId())

    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    init {
        getDriverProfiles()
    }

    private fun getDriverProfiles() {

        screenModelScope.launch {

            _uiState.value = UiState(apiStatus = UiStates.Loading)

            handleApiCall(
                request = { Ktor.client.get(getDriverListByUserIdEndPoint) },
                onSuccess = { response ->
                    driverList = json.decodeFromString(
                        ShowDriverListByUserId.serializer(),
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
        getDriverProfiles()
    }

}