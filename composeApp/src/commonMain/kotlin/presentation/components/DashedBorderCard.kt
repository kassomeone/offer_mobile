package presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun DashedBorderCard(
    modifier: Modifier = Modifier,
    bgColor: Color = Color.Transparent,
    dashedBorderColor: Color = Color.Gray,
    dashBorderStroke: Float = 1f,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor, shape = shape)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = Stroke(
                width = dashBorderStroke, // Border thickness
                pathEffect = PathEffect.dashPathEffect(
                    intervals = floatArrayOf(10f, 10f), // Dash length, Gap length
                    phase = 0f
                )
            )
            drawRoundRect(
                color = dashedBorderColor.copy(alpha = 0.5f), // Border color
                style = stroke,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx())
            )
        }

        // Card Content
        Box(
            modifier = Modifier
                .padding(5.dp)
                .clip(shape)
                .background(bgColor, shape = RoundedCornerShape(10.dp))

        ) {
            content()
        }
    }
}
