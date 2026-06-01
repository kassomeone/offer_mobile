package presentation.fragments.contact_us

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.jetbrains.compose.ui.tooling.preview.Preview
import presentation.components.CustomButton
import presentation.components.CustomOutlinedTextField
import showError
import showSuccessMessage
import utils.Utils
import utils.Utils.isValidEmail
import utils.Utils.isValidMobile
import utils.language.language_manager.LanguageManager

@Preview(
    name = "phone",
    widthDp = 360,
    heightDp = 800
)
@Composable
fun Preview() {
    ContactUsScreen()
}


@Preview(
    name = "Tablet",
    widthDp = 1280,
    heightDp = 800
)
@Composable
fun PreviewTab() {
    ContactUsScreen()
}

@Composable
fun ContactUsScreen(repository: ContactUsRepository = ContactUsRepository()) {

    var name by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }

    var email by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }

    var phone by remember { mutableStateOf("") }
    var phoneError by remember { mutableStateOf<String?>(null) }

    var subject by remember { mutableStateOf("") }
    var subjectError by remember { mutableStateOf<String?>(null) }

    var message by remember { mutableStateOf("") }
    var messageError by remember { mutableStateOf<String?>(null) }

    var loading by remember { mutableStateOf(false) }
    //var statusMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .padding(10.dp)
                .verticalScroll(rememberScrollState())
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        )
        {
            Text(
                LanguageManager.currentStrings.contactUs,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))

            CustomTextField(
                label = LanguageManager.currentStrings.name,
                value = name,
                errorValue = nameError
            ) {
                name = it
                nameError =
                    if (it.isEmpty()) LanguageManager.currentStrings.fieldIsRequired else null
            }

            CustomTextField(
                LanguageManager.currentStrings.email,
                email,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                errorValue = emailError
            ) {
                email = it
                emailError = it.isValidEmail()
            }

            CustomTextField(
                label = LanguageManager.currentStrings.mobileNumber,
                value = phone,
                errorValue = phoneError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                onChange = Utils.withMaxLength {
                    phone = it
                    phoneError = it.isValidMobile()
                }
            )

            CustomTextField(LanguageManager.currentStrings.subject, subject, subjectError) {
                subject = it
                subjectError =
                    if (it.isEmpty()) LanguageManager.currentStrings.fieldIsRequired else null
            }
            CustomTextField(
                LanguageManager.currentStrings.message,
                value = message,
                singleLine = false,
                height = 120.dp,
                errorValue = messageError
            ) {
                message = it
                messageError =
                    if (it.isEmpty()) LanguageManager.currentStrings.fieldIsRequired else null
            }

            Spacer(Modifier.height(10.dp))


            fun isButtonEnabled(): Boolean {
                return nameError == null && emailError == null && phoneError == null && subjectError == null && messageError == null
            }

            fun clearForm() {
                name = ""
                email = ""
                phone = ""
                subject = ""
                message = ""
                nameError = null
                emailError = null
                phoneError = null
                subjectError = null
                messageError = null
                //statusMessage = null
            }

            fun validateAllFields(): Boolean {
                nameError =
                    if (name.isEmpty()) LanguageManager.currentStrings.fieldIsRequired else null
                emailError = email.isValidEmail()
                phoneError = phone.isValidMobile()
                subjectError =
                    if (subject.isEmpty()) LanguageManager.currentStrings.fieldIsRequired else null
                messageError =
                    if (message.isEmpty()) LanguageManager.currentStrings.fieldIsRequired else null

                return nameError == null && emailError == null && phoneError == null &&
                        subjectError == null && messageError == null
            }

            CustomButton(
                enabled = !loading && isButtonEnabled(),
                onClick = {
                    if (validateAllFields()) {
                        loading = true
                        //statusMessage = null

                        CoroutineScope(Dispatchers.Main).launch {
                            val result = repository.submitContact(
                                ContactUsRequest(
                                    email,
                                    name,
                                    phone,
                                    message,
                                    subject,
                                    captcha = true,
                                    Active = true
                                )
                            )
                            loading = false
                            val message = result.fold(onSuccess = { it }, onFailure = {
                                it.message ?: LanguageManager.currentStrings.somethingWentWrong
                            })

                            if (result.isSuccess) {
                                showSuccessMessage(message)
                                clearForm()
                            } else {
                                showError(message)
                            }

                            /*statusMessage = result.fold(onSuccess = { it }, onFailure = {
                                it.message ?: LanguageManager.currentStrings.somethingWentWrong
                            })*/
                        }
                    }
                },
                text = if (loading) LanguageManager.currentStrings.submitting else LanguageManager.currentStrings.submit
            )
        }

        /*statusMessage?.let {
            Spacer(Modifier.height(10.dp))
            Text(it, color = Color.Green)
        }*/
    }
}


@Composable
fun CustomTextField(
    label: String,
    value: String,
    errorValue: String?,
    singleLine: Boolean = true,
    height: Dp = 60.dp,
    keyboardOptions: KeyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
    onChange: (String) -> Unit
) {
    val heightModifier =
        if (height == 60.dp) Modifier.fillMaxWidth() else Modifier.fillMaxWidth().height(height)

    CustomOutlinedTextField(
        value = value,
        errorText = errorValue,
        onValueChange = onChange,
        label = label,
        modifier = heightModifier,
        keyboardOptions = keyboardOptions,
        singleLine = singleLine
    )
}

