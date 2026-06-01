package presentation.screen.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import models.ChangePasswordResponse
import models.LoggedUser
import models.LoginResponse
import models.enums.OtpMethod
import models.enums.OtpType
import network.Ktor
import network.auth
import network.changePwd
import showError
import showSuccessMessage
import utils.AppConstants
import utils.Utils.fromJson
import utils.Utils.isValidNationalId
import utils.language.language_manager.LanguageManager

class LoginInViewModel : ScreenModel {

    var isChangePhoneDialogVisible by mutableStateOf(false)

    override fun onDispose() {
        reset()
    }

    private val _uiSignInState: MutableStateFlow<LoginUiState> = MutableStateFlow(LoginUiState())
    val uiSignInState: StateFlow<LoginUiState> = _uiSignInState

    var signUpStates by mutableStateOf(UiStates.AUTH)
    var loggedUser by mutableStateOf(LoggedUser())

    var nationalId by mutableStateOf("")
    var nationalIdError by mutableStateOf<String?>(null)

    var password by mutableStateOf("")
    var passwordError by mutableStateOf<String?>(null)

    var newPassword by mutableStateOf("")
    var newPasswordError by mutableStateOf<String?>(null)


    var confirmPassword by mutableStateOf("")
    var confirmPasswordError by mutableStateOf<String?>(null)


    var OTP_Error by mutableStateOf<String?>(null)

    var absherOtpVerified by mutableStateOf(false)
    var otpType by mutableStateOf(OtpType.MOBILE)

    fun sendOTP(otpMethod : OtpMethod =  OtpMethod.SMS) {
        if (validateForm()) {

            // Set UI state to loading
            _uiSignInState.value = LoginUiState(SignInState.Loading)

            screenModelScope.launch {

                try {

                    val response = Ktor.client.post(auth) {
                        setBody(
                            SignInRequestBody(
                                username = nationalId,
                                password = password,
                                otpMethod = otpMethod.name
                            )
                        )
                    }

                    val data = response.fromJson<LoginResponse>()

                    if (response.status.isSuccess()) {


                        if (data.errorCode == null) {

                            otpType = when(data.otpType){
                                "totp" -> OtpType.TOTP
                                "mobile" ->  OtpType.MOBILE
                                else ->  OtpType.ABSHAR
                            }

                            _uiSignInState.value = LoginUiState(SignInState.OtpSent(data))
                            signUpStates = UiStates.OTP_VALIDATION

                        } else {
                            val message = data.errorMessage
                                ?: LanguageManager.currentStrings.somethingWentWrong
                            showError(message)
                        }
                    } else {
                        val message =
                            if (response.status.value == 403) data.message else data.errorMessage
                                ?: LanguageManager.currentStrings.somethingWentWrong

                        _uiSignInState.value =
                            LoginUiState(SignInState.Error(data.message))

                        //if (signUpStates != UiStates.OTP_VALIDATION)
                        showError(message)
                    }
                } catch (_: Exception) { }
            }
        }
    }


    fun verifyOtp(otp: String, type: String) {
        screenModelScope.launch {
            OTP_Error = null
            _uiSignInState.value = LoginUiState(SignInState.Loading)

            try {
                val requestBody = VerifyEmailOTPRequestBody(
                    username = nationalId,
                    password = password,
                    type = type,
                    otp = otp
                )

                val response = Ktor.client.post(auth) { setBody(requestBody) }

                if (response.status.isSuccess()) {
                    val date = json.decodeFromString(
                        LoggedUser.serializer(),
                        response.bodyAsText()
                    )


                    when (date.message) {
                        "otp_verification_failed" -> {
                            val error = date.errorMessage ?: date.message
                            OTP_Error = error

                            _uiSignInState.value = LoginUiState(SignInState.Error(error))
                        }

                        "absher_otp_verification_success_and_mobile_otp_sent", "absher_otp_verification_success_and_mobile_otp_already_sent" -> {
                            val otpResponse =
                                json.decodeFromString(
                                    LoginResponse.serializer(),
                                    response.bodyAsText()
                                )

                            OTP_Error = null
                            _uiSignInState.value =
                                LoginUiState(SignInState.AbsherOtpVerified(otpResponse))
                        }

                        else -> {
                            loggedUser = date
                            OTP_Error = null
                            signUpStates = if (date.user?.changePassword == true) {
                                UiStates.CHANGE_PASSWORD
                            } else {
                                UiStates.LOGIN_SUCCESSFULLY
                            }

                            _uiSignInState.value = LoginUiState(SignInState.OtpVerified(date))
                            showSuccessMessage(LanguageManager.currentStrings.loginSuccessfully)
                        }
                    }
                } else {
                    OTP_Error = null
                    _uiSignInState.value =
                        LoginUiState(SignInState.AbsherOtpVerified(LoginResponse()))
                }

            } catch (e: Exception) {
                val errorMessage = e.message ?: LanguageManager.currentStrings.unknownErrorOccurred
                _uiSignInState.value = LoginUiState(SignInState.Error(errorMessage))
            }
        }
    }


    fun changePassword() {
        screenModelScope.launch {
            try {
                // Set UI state to loading
                _uiSignInState.value = LoginUiState(SignInState.Loading)

                // API call to login endpoint
                val response =
                    Ktor.client.post(changePwd) {
                        setBody(
                            mapOf(
                                "id" to loggedUser.user?.id.toString(),
                                "name" to loggedUser.user?.name.toString(),
                                "email" to loggedUser.user?.email.toString(),
                                "userType" to "Client",
                                "userName" to loggedUser.user?.email.toString(),
                                "password" to newPassword,
                                "oldPassword" to password
                            )
                        )
                    }

                if (response.status.isSuccess()) {
                    val data = json.decodeFromString(
                        ChangePasswordResponse.serializer(),
                        response.bodyAsText()
                    )

                    signUpStates = UiStates.LOGIN_SUCCESSFULLY
                    _uiSignInState.value =
                        LoginUiState(SignInState.PasswordChanged(data.message!!))

                    showSuccessMessage(data.message)
                } else {
                    AppConstants.onError(response)
                }

            } catch (e: Exception) {
                val errorMessage = e.message ?: LanguageManager.currentStrings.dobMonth
                _uiSignInState.value = LoginUiState(SignInState.Error(errorMessage))
            }
        }
    }

    public fun isPasswordNotEmpty(password: String): String? {
        return if (password.isBlank()) {
            LanguageManager.currentStrings.passwordIsRequired
        } else null
    }

    private fun validateForm(): Boolean {
        nationalIdError = nationalId.isValidNationalId()
        passwordError = isPasswordNotEmpty(password)

        return nationalIdError == null && passwordError == null
    }

    fun reset() {
        signUpStates = UiStates.AUTH
        _uiSignInState.value = LoginUiState(SignInState.None)

        nationalId = ""
        password = ""

        nationalIdError = null
        passwordError = null

        absherOtpVerified = false
        OTP_Error = null
        otpType = OtpType.MOBILE
    }
}