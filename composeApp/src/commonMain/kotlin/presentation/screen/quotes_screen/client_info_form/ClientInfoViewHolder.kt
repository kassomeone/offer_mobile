package presentation.screen.quotes_screen.client_info_form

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
import io.ktor.http.isSuccess
import json
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer
import models.CreatePolicyHolderBody
import models.LoggedUser
import models.LoginResponse
import models.SequenceResponse
import models.enums.InsuranceType
import models.ui_models.PolicyHolderUiData
import network.Ktor
import network.auth
import network.createPolicyHolderEndPoint
import network.getPolicyholderListByUser
import network.handleApiCall
import network.sendRegisterOtp
import network.signupAutoEndPoint
import presentation.fragments.added_policy_holders.models.PolicyHolderResponseItem
import presentation.screen.login.VerifyEmailOTPRequestBody
import presentation.screen.quotes_screen.BottomSheetCaller
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.handleNationalIdChange
import presentation.screen.quotes_screen.mainQuoteViewModel
import presentation.screen.quotes_screen.models.PolicyHolderData
import presentation.screen.signup_screen.RegistrationViewModel.OtpResponse
import showError
import showLoading
import utils.AppConstants
import utils.AppConstants.Companion.getErrorMessage
import utils.LogInManager
import utils.Utils
import utils.Utils.attachSA
import utils.Utils.fromJson
import utils.Utils.getMonthFromMonthNumber
import utils.Utils.getYearFromYearNumber
import utils.Utils.handleLoginSuccess
import utils.Utils.isValidNationalId
import utils.Utils.isValidSequenceNumber
import utils.Utils.verifyCustomCard
import utils.language.language_manager.LanguageManager

class ClientInfoViewHolder(
    val checkButtonEnabled: (enabled: Boolean) -> Unit,
    val moveNext: () -> Unit,
) : ScreenModel {

    var policyHolderUiData by mutableStateOf(PolicyHolderUiData())

    var isSheetVisible by mutableStateOf(false)
    var addedPolicyHolderSheet by mutableStateOf(false)
    var addCityDialog by mutableStateOf(false)
    var multipleCityDialog by mutableStateOf(false)
    var nationalIdNotExistDialog by mutableStateOf(false)
    var selectedSheet by mutableStateOf(BottomSheetCaller.MONTH)
    var datePickerSheetVisible by mutableStateOf(false)
    var sequenceResponse = mutableListOf<SequenceResponse>()
    var policyHoldersList: MutableList<PolicyHolderResponseItem> = mutableListOf()

    //new variables
    var otpDialogVisibility by mutableStateOf(false)
    var missingInfoDialogVisible by mutableStateOf(false)
    var loginResponse: LoginResponse by mutableStateOf(LoginResponse())
    var otpError by mutableStateOf<String?>(null)
    var absherOtpVerified by mutableStateOf(false)
    var userAlreadyExist = false
    var otpTypeMobile by mutableStateOf(true)
    var ncdErrorDialog by mutableStateOf(false)
    var ncdErrorMessage by mutableStateOf("")



    init {
        if (LogInManager.loggedIn)
            getPolicyholderListByUser()
    }

    override fun onDispose() {
        super.onDispose()
        policyHolderUiData = buildPolicyHolderUiData(true)
        isSheetVisible = false
        datePickerSheetVisible = false
        selectedSheet = BottomSheetCaller.MONTH

        otpDialogVisibility = false
        loginResponse = LoginResponse()
        otpError = null
        absherOtpVerified = false
        userAlreadyExist = false
        otpTypeMobile = true
        ncdErrorDialog = false
    }

    fun checkButtonEnabled(
        insuranceType: InsuranceType
    ): Boolean {
        val dobInfoCorrect =
            policyHolderUiData.dobMonth != null && policyHolderUiData.dobYear != null

        val buttonEnabled = when (insuranceType) {
            InsuranceType.INSURE_YOUR_VEHICLE, InsuranceType.AUTHORIZED_DRIVER -> {
                policyHolderUiData.nationalId.isValidNationalId() == null
                        && policyHolderUiData.sequenceNumber.isValidSequenceNumber() == null
            }

            InsuranceType.OWNER_TRANSFER -> {
                policyHolderUiData.nationalId.isValidNationalId() == null &&
                        policyHolderUiData.sequenceNumber.isValidSequenceNumber() == null &&
                        policyHolderUiData.sellerNationalId.isValidNationalId() == null
            }

            else -> {
                policyHolderUiData.nationalId.isValidNationalId() == null
                        && policyHolderUiData.customCard.verifyCustomCard() == null
                        && policyHolderUiData.manufactureYearError == null
            }
        }

        checkButtonEnabled(buttonEnabled)

        return dobInfoCorrect && buttonEnabled
    }

    fun getSequenceList(nationalId: String) {
        screenModelScope.launch {
            handleApiCall(
                handleErrorLocally = true,
                request = { Ktor.client.get(network.getSequences(nationalId)) },
                onSuccess = { response ->
                    sequenceResponse = json.decodeFromString(
                        ListSerializer(SequenceResponse.serializer()),
                        response.bodyAsText()
                    ).toMutableList()
                },
                onError = {
                    sequenceResponse = arrayListOf()
                    print(it.bodyAsText())
                }
            )
        }
    }

    private fun getPolicyholderListByUser() {

        screenModelScope.launch {
            handleApiCall(
                handleErrorLocally = true,
                request = { Ktor.client.get(getPolicyholderListByUser) },
                onSuccess = { response ->
                    policyHoldersList = json.decodeFromString(
                        ListSerializer(PolicyHolderResponseItem.serializer()),
                        response.bodyAsText()
                    ).toMutableList()
                },
                onError = {
                    policyHoldersList = arrayListOf()
                    print(it.bodyAsText())
                }
            )
        }
    }

    fun onNationalIdChange(nationalId: String) {

        policyHolderUiData = policyHolderUiData.copy(
            nationalId = nationalId,
            //nationalIDError = nationalId.isValidNationalId()
        )

        checkButtonEnabled(mainQuoteViewModel.selectedInsuranceType.value)
        handleNationalIdChange(nationalId)

    }

    fun onSeqNoChange(seq: String) {
        policyHolderUiData =
            policyHolderUiData.copy(
                sequenceNumber = seq,
                //sequenceNumberError = seq.isValidSequenceNumber()
            )

        checkButtonEnabled(mainQuoteViewModel.selectedInsuranceType.value)
    }

    fun sendOtpBasedOnUserStatus() {

        screenModelScope.launch {
            showLoading()
            handleApiCall(
                handleErrorLocally = true,
                request = { Ktor.client.get(sendRegisterOtp(policyHolderUiData.nationalId)) },
                onSuccess = {
                    val otpResponse = it.bodyAsText().fromJson<OtpResponse>()

                    loginResponse = LoginResponse()
                    loginResponse.message = otpResponse.message
                    loginResponse.otpExpiryInSec = otpResponse.remaingOtpTime
                    loginResponse.lastTwoDigitMob = ""
                    otpTypeMobile = false
                    otpDialogVisibility = true
                    userAlreadyExist = false
                    hideLoading()
                },
                onError = {
                    if (it.bodyAsText()
                            .contains("National Id already registered", ignoreCase = true)
                    ) {
                        userAlreadyExist = true
                        sendLoginOTP()
                    } else {
                        showError(it.getErrorMessage())
                        hideLoading()
                    }
                },
            )
        }

    }

    fun sendLoginOTP() {
        screenModelScope.launch {
            showLoading()
            try {
                val response = Ktor.client.post(auth) {
                    setBody(
                        mapOf(
                            "roleType" to AppConstants.RoleType.CLIENT.toString().lowercase(),
                            "username" to policyHolderUiData.nationalId,
                            "dobMonth" to policyHolderUiData.dobMonth?.code.toString()
                                .padStart(2, '0'),
                            "dobYear" to policyHolderUiData.dobYear?.description?.en,
                        )
                    )
                }
                //logHttpDetails(response)

                loginResponse =
                    json.decodeFromString(LoginResponse.serializer(), response.bodyAsText())

                if (response.status.isSuccess()) {
                    otpTypeMobile = loginResponse.otpType == "mobile"

                    if (loginResponse.errorCode == null) {
                        otpDialogVisibility = true
                    } else {
                        otpDialogVisibility = false
                        showError(Utils.getErrorMessage(response, true))
                    }
                } else {
                    otpDialogVisibility = false
                    showError(Utils.getErrorMessage(response, true))
                }
            } catch (_: Exception) {
            } finally {
                hideLoading()
            }
        }
    }

    fun verifyLoginOtp(otp: String, type: String, onSuccess: (LoggedUser) -> Unit) {
        screenModelScope.launch {

            showLoading()
            try {
                val requestBody = VerifyEmailOTPRequestBody(
                    username = policyHolderUiData.nationalId,
                    dobMonth = policyHolderUiData.dobMonth?.code.toString().padStart(2, '0'),
                    dobYear = policyHolderUiData.dobYear?.description?.en,
                    type = type,
                    otp = otp
                )

                val response = Ktor.client.post(auth) { setBody(requestBody) }
                //logHttpDetails(response)
                if (response.status.isSuccess()) {

                    val date = json.decodeFromString(
                        LoggedUser.serializer(),
                        response.bodyAsText()
                    )

                    when (date.message) {
                        "otp_verification_failed" -> {
                            val error = date.errorMessage ?: date.message
                            otpError = error
                            hideLoading()
                        }

                        "absher_otp_verification_success_and_mobile_otp_sent", "absher_otp_verification_success_and_mobile_otp_already_sent" -> {
                            absherOtpVerified = true
                            loginResponse = json.decodeFromString(
                                LoginResponse.serializer(),
                                response.bodyAsText()
                            )
                            otpError = null
                            hideLoading()
                        }

                        else -> {
                            otpError = null
                            onSuccess(date)
                        }
                    }
                } else {
                    showError(Utils.getErrorMessage(response))
                    otpError = null
                    hideLoading()
                }

            } catch (e: Exception) {
                e.message ?: LanguageManager.currentStrings.unknownErrorOccurred
                hideLoading()
            }
        }
    }

    fun verifyRegisterOTP(otp: String, onSuccess: (LoggedUser) -> Unit) {

        screenModelScope.launch {
            showLoading()

            try {
                val response = Ktor.client.post(signupAutoEndPoint) {
                    setBody(
                        mapOf(
                            "nationalId" to policyHolderUiData.nationalId,
                            "dobMonth" to policyHolderUiData.dobMonth?.code.toString()
                                .padStart(2, '0'),
                            "dobYear" to policyHolderUiData.dobYear?.description?.en,
                            "otp" to otp
                        )
                    )
                }

                if (response.status.isSuccess()) {
                    val data = json.decodeFromString(
                        LoggedUser.serializer(),
                        response.bodyAsText()
                    )

                    handleLoginSuccess(data)
                    onSuccess(data)
                } else {
                    showError(Utils.getErrorMessage(response))
                    hideLoading()
                }
            } catch (e: Exception) {
                println(e.message)
                hideLoading()
            }
        }

    }


    fun createPolicyHolder() {

        screenModelScope.launch {
            try {
                showLoading()

                val iban = if (policyHolderUiData.iban.isNullOrEmpty()) null else
                    policyHolderUiData.iban?.attachSA()

                val body = CreatePolicyHolderBody(
                    cityId = policyHolderUiData.cityId,
                    nationalId = policyHolderUiData.nationalId,
                    sellerNationalId = policyHolderUiData.sellerNationalId.ifEmpty { null },
                    iban = iban,
                    dobMonth = policyHolderUiData.dobMonth?.code.toString().padStart(2, '0'),
                    dobYear = policyHolderUiData.dobYear?.description?.en.toString(),
                    sequenceNumber = policyHolderUiData.sequenceNumber.ifEmpty { null },
//                    userId = if (LogInManager.getLoggedInUser() != null && LogInManager.getLoggedInUser()!!.user != null) {
//                        LogInManager.getLoggedInUser()!!.user!!.id
//                    } else 0,
                    //insuranceType = policyHolderUiData.insuranceType,
                    insuranceEffectiveDate = policyHolderUiData.insuranceEffectiveDate,
                    customCard = policyHolderUiData.customCard.ifEmpty { null },
                    manufactureYear = if (policyHolderUiData.selectedTab == "INSURANCE_BY_CUSTMOS_CARD")
                        policyHolderUiData.manufactureYear?.description?.en?.toIntOrNull() else null,
                    //referenceNo = policyHolderData.paymentStatusCheckResponse.referenceNo.ifEmpty { null },
                    selectedTab = policyHolderUiData.selectedTab,
                    selectedCity = policyHolderUiData.selectedCity
                )

                println(body)

                handleApiCall(
                    handleErrorLocally = true,
                    request = {
                        Ktor.client.post(createPolicyHolderEndPoint) { setBody(body) }
                    },
                    onSuccess = {

                        ncdErrorMessage = ""
                        policyHolderData = it.fromJson<PolicyHolderData>()

                        when (policyHolderData.success) {
                            true -> {
                                val make = policyHolderData.data?.vehicle?.vehicleMaker
                                val model = policyHolderData.data?.vehicle?.vehicleModel
                                val showMissingInfoForm = make == null || model == null

                                if (showMissingInfoForm)
                                    missingInfoDialogVisible = true
                                else {
                                    mainQuoteViewModel.vehiclesViewModel.updateVehicleModel()
                                    moveNext()
                                }
                            }

                            else -> {
                                when (policyHolderData.code) {
                                    "address.not.found" -> addCityDialog = true
                                    "multiple.address.found" -> multipleCityDialog = true
                                    else -> nationalIdNotExistDialog = true
                                }
                            }
                        }
                    },
                    onError = {
                        if (it.status.value == 400){
                            ncdErrorDialog = true
                            ncdErrorMessage = it.getErrorMessage()
                        }
                        else { showError(it.getErrorMessage()) }
                    }
                )

            } catch (_: Exception) {
                println()
            } finally {
                hideLoading()
            }
        }
    }

    fun updateErrorMessages() {
        val dobMonth = policyHolderUiData.dobMonth
        val dobYear = policyHolderUiData.dobYear
        val manufactureYear = policyHolderUiData.manufactureYear
        val sellerNationId = policyHolderUiData.sellerNationalId
        val nationalId = policyHolderUiData.nationalId
        val customCard = policyHolderUiData.customCard
        val seqNumber = policyHolderUiData.sequenceNumber

        policyHolderUiData = policyHolderUiData.copy(
            dobMonthError = if (dobMonth == null) LanguageManager.currentStrings.monthIsRequired else null,
            dobYearError = if (dobYear == null) LanguageManager.currentStrings.yearIsRequired else null,
            manufactureYearError = if (manufactureYear == null) LanguageManager.currentStrings.manufactureYearRequired else null,
            sellerNationalIdError = sellerNationId.isValidNationalId(),
            nationalIDError = nationalId.isValidNationalId(),
            customCardError = customCard.verifyCustomCard(),
            sequenceNumberError = seqNumber.isValidSequenceNumber(),
        )
    }

    fun buildPolicyHolderUiData(isFromDispose: Boolean = false): PolicyHolderUiData {

        //val isSaudi = nationalId.startsWith("1")
        val user = LogInManager.getLoggedInUser()?.user

        val nationalId = if (isFromDispose || !LogInManager.loggedIn) ""
        else LogInManager.getLoggedInUser()?.user?.userName.toString()
        val seqNumber = ""
        val customCard = ""
        val sellerNationalId = ""

        val userDobMonth = if (isFromDispose || !LogInManager.loggedIn) null
        else /*if (isSaudi) user?.dobMonthAr?.toIntOrNull() else*/ user?.dobMonthEn?.toIntOrNull()

        val userDobYear = if (isFromDispose || !LogInManager.loggedIn) ""
        else /*if (isSaudi) user?.dobYearAr else*/ user?.dobYearEn

        val dobM = nationalId.getMonthFromMonthNumber(userDobMonth)
        val dobY = nationalId.getYearFromYearNumber(userDobYear ?: "")


        val policyHolderUiDataLocal = PolicyHolderUiData(
            insuranceType = "2",

            nationalId = nationalId,
            nationalIDError = nationalId.isValidNationalId(),

            customCard = customCard,
            customCardError = customCard.verifyCustomCard(),

            dobMonth = dobM,
            dobMonthError = if (dobM == null) LanguageManager.currentStrings.monthIsRequired else null,

            dobYear = dobY,
            dobYearError = if (dobY == null) LanguageManager.currentStrings.yearIsRequired else null,

            manufactureYear = null,
            manufactureYearError = LanguageManager.currentStrings.manufactureYearRequired,

            sellerNationalId = sellerNationalId,
            sellerNationalIdError = sellerNationalId.isValidNationalId(),

            sequenceNumber = seqNumber,
            sequenceNumberError = seqNumber.isValidSequenceNumber(),
        )

        policyHolderUiData = policyHolderUiDataLocal

        return policyHolderUiData
    }

}