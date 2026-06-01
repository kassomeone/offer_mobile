package presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.ui.tooling.preview.Preview
import utils.language.language_manager.LanguageManager

@Preview
@Composable
fun RetryScreenPreview(message: String? = null) {
    RetryScreen(message = message, onRetry = {})
}

@Composable
fun RetryScreen(
    message: String? = null,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(all = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(text = message ?: LanguageManager.currentStrings.message)

            Spacer(modifier = Modifier.height(10.dp))

            CustomButton(
                onClick = { onRetry() } ,
                text = LanguageManager.currentStrings.retry
            )

        }
    }
}