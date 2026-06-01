package network

import io.ktor.client.request.get
import io.ktor.client.request.post
import network.Ktor.API_END_POINTS
import utils.language.language_manager.LanguageManager

//const val rest = "rest/"
const val rest = "motor/"

//Quotes wizard APIS
const val createPolicyHolderEndPoint = "$API_END_POINTS/insurance/motor/createPolicyHolder"
const val updateVehicleEndPoint = "$API_END_POINTS/insurance/motor/updateVehicle"
const val updateDriverEndPoint = "$API_END_POINTS/insurance/motor/updateDriver"
fun validatePolicyholderDetail(refNo: String) =
    "$API_END_POINTS/insurance/motor/validate-policyholder-detail/$refNo"

fun updateDriverPercentage(referenceNo: String) =
    "$API_END_POINTS/insurance/motor/updateDriverPercentage?referenceNo=${referenceNo}"

const val foreignIqamaSearch = "$API_END_POINTS/insurance/foreignEqamaSearch/"
const val saudiHawiyahSearch = "$API_END_POINTS/insurance/motor/saudiHawiyahSearch/"
const val createDriverEndPoint = "$API_END_POINTS/insurance/motor/createDriver"
fun showPolicyHolderByRefNoEndPoints(refNo: String) =
    "$API_END_POINTS/insurance/motor/showPolicyHolderByRefNo/$refNo"

fun deleteDriverEndPoint(driverID: Int) = "$API_END_POINTS/insurance/motor/deleteDriver/$driverID"
fun getQuotesEndPoint(referenceNo: String) =
    "$API_END_POINTS/insurance/motor/ica-get-quotesErrorFree/$referenceNo"

const val createInvoiceEndPoint = "$API_END_POINTS/insurance/motor/createInvoice"
const val saveSelectedQuote = "$API_END_POINTS/insurance/motor/save-selected-quote"
const val getInvoiceEndPoint = "$API_END_POINTS/insurance/motor/getInvoiceByRef/"
const val getPaymentReview = "$API_END_POINTS/insurance/motor/get-payment-review/"
suspend fun getFinalPaymentReview(refNo: String) =
    Ktor.client.get("$API_END_POINTS/insurance/motor/get-final-payment-review/$refNo")

const val getSelectedQuoteByAgent = "$API_END_POINTS/insurance/motor/get-selected-quote-by-agent"
const val sendOTPEndPoint = "$API_END_POINTS/insurance/motor/paymentOtpSend"
const val otpVerifyAndCreateInvoiceEndPoint =
    "$API_END_POINTS/insurance/motor/otpVerifyAndCreateInvoice"
const val changeEmail = "$API_END_POINTS/insurance/changeEmail"
const val sendEmailVerification = "$API_END_POINTS/insurance/sendEmailVerification"
fun shareQuoteWithClient(refNo: String) =
    "$API_END_POINTS/insurance/motor/shareQuoteWithClient/$refNo"

fun getSelectedQuoteDetails(refNo: String) =
    "$API_END_POINTS/insurance/motor/getSelectedQuoteDetail/$refNo"

fun getSequences(nationalId: String) = "$API_END_POINTS/insurance/motor/get-sequences/$nationalId"

const val uploadVehicleImage = "$API_END_POINTS/insurance/motor/uploadVehicleImage"

val uploadVehicleLiveImage = "$API_END_POINTS/insurance/motor/uploadVehicleLiveImage"
const val getVehicleBrands = "$API_END_POINTS/insurance/motor/get-brands"
fun searchByMake(query: String) = "$API_END_POINTS/insurance/motor/search-by-make?make=$query"

fun getVehicleThumbnailsEndPoint(refNo: String) =
    "$API_END_POINTS/insurance/motor/getVehicleThumbnails?referenceNo=$refNo"

suspend fun getVehicleImage(refNo: String, imageType: String) =
    Ktor.client.get("$API_END_POINTS/insurance/motor/getVehicleImage?referenceNo=$refNo&imgType=$imageType")

fun deleteImage(refNo: String, imageType: String) =
    "$API_END_POINTS/insurance/motor/deleteVehicleImage?referenceNo=$refNo&imgType=$imageType"

fun getSurplus(referenceNo: String) =
    "$API_END_POINTS/insurance/motor/get-surplus?referenceNo=$referenceNo&estimatedAmount=500"

fun policyStatusEndPoint(checkoutId: String) =
    "$API_END_POINTS/insurance/motor/policyStatus/$checkoutId"

fun fetchCityList(query: String) =
    "$API_END_POINTS/insurance/motor/fetch-city-list?lang=${LanguageManager.currentLanguage.lowercase()}&query=$query"

suspend fun verifyIban(iban: String, refNo: String) =
    Ktor.client.post("$API_END_POINTS/insurance/ibanVerification?iban=SA${iban}&referenceNo=${refNo}")

suspend fun getAllKioskDevice() =
    Ktor.client.get("$API_END_POINTS/insurance/allKiosikDevice")


fun checkPromoCode(promoCode: String, refNo: String) =
    "$API_END_POINTS/insurance/checkPromoCode?promoCode=$promoCode&refNo=$refNo"


suspend fun getPromoCode(refNo: String) =
    Ktor.client.get("$API_END_POINTS/insurance/getPromoCode?referenceNo=$refNo")


//main services
const val servicesEndPoint = "$API_END_POINTS/insurance/serviceList"
const val productsEndPoint = "$API_END_POINTS/insurance/get-app-metadata"
const val createContactUs = "$API_END_POINTS/insurance/createContactUs"

//feedback
const val getFeedbackData = "$API_END_POINTS/insurance/activeFeedbackQuestions"
const val submitFeedback = "$API_END_POINTS/insurance/submitFeedback"


//login
const val auth = "$API_END_POINTS/insurance/auth"
const val refreshToken = "$API_END_POINTS/insurance/refresh-token"
const val signupAutoEndpoint = "$API_END_POINTS/signup_auto"

//profile
fun showUser(userId: String) = "$API_END_POINTS/insurance/showUser/$userId"
const val changePwd = "$API_END_POINTS/insurance/changePwd"
const val sendChangeMobileVerificationOtp =
    "$API_END_POINTS/insurance/sendChangeMobileVerificationOtp"
const val validateChangeMobileVerificationOtp =
    "$API_END_POINTS/insurance/validateChangeMobileVerificationOtp"
const val totpRegisterOtp = "$API_END_POINTS/insurance/totp-register-otp"
suspend fun verifyTotpRegisterOtp(otp: String) = Ktor.client.post("$API_END_POINTS/insurance/verify-totp-register-otp?otp=$otp")
suspend fun verifyTotpQrOtpRequest(otp: String) = Ktor.client.post("$API_END_POINTS/insurance/verify-totp-qr-otp?otp=$otp")
suspend fun deactivateAccount(userId: String) = Ktor.client.post("$API_END_POINTS/insurance/deactive-account/$userId")


//side menu
const val clientDashboardEndPoint = "$API_END_POINTS/insurance/motor/get-client-dashboard"
fun getPurchasedPolicyByFilter(index: Int) =
    "$API_END_POINTS/insurance/motor/get-purchased-policy-by-filter?pageIndex=$index"

fun getDashboardChartData(selection: String) =
    "$API_END_POINTS/insurance/motor/get-purchased-policy-count?query=$selection"

const val getPolicyHolderByUserId = "$API_END_POINTS/insurance/motor/showPolicyHolderByUserId"
const val getVehicleListByUserId = "$API_END_POINTS/insurance/motor/showVehicleListByUserId"
const val getDriverListByUserIdEndPoint = "$API_END_POINTS/insurance/motor/showDriverListByUserId"
fun searchQuotesEndPoint(page: Int, size: Int) =
    "$API_END_POINTS/insurance/motor/search-quotes?page=$page&size=$size"

fun searchPendingQuotesEndPoint(page: Int) =
    "$API_END_POINTS/insurance/motor/search-pending-quotes?pageIndex=$page"

fun createPolicyHolderByAgent(agentId: Int) =
    "$API_END_POINTS/insurance/motor/create-policyholder-by-agent?id=$agentId"

const val getQuotesDetailEndPoint = "$API_END_POINTS/insurance/motor/getQuotesDetail"
const val getPaymentTransactions = "$API_END_POINTS/insurance/motor/getPaymentTransactions"
const val showPurchasedPoliciesByUserId =
    "$API_END_POINTS/insurance/motor/showPurchasedPoliciesByUser"
const val downloadIssuedPolicy = "$API_END_POINTS/insurance/motor/download-issued-policy/"
const val downloadErpPdf = "$API_END_POINTS/insurance/motor/download-erp-pdf/"

//setting
const val getAgentGeneralSettingsByAgent =
    "$API_END_POINTS/insurance/getAgentGeneralSettingsByAgent"

fun updateLanguage(language: String) = "$API_END_POINTS/insurance/update-user-lang/$language"

//add policy holders
const val getPolicyholderListByUser = "$API_END_POINTS/insurance/motor/getPolicyholderListByUser"
const val sendAbsherOtpForAddPolicyholderEndPoint =
    "$API_END_POINTS/insurance/sendAbsherOtpForAddPolicyholder"

const val sendSendOtpForAddPolicyholderEndPoint =
    "$API_END_POINTS/insurance/sendOtpForAddPolicyholder"
const val validateAbsherOtpForAddPolicyholderEndPoint =
    "$API_END_POINTS/insurance/validateAbsherOtpForAddPolicyholder"
const val validateOtpForAddPolicyholder = "$API_END_POINTS/insurance/validateOtpForAddPolicyholder"
const val addPolicyholderByUserEndPoint = "$API_END_POINTS/insurance/motor/addPolicyholderByUser"

//tickets
fun showTicketsByUserId(pageIndex: Int) =
    "$API_END_POINTS/insurance/tickets-by-userId?pageIndex=$pageIndex"

const val getSeqListForTicket = "$API_END_POINTS/insurance/seq-list-for-ticket"
const val createTicketEndPoint = "$API_END_POINTS/insurance/create-ticket"


//signUp
const val checkAvailability = "$API_END_POINTS/insurance/checkAvailability"
const val sendVerificationCodeAny = "$API_END_POINTS/insurance/sendVerificationCodeAny"
const val verifyEmailCodeAny = "$API_END_POINTS/insurance/verifyEmailCodeAny"
const val sendNationalIdOtpEndPoint = "$API_END_POINTS/insurance/sendNationalIdOtp"
const val verifyNationalIdByOtpEndPoint = "$API_END_POINTS/insurance/verifyNationalIdByOtp"
const val sendVerificationCodeSMSEndPoint = "$API_END_POINTS/insurance/sendVerificationCodeSMS"
const val verifySMSCodeAnyEndPoint = "$API_END_POINTS/insurance/verifySMSCodeAny"
const val signup = "$API_END_POINTS/insurance/signup"
const val signupAutoEndPoint = "$API_END_POINTS/insurance/signup_auto"
fun sendRegisterOtp(nationalID: String) = "$API_END_POINTS/insurance/send-register-otp/$nationalID"

const val showInsuranceCodeName = "$API_END_POINTS/insurance/showInsuranceCodeName"
const val sendTempPass = "$API_END_POINTS/insurance/sendTempPass"
fun forgotPassword(isByEmail: Boolean) = "$API_END_POINTS/insurance/forgot-password/$isByEmail"

fun getShowVehiclesByPolicyholderIdAndOwnerIdEndPoint(policyHolderID: Int, nationalID: String) =
    "$API_END_POINTS/insurance/${rest}showVehiclesByPolicyholderIdAndOwnerId/$policyHolderID/$nationalID"

fun getVehiclesSequenceIdEndPoint(sequenceID: String, nationalID: String) =
    "$API_END_POINTS/insurance/${rest}getVehiclesSequenceId/$sequenceID/$nationalID"

fun updateDriverPercentage(vehicleId: Int) =
    "$API_END_POINTS/insurance/${rest}showDriverByVehicleId/$vehicleId"

fun getChangeReferenceNumEndPoint(referenceNo: String, policyHolderId: Int) =
    "$API_END_POINTS/insurance/${rest}changeReferenceNoOnQuotation/$referenceNo/$policyHolderId"

const val searchQuotes = "$API_END_POINTS/insurance/${rest}getQuotesDetail"
const val sendReferralVerificationCodeSMS =
    "$API_END_POINTS/insurance/motor/sendRefferalVerificationCodeSMS"