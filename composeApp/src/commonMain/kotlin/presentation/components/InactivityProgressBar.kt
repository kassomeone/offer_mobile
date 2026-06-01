package presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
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
import isKioskDevice
import kotlinx.coroutines.delay
import kotlin.time.Clock

@Composable
fun InactivityProgressBar(
    lastInteractionTime: Long,
    inactivityTimeoutMillis: Long,
    onTimeout: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    progressColor: Color = ProgressIndicatorDefaults.circularColor,
    trackColor: Color = ProgressIndicatorDefaults.circularIndeterminateTrackColor,
) {

    if (!isKioskDevice) return

    var remainingTimeMillis by remember { mutableStateOf(inactivityTimeoutMillis) }

    // Countdown effect
    LaunchedEffect(lastInteractionTime , inactivityTimeoutMillis) {
        remainingTimeMillis = inactivityTimeoutMillis

        while (remainingTimeMillis > 0) {
            val now = Clock.System.now().toEpochMilliseconds()
            remainingTimeMillis = inactivityTimeoutMillis - (now - lastInteractionTime)
            if (remainingTimeMillis <= 0L) {
                onTimeout()
                break
            }
            delay(100L) // update every 100ms for smooth progress
        }
    }

    // Calculate progress (0f = empty, 1f = full)
    val progress = remainingTimeMillis.coerceIn(0L, inactivityTimeoutMillis)
        .toFloat() / inactivityTimeoutMillis
    val secondsRemaining = (remainingTimeMillis / 1000).coerceAtLeast(0)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        // Circular progress
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxSize(),
            color = progressColor,
            strokeWidth = 4.dp,
            trackColor = trackColor,
            strokeCap = ProgressIndicatorDefaults.CircularDeterminateStrokeCap,
        )

        // Remaining time text
        Text(
            text = "$secondsRemaining",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
    }


    /*


    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(3.dp))
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .fillMaxHeight()
                .background(progressColor)
        )
    }*/
}