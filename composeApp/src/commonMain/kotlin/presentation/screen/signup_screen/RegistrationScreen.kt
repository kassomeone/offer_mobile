package presentation.screen.signup_screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.koinScreenModel
import kotlinx.coroutines.launch
import navigator
import presentation.components.CustomButton
import presentation.components.CustomOutlinedTextField
import presentation.components.CustomScaffold
import presentation.components.IconType
import presentation.components.LogoIcon
import presentation.components.OtpDialog
import presentation.components.TermsAndConditionsText
import presentation.screen.bioMatricAuth.BioMatricAuth
import presentation.screen.home_screen.HomeScreen
import showSuccessMessage
import utils.AppConstants
import utils.AppConstants.Companion.PRIVACY_POLICY_URL
import utils.AppConstants.Companion.TERMS_AND_CONDITIONS_URL
import utils.Utils
import utils.Utils.launch
import utils.Utils.openInWebView
import utils.Utils.passwordIcon
import utils.language.language_manager.LanguageManager


class RegistrationScreen() : Screen {

    @Composable
    override fun Content() {
        val viewModel: RegistrationViewModel = koinScreenModel<RegistrationViewModel>()
        val state = viewModel.state
        val scope = rememberCoroutineScope()

        CustomScaffold(
            onBackPressed = { navigator?.pop() },
            showLogo = false,
            title = LanguageManager.currentStrings.register,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        top = it.calculateTopPadding(),
                        bottom = WindowInsets.navigationBars.asPaddingValues()
                            .calculateBottomPadding() + 10.dp,
                        start = 24.dp,
                        end = 24.dp
                    ).imePadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Column(
                    modifier = Modifier.widthIn(max = 500.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {

                    LogoIcon(
                        modifier = Modifier.width(150.dp).align(Alignment.CenterHorizontally),
                        onClick = { HomeScreen().launch() }
                    )

                    // Header
                    HeaderSection()

                    // National ID Field
                    NationalIdField(
                        value = state.nationalId,
                        onValueChange = Utils.withMaxLength(isNationalId = true) { newValue ->
                            viewModel.onNationalIdChange(
                                newValue
                            )
                        },
                        error = state.nationalIdError
                    )

                    // Email Field
                    EmailField(
                        value = state.email,
                        onValueChange = viewModel::onEmailChange,
                        error = state.emailError
                    )

                    // Mobile Number Field
                    MobileNumberField(
                        value = state.mobileNumber,
                        onValueChange = Utils.withMaxLength { newValue ->
                            viewModel.onMobileNumberChange(
                                newValue
                            )
                        },
                        error = state.mobileNumberError
                    )

                    // Password Field
                    PasswordField(
                        value = state.password,
                        onValueChange = viewModel::onPasswordChange,
                        error = state.passwordError
                    )

                    // Terms and Conditions
                    TermsCheckbox(
                        isChecked = state.agreeToTerms,
                        onCheckedChange = viewModel::onTermsChange,
                        error = state.termsError
                    )

                    // Register Button
                    RegisterButton(
                        isChecked = state.agreeToTerms,
                        onClick = viewModel::register
                    )

                    // Login Link
                    LoginLink(onClick = { navigator?.pop() })


                    if (viewModel.otpDialog) {
                        OtpDialog(
                            phoneNumber = "${LanguageManager.currentStrings.nationalId} : ${state.nationalId}",
                            onOtpEntered = { otp ->
                                viewModel.verifyOTP(otp = otp, onSuccess = {
                                    viewModel.otpDialog = false
                                    scope.launch {
                                        showSuccessMessage(
                                            LanguageManager
                                                .currentStrings.signUpSuccessfully
                                        )
                                    }
                                    //navigator.popUntil { it is HomeScreen }
                                    if (Utils.isBioMatricEnabled() || !Utils.isBioMatricAvailable()) {
                                        Utils.finishAndGoBackBehindAuth()
                                        //HomeScreen().launch(replaceCurrent = true)
                                    } else {
                                        BioMatricAuth().launch(replaceCurrent = true)
                                    }
                                })
                            },
                            onResendOtp = { viewModel.register() },
                            onClose = {
                                viewModel.otpDialog = false
                            },
                            timeRemaining = viewModel.otpResponse.remaingOtpTime,
                            errorText = ""
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderSection() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = LanguageManager.currentStrings.yourDataPrivacyIsOurPriority,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = LanguageManager.currentStrings.registerSecurelyUsingYourNationalId,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun NationalIdField(
    value: String,
    onValueChange: (String) -> Unit,
    error: String?
) {
    CustomOutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        outlinedBoxModifier = Modifier.fillMaxWidth(),
        singleLine = true,
        isError = error != null,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Next
        ),
        errorText = error,
        placeholder = LanguageManager.currentStrings.nationalIdWithStar,
        label = LanguageManager.currentStrings.nationalIdWithStar
    )
}

@Composable
private fun EmailField(
    value: String,
    onValueChange: (String) -> Unit,
    error: String?
) {
    CustomOutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        outlinedBoxModifier = Modifier.fillMaxWidth(),
        singleLine = true,
        isError = error != null,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next
        ),
        errorText = error,
        label = LanguageManager.currentStrings.email,
        placeholder = LanguageManager.currentStrings.email
    )
}

@Composable
private fun MobileNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    error: String?
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        CustomOutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            outlinedBoxModifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = error != null,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next
            ),
            errorText = error,
            label = LanguageManager.currentStrings.mobileNoWithStar,
            placeholder = LanguageManager.currentStrings.mobileNoWithStar
        )

        Text(
            text = LanguageManager.currentStrings.pleaseMakeSureThatTheMobileNumberYourEnterBelongsToYou,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    error: String?
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {

        CustomOutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            outlinedBoxModifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = error != null,
            passwordVisibility = passwordVisible,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            trailingIcon = IconType.Resource(
                res = passwordVisible.passwordIcon(),
                click = { passwordVisible = !passwordVisible }
            ),
            errorText = error,
            placeholder = LanguageManager.currentStrings.password,
            label = LanguageManager.currentStrings.password
        )

        Text(
            text = LanguageManager.currentStrings.invalidPassword,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TermsCheckbox(
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    error: String?
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isChecked,
                onCheckedChange = onCheckedChange,
                colors = AppConstants.getCheckBoxColors()
            )

            TermsAndConditionsText(onTermsClick = {
                // Navigate to the "Terms and Conditions" screen or perform some action
                println("Terms and Conditions clicked")
                //uriHandler.openUri(TERMS_AND_CONDITIONS_URL)
                TERMS_AND_CONDITIONS_URL.openInWebView(
                    title = LanguageManager.currentStrings.termsAndConditions
                )
            }, onPrivacyClick = {
                // Navigate to the "Privacy Policy" screen or perform some action
                println("Privacy Policy clicked")
                //uriHandler.openUri(PRIVACY_POLICY_URL)

                PRIVACY_POLICY_URL.openInWebView(
                    title = LanguageManager.currentStrings.privacyPolicy
                )

            })

        }

        error?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun RegisterButton(onClick: () -> Unit, isChecked: Boolean) {
    CustomButton(
        enabled = isChecked,
        onClick = onClick,
        text = LanguageManager.currentStrings.register,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shapeRadius = 8.dp
    )
}

@Composable
private fun LoginLink(onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "${LanguageManager.currentStrings.alreadyHaveAccount} ",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = LanguageManager.currentStrings.loginHere,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable(onClick = onClick)
        )
    }
}