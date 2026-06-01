package presentation.fragments.added_policy_holders.policyHolderDialog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import hideLoading
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import network.Ktor
import network.addPolicyholderByUserEndPoint
import network.handleApiCall
import network.sendSendOtpForAddPolicyholderEndPoint
import network.validateOtpForAddPolicyholder
import presentation.components.UiState
import presentation.components.UiStates
import presentation.fragments.added_policy_holders.models.OTPResponse
import presentation.fragments.added_policy_holders.models.OTPVerificationResponse
import presentation.screen.quotes_screen.models.IBANValidationResponse
import showError
import showErrorForBottomSheet
import showLoading
import showSuccessMessage
import utils.AppConstants
import utils.AppConstants.Companion.getErrorMessage
import utils.Utils.attachSA
import utils.Utils.fromJson
import utils.language.language_manager.LanguageManager


class DialogViewModel : ScreenModel {

    private val _otpUiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val otpUiState: StateFlow<UiState> = _otpUiState

    var isOtpSent by mutableStateOf(false)
    var isOtpVerified by mutableStateOf(false)
    var otpResponse = OTPResponse()
    var registeredUser by mutableStateOf<Boolean>(false)
    var otpError by mutableStateOf<String?>(null)
    var verifyingIBAN by mutableStateOf(false)

    override fun onDispose() {
        super.onDispose()

        isOtpSent = false
        isOtpVerified = false
        otpResponse = OTPResponse()
        registeredUser = false
        otpError = null

    }

    fun verifyIban(billingIban: String, refNo: String, onSuccess: (Boolean) -> Unit, onError: (String) -> Unit) {
        verifyingIBAN = true

        screenModelScope.launch {
            handleApiCall(
                handleErrorLocally = true,
                request = { network.verifyIban(billingIban, refNo) },
                onSuccess = { response ->
                    val ibanResponse = response.fromJson<IBANValidationResponse>()
                    val firstItem = ibanResponse.data?.ibanDetails?.get(0)
                    val isValid =
                        firstItem?.status.toString() == "SUCCESS" || firstItem?.accountName != null
                    onSuccess(isValid)
                },
                onError = {
                    onError(it.getErrorMessage())
                },
                finally = { verifyingIBAN = false }
            )
        }
    }

    fun sendAbsherOtpForAddPolicyholder(
        customerID: String,
        mobile: String,
        dobMonth: String,
        dobYear: String?,
        onOtpSent: (remainingTime: Int) -> Unit
    ) {

        screenModelScope.launch {

            _otpUiState.value = UiState(apiStatus = UiStates.Loading)
            isOtpSent = false

            handleApiCall(
                request = {
                    Ktor.client.post(sendSendOtpForAddPolicyholderEndPoint) {
                        setBody(
                            mapOf(
                                "customerId" to customerID,
                                "language" to LanguageManager.currentLanguage.uppercase(),
                                "mobile" to mobile,
                                "dobMonth" to dobMonth,
                                "dobYear" to dobYear
                            )
                        )
                    }
                },
                onSuccess = { response ->

                    otpResponse = json.decodeFromString(
                        OTPResponse.serializer(),
                        response.bodyAsText()
                    )

                    when (otpResponse.message) {
                        "otp_sent_successfully", "otp_already_sent" -> {
                            otpResponse.otpExpiryInSec?.let {
                                onOtpSent(it)
                            }
                            _otpUiState.value = UiState(apiStatus = UiStates.Success)
                            isOtpSent = true
                            otpError = null
                        }

                        else -> {
                            isOtpSent = false
                            _otpUiState.value = UiState(apiStatus = UiStates.Error)
                            otpError = otpResponse.message
                            // showErrorForBottomSheet(LanguageManager.currentStrings.failedToSendOtp)
                        }
                    }

                },
                onError = { response ->
                    isOtpSent = false
                    otpError = response.getErrorMessage()
                    _otpUiState.value = UiState(apiStatus = UiStates.Error)
                },
                onException = { e ->
                    isOtpSent = false
                    _otpUiState.value = UiState(apiStatus = UiStates.Error)
                    showError(e.message.toString())
                }
            )
        }
    }


    fun validateOtpForAddPolicyholder(
        nationalId: String,
        otp: String,
        otpReference: String,
        onSuccess: (otpVerificationResponse: OTPVerificationResponse) -> Unit,
        onError: () -> Unit
    ) {
        screenModelScope.launch {
            try {
                showLoading()
                val response = Ktor.client.post(validateOtpForAddPolicyholder) {
                    setBody(
                        mapOf(
                            "nationalId" to nationalId,
                            "otp" to otp,
                        )
                    )
                }

                if (response.status.isSuccess()) {
                    val otpVerificationResponse = json.decodeFromString(
                        OTPVerificationResponse.serializer(),
                        response.bodyAsText()
                    )

                    onSuccess(otpVerificationResponse)

                    /*if (otpVerificationResponse.success) {
                        onSuccess(otpVerificationResponse)
                    } else {
                        onError()
                    }*/
                } else {
                    onError()
                }
            } catch (e: Exception) {
                println(e.message)
            } finally {
                hideLoading()
            }
        }
    }

    @Serializable
    data class addPolicyHolderRequest(
        val iban: String,
        val nationalId: String,
        val mobile: String,
        val userRegistered: Boolean = false
    )

    fun addPolicyHolder(
        iban : String,
        nationalId: String,
        mobile: String,
        userRegistered: Boolean,
        onSuccess: () -> Unit,
        onError: () -> Unit = {}
    ) {
        screenModelScope.launch {
            try {
                showLoading()
                val response = Ktor.client.post(addPolicyholderByUserEndPoint) {
                    setBody(
                        addPolicyHolderRequest(
                            iban = iban.attachSA(),
                            nationalId = nationalId,
                            mobile = mobile,
                            userRegistered = userRegistered
                        )
                    )
                }

                if (response.status.isSuccess()) {

                    val otpVerificationResponse = json.decodeFromString(
                        OTPVerificationResponse.serializer(),
                        response.bodyAsText()
                    )

                    if (otpVerificationResponse.success) {
                        onSuccess()
                        showSuccessMessage(otpVerificationResponse.message.toString())
                    } else {
                        showErrorForBottomSheet(otpVerificationResponse.message.toString())
                        onError()
                    }

                } else {
                    AppConstants.onError(response)
                    onError()
                }
            } catch (e: Exception) {
                println(e.message)
            } finally {
                hideLoading()
            }
        }
    }

}