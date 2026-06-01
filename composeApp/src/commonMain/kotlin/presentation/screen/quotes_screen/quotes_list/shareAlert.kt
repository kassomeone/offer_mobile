package presentation.screen.quotes_screen.quotes_list

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import utils.language.language_manager.LanguageManager

@Composable
fun ShareAlert(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
){

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = LanguageManager.currentStrings.confirmation)
        },
        text = {
            Text(LanguageManager.currentStrings.areYouSureYouWantToShareThisQuotesWithClient)
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = LanguageManager.currentStrings.yes)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(LanguageManager.currentStrings.no)
            }
        }
    )

}