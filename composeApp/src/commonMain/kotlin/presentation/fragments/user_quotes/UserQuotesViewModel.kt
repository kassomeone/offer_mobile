package presentation.fragments.user_quotes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import models.user_quotes_list.SearchQuotesBody
import models.user_quotes_list.SearchQuotesResponse
import models.user_quotes_list.UserQuotesList
import network.Ktor
import network.getQuotesDetailEndPoint
import network.handleApiCall
import network.searchQuotesEndPoint
import presentation.components.UiState
import presentation.components.UiStates

class UserQuotesViewModel : ScreenModel {

    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    private var refResponse by mutableStateOf(SearchQuotesResponse())
        private set

    var quotesList by mutableStateOf(UserQuotesList())
        private set

    init {
        searchQuotes(true)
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
                        SearchQuotesResponse.serializer(),
                        response.bodyAsText()
                    )

                    if (/*refResponse.last*/ !refResponse.content.isEmpty()) {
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

    private fun getQuotes() {
        screenModelScope.launch {
            handleApiCall(
                request = {
                    Ktor.client.post(getQuotesDetailEndPoint) {
                        setBody(refResponse.content.map { it.requestReferenceNo.take(10) })
                    }
                },
                onSuccess = { response ->
                    quotesList =
                        json.decodeFromString(UserQuotesList.serializer(), response.bodyAsText())

                    val expiryMap =
                        refResponse.content.associateBy({ it.requestReferenceNo.take(10) }, { it.quoteExpiry })

                    quotesList.data?.forEach { quote ->
                        quote?.expiresIn = expiryMap[quote?.referenceNo]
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
    }

}