package presentation.fragments.agent_quotes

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
import models.user_quotes_list.SearchQuotesBody
import models.user_quotes_list.UserQuotesList
import network.Ktor
import network.createPolicyHolderByAgent
import network.getQuotesDetailEndPoint
import network.handleApiCall
import network.searchQuotesEndPoint
import presentation.components.UiState
import presentation.components.UiStates
import presentation.components.paginatedList.PaginationState
import presentation.fragments.agent_quotes.models.AgentSearchQuotesResponse
import presentation.fragments.agent_quotes.models.Content
import presentation.fragments.agent_quotes.models.PendingQuotes
import presentation.fragments.agent_quotes.models.ReferenceResponse

class AgentUserQuotesViewModel : ScreenModel {

    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    private val _pendingUiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val pendingUiState: StateFlow<UiState> = _pendingUiState

    private var refResponse by mutableStateOf(AgentSearchQuotesResponse())
        private set

    var pendingRefResponse by mutableStateOf(PendingQuotes())
        private set

    var quotesList by mutableStateOf(UserQuotesList())
        private set

    private val _paginationState = PaginationState<Content>(
        initialPage = 1
    )
    val paginationState: PaginationState<Content> = _paginationState


    init {
        searchQuotes(true)
        searchPendingQuotes()
    }

    fun createPolicyHolder(agentId: Int?, onSuccess: (String) -> Unit) {
        screenModelScope.launch {

            handleApiCall(
                request = {
                    //showLoading()
                    Ktor.client.post(createPolicyHolderByAgent(agentId ?: 0))
                },
                onSuccess = { response ->
                    val responseBody = json.decodeFromString(
                        ReferenceResponse.serializer(),
                        response.bodyAsText()
                    )
                    onSuccess(responseBody.referenceNo)
                    //hideLoading()
                },
                onError = {  },
                onException = {  }
            )
        }
    }

    fun searchQuotes(activeOnly: Boolean, page: Int = 0, size: Int = 10) {
        screenModelScope.launch {
            _uiState.value = UiState(apiStatus = UiStates.Loading)

            handleApiCall(
                request = {
                    Ktor.client.post(searchQuotesEndPoint(page, size)) {
                        setBody(SearchQuotesBody(activeOnly))
                    }
                },
                onSuccess = { response ->
                    refResponse = json.decodeFromString(
                        AgentSearchQuotesResponse.serializer(),
                        response.bodyAsText()
                    )

                    if (/*refResponse.last*/ refResponse.content?.isEmpty() == false) {
                        getQuotes()
                    }/* else if (refResponse.content.isNotEmpty()) {
                        searchQuotes(activeOnly, page + 1, size)
                    }*/ else {
                        _uiState.value = UiState(apiStatus = UiStates.Success)
                    }
                },
                onError = {
                    _uiState.value = UiState(apiStatus = UiStates.Error)
                }
            )
        }
    }

    fun searchPendingQuotes(pageIndex: Int = 0) {
        screenModelScope.launch {
            if (pageIndex == 0)
                _pendingUiState.value = UiState(apiStatus = UiStates.Loading)
            else
                _paginationState.isLoading = true

            _pendingUiState.value = UiState(apiStatus = UiStates.Loading)

            handleApiCall(
                request = {
                    Ktor.client.get(network.searchPendingQuotesEndPoint(pageIndex))
                },
                onSuccess = { response ->
                    val data = json.decodeFromString(
                        PendingQuotes.serializer(),
                        response.bodyAsText()
                    )

                    if (pageIndex == 0) {
                        pendingRefResponse = data
                        _uiState.value = UiState(apiStatus = UiStates.Success)
                    } else {
                        val mergedList = pendingRefResponse.quotes?.content?.plus(data.quotes?.content ?: emptyList())
                        pendingRefResponse = pendingRefResponse.copy(
                            quotes = pendingRefResponse.quotes?.copy(
                                content = mergedList
                            )
                        )
                    }

                    _paginationState.totalItems = data.quotes?.totalElements ?: 0
                    _paginationState.isLoading = false

                    _pendingUiState.value = UiState(apiStatus = UiStates.Success)
                },
                onError = {
                    _pendingUiState.value = UiState(apiStatus = UiStates.Error)
                }
            )
        }
    }


    private fun getQuotes() {
        screenModelScope.launch {
            _uiState.value = UiState(apiStatus = UiStates.Loading)

            handleApiCall(
                request = {
                    Ktor.client.post(getQuotesDetailEndPoint) {
                        setBody(refResponse.content?.map { it.requestReferenceNo.take(10) })
                    }
                },
                onSuccess = { response ->
                    quotesList =
                        json.decodeFromString(UserQuotesList.serializer(), response.bodyAsText())

                    val expiryMap =
                        refResponse.content?.associateBy(
                            { it.requestReferenceNo.take(10) },
                            { it.quoteExpiry })

                    expiryMap?.let {
                        quotesList.data?.forEach { quote ->
                            quote?.expiresIn = expiryMap[quote.referenceNo]
                        }
                    }


                    _uiState.value = UiState(apiStatus = UiStates.Success)
                },
                onError = {
                    _uiState.value = UiState(apiStatus = UiStates.Error)
                }
            )
        }
    }

    fun retry() {
        _uiState.value = UiState(apiStatus = UiStates.Loading)
        searchQuotes(true)
        searchPendingQuotes()
    }

}