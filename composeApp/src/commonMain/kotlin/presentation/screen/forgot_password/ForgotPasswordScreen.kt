package presentation.screen.forgot_password

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.koinScreenModel
import navigator
import org.jetbrains.compose.ui.tooling.preview.Preview
import presentation.components.CustomButton
import presentation.components.CustomOutlinedTextField
import presentation.components.CustomScaffold
import presentation.components.LogoIcon
import utils.Utils.withMaxLength
import utils.language.language_manager.LanguageManager

class ForgotPasswordScreen : Screen {

    @Composable
    override fun Content() {
        val forgotPasswordViewModel = koinScreenModel<ForgotPasswordViewModel>()
        val uiValues = forgotPasswordViewModel.uiValues.collectAsState()

        ForgotPassCompose(
            uiValues.value,
            onNationalIdChange = {
                forgotPasswordViewModel
                    .onNationalIdChange(it)
            },
            onSendEmailButtonClicked = {
                forgotPasswordViewModel
                    .sendTemporaryPassword(isByEmail = it)
            }
        )
    }
}

@Composable
fun ForgotPassCompose(
    uiValues : UiValues,
    onNationalIdChange: (String) -> Unit,
    onSendEmailButtonClicked: (isByEmail : Boolean) -> Unit,
) {
    CustomScaffold(
        showLogo = false,
        title = LanguageManager.currentStrings.forgotPassword,
        onBackPressed = { navigator?.pop() },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = it.calculateTopPadding())
                .imePadding()
        ) {
            Column(
                modifier = Modifier.widthIn(max = 400.dp).align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {

                Spacer(modifier = Modifier.height(26.dp).fillMaxWidth())

                LogoIcon(modifier = Modifier.width(150.dp))

                Spacer(modifier = Modifier.height(16.dp).fillMaxWidth())

                CustomOutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    outlinedBoxModifier = Modifier.fillMaxWidth(),
                    value = uiValues.nationalId,
                    onValueChange = withMaxLength(isNationalId = true) { nationalId ->
                        onNationalIdChange(nationalId)
                    },
                    label = LanguageManager.currentStrings.nationalidOrIqama,
                    errorText = uiValues.nationalIdError,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Number, imeAction = ImeAction.Next
                    ),
                    /*trailingIcon = if (forgotPasswordViewModel.verifyingNationalId)
                        IconType.CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        ) else null*/
                )

                Spacer(modifier = Modifier.height(16.dp).fillMaxWidth())

                Text(
                    text = LanguageManager.currentStrings.sendLink,
                    modifier = Modifier.fillMaxSize(),
                    textAlign = TextAlign.Start
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                    CustomButton(
                        loading = uiValues.verifyingNationalIdBySms,
                        progressIndicatorModifier = Modifier.size(24.dp),
                        enabled = uiValues.nationalIdError == null && !uiValues.verifyingNationalIdByEmail,
                        onClick = { onSendEmailButtonClicked(false) },
                        modifier = Modifier.padding(vertical = 8.dp).weight(1f),
                        text = LanguageManager.currentStrings.bySms
                    )

                    CustomButton(
                        loading = uiValues.verifyingNationalIdByEmail,
                        progressIndicatorModifier = Modifier.size(24.dp),
                        enabled = uiValues.nationalIdError == null && !uiValues.verifyingNationalIdBySms,
                        onClick = { onSendEmailButtonClicked(true) },
                        modifier = Modifier.padding(vertical = 8.dp).weight(1f),
                        text = LanguageManager.currentStrings.byEmail
                    )

                }
            }
        }
    }
}


@Preview
@Composable
fun Preview() {
    ForgotPassCompose(
        uiValues = UiValues(),
        onNationalIdChange = { },
        onSendEmailButtonClicked = { }
    )
}