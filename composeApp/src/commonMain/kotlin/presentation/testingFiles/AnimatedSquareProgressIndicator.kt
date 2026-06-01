package presentation.testingFiles

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.*
import kotlin.math.min
import kotlin.math.PI

@Composable
fun AnimatedSquareProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    strokeWidth: Dp = 4.dp
) {
    val pathEffect = PathEffect.cornerPathEffect(8f)
    
    Canvas(modifier = modifier.size(50.dp)) {
        // Draw background
        drawRect(color = backgroundColor, size = size)
        
        // Calculate the perimeter path (4 sides of square)
        val perimeter = size.width * 2 + size.height * 2
        val progressLength = perimeter * progress
        
        // Draw progress
        drawPath(
            path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f) // Top
                lineTo(size.width, size.height) // Right
                lineTo(0f, size.height) // Bottom
                lineTo(0f, 0f) // Left
            },
            color = color,
            style = Stroke(
                width = strokeWidth.toPx(),
                pathEffect = pathEffect
            ),
            alpha = if (progress > 0) 1f else 0f
        )
    }
}

@Composable
fun SquareProgressIndicator(
    progress: Float, // between 0f..1f
    size: Dp = 100.dp,
    color: Color = Color.Blue,
    backgroundColor: Color = Color.LightGray
) {
    Box(
        modifier = Modifier
            .size(size)
            .background(backgroundColor)
            .clip(RectangleShape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight(progress.coerceIn(0f, 1f)) // fill according to progress
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(color)
        )
    }
}

@Composable
fun SquareProgressIndicator2(
    progress: Float,
    size: Dp = 100.dp,
    strokeWidth: Dp = 6.dp,
    color: Color = Color.Blue,
    backgroundColor: Color = Color.LightGray,
    cornerRadius: Dp = 16.dp // NEW: control how round the corners are
) {
    Canvas(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius)) // 👈 Clip canvas to rounded square
    ){
        val stroke = strokeWidth.toPx()
        val width = size.toPx()
        val height = size.toPx()
        val pathLength = 4 * width // perimeter of the square

        drawRoundRect(
            color = backgroundColor,
            size = androidx.compose.ui.geometry.Size(width, height),
            cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
            style = Stroke(width = stroke)
        )

        // Calculate how far along the perimeter the progress should go
        val totalProgressLength = pathLength * progress.coerceIn(0f, 1f)

        // Start drawing from top-left corner
        var remaining = totalProgressLength

        val path = Path()

        // Top edge
        if (remaining > 0f) {
            val line = min(remaining, width)
            path.moveTo(0f, 0f)
            path.lineTo(line, 0f)
            remaining -= line
        }

        // Right edge
        if (remaining > 0f) {
            val line = min(remaining, height)
            path.moveTo(width, 0f)
            path.lineTo(width, line)
            remaining -= line
        }

        // Bottom edge
        if (remaining > 0f) {
            val line = min(remaining, width)
            path.moveTo(width, height)
            path.lineTo(width - line, height)
            remaining -= line
        }

        // Left edge
        if (remaining > 0f) {
            val line = min(remaining, height)
            path.moveTo(0f, height)
            path.lineTo(0f, height - line)
            remaining -= line
        }

        // Draw progress path
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
    }
}


@Composable
fun RoundedSquareProgressIndicator(
    progress: Float,
    size: Dp = 100.dp,
    strokeWidth: Dp = 6.dp,
    color: Color = Color.Blue,
    backgroundColor: Color = Color.LightGray,
    cornerRadius: Dp = 20.dp
) {
    Canvas(
        modifier = Modifier
            .size(size)
    ) {
        val stroke = strokeWidth.toPx()
        val width = size.toPx()
        val height = size.toPx()
        val radius = cornerRadius.toPx()

        val straightLength = width - 2 * radius
        val arcLength = (PI * radius / 2).toFloat() // quarter circle
        val totalPathLength = 4 * (straightLength + arcLength)

        val currentProgressLength = totalPathLength * progress.coerceIn(0f, 1f)

        // Background
        drawRoundRect(
            color = backgroundColor,
            size = androidx.compose.ui.geometry.Size(width, height),
            cornerRadius = CornerRadius(radius, radius),
            style = Stroke(width = stroke)
        )

        var remaining = currentProgressLength

        val path = Path()

        fun drawEdgeOrArc(
            moveX: Float,
            moveY: Float,
            lineX: Float,
            lineY: Float,
            arcCenterX: Float,
            arcCenterY: Float,
            startAngle: Float,
            clockwise: Boolean
        ) {
            if (remaining <= 0f) return

            val lineLength = straightLength
            if (remaining <= lineLength) {
                path.moveTo(moveX, moveY)
                path.lineTo(
                    moveX + (lineX - moveX) * (remaining / lineLength),
                    moveY + (lineY - moveY) * (remaining / lineLength)
                )
                remaining = 0f
                return
            } else {
                path.moveTo(moveX, moveY)
                path.lineTo(lineX, lineY)
                remaining -= lineLength
            }

            if (remaining <= 0f) return

            val arcSweep = 90f * (remaining / arcLength)
            path.moveTo(lineX, lineY)
            path.arcTo(
                rect = Rect(
                    offset = Offset(arcCenterX - radius, arcCenterY - radius),
                    size = Size(2 * radius, 2 * radius)
                ),
                startAngleDegrees = startAngle,
                sweepAngleDegrees = arcSweep * if (clockwise) 1 else -1,
                forceMoveTo = false
            )
            remaining -= min(remaining, arcLength)
        }

        // Top edge and top-right corner
        drawEdgeOrArc(
            moveX = radius, moveY = 0f,
            lineX = width - radius, lineY = 0f,
            arcCenterX = width - radius, arcCenterY = radius,
            startAngle = -90f,
            clockwise = true
        )

        // Right edge and bottom-right corner
        drawEdgeOrArc(
            moveX = width, moveY = radius,
            lineX = width, lineY = height - radius,
            arcCenterX = width - radius, arcCenterY = height - radius,
            startAngle = 0f,
            clockwise = true
        )

        // Bottom edge and bottom-left corner
        drawEdgeOrArc(
            moveX = width - radius, moveY = height,
            lineX = radius, lineY = height,
            arcCenterX = radius, arcCenterY = height - radius,
            startAngle = 90f,
            clockwise = true
        )

        // Left edge and top-left corner
        drawEdgeOrArc(
            moveX = 0f, moveY = height - radius,
            lineX = 0f, lineY = radius,
            arcCenterX = radius, arcCenterY = radius,
            startAngle = 180f,
            clockwise = true
        )

        // Finally, draw the path
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
    }
}



