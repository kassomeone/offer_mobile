package presentation.screen.login.otp_for_absher_and_mobile


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import presentation.components.CustomButton
import presentation.components.InActivityDetector.interactionModifier
import presentation.components.OtpInputSection
import utils.AppColors
import utils.language.language_manager.LanguageManager

@Composable
fun OtpDialogForAbsherAndMobile(
    nationalId: String,
    phoneNumber: String?,
    onOtpEntered: (String) -> Unit,
    onResendOtp: () -> Unit,
    onClose: () -> Unit,
    absherOtpVerified: Boolean,
    absherOtpTimeRemaining: Int,
    otpError : String? = null
) {

    var timeRemainingForAbshar by remember { mutableStateOf(absherOtpTimeRemaining) } // Timer in seconds (3 minutes)
    val resendEnabled = timeRemainingForAbshar == 0
    var oTPError by  mutableStateOf<String?>(null)

    LaunchedEffect(otpError){
        oTPError = otpError
    }

    LaunchedEffect(key1 = timeRemainingForAbshar) {
        if (timeRemainingForAbshar > 0) {
            delay(1000L)
            timeRemainingForAbshar -= 1
        }
    }

    Dialog(onDismissRequest = { onClose() }) {
        Box(
            modifier = interactionModifier
                .fillMaxWidth()
                .background(Color.White, shape = RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Close Icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = { onClose() }) {
                        Icon(Icons.Default.Close, contentDescription = "Close Dialog")
                    }
                }


                // Title
                Text(
                    text = LanguageManager.currentStrings.otpSentToYourAbsherRegisteredMobile,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = if (absherOtpVerified) Color.Gray else Color.Black
                )


                // Subtext
                Text(
                    text = "${LanguageManager.currentStrings.nationalId}: $nationalId",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = if (absherOtpVerified) Color.Gray else Color.Black
                )

                val error = if (!absherOtpVerified) oTPError else null

                OtpInputSection(
                    onOtpEntered = { onOtpEntered(it) },
                    onOtpValueChange = {
                        if (it.length != 4){ oTPError = null }
                    },
                    enabled = !absherOtpVerified,
                    errorText = error
                )

                when (absherOtpVerified) {
                    true -> {
                        MobileOtpCompose(
                            onOtpEntered = { onOtpEntered(it) },
                            otpError = oTPError,
                            phoneNumber = phoneNumber,
                            timeRemaining = timeRemainingForAbshar
                        )
                    }

                    else -> {

                        /*absherOtpError?.let {
                            if (areAllOtpValuesFilled(otpValuesForAbshar))
                                AddErrorText(it)
                        }*/

                        // Timer Text
                        Text(
                            text = "${LanguageManager.currentStrings.timeRemaining}: ${timeRemainingForAbshar / 60}:${
                                (timeRemainingForAbshar % 60).toString().padStart(2, '0')
                            }",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )

                        Button(
                            onClick = { onResendOtp() },
                            enabled = resendEnabled,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (resendEnabled) AppColors.AppColor else Color.Gray,
                                contentColor = if (resendEnabled) Color.White else Color.LightGray
                            )
                        ) {
                            Text(LanguageManager.currentStrings.resendOTP)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MobileOtpCompose(
    phoneNumber: String?,
    timeRemaining: Int,
    onOtpEntered: (String) -> Unit,
    otpError : String? = null
) {

    var enteredOtp by remember { mutableStateOf("") }
    var timeRemaining by remember { mutableStateOf(timeRemaining) }
    var oTPError by remember {  mutableStateOf<String?>(null) }

    LaunchedEffect(otpError){
        oTPError = otpError
    }
    LaunchedEffect(key1 = timeRemaining) {
        if (timeRemaining > 0) {
            delay(1000L)
            timeRemaining -= 1
        }
    }

    // Title
    Text(
        text = LanguageManager.currentStrings.yourAbsherOtpVerified,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        color = AppColors.ToastSuccess
    )

    // Title
    Text(
        text = LanguageManager.currentStrings.otpSentToYourRegisteredMobile,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center
    )


    // Subtext
    Text(
        text = "${LanguageManager.currentStrings.mobileNumber}: +966 *** ** ** $phoneNumber",
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
        color = Color.Gray
    )

    if (enteredOtp.length != 4){
        oTPError = null
    }

    OtpInputSection(
        onOtpEntered = {},
        onOtpValueChange = {
            enteredOtp = it
            println("opt_test $enteredOtp")
        },
        enabled = true,
        errorText = oTPError
    )

    /*  mobileOtpError?.let {
          if (areAllOtpValuesFilled(otpValues))
              AddErrorText(it)
      }*/

    // Timer Text
    Text(
        text = "${LanguageManager.currentStrings.timeRemaining}: ${timeRemaining / 60}:${
            (timeRemaining % 60).toString().padStart(2, '0')
        }",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.Gray
    )

    CustomButton(
        modifier = Modifier.fillMaxWidth(),
        text = LanguageManager.currentStrings.ok,
        onClick = {
            if (enteredOtp.length == 4) {
                onOtpEntered(enteredOtp)
                print("opt_test $enteredOtp")

            }
        }
    )
}




