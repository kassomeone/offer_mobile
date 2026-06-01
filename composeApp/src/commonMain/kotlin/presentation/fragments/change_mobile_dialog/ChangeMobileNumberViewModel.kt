package presentation.fragments.change_mobile_dialog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import hideLoading
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import json
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import models.GeneralResponse
import network.Ktor
import network.handleApiCall
import network.sendChangeMobileVerificationOtp
import network.validateChangeMobileVerificationOtp
import showError
import showLoading
import utils.AppConstants
import utils.Utils
import utils.language.language_manager.LanguageManager


class ChangePhoneNumberViewModel : ScreenModel {

    var otpSent by mutableStateOf(false)
    var apiCallInProgress by mutableStateOf(false)

    lateinit var apiCallManager: Job

    init {

    }

    override fun onDispose() {
        super.onDispose()

        if (::apiCallManager.isInitialized && apiCallManager.isActive) {
            apiCallManager.cancel()
        }

    }

    @Serializable
    private data class SendOtpResponse(
        val success: Boolean,
        val code: String?,
        val data: OtpData?,
        val flag: Boolean?,
        val message: String?,
        val objectData: String?,
        val total: String?
    )

    @Serializable
    data class OtpData(
        val message: String?,
        val otpExpiryInSec: Int?,
        val lastTwoDigitMob: String?
    )

    fun sendVerificationEmail(
        phoneNumber: String,
        nationalId: String?,
        onSuccess: (timeRemaining: Int?, lastTwoDigitMob: String?) -> Unit,
        onError: (errorMessage: String) -> Unit
    ) {

        apiCallManager = screenModelScope.launch {

            apiCallInProgress = true
            handleApiCall(
                request = {
                    Ktor.client.post(sendChangeMobileVerificationOtp) {
                        setBody(
                            mapOf(
                                "mobile" to phoneNumber,
                                "type" to AppConstants.RoleType.CLIENT.toString().lowercase(),
                                //"userId" to LogInManager.getLoggedInUser()?.user?.id.toString()
                                "nationalId" to nationalId.toString()
                            )
                        )
                    }
                },
                onSuccess = {
                    val response = json.decodeFromString(
                        SendOtpResponse.serializer(),
                        it.bodyAsText()
                    )

                    if (!response.success && response.message == "mobile_not_linked_with_national_id") {
                        showError(LanguageManager.currentStrings.mobileNotLinkedWithYourNationalId)
                    } else {
                        onSuccess(response.data?.otpExpiryInSec, response.data?.lastTwoDigitMob)
                    }

                    apiCallInProgress = false

                },
                onError = {
                    apiCallInProgress = false
                    println(it)
                    onError(Utils.getErrorMessage(it))
                },
                onException = {
                    apiCallInProgress = false
                }
            )
        }

    }

    fun verifyOtp(
        nationalId: String,
        mobile: String,
        otp: String,
        onSuccess: () -> Unit,
        onError: () -> Unit
    ) {

        apiCallManager = screenModelScope.launch {

            showLoading()
            handleApiCall(
                request = {
                    Ktor.client.post(validateChangeMobileVerificationOtp) {
                        setBody(
                            mapOf(
                                "mobile" to mobile,
                                "otp" to otp,
                                "type" to AppConstants.RoleType.CLIENT.toString().lowercase(),
                                "nationalId" to nationalId
                            )
                        )
                    }
                },
                onSuccess = {
                    val response = json.decodeFromString(
                        GeneralResponse.serializer(),
                        it.bodyAsText()
                    )

                    if (response.success){
                        onSuccess()
                    }else if (response.message == "otp_validation_failed") {
                        showError(LanguageManager.currentStrings.otpVerificationFailed)
                    }
                    hideLoading()

                },
                onError = {
                    println(it)
                    onError()
                    hideLoading()
                }
            )
        }

    }
}