package presentation.fragments.added_policy_holders.policyHolderDialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import isClient
import kotlinx.coroutines.delay
import models.InsuranceTypeCodeModel
import presentation.components.CustomButton
import presentation.components.CustomOutlinedTextField
import presentation.components.IconType
import presentation.components.InActivityDetector
import presentation.components.OtpInputSection
import presentation.components.UiStates
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import utils.GlobalDeviceInfo.isMobile
import utils.LogInManager
import utils.Utils
import utils.Utils.conditionalFillMaxWidth
import utils.Utils.isValidIBAN
import utils.Utils.isValidMobile
import utils.Utils.isValidNationalId
import utils.Utils.withMaxLength
import utils.language.language_manager.LanguageManager

@Composable
fun AddPolicyHolderDialog(
    code: String?,
    isNationalIdEditable: Boolean = true,
    nationalId: String = "",
    onDismiss: () -> Unit,
    onPolicyHolderAdded: (String) -> Unit,
    dobMonth: InsuranceTypeCodeModel?,
    dobYear: InsuranceTypeCodeModel?
) {

    val viewModel = remember { DialogViewModel() }
    val otpState by viewModel.otpUiState.collectAsState()

    var nationalId by remember { mutableStateOf(nationalId) }

    var mobile by remember { mutableStateOf("") }
    var mobileNumberError by remember { mutableStateOf<String?>(null) }

    val oldIban = LogInManager.getLoggedInUser()?.user?.userProfile?.iban

    var iban by remember { mutableStateOf(oldIban?.replace("SA","") ?: "") }
    var ibanError by remember { mutableStateOf<String?>(null) }
    var billingIbanVerified by remember { mutableStateOf(false) }


    var otpErrorValue: String? by remember { mutableStateOf(null) }

    var timeRemaining by remember { mutableStateOf(0) } // in seconds
    val resendEnabled = timeRemaining == 0

    LaunchedEffect(viewModel.isOtpSent) {
        if (viewModel.isOtpSent && !viewModel.isOtpVerified) {
            while (timeRemaining > 0) {
                delay(1000)
                timeRemaining--
            }
        }
    }

    LaunchedEffect(mobile , iban) {
        delay(100L)
        mobileNumberError = mobile.isValidMobile()
        ibanError = iban.isValidIBAN()
    }

    LaunchedEffect(ibanError, iban) {

        val ibanEnabled = Utils.getSettings()?.ibanCheckEnable == true
        if (ibanEnabled) {

            billingIbanVerified = if (ibanError != null)
                false else billingIbanVerified


            if (ibanError == null && iban.isNotEmpty()) {
                viewModel.verifyIban(
                    refNo = policyHolderData.data?.referenceNo.toString(),
                    billingIban = iban,
                    onSuccess = { isValid ->
                        if (isValid && isClient) {
                            Utils.saveInUserProfile(iban)
                        }

                        billingIbanVerified = isValid
                        ibanError =
                            if (isValid) null
                            else LanguageManager.currentStrings.ibanDoesNotBelongToPolicyHolder
                    },
                    onError = {}
                )
            }
        }

    }

    AlertDialog(
        modifier = InActivityDetector.interactionModifier.width(if (isMobile) 300.dp else 200.dp),
        onDismissRequest = onDismiss,
        confirmButton = {},
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = LanguageManager.currentStrings.addPolicyHolder,
                    fontSize = 20.sp
                )

                IconButton(onClick = { onDismiss() }) {
                    Icon(Icons.Default.Close, contentDescription = "Close Dialog")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CustomOutlinedTextField(
                    value = nationalId,
                    onValueChange = withMaxLength(isNationalId = true) { it ->
                        nationalId = it
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    enabled = if (viewModel.isOtpSent || code == "nationalid.not.added.mobile") false
                    else isNationalIdEditable,
                    label = LanguageManager.currentStrings.nationalIdWithStar,
                    singleLine = true,
                    errorText = viewModel.otpError,
                    modifier = Modifier.fillMaxWidth()
                )

                if (code == "nationalid.not.added.mobile") {
                    CustomOutlinedTextField(
                        value = mobile,
                        enabled = !viewModel.isOtpSent,
                        onValueChange = {
                            if (it.length <= 9)
                                mobile = it
                        },
                        leadingIcon = IconType.Text(text = LanguageManager.currentStrings.countryCode),
                        isError = mobileNumberError != null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        //placeholder = { Text(LanguageManager.currentStrings.MOBILE_PLACEHOLDER) },
                        label = LanguageManager.currentStrings.mobile,
                        singleLine = true,
                        errorText = mobileNumberError,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                val ibanLeadingIcon = if (viewModel.verifyingIBAN)
                    IconType.CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                else if (billingIbanVerified)
                    IconType.Vector(icon = Icons.Default.Check)
                else null

                CustomOutlinedTextField(
                    enabled = !viewModel.isOtpSent,
                    value = iban,
                    onValueChange = withMaxLength(22) {
                        iban = it
                    },
                    leadingIcon = IconType.Text(text = "SA"),
                    trailingIcon = ibanLeadingIcon,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    errorText = ibanError,
                    label = LanguageManager.currentStrings.iBANNumber,
                    modifier = Modifier,
                    outlinedBoxModifier = Modifier.fillMaxWidth(),
                )

                CustomButton(
                    onClick = {
                        if (otpState.apiStatus != UiStates.Loading) {
                            viewModel.sendAbsherOtpForAddPolicyholder(
                                customerID = nationalId,
                                dobMonth = dobMonth?.code.toString().padStart(2, '0'),
                                dobYear = dobYear?.description?.en?.padStart(2, '0'),
                                mobile = mobile,
                                onOtpSent = { timeRemaining = it }
                            )
                        }
                    },
                    loading = otpState.apiStatus == UiStates.Loading,
                    text = LanguageManager.currentStrings.sendOtp,
                    enabled = ibanError == null && if (code == "nationalid.not.added.mobile" && !viewModel.isOtpSent) mobileNumberError == null
                    else if (viewModel.isOtpSent) resendEnabled
                    else nationalId.isValidNationalId() == null,
                    modifier = Modifier.conditionalFillMaxWidth(isMobile).align(Alignment.End)
                )



                if (viewModel.isOtpSent) {
                    OtpInputSection(
                        onOtpEntered = { otp ->
                            viewModel.validateOtpForAddPolicyholder(
                                nationalId = nationalId,
                                otp = otp,
                                otpReference =
                                    viewModel.otpResponse.otpReference ?: "",
                                onSuccess = {
                                    it.registeredUser?.let {
                                        viewModel.registeredUser = false
                                    }
                                    viewModel.isOtpVerified = true
                                    otpErrorValue = null

                                    val callApi = !isClient || viewModel.registeredUser


                                    if (callApi) {
                                        viewModel.addPolicyHolder(
                                            iban = iban,
                                            nationalId = nationalId,
                                            mobile = mobile,
                                            userRegistered = viewModel.registeredUser,
                                            onSuccess = {
                                                viewModel.onDispose()
                                                onPolicyHolderAdded(iban)
                                            }
                                        )
                                    }
                                },
                                onError = {
                                    viewModel.isOtpVerified = false
                                    otpErrorValue =
                                        LanguageManager.currentStrings.otpVerificationFailed
                                }
                            )
                        },
                        errorText = otpErrorValue,
                        enabled = !viewModel.isOtpVerified
                    )

                    if (!viewModel.isOtpVerified) {
                        Text(
                            text = "${LanguageManager.currentStrings.timeRemaining}: ${timeRemaining / 60}:${
                                (timeRemaining % 60).toString().padStart(2, '0')
                            }",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 8.dp)
                                .align(Alignment.CenterHorizontally)
                        )
                    }


                }

                if (viewModel.isOtpVerified && isClient && !viewModel.registeredUser) {

                    CustomOutlinedTextField(
                        value = mobile,
                        enabled = !viewModel.isOtpSent,
                        onValueChange = withMaxLength(9) {
                            mobile = it
                        },
                        leadingIcon = IconType.Text(text = LanguageManager.currentStrings.countryCode),
                        isError = mobileNumberError != null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        //placeholder = { Text(LanguageManager.currentStrings.MOBILE_PLACEHOLDER) },
                        label = LanguageManager.currentStrings.mobile,
                        singleLine = true,
                        errorText = mobileNumberError,
                        modifier = Modifier.fillMaxWidth()
                    )


                    CustomButton(
                        text = LanguageManager.currentStrings.addPolicyHolder,
                        onClick = {
                            viewModel.addPolicyHolder(
                                iban = iban,
                                nationalId = nationalId,
                                mobile = mobile,
                                userRegistered = viewModel.registeredUser,
                                onSuccess = {
                                    onPolicyHolderAdded(iban)
                                    onDismiss()
                                },
                                onError = {}
                            )
                        },
                        enabled = if (isClient && !viewModel.registeredUser) {
                            mobileNumberError == null
                        } else true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    )

}
