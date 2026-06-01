package presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun MyRadioButton(
    modifier: Modifier,
    isSelected : Boolean = false,
    onClick : () -> Unit,
    text : String?
) {

    Row(
        modifier = modifier.clickable{ onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(isSelected , onClick = onClick)
        text?.let {
            Text(text = text)
        }
    }
}