package presentation.components

import SharedHelper
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import globalCoroutineScope
import kotlinx.coroutines.launch
import presentation.screen.bioMatricAuth.BioMatricAuth
import presentation.screen.quotes_screen.spaceBwFields
import showSuccessMessage
import utils.AppConstants
import utils.Utils.launch
import utils.language.language_manager.LanguageManager

@Composable
fun BiometricButton(
    fingerPrintEnabled: Boolean,
    onFingerPrintStatusChanged: (Boolean) -> Unit
) {
    Spacer(modifier = Modifier.height(spaceBwFields))
    CustomButton(
        modifier = Modifier.fillMaxWidth(),
        onClick = {
            if (fingerPrintEnabled) {
                // Disable fingerprint
                SharedHelper.put(
                    key = AppConstants.SharedPreferenceKeys.BIOMETRIC_LOGIN_ENABLED,
                    value = false
                )
                onFingerPrintStatusChanged(false)
                globalCoroutineScope.launch {
                    showSuccessMessage(LanguageManager.currentStrings.fingerPrintDisabled)
                }
            } else {
                // Navigate to enable fingerprint
                BioMatricAuth(true).launch()
            }
        },
        shapeRadius = 10.dp,
        text = if (fingerPrintEnabled) {
            LanguageManager.currentStrings.disableFingerPrint
        } else {
            LanguageManager.currentStrings.enableFingerPrintForQuickAccess
        }
    )
}