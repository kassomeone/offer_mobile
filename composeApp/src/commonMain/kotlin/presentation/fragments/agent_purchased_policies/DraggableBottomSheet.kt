package presentation.fragments.agent_purchased_policies

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun DraggableBottomSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    sheetContent: @Composable ColumnScope.() -> Unit
) {
    if (!isVisible) return

    val sheetHeight = remember { mutableStateOf(0f) }
    val coroutineScope = rememberCoroutineScope()

    // Animatable offset for vertical movement
    val offsetY = remember { Animatable(1f) } // 1 = hidden, 0 = visible

    // Launch sheet open animation
    LaunchedEffect(Unit) {
        offsetY.animateTo(0f, animationSpec = tween(300))
    }

    // A Box that holds overlay + sheet
    Box(
        Modifier.fillMaxSize()
    ) {

        // Dimmed Background
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f))
                .clickable { onDismiss() }
        )

        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .onGloballyPositioned { sheetHeight.value = it.size.height.toFloat() }
                .offset { IntOffset(0, (offsetY.value * sheetHeight.value).toInt()) }
                .fillMaxWidth()
                .shadow(12.dp, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(Color.White, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .draggable(
                    state = rememberDraggableState { delta ->
                        coroutineScope.launch {
                            offsetY.snapTo((offsetY.value + delta / sheetHeight.value).coerceIn(0f, 1f))
                        }
                    },
                    orientation = Orientation.Vertical,
                    onDragStopped = {
                        coroutineScope.launch {
                            if (offsetY.value > 0.5f) {
                                offsetY.animateTo(1f, tween(200))
                                onDismiss()
                            } else {
                                offsetY.animateTo(0f, tween(200))
                            }
                        }
                    }
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Grab Handle
            Box(
                Modifier
                    .size(width = 50.dp, height = 5.dp)
                    .background(Color.LightGray, RoundedCornerShape(50))
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 8.dp)
            )

            sheetContent()
        }
    }
}