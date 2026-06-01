package presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import utils.AppColors
import utils.AppConstants
import utils.language.language_manager.LanguageManager

@Composable
fun SessionEndingDialog(
    remainingSeconds: Int = AppConstants.WARNING_DIALOG_TIME,
    onContinue: () -> Unit,
    onDismiss: () -> Unit
) {

    var currentTimeRemaining by remember { mutableStateOf(remainingSeconds) }
    if (currentTimeRemaining == 0) { onDismiss() }

    LaunchedEffect(key1 = currentTimeRemaining) {
        if (currentTimeRemaining > 0) {
            delay(1000L)
            currentTimeRemaining -= 1
        }
    }

    Dialog(onDismissRequest = {}) {

        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Warning icon
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    modifier = Modifier
                        .size(60.dp)
                        .padding(bottom = 12.dp),
                    tint = AppColors.AppColor
                )

                Text(
                    text = LanguageManager.currentStrings.sessionEndingSoon,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = LanguageManager.currentStrings.sessionEndingDes(remainingTime = currentTimeRemaining.toString()),
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(20.dp))

                CustomButton(
                    text = LanguageManager.currentStrings.iWantToContinue,
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shapeRadius = 10.dp
                )

                Spacer(Modifier.height(8.dp))

                CustomButton(
                    text = LanguageManager.currentStrings.exit,
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shapeRadius = 10.dp
                )
            }
        }
    }
}
