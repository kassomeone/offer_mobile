package presentation.components


import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import expect_actual.PlatformOtpRetriever
import kotlinx.coroutines.delay
import presentation.components.InActivityDetector.interactionModifier
import presentation.components.InActivityDetector.lastInteractionTime
import utils.AppColors
import utils.language.language_manager.LanguageManager

@Composable
fun OtpDialog(
    phoneNumber: String,
    onOtpEntered: (String) -> Unit,
    onResendOtp: () -> Unit,
    onClose: () -> Unit,
    errorText: String?,
    timeRemaining: Int = 180,
    title: String = LanguageManager.currentStrings.enterTheFourDigitOtp
) {
    var currentTimeRemaining by remember { mutableStateOf(timeRemaining) }
    val resendEnabled = currentTimeRemaining == 0

    LaunchedEffect(key1 = currentTimeRemaining) {
        if (currentTimeRemaining > 0) {
            delay(1000L)
            currentTimeRemaining -= 1
        }
    }

    Dialog(onDismissRequest = onClose) {
        OtpDialogContent(
            title = title,
            phoneNumber = phoneNumber,
            onOtpEntered = onOtpEntered,
            onResendOtp = {
                currentTimeRemaining = timeRemaining
                onResendOtp()
            },
            onClose = onClose,
            errorText = errorText,
            timeRemaining = currentTimeRemaining,
            resendEnabled = resendEnabled
        )
    }
}

@Composable
private fun OtpDialogContent(
    phoneNumber: String,
    onOtpEntered: (String) -> Unit,
    onResendOtp: () -> Unit,
    onClose: () -> Unit,
    errorText: String?,
    timeRemaining: Int,
    resendEnabled: Boolean,
    title: String
) {

    var oTPError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(errorText) {
        oTPError = errorText
    }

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

            CompositionLocalProvider(value = LocalLayoutDirection provides LayoutDirection.Ltr) {
                PhoneNumberSubtext(phoneNumber = phoneNumber)
                Spacer(modifier = Modifier.height(16.dp))
            }

            OtpInputSection(
                onOtpEntered = onOtpEntered,
                errorText = oTPError,
                onOtpValueChange = {
                    if (it.length != 4) {
                        oTPError = null
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))

            TimerSection(timeRemaining = timeRemaining)
            Spacer(modifier = Modifier.height(16.dp))

            ResendButton(
                resendEnabled = resendEnabled,
                onResendOtp = onResendOtp
            )
        }
    }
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


@Composable
fun OtpInputSection(
    otpLength: Int = 4,
    enabled: Boolean = true,
    onOtpEntered: (String) -> Unit,
    onOtpValueChange: (String) -> Unit = {},
    errorText: String?
) {
    val focusRequesters = remember { List(otpLength) { FocusRequester() } }
    var otpValues by remember { mutableStateOf(List(otpLength) { "" }) }

    LaunchedEffect(Unit) {
        delay(300) // Small delay to let the Dialog animation finish
        focusRequesters[0].requestFocus()
    }

    if (otpLength == 4){
        PlatformOtpRetriever { otp ->
            otpValues = otp.take(n = 4).map { it.toString() }

            val otp = otpValues.joinToString("")
            if (otp.length == otpLength) {
                onOtpEntered(otp)
            }
        }
    }

    CompositionLocalProvider(value = LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = interactionModifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {

            for (index in 0..<otpLength) {
                OTPTextField(
                    enabled = enabled,
                    value = otpValues[index],
                    onValueChange = { newValue ->

                        lastInteractionTime = kotlin.time.Clock.System.now().toEpochMilliseconds()

                        handleOtpValueChange(
                            otpLength = otpLength,
                            newValue = newValue,
                            index = index,
                            otpValues = otpValues,
                            onOtpValuesChange = {
                                otpValues = it
                                onOtpValueChange(it.joinToString(""))
                            },
                            onOtpEntered = onOtpEntered,
                            focusRequesters = focusRequesters
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequesters[index])
                        .padding(horizontal = 4.dp),
                    onBackspace = {
                        handleBackspace(
                            index = index,
                            otpValues = otpValues,
                            onOtpValuesChange = {
                                otpValues = it
                                onOtpValueChange(it.joinToString(""))
                            },
                            focusRequesters = focusRequesters
                        )
                    },
                    isError = errorText != null && areAllOtpValuesFilled(otpValues)
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    errorText?.let {
        if (areAllOtpValuesFilled(otpValues)) {
            AddErrorText(it)
        }
    }
}

private const val HIDDEN_CHAR = "\u200B" // Zero-width space

@Composable
fun OTPTextField(
    enabled: Boolean = true,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    onBackspace: () -> Unit
) {
    val displayValue = value.ifEmpty { HIDDEN_CHAR }
    val textFieldValue = TextFieldValue(
        text = displayValue,
        selection = TextRange(displayValue.length)
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(50.dp)
            .border(
                1.dp,
                if (isError) Color.Red else if (value.isNotEmpty()) AppColors.AppColor else Color.Gray,
                shape = RoundedCornerShape(8.dp)
            )
    ) {
        BasicTextField(
            value = textFieldValue,
            onValueChange = { newTFV ->
                val newText = newTFV.text
                if (newText.length < displayValue.length) {
                    if (value.isEmpty()) onBackspace() else onValueChange("")
                } else if (newText.length > displayValue.length) {
                    val addedChar = newText.replace(HIDDEN_CHAR, "").lastOrNull { it.isDigit() }
                    if (addedChar != null) {
                        onValueChange(addedChar.toString())
                    }
                }
            },
            enabled = enabled,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 7.dp)
                .onPreviewKeyEvent { event ->
                    if (event.key == Key.Backspace && event.type == KeyEventType.KeyDown) {
                        if (value.isEmpty()) {
                            onBackspace()
                            true
                        } else false
                    } else false
                }
                .semantics {
                    contentType = ContentType.SmsOtpCode
                },
            textStyle = TextStyle(
                fontSize = 28.sp,
                textAlign = TextAlign.Center,
                color = if (enabled) Color.Black else Color.Gray
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            visualTransformation = { text ->
                if (text.text == HIDDEN_CHAR) {
                    TransformedText(AnnotatedString(""), object : OffsetMapping {
                        override fun originalToTransformed(offset: Int): Int = 0
                        override fun transformedToOriginal(offset: Int): Int = 0
                    })
                } else VisualTransformation.None.filter(text)
            }
        )
    }
}

private fun handleOtpValueChange(
    otpLength: Int = 4,
    newValue: String,
    index: Int,
    otpValues: List<String>,
    onOtpValuesChange: (List<String>) -> Unit,
    onOtpEntered: (String) -> Unit,
    focusRequesters: List<FocusRequester>
) {
    val digitsOnly = newValue.filter { it.isDigit() }

    if (digitsOnly.isEmpty()) {
        val updatedOtp = otpValues.toMutableList().apply { this[index] = "" }
        onOtpValuesChange(updatedOtp)
        return
    }

    // Capture the digit to be placed
    val charToPlace = digitsOnly.last().toString()

    val updatedOtp = otpValues.toMutableList().apply {
        this[index] = charToPlace
    }

    // 1. Update the UI state first
    onOtpValuesChange(updatedOtp)

    // 2. Move focus immediately
    if (index < otpLength - 1) {
        focusRequesters[index + 1].requestFocus()
    }

    // 3. Final check
    val finalOtp = updatedOtp.joinToString("")
    if (finalOtp.length == otpLength) {
        onOtpEntered(finalOtp)
    }
}

private fun handleBackspace(
    index: Int,
    otpValues: List<String>,
    onOtpValuesChange: (List<String>) -> Unit,
    focusRequesters: List<FocusRequester>
) {
    if (index > 0) {
        // 1. Calculate new state first
        val updatedOtp = otpValues.toMutableList()
        updatedOtp[index - 1] = "" // Clear the PREVIOUS box

        // 2. Update state
        onOtpValuesChange(updatedOtp)

        // 3. Move focus to the previous box
        focusRequesters[index - 1].requestFocus()
    }
}

@Composable
private fun TimerSection(timeRemaining: Int) {
    val minutes = timeRemaining / 60
    val seconds = timeRemaining % 60
    Text(
        text = "${LanguageManager.currentStrings.timeRemaining}: $minutes:${
            seconds.toString().padStart(2, '0')
        }",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.Gray
    )
}

@Composable
private fun ResendButton(
    resendEnabled: Boolean,
    onResendOtp: () -> Unit
) {
    Button(
        onClick = onResendOtp,
        enabled = resendEnabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (resendEnabled) AppColors.AppColor else Color.Gray,
            contentColor = if (resendEnabled) Color.White else Color.LightGray
        )
    ) {
        Text(LanguageManager.currentStrings.resendOTP)
    }
}

fun areAllOtpValuesFilled(otpValues: List<String>): Boolean {
    return otpValues.all { it.isNotEmpty() }
}




