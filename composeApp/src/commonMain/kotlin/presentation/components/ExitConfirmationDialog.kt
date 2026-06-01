package presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import utils.language.language_manager.LanguageManager

@Composable
fun ExitConfirmationDialog(
    onConfirmExit: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(LanguageManager.currentStrings.exitApp)
        },
        text = {
            Text(LanguageManager.currentStrings.exitDesc)
        },
        confirmButton = {
            TextButton(onClick = onConfirmExit) {
                Text(LanguageManager.currentStrings.exit)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(LanguageManager.currentStrings.cancel)
            }
        }
    )

}
