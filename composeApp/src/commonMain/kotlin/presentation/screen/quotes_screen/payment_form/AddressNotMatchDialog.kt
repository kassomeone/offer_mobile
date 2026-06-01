package presentation.screen.quotes_screen.payment_form

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import utils.AppColors
import utils.language.language_manager.LanguageManager

@Composable
fun AddressNotMatchDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {


    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = LanguageManager.currentStrings.cityDoesNotMatch,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                color = AppColors.myTextColor,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(LanguageManager.currentStrings.cityDoesNotMatchDes)
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = LanguageManager.currentStrings.ok)
            }
        },
        dismissButton = {}
    )

}