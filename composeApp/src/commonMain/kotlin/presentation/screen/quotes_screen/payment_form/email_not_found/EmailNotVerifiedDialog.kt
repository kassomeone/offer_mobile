package presentation.screen.quotes_screen.payment_form.email_not_found

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import presentation.components.AddErrorText
import presentation.components.CustomOutlinedTextField
import presentation.components.InActivityDetector.interactionModifier
import utils.Utils.isValidEmail
import utils.language.language_manager.LanguageManager


@Composable
fun EmailNotVerifiedDialog(
    email: String = "",
    onDismissRequest: () -> Unit,
    onVerificationEmailSent: () -> Unit
) {

    val viewModel = remember { EmailNotFoundViewModel() }

    Dialog(onDismissRequest = { onDismissRequest() }) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = interactionModifier.padding(10.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                var userWantToVerify by remember { mutableStateOf(false) }
                var email by remember { mutableStateOf(email) }
                var emailError by remember { mutableStateOf<String?>(null) }

                if (userWantToVerify) {

                    // Title
                    Text(
                        text = LanguageManager.currentStrings.confirmEmail,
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
                        errorText = emailError,
                        isError = emailError != null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        label = LanguageManager.currentStrings.email,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    AddErrorText(viewModel.errorText)

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {

                        TextButton(onClick = { onDismissRequest() }) {
                            Text(
                                text = LanguageManager.currentStrings.cancel,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        TextButton(onClick = {
                            viewModel.sendVerificationEmail(
                                email,
                                onSuccess = { onVerificationEmailSent() },
                                onError = {}
                            )
                        }) {
                            Text(
                                text = LanguageManager.currentStrings.submit,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                } else {
                    // Title
                    Text(
                        text = LanguageManager.currentStrings.verifyEmail,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp),
                        fontWeight = FontWeight.Bold
                    )

                    // description
                    Text(
                        text = LanguageManager.currentStrings.pleaseVerifyYourEmailBeforePaying,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )


                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {

                        TextButton(onClick = { onDismissRequest() }) {
                            Text(
                                text = LanguageManager.currentStrings.cancel,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }


                        TextButton(onClick = { userWantToVerify = true }) {
                            Text(
                                text = LanguageManager.currentStrings.verifyEmail,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                    }

                }
            }
        }
    }
}