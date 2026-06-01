package presentation.screen.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import presentation.components.CustomOutlinedTextField
import utils.AppConstants
import utils.Utils.isValidEmail
import utils.language.language_manager.LanguageManager

@Composable
fun ChangeEmailDialog(
    email: String,
    emailError: String? = null,
    onDismissRequest: () -> Unit,
    onSubmitEmail: (email: String) -> Unit
) {
    var email by remember { mutableStateOf(email) }
    var emailError: String? by remember(emailError) { mutableStateOf(emailError) }

    Dialog(onDismissRequest = { onDismissRequest() }) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp).widthIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Title
                Text(
                    text = LanguageManager.currentStrings.changeEmail,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp),
                    fontWeight = FontWeight.Bold
                )

                CustomOutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = email.isValidEmail()
                    },
                    label = LanguageManager.currentStrings.email,
                    placeholder = LanguageManager.currentStrings.email,
                    singleLine = true,
                    errorText = emailError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    outlinedBoxModifier = Modifier.fillMaxWidth()
                )

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onSubmitEmail(email)
                    },
                    enabled = emailError == null,
                    colors = AppConstants.getButtonColors()
                ) {
                    Text(
                        text = LanguageManager.currentStrings.submit,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                TextButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onDismissRequest() }
                ) {
                    Text(
                        text = LanguageManager.currentStrings.cancel,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}