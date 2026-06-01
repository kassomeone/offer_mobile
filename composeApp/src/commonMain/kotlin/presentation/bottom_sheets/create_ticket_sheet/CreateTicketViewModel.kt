package presentation.bottom_sheets.create_ticket_sheet

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import hideLoading
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import models.InsuranceTypeCodeModel
import models.seq_list_for_tickets.SeqListForTicket
import models.seq_list_for_tickets.SeqNajm
import models.ticket_by_userid.CreateTicketResponse
import network.Ktor.client
import network.createTicketEndPoint
import network.getSeqListForTicket
import network.handleApiCall
import presentation.components.UiState
import showError
import showLoading
import showSuccessMessage
import utils.AppConstants
import utils.language.language_manager.LanguageManager

enum class TicketType {
    TYPE, REF_NO, PRODUCTS
}

class CreateTicketViewModel : ScreenModel {

    var isSheetVisible by mutableStateOf(false)
    var selectedSheet by mutableStateOf(TicketType.TYPE)
    var seqListForTicket by mutableStateOf(SeqListForTicket())
    var showDialog by mutableStateOf(false)
    var selectRefNo by mutableStateOf(SeqNajm())

    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    init {
        getSeqListForTicket()
    }

    private fun getSeqListForTicket() {
        screenModelScope.launch {
            try {
                val response = client.get(getSeqListForTicket)
                if (response.status.isSuccess()) {
                    try {
                        seqListForTicket = json.decodeFromString(
                            SeqListForTicket.serializer(),
                            response.bodyAsText()
                        )
                    } catch (e: Exception) {
                        showError(e.message.toString())
                    }
                } else {
                    AppConstants.onError(response)
                }
            } catch (e: Exception) {
                showError(e.message.toString())
            }
        }
    }

    fun createTicket(
        productType: InsuranceTypeCodeModel,
        type: InsuranceTypeCodeModel,
        refNo: SeqNajm,
        query: String,
        onSuccess: () -> Unit = {}
    ) {

        screenModelScope.launch {

            showLoading()
            handleApiCall(
                request = {
                    client.post(createTicketEndPoint) {
                        setBody(
                            mapOf(
                                "product" to productType.codeString,
                                "type" to type.code.toString(),
                                "refNo" to refNo.refNo.toString(),
                                "query" to query
                            )
                        )
                    }
                },
                onSuccess = { response ->
                    try {
                        val data = json.decodeFromString(
                            CreateTicketResponse.serializer(),
                            response.bodyAsText()
                        )
                        showDialog = false

                        if (data.status.equals("ticket_created", true)) {
                            showSuccessMessage(LanguageManager.currentStrings.yourTicketCreatedSuccessfully)
                            onSuccess()
                        } else {
                            showError(LanguageManager.currentStrings.failToCreateTicket)
                        }
                    } catch (_: Exception) {
                        println()
                    }
                },
                finally = { hideLoading() }
            )
        }
    }

    fun retry() {
        getSeqListForTicket()
    }

}