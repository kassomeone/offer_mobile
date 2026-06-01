package presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.logo
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalResourceApi::class)
@Composable
fun FullScreenLoadingDialog(isLoading: Boolean) {
    if (isLoading) {
        // Full-screen Box for overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f)) // Dim background
                .clickable(enabled = false) {} // Disable clicks on background
        ) {
            // Dialog for loading spinner or content
            Dialog(
                onDismissRequest = { /* Prevent dismissal */ },
                properties = DialogProperties(
                    usePlatformDefaultWidth = false // Full screen dialog
                )
            ) {
                // Centered content (spinner)
                Box(
                    modifier = Modifier
                        .wrapContentSize()
                        .clip(shape = CircleShape)
                        .background(
                            color = Color.White,
                            shape = MaterialTheme.shapes.medium
                        ).padding(5.dp)
                ) {
                    LogoIcon(modifier = Modifier.width(25.dp).align(Alignment.Center))

                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center).size(45.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
