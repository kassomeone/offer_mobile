package presentation.fragments.agent_settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import presentation.components.BiometricButton
import utils.Utils
import utils.language.language_manager.LanguageManager

@Composable
fun AgentSettings() {

    val settingsViewModel = remember { AgentSettingsViewModel() }
    var fingerPrintEnabled by remember {
        mutableStateOf(Utils.isBioMatricEnabled())
    }

    Column(
        modifier = Modifier.padding(vertical = 10.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = LanguageManager.currentStrings.agentSettings,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(15.dp))
        SettingsColumnItem(
            title = LanguageManager.currentStrings.email,
            description = settingsViewModel.paymentTransactions.email.toString()
        )

        SettingsColumnItem(
            title = LanguageManager.currentStrings.companyUnifiedNumber,
            description = settingsViewModel.paymentTransactions.email.toString()
        )

        SettingsRowItem(
            title = LanguageManager.currentStrings.agentClass,
            description = settingsViewModel.paymentTransactions.agentClass.toString()
        )

        SettingsRowItem(
            title = LanguageManager.currentStrings.transitionsPerDay,
            description = settingsViewModel.paymentTransactions.transactionPerDay.toString()
        )

        SettingsRowItem(
            title = LanguageManager.currentStrings.active,
            description = settingsViewModel.paymentTransactions.activation.toString()
        )


        Spacer(modifier = Modifier.height(15.dp))
        Text(
            text = LanguageManager.currentStrings.motor,
            fontWeight = FontWeight.Bold
        )

        settingsViewModel.paymentTransactions.agentCommissionSettings.forEach {
            when (it?.product?.lowercase()) {
                "motor" -> {
                    val title = when (it.type) {
                        "tpl" -> LanguageManager.currentStrings.TPLCommission
                        "comp" -> LanguageManager.currentStrings.CompCommission
                        else -> LanguageManager.currentStrings.TPLPCommission
                    }

                    SettingsRowItem(
                        title = title,
                        description = "${it.commission} %",
                        fontWeight = FontWeight.Normal
                    )
                }
            }

        }



        Spacer(modifier = Modifier.height(15.dp))
        Text(
            text = LanguageManager.currentStrings.health,
            fontWeight = FontWeight.Bold
        )

        settingsViewModel.paymentTransactions.agentCommissionSettings.forEach {
            when (it?.product?.lowercase()) {
                "health" -> {
                    SettingsRowItem(
                        title = LanguageManager.currentStrings.normalCommission,
                        description = "${it.commission} %",
                        fontWeight = FontWeight.Normal
                    )
                }
            }
        }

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
fun SettingsColumnItem(
    title: String,
    description: String,
    fontWeight: FontWeight = FontWeight.Bold
) {

    Column {
        Text(
            text = "$title :",
            fontWeight = fontWeight
        )
        Text(text = description)
    }
}
@Composable
fun SettingsRowItem(
    title: String,
    description: String,
    fontWeight: FontWeight = FontWeight.Bold
) {

    Row {
        Text(
            text = "$title :",
            fontWeight = fontWeight
        )
        Text(text = description)
    }
}