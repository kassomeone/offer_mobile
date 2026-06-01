package presentation.components

sealed class UiStates {
    data object None : UiStates()
    data object Loading : UiStates()
    data object Success : UiStates()
    data object Error : UiStates()
}
