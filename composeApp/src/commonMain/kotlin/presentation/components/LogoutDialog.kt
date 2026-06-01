package presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import utils.language.language_manager.LanguageManager

@Composable
fun LogoutDialog(
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = {
            Text(
                text = LanguageManager.currentStrings.logoutQuestionMark,
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Text(
                text = LanguageManager.currentStrings.areYouSureYouWantToLogout,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text(
                    color = Color.White,
                    text = LanguageManager.currentStrings.logout
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(text = LanguageManager.currentStrings.cancel)
            }
        }
    )
}