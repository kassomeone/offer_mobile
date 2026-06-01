package presentation.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import utils.AppConstants
import kotlin.time.Clock

object InActivityDetector {
    var lastInteractionTime by mutableStateOf(Clock.System.now().toEpochMilliseconds())
    var inactivityTimeoutMillis by mutableStateOf(AppConstants.NormalTimeOut)

    fun setInactivityTimeout(timeout: Long) {
        inactivityTimeoutMillis = timeout
        lastInteractionTime = Clock.System.now().toEpochMilliseconds()
    }

    // Reset activity on any pointer/touch/keypress
    val interactionModifier = Modifier.pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                awaitPointerEvent()
                lastInteractionTime = Clock.System.now().toEpochMilliseconds()
            }
        }
    }
}