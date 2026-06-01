package presentation.fragments

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import presentation.components.BiometricButton
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppColors
import utils.AppConstants.Companion.getCheckBoxColors
import utils.Utils
import utils.language.language_manager.LanguageManager

@Composable
fun Settings() {
    var thirtyDaysCheck by remember { mutableStateOf(false) }
    var fingerPrintEnabled by remember {
        mutableStateOf(Utils.isBioMatricEnabled())
    }

    Column(modifier = Modifier.padding(vertical = 10.dp)) {
        Text(
            text = LanguageManager.currentStrings.notifyMeAboutInsuranceExpiry,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        NotificationRow(
            text = LanguageManager.currentStrings.sevenDaysBefore,
            checked = true,
            enabled = true,
            onCheckedChange = {}
        )

        NotificationRow(
            text = LanguageManager.currentStrings.fifteenDaysBefore,
            checked = true,
            enabled = true,
            onCheckedChange = {}
        )

        NotificationRow(
            text = LanguageManager.currentStrings.thirtyDaysBefore,
            checked = thirtyDaysCheck,
            enabled = true,
            onCheckedChange = { thirtyDaysCheck = it }
        )

        Spacer(modifier = Modifier.height(spaceBwFields))

        SaveButton()

        //ChangeLanguageButton()

        if (Utils.isBioMatricAvailable()){
            BiometricButton(
                fingerPrintEnabled = fingerPrintEnabled,
                onFingerPrintStatusChanged = { enabled ->
                    fingerPrintEnabled = enabled
                }
            )
        }
    }
}

@Composable
private fun NotificationRow(
    text: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { if (enabled) onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = if (enabled) onCheckedChange else null,
            enabled = enabled,
            colors = getCheckBoxColors()
        )

        Text(
            text = text,
            color = if (enabled) MaterialTheme.colorScheme.onBackground else Color.Gray,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp)
        )
    }
}

@Composable
private fun SaveButton() {
    Button(
        modifier = Modifier.fillMaxWidth(),
        onClick = {},
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = LanguageManager.currentStrings.save,
            color = AppColors.textColorOnAppColorBackground
        )
    }
}

/*@Composable
private fun ChangeLanguageButton() {
    Spacer(modifier = Modifier.height(spaceBwFields))
    Button(
        modifier = Modifier.fillMaxWidth(),
        onClick = {
            navigator.push(Language())
        },
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = LanguageManager.currentStrings.changeLanguage,
            color = AppColors.textColorOnAppColorBackground
        )
    }
}*/

