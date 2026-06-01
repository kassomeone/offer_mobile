package presentation.fragments.ticket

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
import models.ticket_by_userid.Ticket
import models.ticket_by_userid.TicketsListResponse
import network.Ktor
import network.handleApiCall
import network.showTicketsByUserId
import presentation.components.UiState
import presentation.components.UiStates
import presentation.components.paginatedList.PaginationState


class TicketsViewModel : ScreenModel {

    var tickets by mutableStateOf(TicketsListResponse())
    var showDialog by mutableStateOf(false)

    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    private val _paginationState = PaginationState<Ticket>(
        initialPage = 1
    )
    val paginationState: PaginationState<Ticket> = _paginationState



    init { getTickets(0) }

    fun getTickets(index: Int, onSuccess: () -> Unit = {}) {
        screenModelScope.launch {
            if (index == 0)
                _uiState.value = UiState(apiStatus = UiStates.Loading)
            else
                _paginationState.isLoading = true

            handleApiCall(
                request = { Ktor.client.get(showTicketsByUserId(index)) },
                onSuccess = { response ->
                    val data = json.decodeFromString(
                        TicketsListResponse.serializer(),
                        response.bodyAsText()
                    )

                    if (index == 0) {
                        tickets = data
                        _uiState.value = UiState(apiStatus = UiStates.Success)
                    } else {
                        val mergedList = tickets.tickets?.plus(data.tickets ?: emptyList())
                        tickets = tickets.copy(tickets = mergedList)
                    }

                    _paginationState.totalItems = data.totalTickets ?: 0
                    _paginationState.isLoading = false
                    onSuccess()
                },
                onError = {
                    _paginationState.isLoading = false
                    if (index == 0) _uiState.value = UiState(apiStatus = UiStates.Error)
                },
                onException = {
                    _paginationState.isLoading = false
                    if (index == 0) _uiState.value = UiState(apiStatus = UiStates.Error)
                },
            )
        }
    }

    fun retry() {
        getTickets(_paginationState.currentPage)
    }
}