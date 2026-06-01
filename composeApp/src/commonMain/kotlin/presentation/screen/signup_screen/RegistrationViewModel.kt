package presentation.screen.signup_screen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import hideLoading
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import models.LoggedUser
import network.Ktor
import network.handleApiCall
import network.sendRegisterOtp
import network.signup
import showLoading
import utils.Utils.fromJson
import utils.Utils.handleLoginSuccess
import utils.Utils.isValidEmail
import utils.Utils.isValidMobile
import utils.Utils.isValidNationalId
import utils.language.language_manager.LanguageManager

private val PASSWORD_REGEX = Regex(
    "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9])[^\\s]{8,}$"
)

// RegistrationViewModel.kt
class RegistrationViewModel : ScreenModel {

    var state by mutableStateOf(RegistrationFormState())
        private set

    var otpDialog by mutableStateOf(false)
    var otpResponse by mutableStateOf(OtpResponse("", 0))


    override fun onDispose() {
        super.onDispose()
        state = RegistrationFormState()
    }

    fun onNationalIdChange(nationalId: String) {
        state = state.copy(
            nationalId = nationalId.filter { it.isDigit() },
            nationalIdError = nationalId.isValidNationalId()
        )
    }

    fun onEmailChange(email: String) {
        state = state.copy(
            email = email,
            emailError = email.isValidEmail()
        )
    }

    fun onMobileNumberChange(mobileNumber: String) {
        state = state.copy(
            mobileNumber = mobileNumber.filter { it.isDigit() },
            mobileNumberError = mobileNumber.isValidMobile()
        )
    }

    fun onPasswordChange(password: String) {
        state = state.copy(
            password = password,
            passwordError = password.passwordValidationError()
        )
    }

    fun onTermsChange(agreed: Boolean) {
        state = state.copy(
            agreeToTerms = agreed,
            termsError = null
        )
    }

    private fun validateNationalId(): Boolean {
        return state.nationalId.isValidNationalId() == null
    }

    private fun validateEmail(): Boolean {
        val emailRegex = Regex("^[A-Za-z](.*)([@]{1})(.{1,})(\\.)(.{1,})")
        return if (state.email.matches(emailRegex)) {
            true
        } else {
            state = state.copy(emailError = LanguageManager.currentStrings.invalidEmailFormat)
            false
        }
    }

    private fun validateMobileNumber(): Boolean {
        return state.mobileNumber.isValidMobile() == null
    }

    private fun String.passwordValidationError(): String? {

        return if (this.matches(PASSWORD_REGEX)) {
            null
        } else {
            state = state.copy(passwordError = LanguageManager.currentStrings.invalidPassword)
            LanguageManager.currentStrings.invalidPassword
        }

    }

    private fun validateTerms(): Boolean {
        return if (state.agreeToTerms) {
            true
        } else {
            state = state.copy(termsError = LanguageManager.currentStrings.acceptTermsAndConditionDesc)
            false
        }
    }

    @Serializable
    data class OtpResponse(val message: String, val remaingOtpTime: Int)

    fun register() {
        val isValid = validateNationalId() &&
                validateEmail() &&
                validateMobileNumber() &&
                state.password.passwordValidationError() == null &&
                validateTerms()

        if (isValid) {
            screenModelScope.launch {
                showLoading()
                handleApiCall(
                    request = {
                        Ktor.client.get(sendRegisterOtp(state.nationalId))
                    },
                    onSuccess = {
                        otpResponse = it.fromJson()
                        otpDialog = true
                        hideLoading()
                    },
                    onError = { hideLoading() }
                )
            }
        }else{
            reflectErrorFields()
        }
    }

    private fun reflectErrorFields() {

        state = state.copy(
            nationalIdError = state.nationalId.isValidNationalId(),
            emailError = state.email.isValidEmail(),
            mobileNumberError = state.mobileNumber.isValidMobile(),
            passwordError = state.password.passwordValidationError()
        )

    }


    fun verifyOTP(otp: String, onSuccess: () -> Unit) {

        screenModelScope.launch {
            showLoading()
            handleApiCall(
                request = {
                    val body = mapOf(
                        "email" to state.email,
                        "password" to state.password,
                        "nationalId" to state.nationalId,
                        "otp" to otp,
                        "mobileNo" to state.mobileNumber.trimStart('0')
                    )

                    println("BODY ++ = $body")

                    Ktor.client.post(signup) { setBody(body) }
                },
                onSuccess = { response ->
                    val data = response.fromJson<LoggedUser>()
                    handleLoginSuccess(data)
                    onSuccess()
                },
                onError = {},
                finally = { hideLoading() }
            )
        }

    }
}