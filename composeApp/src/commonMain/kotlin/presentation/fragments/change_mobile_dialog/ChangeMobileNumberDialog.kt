package presentation.fragments.change_mobile_dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import presentation.components.CustomButton
import presentation.components.CustomOutlinedTextField
import presentation.components.IconType
import presentation.components.InActivityDetector
import presentation.components.OtpInputSection
import utils.AppConstants
import utils.Utils.isValidMobile
import utils.Utils.isValidNationalId
import utils.Utils.withMaxLength
import utils.language.language_manager.LanguageManager
import utils.language.languages.EnglishStrings.countryCode


@Composable
fun ChangePhoneNumber(
    isFromLogin: Boolean = false,
    nationalId: String,
    isMobileLined: Boolean = true,
    onDismissRequest: () -> Unit,
    errorText: String?,
    onMobileNumberChanged: (phoneNumber: String) -> Unit
) {
    val changePhoneNumberViewModel = remember { ChangePhoneNumberViewModel() }

    var nationalId by remember { mutableStateOf(nationalId) }
    var nationalIdError: String? by remember { mutableStateOf(null) }

    var phoneNumber by remember { mutableStateOf("") }
    var phoneNumberError: String? by remember { mutableStateOf(null) }

    val isSaveEnabled = phoneNumberError == null && nationalIdError == null

    var timeRemaining by remember { mutableStateOf(0) } // Timer in seconds (3 minutes)
    val resendEnabled = timeRemaining == 0

    LaunchedEffect(key1 = timeRemaining) {
        if (timeRemaining > 0) {
            delay(1000L) // 1-second delay
            timeRemaining -= 1
        }
    }

    Dialog(onDismissRequest = { onDismissRequest() }) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = InActivityDetector.interactionModifier.padding(0.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp).widthIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val title = if (isMobileLined) LanguageManager.currentStrings.changePhone
                else LanguageManager.currentStrings.updateMobile

                // Title
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp).align(Alignment.CenterHorizontally),
                    fontWeight = FontWeight.Bold
                )

                if (isFromLogin) {
                    Text(
                        text = LanguageManager.currentStrings.pleaseEnterYourNationalIdAndTheMobileNoLinkedToIt,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                            .align(Alignment.CenterHorizontally),
                        textAlign = TextAlign.Center
                    )
                }

                if (!isMobileLined) {
                    Text(
                        text = LanguageManager.currentStrings.mobileNotLinkedWithYourNationalId,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp),
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isFromLogin) {
                    CustomOutlinedTextField(
                        value = nationalId,
                        onValueChange = withMaxLength(isNationalId = true) {
                            nationalId = it.filter { it2 -> it2.isDigit() }
                            nationalIdError = nationalId.isValidNationalId()
                        },
                        label = LanguageManager.currentStrings.nationalId,
                        placeholder = LanguageManager.currentStrings.nationalId,
                        singleLine = true,
                        enabled = !changePhoneNumberViewModel.otpSent,
                        errorText = nationalIdError,
                        isError = nationalIdError != null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        outlinedBoxModifier = Modifier.fillMaxWidth()
                    )
                }


                CustomOutlinedTextField(
                    value = phoneNumber,
                    onValueChange = withMaxLength { it: String ->
                        phoneNumber = it.filter { it2 -> it2.isDigit() }
                        phoneNumberError = phoneNumber.isValidMobile()
                    },
                    leadingIcon = IconType.Text(text = countryCode),
                    label = LanguageManager.currentStrings.mobileNoWithStar,
                    placeholder = AppConstants.MOBILE_PLACEHOLDER,
                    singleLine = true,
                    enabled = !changePhoneNumberViewModel.otpSent,
                    errorText = phoneNumberError,
                    isError = phoneNumberError != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    outlinedBoxModifier = Modifier.fillMaxWidth()
                )

                if (!changePhoneNumberViewModel.otpSent) {
                    CustomButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            phoneNumberError = phoneNumber.isValidMobile()
                            nationalIdError = nationalId.isValidNationalId()

                            if (phoneNumberError == null && nationalIdError == null) {
                                changePhoneNumberViewModel.sendVerificationEmail(
                                    phoneNumber = phoneNumber,
                                    nationalId = nationalId,
                                    onSuccess = { time, lastTwoDigitMob ->
                                        time?.let { timeRemaining = it }
                                        changePhoneNumberViewModel.otpSent = true
                                    },
                                    onError = {}
                                )
                            }

                        },
                        loading = changePhoneNumberViewModel.apiCallInProgress,
                        enabled = isSaveEnabled,
                        text = LanguageManager.currentStrings.sendOtp
                    )
                } else {
                    Column(
                        modifier = Modifier,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        OtpInputSection(
                            onOtpEntered = {
                                changePhoneNumberViewModel.verifyOtp(
                                    mobile = phoneNumber,
                                    nationalId = nationalId,
                                    otp = it,
                                    onSuccess = { onMobileNumberChanged(phoneNumber) },
                                    onError = {}
                                )
                            },
                            errorText = errorText
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Timer Text
                        Text(
                            text = "${LanguageManager.currentStrings.timeRemaining}: ${timeRemaining / 60}:${
                                (timeRemaining % 60).toString().padStart(2, '0')
                            }",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Resend Button
                        CustomButton(
                            onClick = {
                                changePhoneNumberViewModel.sendVerificationEmail(
                                    phoneNumber = phoneNumber,
                                    nationalId = nationalId,
                                    onSuccess = { time, lastTwoDigitMob ->
                                        time?.let { timeRemaining = it }
                                        changePhoneNumberViewModel.otpSent = true
                                    },
                                    onError = {}
                                )
                            },
                            loading = changePhoneNumberViewModel.apiCallInProgress,
                            text = LanguageManager.currentStrings.resendOTP,
                            enabled = resendEnabled
                        )
                    }
                }



                TextButton(
                    onClick = { onDismissRequest() },
                    modifier = Modifier.fillMaxWidth().align(Alignment.End),
                ) {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        text = LanguageManager.currentStrings.cancel,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

        }
    }
}