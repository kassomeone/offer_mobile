package presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.riyal_symbol
import org.jetbrains.compose.resources.painterResource
import utils.GlobalDeviceInfo.isDesktop
import utils.GlobalDeviceInfo.isTablet
import utils.language.language_manager.LanguageManager

@Composable
fun SurPlusCompose(
    surplusApplied : Boolean = false,
    modifier: Modifier = Modifier,
    amount: Double?,
    onCheckChange: (Boolean) -> Unit
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        val textBefore = LanguageManager.currentStrings.youHaveSurplusAmount
        val amount = amount.toString()
        val textAfter = "."

        var surplusApplied by remember(surplusApplied) {
            mutableStateOf(surplusApplied)
        }

        DynamicInlineIconText(
            textBefore = textBefore,
            textAfter = textAfter,
            amount = amount,
            icon = painterResource(Res.drawable.riyal_symbol)
        )

        CustomToggleSwitch(
            checked = surplusApplied,
            onCheckedChange = {
                surplusApplied = it
                onCheckChange(it)
            }
        )

        if (isDesktop || isTablet)
            Text(LanguageManager.currentStrings.applyText)
    }
}