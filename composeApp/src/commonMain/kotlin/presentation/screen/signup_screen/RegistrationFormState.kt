package presentation.screen.signup_screen

// RegistrationForm.kt
data class RegistrationFormState(
    val nationalId: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val password: String = "",
    val agreeToTerms: Boolean = false,
    
    val nationalIdError: String? = null,
    val emailError: String? = null,
    val mobileNumberError: String? = null,
    val passwordError: String? = null,
    val termsError: String? = null
)

sealed class RegistrationEvent {
    data object Success : RegistrationEvent()
    data class Error(val message: String) : RegistrationEvent()
}