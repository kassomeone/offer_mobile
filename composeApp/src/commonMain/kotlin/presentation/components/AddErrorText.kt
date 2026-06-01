package presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import utils.AppColors
import utils.GlobalDeviceInfo.isMobile

@Composable
fun AddErrorText(errorValue: String?) {
    errorValue?.let {
        Text(
            modifier = if (isMobile) Modifier.fillMaxWidth() else Modifier,
            text = it,
            textAlign = TextAlign.Start,
            color = AppColors.Red,
            fontSize = 12.sp
        )
    }
}
