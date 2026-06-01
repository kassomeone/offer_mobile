package presentation.screen.quotes_screen.quotes_list

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import kotlinx.coroutines.delay
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import utils.AppColors
import utils.language.language_manager.LanguageManager
import kotlin.time.Duration.Companion.seconds


@Composable
fun QuoteCountdownTimer(expiryTime: String) {
    val expiryInstant = remember {
        try {
            parseToInstantSafe(expiryTime)
        } catch (_: Exception) {
            Instant.DISTANT_PAST // fallback
        }
    }

    var remainingTime by remember { mutableStateOf(calculateRemaining(expiryInstant)) }

    LaunchedEffect(Unit) {
        while (true) {
            remainingTime = calculateRemaining(expiryInstant)
            delay(1.seconds)
        }
    }

    val (hours, minutes, seconds) = formatDuration(remainingTime)

    // UI Display
    Text(
        modifier = Modifier.fillMaxWidth(),
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        text = buildAnnotatedString {
            withStyle(style = SpanStyle(color = AppColors.AppColor)) {   // Title color
                append(LanguageManager.currentStrings.quoteValidFor)
            }
            append(" : ")
            withStyle(style = SpanStyle(color = AppColors.myTextColor)) {         // Time color
                append("${hours}h ${minutes}m ${seconds}s")
            }
        }
    )

}

private fun calculateRemaining(expiry: Instant): Long {
    val now = kotlin.time.Clock.System.now()
    val diff = expiry - now
    return diff.inWholeSeconds.coerceAtLeast(0)
}

fun parseToInstantSafe(dateTimeStr: String): Instant {
    return try {
        // Example: "2025-10-28T20:08:30.368"
        val parts = dateTimeStr.split("T")
        if (parts.size != 2) return Instant.DISTANT_PAST

        val (datePart, timePartFull) = parts
        val (year, month, day) = datePart.split("-").map { it.toInt() }

        // Remove milliseconds if present
        val timePart = timePartFull.substringBefore(".")
        val (hour, minute, second) = timePart.split(":").map { it.toInt() }

        val localDateTime = LocalDateTime(year, month, day, hour, minute, second)
        val timeZone = TimeZone.currentSystemDefault()
        localDateTime.toInstant(timeZone)
    } catch (e: Exception) {
        e.printStackTrace()
        Instant.DISTANT_PAST
    }
}

private fun formatDuration(totalSeconds: Long): Triple<String, String, String> {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return Triple(
        hours.toString().padStart(2, '0'),
        minutes.toString().padStart(2, '0'),
        seconds.toString().padStart(2, '0')
    )
}