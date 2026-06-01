package presentation.screen.quotes_screen.client_info_form

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import layoutDirection
import presentation.components.CustomButton
import presentation.screen.quotes_screen.spaceBwFields
import utils.language.language_manager.LanguageManager

@Preview
@Composable
fun NcdErrorDialogPreview() {

    NcdErrorDialog(
        onDismissed = {},
        message = "This is a test"
    )

}

@Composable
fun NcdErrorDialog(
    onDismissed: () -> Unit,
    message: String
) {

    CompositionLocalProvider(value = LocalLayoutDirection provides layoutDirection) {

        Dialog(onDismissRequest = onDismissed) {

            Column(
                verticalArrangement = Arrangement.spacedBy(spaceBwFields),
                modifier = Modifier.background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium
                ).padding(16.dp)
                    .fillMaxWidth()
            ) {

                Text(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    text = LanguageManager.currentStrings.ncdEligibilityError,
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium
                )

                CustomButton(
                    modifier = Modifier.align(Alignment.End),
                    text = LanguageManager.currentStrings.ok,
                    onClick = onDismissed
                )

            }
        }
    }
}