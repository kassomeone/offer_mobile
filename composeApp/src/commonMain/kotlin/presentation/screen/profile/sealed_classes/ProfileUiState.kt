package presentation.screen.profile.sealed_classes

import models.user.Data

sealed interface ProfileUiState {
    data object Idle : ProfileUiState
    data object Loading : ProfileUiState
    data class Success(val data: Data) : ProfileUiState
    data class Error(val message: String? = null) : ProfileUiState
}
