package presentation.screen.signup_screen

import SharedHelper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import json
import kotlinx.coroutines.launch
import models.GeneralResponse
import models.NationalIdResponse
import models.SignUpRequest
import models.SignUpResponse
import models.UserProfile
import models.enums.SignUpStates
import network.Ktor
import network.checkAvailability
import network.sendNationalIdOtpEndPoint
import network.sendVerificationCodeAny
import network.sendVerificationCodeSMSEndPoint
import network.signup
import network.verifyEmailCodeAny
import network.verifyNationalIdByOtpEndPoint
import network.verifySMSCodeAnyEndPoint
import showError
import utils.AppConstants
import utils.Utils.isValidEmail
import utils.language.language_manager.LanguageManager

class SignupViewModel : ScreenModel {
    var signUpStates by mutableStateOf(SignUpStates.EMAIL_VALIDATION)

    var email by mutableStateOf("")
    var verifyingEmail by mutableStateOf(false)
    var emailOTPVerification by mutableStateOf("")

    var nationalId by mutableStateOf("")
    var verifyingNationalID by mutableStateOf(false)
    var nationalIdOTP by mutableStateOf("")

    var mobileNumber by mutableStateOf("")
    var verifyingMobile by mutableStateOf(false)
    var mobileOtp by mutableStateOf("")

    var password by mutableStateOf("")
    var confirmPassword by mutableStateOf("")

    var isTermsChecked by mutableStateOf(false)
    var buttonEnabled by mutableStateOf(false)

    var emailError by mutableStateOf<String?>(null)
    var emailOTPError by mutableStateOf<String?>(null)

    var nationalIdError by mutableStateOf<String?>(null)
    var nationalIdOTPError by mutableStateOf<String?>(null)

    var mobileNumberError by mutableStateOf<String?>(null)
    var mobileOtpError by mutableStateOf<String?>(null)

    var passwordError by mutableStateOf<String?>(null)
    var confirmPasswordError by mutableStateOf<String?>(null)

    var apiInProgress by mutableStateOf(false)



    //resend
    var timeRemaining by  mutableStateOf(200)  // Timer in seconds (3 minutes)
   // var nationalIdTimeRemaining by  mutableStateOf(200)  // Timer in seconds (3 minutes)
   // var phoneNumberTimeRemaining by  mutableStateOf(200)  // Timer in seconds (3 minutes)


    // email verification section
    private fun isValidEmail(): Boolean {
        var isValid = true
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"

        emailError = if (email.isBlank()) {
            isValid = false
            LanguageManager.currentStrings.emailIsRequired
        } else if (!email.matches(emailRegex.toRegex())) {
            isValid = false
            LanguageManager.currentStrings.invalidEmailFormat
        } else null

        return isValid
    }

    fun emailAvailable() {
        if (isValidEmail()) {
            screenModelScope.launch {
                apiInProgress = true
                verifyingEmail = true
                try {
                    val response = Ktor.client.post(checkAvailability) {
                        setBody(mapOf("email" to email))
                    }.body<GeneralResponse>()

                    buttonEnabled = response.data?.emailAvailable == false

                    if (response.data?.emailAvailable == true) {
                        emailError = response.message
                    }

                } catch (e: Exception) {
                    emailError = e.message
                } finally {
                    apiInProgress = false
                    verifyingEmail = false
                }
            }
        } else{
            apiInProgress = false
            buttonEnabled = false
        }
    }

    fun sendOtpToEmail() {
        screenModelScope.launch {
            apiInProgress = true
            screenModelScope.launch {
                try {
                    val response = Ktor.client.post(sendVerificationCodeAny) {
                        setBody(mapOf("email" to email))
                    }.body<GeneralResponse>()

                    if (response.success) {
                        signUpStates = SignUpStates.EMAIL_OTP_VALIDATION
                        timeRemaining = 120
                    } else
                        emailOTPError = response.message
                } catch (e: Exception) {
                    emailOTPError = e.message
                }finally {
                    apiInProgress = false
                }
            }
        }
    }

    fun verifyEmailOTP(otp: String) {
        screenModelScope.launch {
            screenModelScope.launch {
                apiInProgress = true
                try {
                    val response = Ktor.client.post(verifyEmailCodeAny) {
                        setBody(mapOf("email" to email, "code" to otp))
                    }.body<GeneralResponse>()

                    buttonEnabled = !response.success

                    if (response.success) {
                        signUpStates = SignUpStates.IQAMA_VALIDATION
                    } else
                        emailOTPError = response.message

                } catch (e: Exception) {
                    emailOTPError = e.message
                }finally {
                    apiInProgress = false
                }
            }
        }
    }


    //iqama verification section
    private fun isValidIqama(): Boolean {
        var isValid = true

        nationalIdError = if (nationalId.isBlank()) {
            isValid = false
            LanguageManager.currentStrings.nationalIdIsRequired
        } else null
        return isValid
    }

    fun verifyIqama() {
        if (isValidIqama()) {
            screenModelScope.launch {
                apiInProgress = true
                verifyingNationalID = true
                try {
                    val response = Ktor.client.post(checkAvailability) {
                        setBody(mapOf("nationalId" to nationalId))
                    }.body<GeneralResponse>()

                    buttonEnabled = response.data?.nationalIdAvailable == false

                    if (response.data?.nationalIdAvailable == true) {
                        nationalIdError = LanguageManager.currentStrings.noInfoFound
                    }

                } catch (e: Exception) {
                    nationalIdError = e.message
                } finally {
                    apiInProgress = false
                    verifyingNationalID = false
                }
            }
        } else
            buttonEnabled = false
    }

    fun sendNationalIdOtp() {
        if (isValidIqama()) {
            screenModelScope.launch {
                apiInProgress = true
                try {
                    val response = Ktor.client.post(sendNationalIdOtpEndPoint) {
                        setBody(
                            mapOf(
                                "email" to email,
                                "nationalId" to nationalId,
                                "lang" to (SharedHelper.getString(AppConstants.SharedPreferenceKeys.LANGUAGE)
                                    ?.uppercase() ?: "EN")
                            )
                        )
                    }.body<NationalIdResponse>()

                    buttonEnabled = response.success

                    if (response.success) {
                        signUpStates = SignUpStates.IQAMA_OTP_VALIDATION
                        timeRemaining = 120
                    } else
                        nationalIdError = response.message

                } catch (e: Exception) {
                    nationalIdError = e.message
                }finally {
                    apiInProgress = false
                }
            }
        } else
            buttonEnabled = false
    }

    fun verifyNationalIdByOtp(email: String, otp: String) {
        if (isValidIqama()) {
            screenModelScope.launch {
                apiInProgress = true
                try {
                    val response = Ktor.client.post(verifyNationalIdByOtpEndPoint) {
                        setBody(
                            mapOf(
                                "email" to email,
                                "otp" to otp
                            )
                        )
                    }.body<NationalIdResponse>()

                    buttonEnabled = !response.success

                    //signUpStates = SignUpStates.MOBILE_VALIDATION

                    if (response.success) {
                        signUpStates = SignUpStates.MOBILE_VALIDATION
                    } else
                        nationalIdOTPError = response.message
                    //nationalIdOTPError = LanguageManager.currentStrings.emailNotAvailable


                } catch (e: Exception) {
                    nationalIdOTPError = e.message
                }finally {
                    apiInProgress = false
                }
            }
        } else
            buttonEnabled = false
    }


    //mobile verification section
    fun isValidMobile(): Boolean {
        var isValid = true

        mobileNumberError = if (mobileNumber.isBlank()) {
            isValid = false
            LanguageManager.currentStrings.mobileNumberIsRequired
        }else if (mobileNumber.startsWith("05") || mobileNumber.startsWith("5")) {
            null
        } else if (mobileNumber.length != 10 || mobileNumber.length != 9) { // Assuming a 9-digit mobile number
            isValid = false
            LanguageManager.currentStrings.invalidMobileNumber
        }  else LanguageManager.currentStrings.mobileNumberShouldStartWith05Or5

        return isValid
    }

    fun checkMobileAvailability(mobileNumber: String) {
        if (isValidMobile()) {
            screenModelScope.launch {
                apiInProgress = true
                verifyingMobile = true
                try {
                    val response = Ktor.client.post(checkAvailability) {
                        setBody(
                            mapOf(
                                "mobile" to mobileNumber
                            )
                        )
                    }.body<GeneralResponse>()

                    buttonEnabled = (response.data?.mobileAvailable ?: false) == false

                    if (response.data?.mobileAvailable == true) {
                        mobileNumberError = LanguageManager.currentStrings.mobileNumberNotAvailable
                    }

                } catch (e: Exception) {
                    mobileNumberError = e.message
                } finally {
                    apiInProgress = false
                    verifyingMobile = false
                }
            }
        } else
            buttonEnabled = false
    }

    fun sendVerificationCodeSMS(email: String, mobileNumber: String) {
        if (isValidMobile()) {
            screenModelScope.launch {

                apiInProgress = true
                try {
                    val response = Ktor.client.post(sendVerificationCodeSMSEndPoint) {
                        setBody(
                            mapOf(
                                "email" to email,
                                "mobile" to mobileNumber
                            )
                        )
                    }.body<GeneralResponse>()

                    if (response.success) {
                        signUpStates = SignUpStates.MOBILE_OTP_VALIDATION
                        timeRemaining = 120
                    } else
                        mobileNumberError = response.message

                } catch (e: Exception) {
                    mobileNumberError = e.message
                }finally {
                    apiInProgress = false
                }
            }
        } else
            buttonEnabled = false
    }

    fun verifySMSCodeAny(email: String, otp: String) {
        if (isValidMobile()) {

            apiInProgress = true
            screenModelScope.launch {
                try {
                    val response = Ktor.client.post(verifySMSCodeAnyEndPoint) {
                        setBody(
                            mapOf(
                                "email" to email,
                                "otp" to otp
                            )
                        )
                    }.body<GeneralResponse>()

                    if (response.success) {
                        signUpStates = SignUpStates.PASSWORD_VALIDATION
                    } else
                        mobileOtpError = response.message

                } catch (e: Exception) {
                    mobileOtpError = e.message
                }finally {
                    apiInProgress = false
                }
            }
        } else
            buttonEnabled = false

    }

    // sign up section
    private fun validateForm(): Boolean {
        var isValid = true

        emailError = email.isValidEmail()

        nationalIdError = if (nationalId.isBlank()) {
            isValid = false
            "${LanguageManager.currentStrings.nationalIdIsRequired}}"
        } else null

        mobileNumberError = if (mobileNumber.isBlank()) {
            isValid = false
            LanguageManager.currentStrings.mobileNumberIsRequired
        } else if (mobileNumber.length != 9) { // Assuming a 9-digit mobile number
            isValid = false
            LanguageManager.currentStrings.invalidMobileNumber
        } else null

        passwordError = if (password.isBlank()) {
            isValid = false
            LanguageManager.currentStrings.passwordIsRequired
        } else if (password.length < 8) {
            isValid = false
            LanguageManager.currentStrings.passwordValidationMessage
        } else null

        confirmPasswordError = if (confirmPassword != password) {
            isValid = false
            LanguageManager.currentStrings.passwordsDoNotMatch
        } else null

        return isValid
    }

    fun onSignup() {
        if (validateForm()) {
            screenModelScope.launch {
                try {
                    apiInProgress = true
                    val response = Ktor.client.post(signup) {
                        setBody(
                            SignUpRequest(
                                email = email,
                                password = password,
                                userName = email,
                                userProfile = UserProfile(
                                    mobileNumber = mobileNumber,
                                    nationalId = nationalId
                                ),
                            )
                        )
                    }

                    if (response.status.isSuccess()){
                        val data = json.decodeFromString(
                            SignUpResponse.serializer(),
                            response.bodyAsText()
                        )
                        if (data.success == true) {
                            signUpStates = SignUpStates.SIGN_UP_SUCCESSFULLY
                        } else
                            showError(data.message.toString())
                    }else{
                        AppConstants.onError(response)
                    }

                } catch (e: Exception) {
                    confirmPasswordError = e.message
                }finally {
                    apiInProgress = false
                }
            }
        }
    }
}