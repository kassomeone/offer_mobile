package presentation.components


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import presentation.components.InActivityDetector.interactionModifier
import utils.language.language_manager.LanguageManager

@Composable
fun TOtpDialog(
    onOtpEntered: (String) -> Unit,
    onClose: () -> Unit,
    errorText: String?,
    title: String = LanguageManager.currentStrings.enterTheFourDigitOtp
) {

    Dialog(onDismissRequest = onClose) {
        TOtpDialogContent(
            title = title,
            onOtpEntered = onOtpEntered,
            onClose = onClose,
            errorText = errorText
        )
    }
}

@Composable
private fun TOtpDialogContent(
    onOtpEntered: (String) -> Unit,
    onClose: () -> Unit,
    errorText: String?,
    title: String
) {

    var oTPError by remember(errorText) { mutableStateOf(errorText) }
    var otp by remember(errorText) { mutableStateOf("") }

    Box(
        modifier = interactionModifier
            .fillMaxWidth()
            .padding(5.dp)
            .background(Color.White, shape = RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CloseHeader(onClose = onClose)
            Spacer(modifier = Modifier.height(16.dp))

            TitleSection(title)
            Spacer(modifier = Modifier.height(8.dp))

            val tOtpLength = 6
            OtpInputSection(
                otpLength = tOtpLength,
                onOtpEntered = {
                    otp = it
                    onOtpEntered(it)
                },
                errorText = oTPError,
                onOtpValueChange = {
                    otp = it

                    if (it.length != tOtpLength) {
                        oTPError = null
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))

            VerifyButton(
                enabled = otp.length == tOtpLength,
                onVerify = { onOtpEntered(otp) }
            )
        }
    }
}

@Composable
private fun VerifyButton(
    enabled: Boolean,
    onVerify: () -> Unit
) {
    CustomButton(
        onClick = onVerify,
        enabled = enabled,
        text = LanguageManager.currentStrings.verifyOtp
    )
}


@Composable
private fun CloseHeader(onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        IconButton(onClick = onClose) {
            Icon(Icons.Default.Close, contentDescription = "Close Dialog")
        }
    }
}

@Composable
private fun TitleSection(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun PhoneNumberSubtext(phoneNumber: String) {
    Text(
        text = phoneNumber,
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
        color = Color.Gray
    )
}



