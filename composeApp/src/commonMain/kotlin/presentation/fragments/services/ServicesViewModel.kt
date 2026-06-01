package presentation.fragments.services

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.mvvm.viewmodel.ViewModel
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import models.ProductsResponse
import models.ServicesResponse
import network.Ktor
import network.handleApiCall
import network.servicesEndPoint
import presentation.components.UiState
import presentation.components.UiStates
import showError
import utils.Utils
import utils.Utils.fromJson

class ServicesViewModel : ViewModel() {
    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()

    var services by mutableStateOf(ServicesResponse())
    var products by mutableStateOf(ProductsResponse())

    override fun onCleared() {
        //Ktor.client.close()
    }

    init { getProducts() }

    fun getProducts() {
        viewModelScope.launch {

            _uiState.value = UiState(apiStatus = UiStates.Loading)
            handleApiCall(
                request = { Ktor.client.get(network.productsEndPoint) },
                onSuccess = {
                    products = it.fromJson()
                    Utils.saveSettings(products)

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

    fun getServicesFromServer() {
        viewModelScope.launch {

            handleApiCall(
                request = {
                    Ktor.client.get(servicesEndPoint)
                },
                onSuccess = {
                    services = json.decodeFromString(
                        ServicesResponse.serializer(),
                        it.bodyAsText()
                    )

                    services = services.copy(data = services.data.asReversed())
                },
                onError = {
                    val myService = ServicesResponse()
                    myService.success = false
                    myService.message = Utils.getErrorMessage(it)
                    services = myService
                },
                onException = {
                    services = services.copy(success = false)
                    showError(it.message.toString())
                }
            )
        }
    }
}