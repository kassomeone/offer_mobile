package presentation.components

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

@Composable
fun BottomSlideContainer(
    isVisible: Boolean,
    sheetHeight: Dp = 260.dp,
    content: @Composable () -> Unit
) {
    val offsetY by animateDpAsState(
        targetValue = if (isVisible) 0.dp else sheetHeight,
        animationSpec = tween(durationMillis = 320, easing = LinearOutSlowInEasing)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(sheetHeight)
            .offset(y = offsetY)
            .zIndex(999f)   // 👈 IMPORTANT: always on top
            .background(
                color = Color.White,
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
            )
            .shadow(12.dp, RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
    ) {
        content()
    }
}