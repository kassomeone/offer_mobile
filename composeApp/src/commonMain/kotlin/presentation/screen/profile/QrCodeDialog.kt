package presentation.screen.profile


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import camera_view.toImageBitmap
import presentation.components.CustomButton
import presentation.components.CustomOutlinedTextField
import utils.Utils
import utils.Utils.base64ToByteArray
import utils.language.language_manager.LanguageManager


@Preview
@Composable
fun QrCodeDialogPreview() {
    QrCodeDialog()
}

@Composable
fun QrCodeDialog(
    otpError: String? = null,
    otpVerificationResponse: OtpVerification = OtpVerification(),
    onDismissRequest: () -> Unit = {},
    onConfirm: (String) -> Unit = {},
) {

    var otpValues by remember { mutableStateOf("") }
    var otpError by remember(otpError) { mutableStateOf(otpError) }
    val qrCodeUrl = remember(otpVerificationResponse.qrCode) {
        base64ToByteArray(otpVerificationResponse.qrCode)?.toImageBitmap()
    }

    Dialog(onDismissRequest = onDismissRequest) {

        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background, shape = RoundedCornerShape(16.dp))
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Text(
                text = LanguageManager.currentStrings.qrCodeGuideText,
                style = MaterialTheme.typography.bodyLarge
            )

            qrCodeUrl?.let {
                Image(
                    modifier = Modifier.size(220.dp),
                    bitmap = it,
                    contentScale = ContentScale.Crop,
                    contentDescription = ""
                )
            }

            Text(text = "${LanguageManager.currentStrings.secret} : ${otpVerificationResponse.secret}")

            CustomOutlinedTextField(
                value = otpValues,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                onValueChange = Utils.withMaxLength(6) {
                    otpError = null
                    otpValues = it
                },
                label = LanguageManager.currentStrings.enter6DigitCode,
                errorText = otpError
            )

            Row(modifier = Modifier.align(Alignment.End)) {

                CustomButton(
                    modifier = Modifier,
                    text = LanguageManager.currentStrings.cancel,
                    onClick = { onDismissRequest() }
                )

                Spacer(modifier = Modifier.width(10.dp))

                CustomButton(
                    modifier = Modifier,
                    text = LanguageManager.currentStrings.ok,
                    onClick = { onConfirm(otpValues) }
                )

            }

        }

    }
}
