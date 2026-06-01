package presentation.fragments.agent_dashboard

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import utils.AppColors


val ChartHeight = 200.dp
val YAxisWidth = 20.dp
val BottomPadding = 20.dp
val ChartColor = Color(0xFF6366F1) // Indigo 500
val ChartFillStartColor = ChartColor.copy(alpha = 0.5f)
val ChartFillEndColor = ChartColor.copy(alpha = 0.0f)
val AxisLineColor = Color(0xFFE5E7EB) // Gray 200


@Composable
fun SmoothAreaChart(data: List<PolicyData>) {
    val numPoints = data.size
    val textMeasurer = rememberTextMeasurer()

    // Early return for empty paymentStatusCheckResponse
    if (data.isEmpty()) return

    // --- Optimized Y-Axis Calculation ---
    val (maxCount, yAxisSteps) = remember(data) {
        val max = data.maxOfOrNull { it.count }?.takeIf { it > 0 } ?: 7
        val stepInterval = if (max <= 7) 1 else (max + 6) / 7
        val steps = List(8) { i -> i * stepInterval }
        val finalSteps = if (steps.last() < max) steps.dropLast(1) + max else steps
        max to finalSteps.reversed()
    }

    // --- Smart X-Axis Label Handling ---
    val (isMonthData, visibleXIndices) = remember(data) {
        val hasNonNumeric = data.any { it.month.toIntOrNull() == null }
        val indices = if (hasNonNumeric) {
            data.indices.toList()
        } else {
            data.indices.filter { it % 2 == 0 }
        }
        hasNonNumeric to indices
    }

    // --- Animation State ---
    var chartProgress by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        delay(300)
        chartProgress = 1f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = chartProgress,
        animationSpec = tween(durationMillis = 1500, easing = LinearEasing)
    )

    // Constants
    val leftPaddingForYLabels = if (maxCount < 100) 40f else 60f
    val bottomPaddingForXLabels = 50f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(ChartHeight + BottomPadding * 2)
            .padding()
    ) {
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            drawChartContent(
                data = data,
                maxCount = maxCount,
                yAxisSteps = yAxisSteps,
                visibleXIndices = visibleXIndices,
                isMonthData = isMonthData,
                animatedProgress = animatedProgress,
                textMeasurer = textMeasurer,
                leftPaddingForYLabels = leftPaddingForYLabels,
                bottomPaddingForXLabels = bottomPaddingForXLabels,
                size = size
            )
        }
    }
}

@Composable
private fun calculateYAxisSteps(maxCount: Int): List<Int> {
    return remember(maxCount) {
        val stepInterval = if (maxCount <= 7) 1 else (maxCount + 6) / 7
        val steps = List(8) { i -> i * stepInterval }
        // Ensure last value covers maxCount
        if (steps.last() < maxCount) steps.dropLast(1) + maxCount else steps
    }.reversed()
}

private fun DrawScope.drawChartContent(
    data: List<PolicyData>,
    maxCount: Int,
    yAxisSteps: List<Int>,
    visibleXIndices: List<Int>,
    isMonthData: Boolean,
    animatedProgress: Float,
    textMeasurer: TextMeasurer,
    leftPaddingForYLabels: Float,
    bottomPaddingForXLabels: Float,
    size: Size
) {
    val numPoints = data.size
    val chartWidth = size.width - leftPaddingForYLabels
    val chartHeight = size.height - bottomPaddingForXLabels - BottomPadding.toPx()
    val xStep = if (numPoints > 1) chartWidth / (numPoints - 1) else 0f

    // Coordinate conversion function
    fun PolicyData.toOffset(index: Int): Offset {
        val x = leftPaddingForYLabels + index * xStep
        val y = chartHeight - (count.toFloat() / maxCount) * chartHeight
        return Offset(x, y)
    }

    // Pre-calculate all points
    val allPoints = List(numPoints) { index -> data[index].toOffset(index) }

    // Draw grid and labels first
    drawGridAndLabels(
        yAxisSteps = yAxisSteps,
        visibleXIndices = visibleXIndices,
        data = data,
        chartHeight = chartHeight,
        chartWidth = chartWidth,
        leftPaddingForYLabels = leftPaddingForYLabels,
        xStep = xStep,
        textMeasurer = textMeasurer,
        maxCount = maxCount
    )

    if (allPoints.size < 2) return

    // Calculate paths
    val (linePath, fillPath) = createSmoothPaths(allPoints, chartHeight)

    // Draw animated content
    val animatedWidth = leftPaddingForYLabels + (chartWidth * animatedProgress)

    withTransform({
        clipRect(left = 0f, top = 0f, right = animatedWidth, bottom = chartHeight)
    }) {
        // Filled area
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(ChartFillStartColor, ChartFillEndColor),
                startY = 0f,
                endY = chartHeight
            ),
            style = Fill
        )

        // Line stroke
        drawPath(
            path = linePath,
            color = ChartColor,
            style = Stroke(width = 3.dp.toPx())
        )
    }

    // Draw paymentStatusCheckResponse points
    drawDataPoints(allPoints, animatedWidth)
}

private fun DrawScope.drawGridAndLabels(
    yAxisSteps: List<Int>,
    visibleXIndices: List<Int>,
    data: List<PolicyData>,
    chartHeight: Float,
    chartWidth: Float,
    leftPaddingForYLabels: Float,
    xStep: Float,
    textMeasurer: TextMeasurer,
    maxCount: Int
) {
    // Horizontal grid lines and Y-axis labels
    yAxisSteps.forEach { value ->
        val y = chartHeight - (value.toFloat() / maxCount) * chartHeight
        val pathEffect = if (value != 0) PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f) else null

        // Y-axis label
        val yTextLayoutResult = textMeasurer.measure(
            text = AnnotatedString(value.toString()),
            style = TextStyle(fontSize = 10.sp, color = AppColors.textColor)
        )

        drawText(
            textLayoutResult = yTextLayoutResult,
            topLeft = Offset(0f, y - (yTextLayoutResult.size.height / 2))
        )

        // Horizontal grid line
        drawLine(
            color = AxisLineColor,
            start = Offset(leftPaddingForYLabels, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx(),
            pathEffect = pathEffect
        )
    }

    // Vertical grid lines and X-axis labels
    data.forEachIndexed { index, monthData ->
        val x = leftPaddingForYLabels + index * xStep

        // Vertical grid line
        drawLine(
            color = AxisLineColor,
            start = Offset(x, 0f),
            end = Offset(x, chartHeight),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
        )

        // X-axis label
        if (visibleXIndices.contains(index)) {
            val xTextLayoutResult = textMeasurer.measure(
                text = AnnotatedString(monthData.month.take(3)),
                style = TextStyle(fontSize = 10.sp, color = Color.DarkGray)
            )

            drawText(
                textLayoutResult = xTextLayoutResult,
                topLeft = Offset(x - (xTextLayoutResult.size.width / 2), chartHeight + 25f)
            )
        }
    }

    // X-axis line
    drawLine(
        color = AxisLineColor,
        start = Offset(leftPaddingForYLabels, chartHeight),
        end = Offset(size.width, chartHeight),
        strokeWidth = 2.dp.toPx()
    )

    // Y-axis line
    drawLine(
        color = AxisLineColor,
        start = Offset(leftPaddingForYLabels, 0f),
        end = Offset(leftPaddingForYLabels, chartHeight),
        strokeWidth = 2.dp.toPx()
    )
}

private fun createSmoothPaths(points: List<Offset>, chartHeight: Float): Pair<Path, Path> {
    val linePath = Path()
    val fillPath = Path()

    if (points.isEmpty()) return linePath to fillPath

    linePath.moveTo(points.first().x, points.first().y)
    fillPath.moveTo(points.first().x, chartHeight)
    fillPath.lineTo(points.first().x, points.first().y)

    for (i in 1 until points.size) {
        val previous = points[i - 1]
        val current = points[i]
        val midX = (previous.x + current.x) / 2f

        val cp1 = Offset(midX, previous.y)
        val cp2 = Offset(midX, current.y)

        linePath.cubicTo(cp1.x, cp1.y, cp2.x, cp2.y, current.x, current.y)
        fillPath.cubicTo(cp1.x, cp1.y, cp2.x, cp2.y, current.x, current.y)
    }

    fillPath.lineTo(points.last().x, chartHeight)
    fillPath.lineTo(points.first().x, chartHeight)
    fillPath.close()

    return linePath to fillPath
}

private fun DrawScope.drawDataPoints(points: List<Offset>, animatedWidth: Float) {
    points.filter { it.x <= animatedWidth }.forEach { point ->
        // Outer white circle
        drawCircle(
            color = Color.White,
            radius = 5.dp.toPx(),
            center = point
        )
        // Inner colored circle
        drawCircle(
            color = ChartColor,
            radius = 3.dp.toPx(),
            center = point
        )
    }
}