package presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import layoutDirection
import utils.AppColors

@Preview
@Composable
fun SliderPreview(){
    SlideDrawer(
        menuContent = {},
        mainContent = {}
    )
}

@Composable
fun SlideDrawer(
    showDrawer: Boolean = true,
    menuWidth: Dp = 230.dp,
    isRtl: Boolean = layoutDirection == LayoutDirection.Rtl,
    menuContent: @Composable ColumnScope.(toggleDrawer: () -> Unit) -> Unit,
    mainContent: @Composable (toggleDrawer: () -> Unit) -> Unit
) {
    val density = LocalDensity.current
    val menuWidthPx = with(density) { menuWidth.toPx() }

    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(0f) }


    val effectiveOffsetX by remember { derivedStateOf { offset.value } }
    val openFraction by remember {
        derivedStateOf {
            (effectiveOffsetX / menuWidthPx).coerceIn(
                0f,
                1f
            )
        }
    }

    val scale = 1f - openFraction * 0.08f
    val cornerRadius = (openFraction * 18).dp
    val overlayAlpha = openFraction * 0.45f

    fun openCloseDrawer() {
        scope.launch {
            if (offset.value == 0f)
                offset.animateTo(
                    menuWidthPx, animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            else
                offset.animateTo(0f, animationSpec = tween(300))
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(AppColors.AppColor)) {

        // Drawer background
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(menuWidth + 10.dp)
                .padding(vertical = 30.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            menuContent { openCloseDrawer() }
        }

        // Main content (animated)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = if (isRtl) -effectiveOffsetX else effectiveOffsetX
                    scaleX = scale
                    scaleY = scale
                    shape = RoundedCornerShape(cornerRadius.toPx())
                    clip = true
                }
                .background(MaterialTheme.colorScheme.background)
                .then(
                    if (showDrawer)
                        Modifier.pointerInput(menuWidthPx, isRtl) {
                            detectDragGestures(
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val adjustedDrag = if (isRtl) -dragAmount.x else dragAmount.x
                                    val new =
                                        (offset.value + adjustedDrag).coerceIn(0f, menuWidthPx)
                                    scope.launch { offset.snapTo(new) }
                                },
                                onDragEnd = {
                                    val shouldOpen = offset.value > menuWidthPx / 2f
                                    scope.launch {
                                        if (shouldOpen) offset.animateTo(menuWidthPx, tween(250))
                                        else offset.animateTo(0f, tween(250))
                                    }
                                }
                            )
                        }
                    else
                        Modifier
                )

        ) {
            mainContent { openCloseDrawer() }

            // Dim background overlay when drawer open
            if (effectiveOffsetX > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = overlayAlpha))
                        .clickable {
                            scope.launch { offset.animateTo(0f, tween(250)) }
                        }
                )
            }
        }
    }
}