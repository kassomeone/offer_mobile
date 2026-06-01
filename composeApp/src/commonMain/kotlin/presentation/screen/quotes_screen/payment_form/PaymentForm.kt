package presentation.screen.quotes_screen.payment_form

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import dropDownValues
import hyper_pay.StartPaymentActivity
import kotlinx.coroutines.launch
import localContext
import models.enums.PaymentMethods
import models.ResponseTPL
import models.ui_models.CreateInvoiceUiModel
import presentation.bottom_sheets.BottomSheet
import presentation.components.InActivityDetector.setInactivityTimeout
import presentation.components.OtpDialog
import presentation.fragments.change_mobile_dialog.ChangePhoneNumber
import presentation.screen.payment_status.PaymentStatusScreen
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.models.InvoiceData
import presentation.screen.quotes_screen.payment_form.email_not_found.EmailNotVerifiedDialog
import showSuccessMessage
import utils.AppConstants
import utils.GlobalDeviceInfo.isMobile
import utils.Utils.launch
import utils.language.language_manager.LanguageManager


private lateinit var reviewInsuranceViewModel: ReviewInsurancePolicyViewModel

@Composable
fun PaymentForm(
    reviewInsuranceModel: ReviewInsurancePolicyViewModel,
    selectedQuoteLocal: ResponseTPL,
    createInvoiceUiModel: CreateInvoiceUiModel,
    selectedProductIndex: Int,
    invoiceResponse: InvoiceData,
    onAddressMissMatch: () -> Unit
) {



    reviewInsuranceViewModel = remember { reviewInsuranceModel }
    reviewInsuranceViewModel.selectedQuote = selectedQuoteLocal
    selectedQuoteLocal.products[selectedProductIndex]?.let {
        reviewInsuranceViewModel.selectedProduct =
            selectedQuoteLocal.products[selectedProductIndex]!!
        reviewInsuranceViewModel.selectedProductIndex = selectedProductIndex
    }

    reviewInsuranceViewModel.selectedVehicle = policyHolderData.data!!.vehicle
    reviewInsuranceViewModel.createInvoiceUiModel = remember { createInvoiceUiModel }
    reviewInsuranceViewModel.invoiceResponse = remember { invoiceResponse }

    LaunchedEffect(Unit){
        setInactivityTimeout(AppConstants.OtpDialogTimeOut)
    }

    val scope = rememberCoroutineScope()

    if (reviewInsuranceViewModel.userDataValidate) {
        ReviewInsurancePolicy(reviewInsuranceModel)
    } else {
        DetailsAndVoiceScreen(
            reviewInsuranceViewModel = reviewInsuranceModel,
            onVerified = { reviewInsuranceViewModel.userDataValidate = true },
            onAddressMissMatch = onAddressMissMatch
        )
    }

    if (reviewInsuranceViewModel.isSheetVisible) {
        BottomSheet(
            title = LanguageManager.currentStrings.selectAOption,
            onDismiss = { reviewInsuranceViewModel.isSheetVisible = false },
            onSelected = {
                reviewInsuranceViewModel.billingDetailsUIData =
                    reviewInsuranceViewModel.billingDetailsUIData.copy(
                        billingCountry = it
                    )
                reviewInsuranceViewModel.isSheetVisible = false
            }, data = dropDownValues.drivingLicenceCountryList
        )
    } else if (reviewInsuranceViewModel.emailNotVerifiedDialogVisible) {
        EmailNotVerifiedDialog(
            email = reviewInsuranceViewModel.billingDetailsUIData.customerEmail,
            onDismissRequest = {
                reviewInsuranceViewModel.emailNotVerifiedDialogVisible = false
            },
            onVerificationEmailSent = {
                reviewInsuranceViewModel.emailNotVerifiedDialogVisible = false
                scope.launch { showSuccessMessage(LanguageManager.currentStrings.verificationEmailSent) }
            }
        )
    } else if (reviewInsuranceViewModel.showMoreContent && isMobile) {
        BenefitsAndDiscountDialog(
            onDismissRequest = { reviewInsuranceViewModel.showMoreContent = false },
            quote = selectedQuoteLocal,
            selectedProductIndex = selectedProductIndex
        )
    } else if (reviewInsuranceViewModel.paymentOTPVisible) {
        OtpDialog(
            title = LanguageManager.currentStrings.enterTheFourDigitPaymentOtp,
            phoneNumber = "+966 *** *** **${reviewInsuranceViewModel.paymentOTPResponse.lastTwoDigitMob}",
            onOtpEntered = { enteredOtp ->
                reviewInsuranceViewModel.billingDetailsUIData =
                    reviewInsuranceViewModel.billingDetailsUIData.copy(
                        otp = enteredOtp
                    )
                reviewInsuranceViewModel.verifyPaymentOTPAndCreateInvoice()
                println("OTP Entered: $enteredOtp") // Handle OTP submission
            },
            onResendOtp = {
                reviewInsuranceViewModel.sendPaymentOTP()
                println("Resend OTP triggered") // Handle resend logic
            },
            onClose = {
                reviewInsuranceViewModel.paymentOTPVisible = false
            },
            errorText = null,
            timeRemaining = reviewInsuranceViewModel.paymentOTPResponse.otpTimeRemaining ?: 0
        )
    } else if (reviewInsuranceViewModel.startHyperPaySdkActivity) {
        val selectedPaymentMethod = getSelectedPaymentMethod()

        StartPaymentActivity(
            context = localContext,
            paymentMode = selectedPaymentMethod,
            checkoutID = reviewInsuranceViewModel.hyperPayPaymentId,
            onResult = {
                reviewInsuranceViewModel.startHyperPaySdkActivity = false

                PaymentStatusScreen(
                    checkoutId = reviewInsuranceViewModel.hyperPayPaymentId,
                    selectedPaymentMethod = selectedPaymentMethod
                ).launch()
            },
            onCancelled = {
                reviewInsuranceViewModel.startHyperPaySdkActivity = false
            }
        )

    } else if (reviewInsuranceViewModel.isChangePhoneDialogVisible) {
        policyHolderData.data?.nationalId?.let {

            ChangePhoneNumber(
                isMobileLined = false,
                errorText = null,
                nationalId = it,
                onDismissRequest = {
                    reviewInsuranceViewModel.isChangePhoneDialogVisible = false
                },
                onMobileNumberChanged = { phoneNumber ->
                    reviewInsuranceViewModel.isChangePhoneDialogVisible = false
                    reviewInsuranceViewModel.sendPaymentOTP()
                }
            )

        }
    }

    /*
    LaunchedEffect(reviewInsuranceViewModel.paymentOTPVisible){
        val time = if (reviewInsuranceViewModel.paymentOTPVisible) AppConstants.OtpDialogTimeOut
        else AppConstants.NormalTimeOut
        setInactivityTimeout(time)
    }
*/

}

fun onPaymentResult(isSuccessful: Boolean, checkoutId: String) {
    if (isSuccessful) {
        PaymentStatusScreen(checkoutId, getSelectedPaymentMethod()).launch(replaceCurrent = true)
    }
}

fun getSelectedPaymentMethod(): PaymentMethods {
    return when (reviewInsuranceViewModel.billingDetailsUIData.cardType.uppercase()) {
        PaymentMethods.SADAD.toString() -> PaymentMethods.SADAD
        PaymentMethods.VISA.toString() -> PaymentMethods.VISA
        PaymentMethods.MASTER.toString() -> PaymentMethods.MASTER
        else -> PaymentMethods.MADA
    }
}