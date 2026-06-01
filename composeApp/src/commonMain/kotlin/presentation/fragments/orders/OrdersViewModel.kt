package presentation.fragments.orders

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import models.payment_transactions.PaymentTransactionsResponseItem
import network.Ktor
import network.getPaymentTransactions
import network.handleApiCall
import presentation.components.UiState
import presentation.components.UiStates

class OrdersViewModel : ScreenModel {

    var paymentTransactions: MutableList<PaymentTransactionsResponseItem> = mutableListOf()

    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    init { getOrders() }

    private fun getOrders() {

        screenModelScope.launch {
            _uiState.value = UiState(apiStatus = UiStates.Loading)
            handleApiCall(
                request = {
                    Ktor.client.get(getPaymentTransactions)
                },
                onSuccess = { response ->
                    paymentTransactions = json.decodeFromString(
                        kotlinx.serialization.builtins.ListSerializer(
                            PaymentTransactionsResponseItem.serializer()
                        ),
                        response.bodyAsText()
                    ).toMutableList()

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
        getOrders()
    }

}