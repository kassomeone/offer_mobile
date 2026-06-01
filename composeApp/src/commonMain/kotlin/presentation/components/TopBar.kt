package presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import hyper_pay.finishHyperPayActivity
import navigator
import presentation.components.InActivityDetector.inactivityTimeoutMillis
import presentation.components.InActivityDetector.lastInteractionTime

@Composable
fun TopBar(
    title: String,
    showLogo: Boolean = true,
    showInActivityTimer: Boolean = true,
    modifier: Modifier = Modifier,
    navigationIcon: ImageVector? = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
    onBackPressed: (() -> Unit)? = null
) {

    Box(modifier){

        // --- LEFT: Back Button ---
        navigationIcon?.let {
            IconButton(
                modifier = Modifier.align(Alignment.CenterStart),
                onClick = {
                    if (onBackPressed == null) navigator?.pop()
                    else onBackPressed()
                }
            ) {
                Icon(
                    imageVector = navigationIcon,
                    contentDescription = "Back"
                )
            }
        }

        // --- CENTER: Logo + Title Row ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {

            if (showLogo) {
                LogoIcon(modifier = Modifier.width(100.dp))
                Spacer(modifier = Modifier.width(8.dp))
            }

            Text(
                text = title,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }

        // --- RIGHT: Timer / Progress View ---
        if (showInActivityTimer) {
            InactivityProgressBar(
                lastInteractionTime = lastInteractionTime,
                inactivityTimeoutMillis = inactivityTimeoutMillis,
                modifier = Modifier.size(60.dp).align(Alignment.CenterEnd),
                onTimeout = {
                    finishHyperPayActivity()
                }
            )
        }
    }

}