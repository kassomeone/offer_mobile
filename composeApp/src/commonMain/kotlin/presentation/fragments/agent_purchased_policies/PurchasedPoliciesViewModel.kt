package presentation.fragments.agent_purchased_policies

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import network.Ktor
import network.downloadErpPdf
import network.downloadIssuedPolicy
import network.getPurchasedPolicyByFilter
import network.handleApiCall
import presentation.components.UiState
import presentation.components.UiStates
import presentation.components.paginatedList.PaginationState
import presentation.fragments.agent_dashboard.models.DashboardDataModel
import presentation.fragments.agent_dashboard.models.Policy
import utils.Utils

class AgentPurchasedPoliciesViewModel : ScreenModel {

    var purchasedPoliciesByUser by mutableStateOf(DashboardDataModel())

    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    private val _paginationState = PaginationState<Policy>(
        initialPage = 1
    )
    val paginationState: PaginationState<Policy> = _paginationState


    init {
        getPurchasedPolicies(0)
    }

    @Serializable
    data class PurchasedBody(
        val companyId: String?,
        val product: String?,
        val referenceNo: String?,
        val startDate: String?,
        val endDate: String?
    )

    fun getPurchasedPolicies(
        page: Int,
        company: Pair<String, String>? = null,
        type: Pair<String, String>? = null,
        referenceNo: String? = null,
        startDate: String? = null,
        endDate: String? = null
    ) {
        screenModelScope.launch {

            if (page == 0)
                _uiState.value = UiState(apiStatus = UiStates.Loading)
            else
                _paginationState.isLoading = true

            handleApiCall(
                request = {
                    Ktor.client.post(getPurchasedPolicyByFilter(page)) {
                        setBody(
                            PurchasedBody(
                                company?.second,
                                type?.second,
                                referenceNo,
                                startDate,
                                endDate
                            )
                        )
                    }
                },
                onSuccess = {
                    val newItems = json.decodeFromString(
                        DashboardDataModel.serializer(),
                        it.bodyAsText()
                    )

                    purchasedPoliciesByUser = if (page == 0) {
                        newItems
                    } else {
                        val previousList = purchasedPoliciesByUser.policies
                        val newList = newItems.policies
                        val mergedList = previousList?.plus(newList ?: emptyList())

                        purchasedPoliciesByUser.copy(policies = mergedList)
                    }

                    _paginationState.totalItems = purchasedPoliciesByUser.totalElements ?: 0
                    _paginationState.isLoading = false

                    _uiState.value = UiState(apiStatus = UiStates.Success)

                },
                onError = {
                    _paginationState.isLoading = false
                    if (page == 0)
                        _uiState.value = UiState(apiStatus = UiStates.Error)
                },
                onException = {
                    _paginationState.isLoading = false
                    if (page == 0)
                        _uiState.value = UiState(apiStatus = UiStates.Error)
                }
            )
        }
    }

    fun download(refNo: Policy) {
        screenModelScope.launch {
            updateItemFlag(item = refNo, value = true, isPolicy = true)
            handleApiCall(
                request = { Ktor.client.get("$downloadIssuedPolicy${refNo.referenceNo.toString()}") },
                onSuccess = { response ->
                    val bytes = response.body<ByteArray>()
                    Utils.saveFile(bytes, "Policy_${kotlin.time.Clock.System.now()}")
                },
                finally = {
                    updateItemFlag(item = refNo, value = false, isPolicy = true)
                }
            )
        }
    }


    fun downloadErp(refNo: Policy) {
        screenModelScope.launch {
            updateItemFlag(item = refNo, value = true, isPolicy = true)
            handleApiCall(
                request = { Ktor.client.get("$downloadErpPdf${refNo.referenceNo.toString()}") },
                onSuccess = { response ->
                    val bytes = response.body<ByteArray>()
                    Utils.saveFile(bytes, "Policy_Receipt_${kotlin.time.Clock.System.now()}")
                },
                finally = {
                    updateItemFlag(item = refNo, value = false, isPolicy = false)
                }
            )
        }
    }

    private fun updateItemFlag(item: Policy?, value: Boolean, isPolicy: Boolean) {
        purchasedPoliciesByUser = purchasedPoliciesByUser.copy(
            policies = purchasedPoliciesByUser.policies?.map {
                if (it.referenceNo == item?.referenceNo) {
                    if (isPolicy) it.copy(downloadingPolicy = value)
                    else it.copy(downloadingReceipt = value)
                } else it
            }
        )

        println()
    }

    fun retry() { getPurchasedPolicies(0) }
}


