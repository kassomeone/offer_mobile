package presentation.screen.login

import SharedHelper
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.ic_touch_id
import org.jetbrains.compose.resources.painterResource
import presentation.BioMatricAuth.AuthResult
import presentation.BioMatricAuth.FingerprintAuth
import showSuccessMessage
import utils.AppColors
import utils.AppConstants
import utils.LogInManager
import utils.Utils.isRefreshTokenValid
import utils.language.language_manager.LanguageManager

@Composable
fun FingerprintSection(
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val fingerprintAuth = remember { FingerprintAuth() }
    val isAvailable by remember { derivedStateOf { fingerprintAuth.isFingerprintAvailable() } }
    var authenticating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val refreshToken = LogInManager.getLoggedInUser()?.refreshToken
    val isValidRefreshToken = isRefreshTokenValid(refreshToken)
    val fingerPrintEnabled = SharedHelper.getBool(
        key = AppConstants.SharedPreferenceKeys.BIOMETRIC_LOGIN_ENABLED,
        default = false
    )

    if (!isAvailable || !isValidRefreshToken || !fingerPrintEnabled) return

    Button(
        onClick = {
            authenticating = true
            scope.launch {
                when (val result = fingerprintAuth.authenticate()) {
                    is AuthResult.Success -> {
                        showSuccessMessage(LanguageManager.currentStrings.loginSuccessfully)
                        onAuthSuccess()
                    }

                    is AuthResult.Error -> onAuthError(result.message)
                    is AuthResult.Help -> onAuthError("Help text")
                    AuthResult.Failed -> onAuthError("Authentication failed")
                    AuthResult.Cancelled -> { /* User cancelled, no action needed */
                    }
                }
                authenticating = false
            }
        },
        shape = RoundedCornerShape(4.dp),
        modifier = modifier.fillMaxWidth(),
        enabled = !authenticating
    ) {
        FingerprintButtonContent(
            authenticating = authenticating,
            text = LanguageManager.currentStrings.loginWithFingerPrint
        )
    }
}

@Composable
private fun FingerprintButtonContent(
    authenticating: Boolean,
    text: String
) {
    if (authenticating) {
        CircularProgressIndicator(
            color = Color.White,
            modifier = Modifier.size(20.dp)
        )
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {

            Image(
                modifier = Modifier.padding(2.dp),
                painter = painterResource(Res.drawable.ic_touch_id),
                contentDescription = "camera",
                colorFilter = ColorFilter.tint(Color.White)
            )

            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                color = AppColors.TextColorOnAppColor
            )
        }
    }
}