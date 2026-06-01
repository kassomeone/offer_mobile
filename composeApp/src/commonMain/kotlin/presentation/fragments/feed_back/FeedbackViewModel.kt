package presentation.fragments.feed_back

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import network.Ktor
import network.handleApiCall
import presentation.components.UiState
import presentation.components.UiStates
import presentation.fragments.feed_back.model.Answer
import presentation.fragments.feed_back.model.FeedbackResponseItem
import presentation.fragments.feed_back.model.SubmitFeedbackBody
import showSuccessMessage
import utils.LogInManager
import utils.Utils.getMutableList
import utils.language.language_manager.LanguageManager

class FeedbackViewModel(val refNo : String) : ScreenModel {

    var feedBackData = mutableListOf(FeedbackResponseItem())
        private set

    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    private val _submitUiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val submitUiState: StateFlow<UiState> = _submitUiState


    init {
        getFeedbackData()
    }

    private fun getFeedbackData() {

        screenModelScope.launch {
            _uiState.value = UiState(apiStatus = UiStates.Loading)
            handleApiCall(
                request = { Ktor.client.get(network.getFeedbackData) },
                onSuccess = {
                    feedBackData = it.getMutableList<FeedbackResponseItem>()
                    _uiState.value = UiState(apiStatus = UiStates.Success)
                },
                onError = {
                    _uiState.value = UiState(apiStatus = UiStates.Error)
                }
            )
        }

    }


    fun submit(
        feedbackList: MutableList<FeedbackResponseItem>,
        feedbackText : String ,
        onSuccess: () -> Unit
    ) {

        screenModelScope.launch {
            _submitUiState.value = UiState(apiStatus = UiStates.Loading)

            val answerList = feedbackList.map {
                Answer(it.id, it.selectedValue.value)
            }

            val body = SubmitFeedbackBody(
                answers = answerList,
                referenceNo = refNo,
                suggestion = "-----",
                userId = LogInManager.getLoggedInUser()?.user?.id
            )

            handleApiCall(
                request = {
                    Ktor.client.post(network.submitFeedback) {
                        setBody(body)
                    }
                },
                onSuccess = {
                    _submitUiState.value = UiState(apiStatus = UiStates.Success)
                    showSuccessMessage(LanguageManager.currentStrings.thankYouForYourFeedback)
                    onSuccess()
                },
                onError = {
                    _submitUiState.value = UiState(apiStatus = UiStates.Error)
                }
            )
        }

    }
}