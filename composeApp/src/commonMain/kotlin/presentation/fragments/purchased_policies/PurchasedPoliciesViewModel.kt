package presentation.fragments.purchased_policies

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import models.purchased_policies_by_userId.Data
import models.purchased_policies_by_userId.PurchasedPoliciesByUserIdResponse
import network.Ktor
import network.downloadErpPdf
import network.downloadIssuedPolicy
import network.handleApiCall
import network.showPurchasedPoliciesByUserId
import presentation.components.UiState
import presentation.components.UiStates
import utils.Utils

class PurchasedPoliciesViewModel : ScreenModel {

    var purchasedPoliciesByUser by mutableStateOf(PurchasedPoliciesByUserIdResponse())

    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState


    init {
        getPurchasedPolicies()
    }

    private fun getPurchasedPolicies() {
        screenModelScope.launch {

            _uiState.value = UiState(apiStatus = UiStates.Loading)

            handleApiCall(
                request = { Ktor.client.get(showPurchasedPoliciesByUserId) },
                onSuccess = { response ->
                    purchasedPoliciesByUser = json.decodeFromString(
                        PurchasedPoliciesByUserIdResponse.serializer(), response.bodyAsText()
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


    fun download(refNo: Data) {
        screenModelScope.launch {

            updateItemFlag(item = refNo, value = true, isPolicy = true)
            handleApiCall(
                request = {
                    Ktor.client.get("$downloadIssuedPolicy${refNo.referenceNo.toString()}")
                },
                onSuccess = { response ->
                    val bodyAsChannel = response.bodyAsChannel()
                    val bytes = response.body<ByteArray>()
                    Utils.saveFile(bytes, "Policy_${kotlin.time.Clock.System.now()}")
                },
                onError = {},
                onException = {},
                finally = {
                    updateItemFlag(item = refNo, value = false, isPolicy = true)
                }
            )
        }
    }


    fun downloadErp(refNo: Data) {
        screenModelScope.launch {

            updateItemFlag(item = refNo, value = true, isPolicy = false)
            handleApiCall(
                request = {
                    Ktor.client.get("$downloadErpPdf${refNo.referenceNo.toString()}")
                },
                onSuccess = { response ->
                    val bytes = response.body<ByteArray>()
                    Utils.saveFile(bytes, "Policy_Receipt_${kotlin.time.Clock.System.now()}")
                },
                onError = {},
                onException = {},
                finally = {
                    updateItemFlag(item = refNo, value = false, isPolicy = false)
                }
            )

        }
    }

    private fun updateItemFlag(item: Data, value: Boolean, isPolicy: Boolean) {
        purchasedPoliciesByUser = purchasedPoliciesByUser.copy(
            data = purchasedPoliciesByUser.data?.map {
                if (it.referenceNo == item.referenceNo) {
                    if (isPolicy) it.copy(downloadingPolicy = value)
                    else it.copy(downloadingReceipt = value)
                } else it
            }
        )

        println()
    }

    fun retry() {
        getPurchasedPolicies()
    }
}


