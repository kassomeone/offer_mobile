package presentation.screen.login

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.koinScreenModel
import globalCoroutineScope
import isLoading
import kotlinx.coroutines.launch
import models.LoginResponse
import models.enums.OtpMethod
import models.enums.OtpType
import navigator
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.ic_baseline_lock_24
import offer.composeapp.generated.resources.ic_change_language
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import presentation.components.CustomButton
import presentation.components.CustomOutlinedTextField
import presentation.components.CustomScaffold
import presentation.components.IconType
import presentation.components.LogoIcon
import presentation.components.OtpDialog
import presentation.components.TOtpDialog
import presentation.fragments.change_mobile_dialog.ChangePhoneNumber
import presentation.screen.bioMatricAuth.BioMatricAuth
import presentation.screen.forgot_password.ForgotPasswordScreen
import presentation.screen.home_screen.HomeScreen
import presentation.screen.login.otp_for_absher_and_mobile.OtpDialogForAbsherAndMobile
import presentation.screen.signup_screen.RegistrationScreen
import showSuccessMessage
import utils.AppColors
import utils.AppConstants
import utils.LogInManager
import utils.Utils
import utils.Utils.getOnlyDigits
import utils.Utils.handleLoginSuccess
import utils.Utils.isValidNationalId
import utils.Utils.launch
import utils.Utils.openInWebView
import utils.Utils.passwordIcon
import utils.Utils.validateConfirmPassword
import utils.Utils.validatePassword
import utils.language.language_manager.LanguageManager

// Data classes for UI state and API request/response
data class LoginUiState(val apiStatus: SignInState = SignInState.None)


private lateinit var loginInViewModel: LoginInViewModel
lateinit var uiSignInState: LoginUiState


class LoginScreen : Screen {

    @Composable
    override fun Content() {
        loginInViewModel = koinScreenModel<LoginInViewModel>()
        uiSignInState = loginInViewModel.uiSignInState.collectAsState().value

        var otpResponse by remember { mutableStateOf(LoginResponse()) }

        CustomScaffold(
            showLogo = false,
            title = LanguageManager.currentStrings.signIn,
            onBackPressed = {
                when (loginInViewModel.signUpStates) {
                    UiStates.OTP_VALIDATION -> loginInViewModel.signUpStates = UiStates.AUTH
                    else -> navigator?.pop()
                }
            },
            content = {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .padding(
                            top = it.calculateTopPadding(),
                            start = 20.dp,
                            end = 20.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    LoginCompose()

                    if (loginInViewModel.signUpStates == UiStates.OTP_VALIDATION) {
                        OtpDialogCompose(otpResponse)
                    }

                    if (loginInViewModel.isChangePhoneDialogVisible) {
                        ChangePhoneNumber(
                            isFromLogin = true,
                            errorText = null,
                            nationalId = "",
                            onDismissRequest = {
                                loginInViewModel.isChangePhoneDialogVisible = false
                            },
                            onMobileNumberChanged = { _ ->
                                loginInViewModel.isChangePhoneDialogVisible = false
                                globalCoroutineScope.launch {
                                    showSuccessMessage(LanguageManager.currentStrings.phoneNumberChangedSuccessfully)
                                }
                            }
                        )
                    }

                    HandleSignInState(uiSignInState.apiStatus) { newOtpResponse ->
                        otpResponse = newOtpResponse
                    }
                }
            }
        )
    }

    // --- OTP Dialog ---
    @Composable
    private fun OtpDialogCompose(loginResponse: LoginResponse) {
        when(loginInViewModel.otpType){
            OtpType.MOBILE -> {
                OtpDialog(
                    phoneNumber = "+966 *** *** **${loginResponse.lastTwoDigitMob}",
                    onOtpEntered = { loginInViewModel.verifyOtp(it, loginResponse.otpType) },
                    onResendOtp = { loginInViewModel.sendOTP() },
                    onClose = {
                        if (loginInViewModel.signUpStates == UiStates.CHANGE_PASSWORD)
                            navigator?.pop()
                        else
                            loginInViewModel.signUpStates = UiStates.AUTH
                    },
                    timeRemaining = loginResponse.otpExpiryInSec,
                    errorText = loginInViewModel.OTP_Error
                )
            }

            OtpType.TOTP -> {
                TOtpDialog(
                    onOtpEntered = { loginInViewModel.verifyOtp(it, "mobile") },
                    onClose = { loginInViewModel.signUpStates = UiStates.AUTH },
                    errorText = loginInViewModel.OTP_Error,
                    title = LanguageManager.currentStrings.totpDialogTitle,
                )
            }

            else -> {
                OtpDialogForAbsherAndMobile(
                    phoneNumber = loginResponse.lastTwoDigitMob,
                    absherOtpVerified = loginInViewModel.absherOtpVerified,
                    nationalId = loginInViewModel.nationalId,
                    onOtpEntered = { otp ->
                        loginInViewModel.verifyOtp(otp, loginResponse.otpType)
                    },
                    onResendOtp = { loginInViewModel.sendOTP() },
                    onClose = {
                        loginInViewModel.absherOtpVerified = false
                        loginInViewModel.OTP_Error = null
                        loginInViewModel.signUpStates = UiStates.AUTH
                    },
                    absherOtpTimeRemaining = loginResponse.otpExpiryInSec,
                )
            }
        }

    }

    @Preview
    @Composable
    fun LoginPreview(){
        // Initialize the lateinit properties to avoid UninitializedPropertyAccessException in Preview
        loginInViewModel = LoginInViewModel()
        uiSignInState = LoginUiState()
        LoginCompose()
    }

    // --- Login Section ---
    @Composable
    private fun LoginCompose() {
        var passwordVisibility by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier.widthIn(max = 400.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LanguageText()

            LogoIcon(
                modifier = Modifier.width(150.dp),
                onClick = { HomeScreen().launch(replaceCurrent = true) }
            )

            Spacer(Modifier.height(20.dp))

            // Username / Email
            CustomOutlinedTextField(
                outlinedBoxModifier = Modifier.fillMaxWidth(),
                value = loginInViewModel.nationalId,
                onValueChange = Utils.withMaxLength {
                    loginInViewModel.nationalId = it.getOnlyDigits()
                    loginInViewModel.nationalIdError = it.isValidNationalId()
                },
                enabled = loginInViewModel.signUpStates != UiStates.CHANGE_PASSWORD,
                isError = loginInViewModel.nationalIdError != null,
                label = LanguageManager.currentStrings.nationalidOrIqama,
                leadingIcon = IconType.Vector(Icons.Default.Person),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                errorText = loginInViewModel.nationalIdError
            )

            // Password
            CustomOutlinedTextField(
                outlinedBoxModifier = Modifier.fillMaxWidth(),
                value = loginInViewModel.password,
                onValueChange = {
                    loginInViewModel.password = it
                    loginInViewModel.passwordError = loginInViewModel.isPasswordNotEmpty(it)
                },
                enabled = loginInViewModel.signUpStates != UiStates.CHANGE_PASSWORD,
                isError = loginInViewModel.passwordError != null,
                label = LanguageManager.currentStrings.password,
                leadingIcon = IconType.Resource(Res.drawable.ic_baseline_lock_24),
                trailingIcon = IconType.Resource(
                    res = passwordVisibility.passwordIcon(),
                    click = { passwordVisibility = !passwordVisibility }
                ),
                passwordVisibility = passwordVisibility,
                errorText = loginInViewModel.passwordError
            )

            when (loginInViewModel.signUpStates) {
                UiStates.CHANGE_PASSWORD -> ChangePasswordCompose(loginInViewModel)
                else -> ForgotPasswordSection()
            }

            CustomButton(
                text = if (loginInViewModel.signUpStates == UiStates.CHANGE_PASSWORD)
                    LanguageManager.currentStrings.updatePassword
                else LanguageManager.currentStrings.login,
                onClick = {
                    if (loginInViewModel.signUpStates == UiStates.CHANGE_PASSWORD)
                        loginInViewModel.changePassword()
                    else
                        loginInViewModel.sendOTP()
                },
                modifier = Modifier.fillMaxWidth()
            )

            CustomButton(
                text = LanguageManager.currentStrings.loginWithTOTP,
                onClick = { loginInViewModel.sendOTP(OtpMethod.TOTP) },
                modifier = Modifier.fillMaxWidth()
            )


            FingerprintSection(
                onAuthSuccess = {
                    val oldUser = LogInManager.getLoggedInUser()
                    oldUser?.let { handleLoginSuccess(it) }
                    //HomeScreen().launch(replaceCurrent = true)
                    navigator?.pop()
                },
                onAuthError = { _ -> },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            Text(
                modifier = Modifier.clickable {
                    loginInViewModel.isChangePhoneDialogVisible = true
                },
                text = LanguageManager.currentStrings.changeMobileNumber,
                color = AppColors.AppColor,
                style = TextStyle(
                    color = AppColors.AppColor,
                    fontWeight = FontWeight.Normal,
                    textDecoration = TextDecoration.Underline
                )
            )

            if (loginInViewModel.signUpStates != UiStates.CHANGE_PASSWORD) {
                CreateAccountSection()
            }

            Text(
                modifier = Modifier.clickable {
                    AppConstants.CONTACT_US.openInWebView(
                        title = LanguageManager.currentStrings.contactUs
                    )
                },
                text = LanguageManager.currentStrings.contactUs,
                color = AppColors.AppColor,
                style = TextStyle(
                    color = AppColors.AppColor,
                    fontWeight = FontWeight.Normal,
                    textDecoration = TextDecoration.Underline
                )
            )
        }
    }

    @Composable
    fun ColumnScope.LanguageText() {

        val title = if (LanguageManager.isEnglishLanguage())
            "العربية"
        else
            "English"


        TextButton(
            modifier = Modifier
                .align(Alignment.End),
            onClick = {
                val selection = if (LanguageManager.isEnglishLanguage()) 1
                else 2

                Utils.changeLanguage(selection)
            }
        ) {
            Icon(
                tint = AppColors.AppColor,
                painter = painterResource(Res.drawable.ic_change_language),
                contentDescription = "",
                modifier = Modifier.size(24.dp).padding(4.dp)
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AppColors.AppColor,
                    fontWeight = FontWeight.Bold
                )
            )

        }
    }


    // --- Forgot Password ---
    @Composable
    private fun ForgotPasswordSection() {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TextButton(
                onClick = { ForgotPasswordScreen().launch() }
            ) {
                Text(
                    text = LanguageManager.currentStrings.forgotPassword,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = AppColors.textColor,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }


    // --- Create Account ---
    @Composable
    private fun CreateAccountSection() {
        Spacer(Modifier.height(8.dp))
        Row {
            Text(
                text = LanguageManager.currentStrings.doNotHaveAccount,
                color = Color.Gray
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = LanguageManager.currentStrings.signUp,
                fontWeight = FontWeight.Bold,
                color = AppColors.AppColor,
                modifier = Modifier.clickable { RegistrationScreen().launch() }
            )
        }
    }

    // --- Change Password Section ---
    @Composable
    private fun ChangePasswordCompose(loginInViewModel: LoginInViewModel) {
        var newPasswordVisibility by remember { mutableStateOf(false) }
        var confirmPasswordVisibility by remember { mutableStateOf(false) }

        Spacer(Modifier.height(16.dp))

        CustomOutlinedTextField(
            value = loginInViewModel.newPassword,
            onValueChange = {
                loginInViewModel.newPassword = it
                val (_, error) = validatePassword(it)
                loginInViewModel.newPasswordError = error
            },
            label = LanguageManager.currentStrings.newPassword,
            leadingIcon = IconType.Resource(Res.drawable.ic_baseline_lock_24),
            trailingIcon = IconType.Resource(
                res = newPasswordVisibility.passwordIcon(),
                click = { newPasswordVisibility = !newPasswordVisibility }
            ),
            passwordVisibility = newPasswordVisibility,
            isError = loginInViewModel.newPasswordError != null,
            errorText = loginInViewModel.newPasswordError
        )

        Spacer(Modifier.height(16.dp))

        CustomOutlinedTextField(
            value = loginInViewModel.confirmPassword,
            onValueChange = {
                loginInViewModel.confirmPassword = it
                val (_, error) = validateConfirmPassword(
                    loginInViewModel.newPassword,
                    loginInViewModel.confirmPassword
                )
                loginInViewModel.confirmPasswordError = error
            },
            label = LanguageManager.currentStrings.confirmPassword,
            leadingIcon = IconType.Resource(Res.drawable.ic_baseline_lock_24),
            trailingIcon = IconType.Resource(
                res = confirmPasswordVisibility.passwordIcon(),
                click = { confirmPasswordVisibility = !confirmPasswordVisibility }
            ),
            passwordVisibility = confirmPasswordVisibility,
            isError = loginInViewModel.confirmPasswordError != null,
            errorText = loginInViewModel.confirmPasswordError
        )
    }

    // --- Handle API States ---
    @Composable
    private fun HandleSignInState(state: SignInState, updateOtpResponse: (LoginResponse) -> Unit) {
        when (state) {
            is SignInState.None -> Unit
            is SignInState.Loading -> isLoading = true
            is SignInState.OtpSent -> {
                isLoading = false
                updateOtpResponse(state.response)
            }

            is SignInState.OtpVerified -> {
                isLoading = false
                handleLoginSuccess(state.response)

                if (Utils.isBioMatricEnabled() || !Utils.isBioMatricAvailable()) {
                    navigator?.pop()
                   // HomeScreen().launch(replaceAll = true)
                } else {
                    BioMatricAuth().launch(replaceCurrent = true)
                }
            }

            is SignInState.AbsherOtpVerified -> {
                isLoading = false
                loginInViewModel.absherOtpVerified = true
                updateOtpResponse(state.response)
            }

            is SignInState.PasswordChanged -> {
                isLoading = false
                navigator?.pop()
            }

            is SignInState.Error -> {
                isLoading = false

            }
        }
    }
}