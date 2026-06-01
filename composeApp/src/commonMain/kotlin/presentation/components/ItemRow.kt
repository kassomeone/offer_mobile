package presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import utils.GlobalDeviceInfo.isMobile
import utils.Utils
import utils.Utils.conditionalFillMaxWidth

@Composable
fun ItemRow(
    title: String,
    value: String,
    attachCurrency: Boolean = false,
    isError: Boolean = false
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            modifier = Modifier.weight(1f),
            text = "$title ",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
        if (attachCurrency)
            Utils.GetFormatedAmountCompose(
                input = value,
                parentModifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            )
        else
            Text(
                modifier = Modifier.weight(1f),
                text = value,
                color = if (isError) Color.Red else Color.Unspecified,
                style = MaterialTheme.typography.bodyMedium
            )
    }
}


@Composable
fun ItemColumn(title: String, value: String , modifier : Modifier = Modifier) {
    Box(
        modifier = modifier.conditionalFillMaxWidth(isMobile = isMobile)
            .border(1.dp, Color.Gray, RoundedCornerShape(10.dp))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.Start
        ) {

            Text(
                modifier = Modifier.conditionalFillMaxWidth(isMobile = isMobile),
                text = "$title ",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                modifier = Modifier.conditionalFillMaxWidth(isMobile = isMobile),
                text = if (value == "null") "--" else value,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}