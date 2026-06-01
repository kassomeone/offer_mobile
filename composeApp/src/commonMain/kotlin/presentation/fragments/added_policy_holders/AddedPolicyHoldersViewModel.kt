package presentation.fragments.added_policy_holders

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import presentation.components.UiState
import presentation.components.UiStates
import presentation.fragments.added_policy_holders.models.PolicyHolderResponseItem

class AddedPolicyHoldersViewModel(val repo: AddedPHRepo) : ScreenModel {

    var showDialog by mutableStateOf(false)
    var policyHoldersList: MutableList<PolicyHolderResponseItem> = mutableListOf()

    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    init { getPolicyholderListByUser() }

    private fun getPolicyholderListByUser() {

        screenModelScope.launch {
            _uiState.value = UiState(apiStatus = UiStates.Loading)
            repo.getPolicyHolder(
                onSuccess = {
                    policyHoldersList = it
                    _uiState.value = UiState(apiStatus = UiStates.Success)
                },
                onError = {
                    _uiState.value = UiState(apiStatus = UiStates.Error)
                }
            )
        }

    }

    fun retry() {
        getPolicyholderListByUser()
    }

}