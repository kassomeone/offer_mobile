package presentation.screen.profile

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
import io.ktor.http.ContentType
import io.ktor.http.contentType
import json
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import models.GeneralResponse
import models.LoginResponse
import models.user.ProfileResponse
import network.Ktor
import network.changePwd
import network.deactivateAccount
import network.handleApiCall
import network.sendEmailVerification
import network.showUser
import network.totpRegisterOtp
import network.verifyTotpQrOtpRequest
import network.verifyTotpRegisterOtp
import presentation.screen.profile.sealed_classes.ProfileDialog
import presentation.screen.profile.sealed_classes.ProfileUiState
import showError
import showLoading
import showSuccessMessage
import utils.AppConstants.Companion.getErrorMessage
import utils.LogInManager
import utils.Utils
import utils.Utils.fromJson
import utils.language.language_manager.LanguageManager

@Serializable
data class OtpVerification(
    val qrCode: String = "",
    val secret: String = ""
)


class ProfileVM : ScreenModel {

    // Keep old response too (so existing UI pieces still work)
    var profileData by mutableStateOf(ProfileResponse())

    // New UI state
    var profileUiState by mutableStateOf<ProfileUiState>(ProfileUiState.Idle)
        private set

    // Dialog state
    var activeDialog by mutableStateOf<ProfileDialog?>(null)

    // 2FA state
    var otpResponse by mutableStateOf(LoginResponse())
    var otpVerificationResponse by mutableStateOf(OtpVerification())
    var otpError by mutableStateOf<String?>(null)

    // for showing OTP dialog
    var smsMaskedPhone by mutableStateOf("")
    var smsExpirySec by mutableStateOf(0)
    var emailError by mutableStateOf<String?>(null)

    // change password response
    var changePassword by mutableStateOf(LoginResponse())

    fun setErrorState(msg: String?) {
        profileUiState = ProfileUiState.Error(msg)
    }

    fun loadProfile(userid: String) {
        if (profileUiState is ProfileUiState.Loading) return

        screenModelScope.launch {
            profileUiState = ProfileUiState.Loading

            handleApiCall(
                request = { Ktor.client.get(showUser(userid)) },
                onSuccess = { response ->
                    val profile: ProfileResponse = try { response.fromJson() }
                    catch (_: Exception) { ProfileResponse(success = false) }

                    profileData = profile

                    val data = profile.data
                    if (profile.success == true && data != null) {
                        profileUiState = ProfileUiState.Success(data)
                    } else {
                        profileUiState = ProfileUiState.Error(profile.message)
                    }
                },
                onError = { err ->
                    profileUiState = ProfileUiState.Error(Utils.getErrorMessage(err))
                },
                onException = { e ->
                    profileUiState = ProfileUiState.Error(e.message)
                }
            )
        }
    }

    fun sendEmailVerification(onSuccess: () -> Unit, onError: (errorMessage: String) -> Unit) {
        screenModelScope.launch {
            showLoading()
            handleApiCall(
                request = { Ktor.client.post(sendEmailVerification) },
                onSuccess = {
                    showSuccessMessage(LanguageManager.currentStrings.verificationEmailSent)
                    hideLoading()
                    onSuccess()
                },
                onError = {
                    hideLoading()
                    onError(Utils.getErrorMessage(it))
                }
            )
        }
    }

    fun changePassword(
        oldPassword: String,
        newPassword: String,
        onSuccess: () -> Unit
    ) {
        screenModelScope.launch {
            showLoading()
            handleApiCall(
                request = {
                    Ktor.client.post(changePwd) {
                        setBody(
                            mapOf(
                                "id" to LogInManager.getLoggedInUser()?.user?.id.toString(),
                                "oldPassword" to oldPassword,
                                "password" to newPassword
                            )
                        )
                    }
                },
                onSuccess = { response ->
                    try {
                        changePassword = json.decodeFromString(
                            LoginResponse.serializer(),
                            response.bodyAsText()
                        )

                        if (changePassword.success == true) {
                            onSuccess()
                            showSuccessMessage(changePassword.message)
                        } else {
                            showError(changePassword.message)
                        }
                    } catch (_: Exception) {
                        showError(changePassword.message)
                    }
                },
                onError = { changePassword = changePassword.copy(success = false) },
                onException = { changePassword = changePassword.copy(success = false) },
                finally = { hideLoading() }
            )
        }
    }

    fun deActivateAccount(
        userId: String,
        onSuccess: () -> Unit = {},
        onError: (errorMessage: String) -> Unit = {}
    ) {
        screenModelScope.launch {
            showLoading()
            handleApiCall(
                request = { deactivateAccount(userId) },
                onSuccess = {
                    showSuccessMessage(LanguageManager.currentStrings.accountDeletedSuccessfully)
                    hideLoading()
                    onSuccess()
                },
                onError = {
                    hideLoading()
                    onError(Utils.getErrorMessage(it))
                }
            )
        }
    }

    // ✅ 2FA (OTP -> QR -> TOTP)
    fun start2faAndShowDialog() {
        otpError = null

        screenModelScope.launch {
            showLoading()
            handleApiCall(
                request = { Ktor.client.post(totpRegisterOtp) },
                onSuccess = {
                    otpResponse = it.fromJson()
                    smsMaskedPhone = "+966 *** *** **${otpResponse.lastTwoDigitMob}"
                    smsExpirySec = otpResponse.otpExpiryInSec
                    activeDialog = ProfileDialog.SmsOtp
                },
                onError = { err ->
                    otpError = Utils.getErrorMessage(err)
                },
                finally = { hideLoading() }
            )
        }
    }

    fun verifySmsOtpAndOpenQr(otp: String) {
        otpError = null

        screenModelScope.launch {
            showLoading()
            handleApiCall(
                request = { verifyTotpRegisterOtp(otp) },
                onSuccess = {
                    otpVerificationResponse = it.fromJson()
                    activeDialog = ProfileDialog.QrSetup
                },
                onError = { err ->
                    otpError = Utils.getErrorMessage(err)
                    activeDialog = ProfileDialog.SmsOtp // keep dialog open
                },
                finally = { hideLoading() }
            )
        }
    }

    fun verifyTotpQrOtp(
        otp: String,
        onSuccess: () -> Unit = {},
        onError: (errorMessage: String) -> Unit = {}
    ) {
        otpError = null

        screenModelScope.launch {
            showLoading()
            handleApiCall(
                request = { verifyTotpQrOtpRequest(otp) },
                onSuccess = {
                    hideLoading()
                    val data = it.fromJson<GeneralResponse>()
                    showSuccessMessage(data.message.toString())
                    onSuccess()
                },
                onError = {
                    val errorMsg = Utils.getErrorMessage(it)
                    otpError = errorMsg
                    hideLoading()
                    onError(errorMsg)
                }
            )
        }
    }

    fun changeEmail(email: String, onSuccess: () -> Unit, onError: (errorMessage: String) -> Unit ={}) {
        screenModelScope.launch {
            emailError = null
            showLoading()
            handleApiCall(
                request = {
                    Ktor.client.post(network.changeEmail) {
                        contentType(ContentType.Text.Plain)
                        setBody(email)
                    }
                },
                onSuccess = {
                    showSuccessMessage(LanguageManager.currentStrings.verificationEmailSent)
                    hideLoading()
                    onSuccess()
                },
                onError = {
                    emailError = it.getErrorMessage()
                    hideLoading()
                    onError(emailError.orEmpty())
                }
            )
        }
    }
}