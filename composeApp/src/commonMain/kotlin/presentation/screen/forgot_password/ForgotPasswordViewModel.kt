package presentation.screen.forgot_password

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import navigator
import showError
import showSuccessMessage
import utils.Utils.isValidNationalId
import utils.language.language_manager.LanguageManager

data class UiValues(
    val nationalId: String = "",
    val nationalIdError: String? = null,
    val verifyingNationalIdBySms: Boolean = false,
    val verifyingNationalIdByEmail: Boolean = false
)

class ForgotPasswordViewModel(val repo: ForgotPasswordRepo) : ScreenModel {

    private val _uiValues = MutableStateFlow(UiValues())
    val uiValues = _uiValues.asStateFlow()

    override fun onDispose() {
        super.onDispose()
        reset()
    }

    fun onNationalIdChange(input: String) {
        val filteredNationalId = input.filter { it.isDigit() }

        _uiValues.update {
            it.copy(
                nationalId = filteredNationalId,
                nationalIdError = filteredNationalId.isValidNationalId()
            )
        }
    }

    fun sendTemporaryPassword(isByEmail: Boolean) {
        val current = _uiValues.value

        val error = current.nationalId.isValidNationalId()
        if (error != null) {
            _uiValues.update { it.copy(nationalIdError = error) }
            return
        }

        screenModelScope.launch {
            setLoading(isByEmail, true)
            try {
                val response = repo.sendResetLink(isByEmail, current)
                if (response.success) {
                    showSuccessMessage(response.message ?: LanguageManager.currentStrings.SUCCESS)
                    navigator?.pop()
                } else {
                    showError(response.message ?: LanguageManager.currentStrings.somethingWentWrong)
                }
            } catch (_: Exception) {
                showError(LanguageManager.currentStrings.somethingWentWrong)
            } finally {
                setLoading(isByEmail, false)
            }
        }
    }

    private fun setLoading(isByEmail: Boolean, loading: Boolean) {
        _uiValues.update {
            it.copy(
                verifyingNationalIdByEmail = if (isByEmail) loading else false,
                verifyingNationalIdBySms = if (!isByEmail) loading else false
            )
        }
    }

    fun reset() {
        _uiValues.value = UiValues()
    }
}