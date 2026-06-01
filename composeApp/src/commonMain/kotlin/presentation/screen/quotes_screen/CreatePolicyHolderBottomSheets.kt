package presentation.screen.quotes_screen

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import dropDownValues
import models.LoginResponse
import presentation.bottom_sheets.BottomSheet
import presentation.bottom_sheets.DateBottomSheet
import presentation.components.InActivityDetector.setInactivityTimeout
import presentation.components.OtpDialog
import presentation.fragments.added_policy_holders.policyHolderDialog.AddPolicyHolderDialog
import presentation.screen.city.CitySelectionDialog
import presentation.screen.city.CitySelectionViewModel
import presentation.screen.login.otp_for_absher_and_mobile.OtpDialogForAbsherAndMobile
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.client_info_form.ClientInfoViewHolder
import presentation.screen.quotes_screen.client_info_form.MultipleAddressDialog
import presentation.screen.quotes_screen.client_info_form.NationalIdNotFoundDialog
import presentation.screen.quotes_screen.client_info_form.NcdErrorDialog
import presentation.screen.quotes_screen.vehicles.missingInformation.MissingInfoDialog
import utils.AppConstants
import utils.LogInManager
import utils.Utils.handleLoginSuccess
import utils.language.language_manager.LanguageManager

@Composable
fun CreatePolicyHolderBottomSheets(clientFormViewModel: ClientInfoViewHolder) {

    val nationalId = clientFormViewModel.policyHolderUiData.nationalId

    LaunchedEffect(nationalId) {
        if (nationalId.length == 10) {
            if (LogInManager.loggedIn)
                clientFormViewModel.getSequenceList(nationalId)
        } else {
            clientFormViewModel.sequenceResponse = arrayListOf()
        }
    }

    if (clientFormViewModel.missingInfoDialogVisible){
        MissingInfoDialog(
            onDismissRequest = { clientFormViewModel.missingInfoDialogVisible = false },
            quoteViewModel = mainQuoteViewModel.vehiclesViewModel,
            onSubmitted = {
                clientFormViewModel.missingInfoDialogVisible = false
                clientFormViewModel.moveNext()
            }
        )
    }

    if (clientFormViewModel.otpDialogVisibility) {

        setInactivityTimeout(AppConstants.OtpDialogTimeOut)
        OtpDialogCompose(
            clientFormViewModel,
            clientFormViewModel.loginResponse,
            onOtpEntered = {
                if (clientFormViewModel.userAlreadyExist) {
                    clientFormViewModel.verifyLoginOtp(
                        it,
                        clientFormViewModel.loginResponse.otpType,
                        onSuccess = {
                            handleLoginSuccess(it)
                            clientFormViewModel.otpDialogVisibility = false
                            clientFormViewModel.createPolicyHolder()
                        }
                    )
                } else {
                    clientFormViewModel.verifyRegisterOTP(
                        otp = it,
                        onSuccess = {
                            handleLoginSuccess(it)
                            clientFormViewModel.otpDialogVisibility = false
                            clientFormViewModel.createPolicyHolder()
                        }
                    )
                }
            },
            onResendOtp = {
                if (clientFormViewModel.userAlreadyExist) {
                    clientFormViewModel.sendLoginOTP()
                } else {
                    clientFormViewModel.sendOtpBasedOnUserStatus()
                }
            },
            onClose = {
                clientFormViewModel.absherOtpVerified = false
                clientFormViewModel.otpError = null
                clientFormViewModel.otpDialogVisibility = false
            }
        )
    } else if (clientFormViewModel.ncdErrorDialog){
        NcdErrorDialog(
            onDismissed = { clientFormViewModel.ncdErrorDialog = false },
            message = clientFormViewModel.ncdErrorMessage,
        )
    }

    LaunchedEffect(clientFormViewModel.otpDialogVisibility){
        val time = if (clientFormViewModel.otpDialogVisibility) AppConstants.OtpDialogTimeOut
        else AppConstants.NormalTimeOut

        setInactivityTimeout(time)
    }

    if (clientFormViewModel.isSheetVisible) {

        val keyboardType = when (clientFormViewModel.selectedSheet){
            BottomSheetCaller.YEAR ,
            BottomSheetCaller.MANUFACTURING_YEAR -> KeyboardType.Number
            else -> KeyboardType.Text
        }

        BottomSheet(
            title = LanguageManager.currentStrings.selectAOption, onDismiss = {
                clientFormViewModel.isSheetVisible = false
            }, onSelected = {
                when (clientFormViewModel.selectedSheet) {
                    BottomSheetCaller.MONTH -> {
                        clientFormViewModel.policyHolderUiData =
                            clientFormViewModel.policyHolderUiData.copy(
                                dobMonth = it
                            )
                    }

                    BottomSheetCaller.YEAR -> {
                        clientFormViewModel.policyHolderUiData =
                            clientFormViewModel.policyHolderUiData.copy(
                                dobYear = it
                            )
                    }

                    BottomSheetCaller.MANUFACTURING_YEAR -> {
                        clientFormViewModel.policyHolderUiData =
                            clientFormViewModel.policyHolderUiData.copy(
                                manufactureYear = it
                            )
                    }

                    else -> {}
                }

                clientFormViewModel.isSheetVisible = false
            }, data = when (clientFormViewModel.selectedSheet) {
                BottomSheetCaller.MONTH ->
                    if (clientFormViewModel.policyHolderUiData.nationalId.startsWith("1")
                    ) dropDownValues.monthsArabic else dropDownValues.monthsEnglish

                BottomSheetCaller.YEAR ->
                    if (clientFormViewModel.policyHolderUiData.nationalId.startsWith("1")
                    ) dropDownValues.arabicYears else dropDownValues.englishYears

                else ->dropDownValues.manufactureYear
            },
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = keyboardType,
                imeAction = ImeAction.Done
            )
        )
    }

    if (clientFormViewModel.datePickerSheetVisible) {
        DateBottomSheet(
            LanguageManager.currentStrings.selectEffectiveDate,
            onDismissSheet = {
                clientFormViewModel.datePickerSheetVisible = false
            },
            onDateSelected = { it, _ ->
                clientFormViewModel.policyHolderUiData =
                    clientFormViewModel.policyHolderUiData.copy(
                        insuranceEffectiveDate = it
                    )
                clientFormViewModel.datePickerSheetVisible = false
            })
    }

    if (clientFormViewModel.addedPolicyHolderSheet) {
        AddPolicyHolderDialog(
            code = policyHolderData.code,
            isNationalIdEditable = false,
            nationalId = mainQuoteViewModel.clientFormViewModel.policyHolderUiData.nationalId,
            dobMonth = mainQuoteViewModel.clientFormViewModel.policyHolderUiData.dobMonth,
            dobYear = mainQuoteViewModel.clientFormViewModel.policyHolderUiData.dobYear,
            onDismiss = { mainQuoteViewModel.clientFormViewModel.addedPolicyHolderSheet = false },
            onPolicyHolderAdded = {
                mainQuoteViewModel.clientFormViewModel.addedPolicyHolderSheet = false
                mainQuoteViewModel.clientFormViewModel.policyHolderUiData.iban = it
                mainQuoteViewModel.clientFormViewModel.createPolicyHolder()
            }
        )
    }


    if (clientFormViewModel.nationalIdNotExistDialog) {
        NationalIdNotFoundDialog(
            mainQuoteViewModel.clientFormViewModel.policyHolderUiData.nationalId,
            onDismissRequest = {
                mainQuoteViewModel.clientFormViewModel.nationalIdNotExistDialog = false
            },
            onConfirmed = {
                mainQuoteViewModel.clientFormViewModel.nationalIdNotExistDialog = false
                mainQuoteViewModel.clientFormViewModel.addedPolicyHolderSheet = true
            }
        )
    }

    if (clientFormViewModel.addCityDialog) {
        val cityViewModel = remember { CitySelectionViewModel() }

        CitySelectionDialog(
            viewModel = cityViewModel,
            onDismiss = { clientFormViewModel.addCityDialog = false },
            onCitySelected = { city ->
                clientFormViewModel.policyHolderUiData.cityId = city.id
                clientFormViewModel.createPolicyHolder()
                clientFormViewModel.addCityDialog = false
                // You can now use the selected city in your form
                println("Selected city: ${city.cityEn} (ID: ${city.id})")
            }
        )

    } else if (clientFormViewModel.multipleCityDialog) {
        MultipleAddressDialog(
            onDismiss = { clientFormViewModel.multipleCityDialog = false },
            addresses = policyHolderData.objectData,
            onCitySelected = {
                clientFormViewModel.policyHolderUiData.selectedCity = it.city
                clientFormViewModel.createPolicyHolder()
            }
        )
    }
}

@Composable
private fun OtpDialogCompose(
    clientInfoViewHolder: ClientInfoViewHolder,
    loginResponse: LoginResponse,
    onOtpEntered: (String) -> Unit,
    onResendOtp: () -> Unit,
    onClose: () -> Unit,
) {
    if (clientInfoViewHolder.otpTypeMobile /*clientInfoViewHolder.loginResponse.otpType == "mobile" || !clientInfoViewHolder.userAlreadyExist*/) {

        val phoneNumberTitle =
            if (clientInfoViewHolder.userAlreadyExist) "+966 *** *** **${loginResponse.lastTwoDigitMob}"
            else "${LanguageManager.currentStrings.nationalId} : ${clientInfoViewHolder.policyHolderUiData.nationalId}"

        OtpDialog(
            phoneNumber = phoneNumberTitle,
            onOtpEntered = onOtpEntered,
            onResendOtp = onResendOtp,
            onClose = onClose,
            timeRemaining = loginResponse.otpExpiryInSec,
            errorText = clientInfoViewHolder.otpError
        )

    } else {

        OtpDialogForAbsherAndMobile(
            phoneNumber = loginResponse.lastTwoDigitMob,
            absherOtpVerified = clientInfoViewHolder.absherOtpVerified,
            nationalId = clientInfoViewHolder.policyHolderUiData.nationalId,
            onOtpEntered = onOtpEntered,
            onResendOtp = onResendOtp,
            onClose = onClose,
            absherOtpTimeRemaining = loginResponse.otpExpiryInSec,
            otpError = clientInfoViewHolder.otpError
        )

    }
}
