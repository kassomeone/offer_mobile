package presentation.components

import Loader
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import models.enums.ToastType
import utils.AppColors
import utils.language.language_manager.LanguageManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomToast(
    loader: Loader,
    onDismiss: () -> Unit,
) {
    if (!loader.isToastVisible) return

    val backgroundColor = when (loader.type) {
        ToastType.SUCCESS -> AppColors.ToastSuccess
        ToastType.ERROR -> Color.Red
        ToastType.INFO -> AppColors.AppColor
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { onDismiss() },
        sheetState = sheetState,
        scrimColor = Color.Transparent,
        shape = RectangleShape,
        dragHandle = null,
        containerColor = Color.Transparent, // so only toast background shows
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundColor)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = loader.messageToDisplay,
                color = Color.White,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }

    // Auto dismiss after duration
    LaunchedEffect(loader.isToastVisible) {
        if (loader.isToastVisible) {
            delay(loader.duration)
            onDismiss()
        }
    }
}


@Composable
private fun ShowMessageDialog(
    data: Loader,
    ok: () -> Unit
) {

    Dialog(onDismissRequest = { ok() }) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.padding(5.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Title
                Text(
                    text = data.messageToDisplay,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp).fillMaxWidth()
                )

                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                    TextButton(onClick = { ok() }) {
                        Text(
                            text = LanguageManager.currentStrings.ok,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

