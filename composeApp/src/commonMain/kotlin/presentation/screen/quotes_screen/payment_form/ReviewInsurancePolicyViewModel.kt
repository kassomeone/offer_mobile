package presentation.screen.quotes_screen.payment_form

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import dropDownValues
import hideLoading
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.request
import json
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import models.BillingDetailsBody
import models.ErrorResponse
import models.enums.PaymentMethods
import models.PaymentOTPResponse
import models.Product
import models.ResponseTPL
import models.UpdateVehicleBodyDTO
import models.VerifyPaymentOTPResponse
import models.ui_models.BillingDetailsUIData
import models.ui_models.CreateInvoiceUiModel
import network.Ktor
import network.Ktor.API_END_POINTS
import network.checkPromoCode
import network.handleApiCall
import network.otpVerifyAndCreateInvoiceEndPoint
import network.sendOTPEndPoint
import presentation.components.InActivityDetector.setInactivityTimeout
import presentation.screen.payment_status.PaymentStatusScreen
import presentation.screen.payment_webView.PaymentWebViewSheet
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.models.Data
import presentation.screen.quotes_screen.models.IBANValidationResponse
import presentation.screen.quotes_screen.models.InvoiceData
import presentation.screen.quotes_screen.models.PolicyHolderData
import presentation.screen.quotes_screen.models.PromoResponse
import presentation.screen.quotes_screen.models.Vehicle
import showError
import showLoading
import utils.AppConstants
import utils.AppConstants.Companion.getErrorMessage
import utils.LogInManager
import utils.Utils
import utils.Utils.attachSA
import utils.Utils.fromJson
import utils.Utils.getCountryCode
import utils.Utils.isValidEmail
import utils.Utils.isValidIBAN
import utils.Utils.isValidMobile
import utils.Utils.launch
import utils.language.language_manager.LanguageManager
import utils.language.language_manager.LanguageManager.currentLanguage
import kotlin.time.Duration.Companion.seconds

class ReviewInsurancePolicyViewModel : ScreenModel {

    lateinit var selectedQuote: ResponseTPL
    lateinit var selectedProduct: Product
    lateinit var selectedVehicle: Vehicle

    var paymentOTPVisible by mutableStateOf(false)
    var selectedProductIndex by mutableStateOf(0)
    var userDataValidate by mutableStateOf(false)

    var showMoreContent by mutableStateOf(false)
    var isChangePhoneDialogVisible by mutableStateOf(false)
    var emailNotVerifiedDialogVisible by mutableStateOf(false)
    var paymentOTPResponse by mutableStateOf(PaymentOTPResponse())
    var billingDetailsUIData by mutableStateOf(
        BillingDetailsUIData(
            billingCountry = dropDownValues.getSaudiArabia()
        )
    )

    var addressNotMatch by mutableStateOf(false)
    var startHyperPaySdkActivity by mutableStateOf(false)
    var hyperPayPaymentId by mutableStateOf("")

    //promo code
    var couponValue by mutableStateOf("")
    var couponValueError by mutableStateOf<String?>(null)

    var promoCodeResponse by mutableStateOf<PromoResponse?>(null)

    var couponValueSuccessMessage by mutableStateOf<String?>(null)

    //var createInvoiceResponse by mutableStateOf(CreateInvoiceResponse())
    var invoiceResponse by mutableStateOf(InvoiceData())
    var isSheetVisible by mutableStateOf(false)  // State for dropdown menu
    lateinit var createInvoiceUiModel: CreateInvoiceUiModel

    private var updateVehicleBodyData by mutableStateOf(UpdateVehicleBodyDTO())

    override fun onDispose() {
        super.onDispose()
        paymentOTPResponse = PaymentOTPResponse()
        updateVehicleBodyData = UpdateVehicleBodyDTO()
        billingDetailsUIData =
            BillingDetailsUIData(billingCountry = dropDownValues.getSaudiArabia())
        //createInvoiceResponse = CreateInvoiceResponse()
        isSheetVisible = false
        paymentOTPVisible = false
        createInvoiceUiModel = CreateInvoiceUiModel()
        selectedQuote = ResponseTPL()
        emailNotVerifiedDialogVisible = false
        userDataValidate = false
        promoCodeResponse = null
    }

    fun isGetPaymentOtpButtonEnabled(data: BillingDetailsUIData): Boolean {
        return data.billingCity.isNotEmpty() &&
                data.billingMobileNo.isNotEmpty() &&
                data.billingPostcode.isNotEmpty() &&
                data.billingState.isNotEmpty() &&
                data.billingStreet1.isNotEmpty() &&
                data.cardType.isNotEmpty() &&
                data.customerEmail.isNotEmpty() &&
                data.customerGivenName.isNotEmpty() &&
                data.customerSurname.isNotEmpty() &&
                data.termsAndConditionsAccepted &&
                data.billingIbanError == null &&
                data.billingIban.isNotEmpty()
    }

    fun sendPaymentOTP() {
        screenModelScope.launch {
            showLoading()
            handleApiCall(
                request = { Ktor.client.post("$sendOTPEndPoint?refNo=${policyHolderData.data!!.referenceNo}") },
                onSuccess = {
                    paymentOTPResponse = it.fromJson<PaymentOTPResponse>()

                    when (paymentOTPResponse.message) {
                        "skip_payment_otp" -> {
                            verifyPaymentOTPAndCreateInvoice()
                        }

                        "email_not_verified" -> {
                            emailNotVerifiedDialogVisible = true
                        }

                        "mobile_not_linked_with_national_id" -> isChangePhoneDialogVisible = true
                        else -> {
                            paymentOTPVisible = true
                            println()
                        }
                    }

                    hideLoading()
                },
                onError = {
                    paymentOTPVisible = false
                    hideLoading()
                }
            )
        }
    }



    fun validatePolicyholderDetailAndGetFinalPaymentReview(
        refNo: String,
        onSuccess: () -> Unit
    ) {
        screenModelScope.launch {
            showLoading()
            handleApiCall(
                handleErrorLocally = true,
                request = { Ktor.client.get(network.validatePolicyholderDetail(refNo)) },
                onSuccess = {
                    val responseData = it.fromJson<PolicyHolderData>()
                    policyHolderData = responseData

                    getFinalPaymentReview(
                        refNumber = refNo,
                        onSuccess = onSuccess
                    )
                },
                onError = {
                    try {
                        val response = json.decodeFromString(
                            ErrorResponse.serializer(),
                            it.bodyAsText()
                        )

                        if (response.errorCode == 1005) {
                            addressNotMatch = true
                        } else {
                            showError(response.errorMessage.toString())
                        }

                    } catch (e: Exception) {
                        println(it.request.url.toString() + " " + e.message.toString())
                    }

                    hideLoading()
                }
            )
        }
    }

    fun verifyPromoCode(promoCode: String, refNo: String) {
        screenModelScope.launch {
            showLoading()
            handleApiCall(
                request = { Ktor.client.get(checkPromoCode(promoCode, refNo)) },
                onSuccess = {
                    val promoCode = it.fromJson<PromoResponse>()
                    if (promoCode.success == true) {
                        promoCodeResponse = promoCode
                        couponValueError = null
                    } else {
                        promoCodeResponse = null
                        couponValueError = LanguageManager.currentStrings.promocodeIsNotValid
                    }

                    hideLoading()
                },
                onError = {
                    promoCodeResponse = null
                    hideLoading()
                }
            )
        }
    }


    fun verifyPaymentOTPAndCreateInvoice() {

        screenModelScope.launch {
            try {

                val billingDetailsBody = BillingDetailsBody(
                    billingCity = billingDetailsUIData.billingCity,
                    billingCountry = getCountryCode(billingDetailsUIData.billingCountry.description.en),
                    billingIban = billingDetailsUIData.billingIban.attachSA(),
                    billingMobileNo = billingDetailsUIData.billingMobileNo,
                    billingPostcode = billingDetailsUIData.billingPostcode,
                    billingState = billingDetailsUIData.billingState,
                    billingStreet1 = billingDetailsUIData.billingStreet1,
                    //billingVat = billingDetailsUIData.billingVat,
                    cardType = billingDetailsUIData.cardType.uppercase(),
                    customerEmail = billingDetailsUIData.customerEmail,
                    customerGivenName = billingDetailsUIData.customerGivenName,
                    customerSurname = billingDetailsUIData.customerSurname,
                    lang = currentLanguage,
                    promoCode = promoCodeResponse?.data?.promoCode,
                    otp = billingDetailsUIData.otp,
                    referenceNo = policyHolderData.data!!.referenceNo
                )

                showLoading()
                handleApiCall(
                    request = {
                        Ktor.client.post(otpVerifyAndCreateInvoiceEndPoint) {
                            setBody(billingDetailsBody)
                        }
                    },
                    onSuccess = {
                        try {
                            val data = it.fromJson<VerifyPaymentOTPResponse>()
                            when (data.success) {
                                true -> {

                                    val paymentId = data.data?.paymentId ?: API_END_POINTS
                                    //val integrity = data.data?.integrity ?: API_END_POINTS
                                    val paymentType = data.data?.paymentType ?: API_END_POINTS
                                    val paymentMethod = getSelectedPaymentMethod()
                                    paymentOTPVisible = false

                                    if (paymentMethod == PaymentMethods.SADAD) {
                                        PaymentStatusScreen(
                                            checkoutId = paymentId,
                                            selectedPaymentMethod = PaymentMethods.SADAD
                                        ).launch()
                                    } else if (paymentType == "HYPERPAY") {
                                        hyperPayPaymentId = paymentId
                                        startHyperPaySdkActivity = true

                                        delay(2.seconds)
                                        setInactivityTimeout(AppConstants.OtpDialogTimeOut)
                                    } else {
                                        PaymentWebViewSheet(
                                            paymentId = paymentId
                                        ).launch()
                                    }
                                }

                                else -> {
                                    hideLoading()
                                    showError(data.message.toString())
                                }
                            }
                        } catch (_: Exception) {
                            showError(LanguageManager.currentStrings.unknownErrorOccurred)
                        }
                    }
                )

                hideLoading()
            } catch (e: Exception) {
                hideLoading()
                val message =
                    if (e.message == null) LanguageManager.currentStrings.unknownErrorOccurred else e.message!!
                showError(message)
            }
        }
    }

    fun getFinalPaymentReview(
        refNumber: String,
        onSuccess: () -> Unit
    ) {
        screenModelScope.launch {
            handleApiCall(
                request = { network.getFinalPaymentReview(refNumber) },
                onSuccess = {
                    invoiceResponse = it.fromJson<InvoiceData>()
                    onSuccess()
                    hideLoading()
                },
                onError = {}
            )
        }
    }

    fun buildBillingDetailsData(policyHolder: Data) {
        val isEnglish = LanguageManager.isEnglishLanguage()

        val oldIban = billingDetailsUIData.billingIban
        val iban = oldIban.ifEmpty {
            val iban = LogInManager.getLoggedInUser()?.user?.userProfile?.iban
            iban?.replace("SA","") ?: ""
        }

        billingDetailsUIData = billingDetailsUIData.copy(
            billingCountry = dropDownValues.getSaudiArabia(),
            billingCity = policyHolder.insuredAddressCity ?: "",
            billingMobileNo = LogInManager.getLoggedInUser()?.user?.userProfile?.mobileNumber ?: "",
            billingPostcode = policyHolder.postCode ?: "",
            billingState = policyHolder.district ?: "",
            billingStreet1 = policyHolder.street ?: "",
            customerEmail = LogInManager.getLoggedInUser()?.user?.email ?: "",
            customerEmailError = LogInManager.getLoggedInUser()?.user?.email?.isValidEmail(),
            customerGivenName = if (isEnglish) policyHolder.firstNameEn ?: "" else policyHolder.firstNameAr?:"",
            customerSurname = if (isEnglish) policyHolder.middleNameEn ?: "" else policyHolder.middleNameAr?:"",
            billingIban = iban,
            billingIbanError = iban.isValidIBAN()
        )
    }

    fun validateInitialFormData() {
        val current = billingDetailsUIData
        billingDetailsUIData = current.copy(
            customerGivenNameError = if (current.customerGivenName.isEmpty()) LanguageManager.currentStrings.firstNameIsRequired else null,
            customerSurnameError = if (current.customerSurname.isEmpty()) LanguageManager.currentStrings.lastNameIsRequired else null,
            customerEmailError = billingDetailsUIData.customerEmail.isValidEmail(),
            billingMobileNoError = billingDetailsUIData.billingMobileNo.isValidMobile(),
            billingStreet1Error = if (current.billingStreet1.isEmpty()) LanguageManager.currentStrings.streetIsRequired else null,
            billingCityError = if (current.billingCity.isEmpty()) LanguageManager.currentStrings.cityIsRequired else null,
            billingStateError = if (current.billingState.isEmpty()) LanguageManager.currentStrings.stateIsRequired else null,
            billingPostcodeError = if (current.billingPostcode.isEmpty()) LanguageManager.currentStrings.postcodeIsRequired else null,
            /*billingIbanError = when {
                current.billingIban.isEmpty() -> LanguageManager.currentStrings.ibanIsRequired
                Utils.validateSaudiIban("SA${current.billingIban}") != 0 -> LanguageManager.currentStrings.invalidIban
                else -> null
            }*/
        )
    }

    var verifyingIBAN by mutableStateOf(false)

    fun verifyIban(billingIban: String, refNo: String) {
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
                    if (isValid) {
                        Utils.saveInUserProfile(billingDetailsUIData.billingIban)
                    }

                    billingDetailsUIData = billingDetailsUIData.copy(
                        billingIbanVerified = isValid,
                        billingIbanBank = firstItem?.bankName,
                        billingIbanError = if (isValid) null else LanguageManager.currentStrings.ibanDoesNotBelongToPolicyHolder
                    )
                },
                onError = {
                    billingDetailsUIData = billingDetailsUIData.copy(
                        billingIbanError = it.getErrorMessage()
                    )
                },
                finally = { verifyingIBAN = false }
            )
        }
    }
}