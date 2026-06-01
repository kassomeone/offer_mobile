package presentation.screen.signup_screen

import ShowToast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.annotation.InternalVoyagerApi
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.internal.BackHandler
import kotlinx.coroutines.delay
import models.enums.SignUpStates
import models.enums.ToastType
import navigator
import presentation.components.CustomButton
import presentation.components.CustomOutlinedTextField
import presentation.components.CustomScaffold
import presentation.components.IconType
import presentation.components.LogoIcon
import presentation.components.TermsAndConditionsText
import utils.AppColors
import utils.AppConstants.Companion.getCheckBoxColors
import utils.Utils
import utils.Utils.passwordIcon
import utils.language.language_manager.LanguageManager


class SignUpScreen() : Screen {

    @OptIn(InternalVoyagerApi::class)
    @Composable
    override fun Content() {


        val signUpUiState: SignupViewModel = remember { SignupViewModel() }
        //val signUpUiState = getScreenModel<SignupViewModel>()


        BackHandler(enabled = true) {
            handleBackPress(signUpUiState)
        }

        LaunchedEffect(key1 = signUpUiState.timeRemaining) {
            if (
                signUpUiState.signUpStates == SignUpStates.EMAIL_OTP_VALIDATION ||
                signUpUiState.signUpStates == SignUpStates.MOBILE_OTP_VALIDATION ||
                signUpUiState.signUpStates == SignUpStates.IQAMA_OTP_VALIDATION
            ) {
                if (signUpUiState.timeRemaining > 0) {
                    delay(1000L) // 1-second delay
                    signUpUiState.timeRemaining -= 1
                }
            }
        }

        CustomScaffold(
            title = LanguageManager.currentStrings.signIn,
            onBackPressed = { handleBackPress(signUpUiState) },
            content = {
                Box(
                    Modifier.fillMaxSize()
                        .padding(top = it.calculateTopPadding(), start = 20.dp, end = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Logo
                        LogoIcon(modifier = Modifier.width(150.dp))

                        Spacer(modifier = Modifier.height(16.dp))

                        when (signUpUiState.signUpStates) {
                            SignUpStates.EMAIL_VALIDATION -> {
                                emailComposeUi(signUpUiState)
                            }

                            SignUpStates.EMAIL_OTP_VALIDATION -> {
                                emailComposeUi(signUpUiState)
                            }

                            SignUpStates.IQAMA_VALIDATION -> {
                                IqamaComposeUi(signUpUiState)
                            }

                            SignUpStates.IQAMA_OTP_VALIDATION -> {
                                IqamaComposeUi(signUpUiState)
                            }

                            SignUpStates.MOBILE_VALIDATION -> {
                                mobileComposeUi(signUpUiState)
                            }

                            SignUpStates.MOBILE_OTP_VALIDATION -> {
                                mobileComposeUi(signUpUiState)
                            }

                            SignUpStates.PASSWORD_VALIDATION -> {
                                passwordComposeUi(signUpUiState)
                            }

                            else -> {
                                ShowToast(
                                    LanguageManager.currentStrings.signUpSuccessfully,
                                    ToastType.SUCCESS
                                )
                                navigator?.pop()
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Column(Modifier.fillMaxWidth().align(Alignment.BottomCenter)) {
                        CustomButton(
                            modifier = Modifier.fillMaxWidth(),
                            text = getSignUpButtonText(signUpUiState.signUpStates),
                            loading = signUpUiState.apiInProgress,
                            onClick = {
                                if (!signUpUiState.apiInProgress)
                                    handleButtonClick(signUpUiState)
                            },
                            enabled = /*if(signUpUiState.signUpStates == SignUpStates.MOBILE_OTP_VALIDATION)*/
                                (signUpUiState.isTermsChecked) || signUpUiState.buttonEnabled
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth() // Make the Row take up the full width
                                .padding(bottom = 15.dp, top = 10.dp, start = 10.dp, end = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center // Center the content horizontally
                        ) {
                            Text(
                                text = LanguageManager.currentStrings.alreadyHaveAccount,
                                color = Color.Gray,
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = LanguageManager.currentStrings.signIn,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.AppColor,
                                modifier = Modifier.clickable { navigator?.pop() })
                        }
                    }
                }
            }
        )
    }

    private fun getSignUpButtonText(signUpStates: SignUpStates): String {

        return when (signUpStates) {
            SignUpStates.EMAIL_VALIDATION -> {
                LanguageManager.currentStrings.sendOtp
            }

            SignUpStates.EMAIL_OTP_VALIDATION -> {
                LanguageManager.currentStrings.verifyOtp
            }

            SignUpStates.IQAMA_VALIDATION -> {
                LanguageManager.currentStrings.sendOtp
            }

            SignUpStates.IQAMA_OTP_VALIDATION -> {
                LanguageManager.currentStrings.verifyOtp
            }

            SignUpStates.MOBILE_VALIDATION -> {
                LanguageManager.currentStrings.sendOtp
            }

            SignUpStates.MOBILE_OTP_VALIDATION -> {
                LanguageManager.currentStrings.verifyOtp
            }

            else -> {
                LanguageManager.currentStrings.signUp
            }
        }
    }

    private fun handleBackPress(signInViewModel: SignupViewModel) {

        when (signInViewModel.signUpStates) {
            SignUpStates.EMAIL_VALIDATION -> {
                navigator?.pop()
            }

            SignUpStates.EMAIL_OTP_VALIDATION -> {
                signInViewModel.signUpStates = SignUpStates.EMAIL_VALIDATION
            }

            SignUpStates.IQAMA_VALIDATION -> {
                signInViewModel.signUpStates = SignUpStates.EMAIL_VALIDATION
            }

            SignUpStates.IQAMA_OTP_VALIDATION -> {
                signInViewModel.signUpStates = SignUpStates.IQAMA_VALIDATION
            }

            SignUpStates.MOBILE_VALIDATION -> {
                signInViewModel.signUpStates = SignUpStates.IQAMA_VALIDATION
            }

            SignUpStates.MOBILE_OTP_VALIDATION -> {
                signInViewModel.signUpStates = SignUpStates.MOBILE_VALIDATION
            }

            else -> {
                signInViewModel.signUpStates = SignUpStates.MOBILE_VALIDATION
            }
        }

    }

    private fun handleButtonClick(signInViewModel: SignupViewModel) {
        when (signInViewModel.signUpStates) {
            SignUpStates.EMAIL_VALIDATION -> {
                signInViewModel.sendOtpToEmail()
            }

            SignUpStates.EMAIL_OTP_VALIDATION -> {
                signInViewModel.verifyEmailOTP(signInViewModel.emailOTPVerification)
            }

            SignUpStates.IQAMA_VALIDATION -> {
                signInViewModel.sendNationalIdOtp()
            }

            SignUpStates.IQAMA_OTP_VALIDATION -> {
                signInViewModel.verifyNationalIdByOtp(
                    signInViewModel.email, signInViewModel.nationalIdOTP
                )
            }

            SignUpStates.MOBILE_VALIDATION -> {
                signInViewModel.sendVerificationCodeSMS(
                    signInViewModel.email, signInViewModel.mobileNumber
                )
            }

            SignUpStates.MOBILE_OTP_VALIDATION -> {
                signInViewModel.verifySMSCodeAny(signInViewModel.email, signInViewModel.mobileOtp)
            }

            else -> {
                signInViewModel.onSignup()
            }
        }
    }

    private fun getButtonText(signInViewModel: SignupViewModel): String {
        return when (signInViewModel.signUpStates) {
            SignUpStates.EMAIL_VALIDATION -> {
                LanguageManager.currentStrings.sendOtp
            }

            SignUpStates.EMAIL_OTP_VALIDATION -> {
                LanguageManager.currentStrings.verifyOtp
            }

            SignUpStates.IQAMA_VALIDATION -> {
                LanguageManager.currentStrings.sendOtp
            }

            SignUpStates.IQAMA_OTP_VALIDATION -> {
                LanguageManager.currentStrings.verifyOtp
            }

            SignUpStates.MOBILE_VALIDATION -> {
                LanguageManager.currentStrings.sendOtp
            }

            SignUpStates.MOBILE_OTP_VALIDATION -> {
                LanguageManager.currentStrings.verifyOtp
            }

            else -> {
                LanguageManager.currentStrings.register
            }
        }
    }

    @Composable
    private fun passwordComposeUi(signInViewModel: SignupViewModel) {
        var passwordVisibility by remember { mutableStateOf(false) }
        var confirmPasswordVisibility by remember { mutableStateOf(false) }


        Spacer(modifier = Modifier.height(8.dp))

        // Password Field
        CustomOutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = signInViewModel.password,
            onValueChange = { signInViewModel.password = it },
            label = LanguageManager.currentStrings.password,
            isError = signInViewModel.passwordError != null,
            passwordVisibility = passwordVisibility,
            trailingIcon = IconType.Resource(
                click = { passwordVisibility = !passwordVisibility },
                res = passwordVisibility.passwordIcon()
            ),
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Password, imeAction = ImeAction.Next
            ),
            singleLine = true,
            errorText = signInViewModel.passwordError
        )


        Spacer(modifier = Modifier.height(8.dp))

        // Confirm Password Field
        CustomOutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = signInViewModel.confirmPassword,
            onValueChange = { signInViewModel.confirmPassword = it },
            label = LanguageManager.currentStrings.confirmPassword,
            isError = signInViewModel.confirmPasswordError != null,
            passwordVisibility = confirmPasswordVisibility,
            trailingIcon = IconType.Resource(
                click = { confirmPasswordVisibility = !confirmPasswordVisibility },
                res = confirmPasswordVisibility.passwordIcon()
            ),
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Password, imeAction = ImeAction.Done
            ),
            singleLine = true,
            errorText = signInViewModel.confirmPasswordError
        )

        Spacer(modifier = Modifier.height(16.dp))
        // Terms and Conditions Checkbox
        Row(
            verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = signInViewModel.isTermsChecked,
                onCheckedChange = { signInViewModel.isTermsChecked = it },
                colors = getCheckBoxColors()
            )

            TermsAndConditionsText(onTermsClick = {
                // Navigate to the "Terms and Conditions" screen or perform some action
                println("Terms and Conditions clicked")
            }, onPrivacyClick = {
                // Navigate to the "Privacy Policy" screen or perform some action
                println("Privacy Policy clicked")
            })
        }
    }

    @Composable
    private fun mobileComposeUi(signInViewModel: SignupViewModel) {

        Spacer(modifier = Modifier.height(8.dp))
        CustomOutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = signInViewModel.mobileNumber,
            onValueChange = { if (it.length <= 9) signInViewModel.mobileNumber = it },
            label = LanguageManager.currentStrings.mobileNoWithStar,
            isError = signInViewModel.mobileNumberError != null,
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next
            ),
            trailingIcon =
                if (signInViewModel.verifyingMobile) {
                    IconType.CircularProgressIndicator(
                        modifier = Modifier.size(24.dp), strokeWidth = 2.dp
                    )
                } else null,
            singleLine = true,
            leadingIcon = IconType.Text(text = LanguageManager.currentStrings.countryCode),
            enabled = signInViewModel.signUpStates == SignUpStates.MOBILE_VALIDATION,
            errorText = signInViewModel.mobileNumberError
        )

        LaunchedEffect(signInViewModel.mobileNumber) {
            delay(500L)
            signInViewModel.checkMobileAvailability(signInViewModel.mobileNumber)
        }

        if (signInViewModel.signUpStates == SignUpStates.MOBILE_OTP_VALIDATION) {
            Spacer(modifier = Modifier.height(8.dp))
            CustomOutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = signInViewModel.mobileOtp,
                onValueChange = { if (it.length <= 6) signInViewModel.mobileOtp = it },
                label = LanguageManager.currentStrings.enterOTP,
                isError = signInViewModel.mobileNumberError != null,
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next
                ),
                trailingIcon = getResendButton(signInViewModel),
                singleLine = true,
                errorText = signInViewModel.mobileOtpError
            )


            if (signInViewModel.timeRemaining > 0) {
                otpExpireTime(signInViewModel.timeRemaining)
            }
        }
    }

    @Composable
    private fun IqamaComposeUi(signInViewModel: SignupViewModel) {
        Spacer(modifier = Modifier.height(8.dp))
        // National ID Field
        CustomOutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = signInViewModel.nationalId,
            onValueChange = Utils.withMaxLength(isNationalId = true) {
                signInViewModel.nationalId = it
            },
            label = LanguageManager.currentStrings.nationalIdWithStar,
            isError = signInViewModel.nationalIdError != null,
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number, imeAction = ImeAction.Next
            ),
            singleLine = true,
            trailingIcon = if (signInViewModel.verifyingNationalID)
                IconType.CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                ) else null,
            enabled = signInViewModel.signUpStates == SignUpStates.IQAMA_VALIDATION,
            errorText = signInViewModel.nationalIdError
        )

        LaunchedEffect(signInViewModel.nationalId) {
            delay(500L)
            signInViewModel.verifyIqama()
        }

        if (signInViewModel.signUpStates == SignUpStates.IQAMA_OTP_VALIDATION) {
            Spacer(modifier = Modifier.height(16.dp))

            // National id otp Field
            CustomOutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = signInViewModel.nationalIdOTP,
                onValueChange = { if (it.length <= 6) signInViewModel.nationalIdOTP = it },
                label = LanguageManager.currentStrings.otp,
                isError = signInViewModel.emailOTPError != null,
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Number, imeAction = ImeAction.Next
                ),
                singleLine = true,
                trailingIcon = getResendButton(signInViewModel),
                errorText = signInViewModel.nationalIdOTPError
            )

            if (signInViewModel.timeRemaining > 0) {
                otpExpireTime(signInViewModel.timeRemaining)
            }
        }

    }

    @Composable
    private fun emailComposeUi(signInViewModel: SignupViewModel) {

        // Email Field
        CustomOutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = signInViewModel.email,
            onValueChange = { signInViewModel.email = it },
            label = LanguageManager.currentStrings.emailStar,
            isError = signInViewModel.emailError != null,
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Email, imeAction = ImeAction.Next
            ),
            trailingIcon =
                if (signInViewModel.verifyingEmail) {
                    IconType.CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else null,
            errorText = signInViewModel.emailError,
            enabled = signInViewModel.signUpStates == SignUpStates.EMAIL_VALIDATION,
        )

        //to check email availability online when user type.
        LaunchedEffect(signInViewModel.email) {
            delay(500L)
            signInViewModel.emailAvailable()
        }

        if (signInViewModel.signUpStates == SignUpStates.EMAIL_OTP_VALIDATION) {

            Spacer(modifier = Modifier.height(16.dp))

            CustomOutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = signInViewModel.emailOTPVerification,
                onValueChange = { if (it.length <= 6) signInViewModel.emailOTPVerification = it },
                label = LanguageManager.currentStrings.otp,
                isError = signInViewModel.emailOTPError != null,
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Number, imeAction = ImeAction.Next
                ),
                singleLine = true,
                trailingIcon = getResendButton(signInViewModel),
                errorText = signInViewModel.emailOTPError
            )


            if (signInViewModel.timeRemaining > 0) {
                otpExpireTime(signInViewModel.timeRemaining)
            }
        }
    }

    @Composable
    private fun getResendButton(signInViewModel: SignupViewModel): IconType {
        return IconType.CustomButton(
            enabled = signInViewModel.timeRemaining == 0,
            modifier = Modifier.padding(5.dp),
            text = LanguageManager.currentStrings.resendOTP,
            onClick = {
                when (signInViewModel.signUpStates) {
                    SignUpStates.EMAIL_OTP_VALIDATION -> {
                        signInViewModel.sendOtpToEmail()
                    }

                    SignUpStates.MOBILE_OTP_VALIDATION -> {
                        signInViewModel.sendVerificationCodeSMS(
                            signInViewModel.email, signInViewModel.mobileNumber
                        )
                    }

                    else -> {
                        signInViewModel.sendNationalIdOtp()
                    }
                }
            }
        )
    }

    @Composable
    private fun otpExpireTime(timeRemaining: Int) {
        Text(
            modifier = Modifier.padding(10.dp),
            text = "${LanguageManager.currentStrings.timeRemaining} ${timeRemaining / 60}:${
                (timeRemaining % 60).toString().padStart(2, '0')
            }",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Red
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}