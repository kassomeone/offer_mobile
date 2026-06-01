package presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.Blue
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import utils.AppColors

@Composable
fun Tabs(
    modifier: Modifier = Modifier,
    items: List<String>,
    parentWidth: Dp,
    onTabChanged: (Int) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }

    CustomTab(
        items = items,
        modifier = modifier,
        tabBackgroundColor = AppColors.cardBackgroundColor,
        tabWidth = (parentWidth / items.size),
        selectedItemIndex = selectedTab,
        selectedTabColor = AppColors.AppColor,
        onClick = {
            selectedTab = it
            onTabChanged(selectedTab)
        },
    )
}

@Composable
fun CustomTab(
    selectedItemIndex: Int,
    items: List<String>,
    modifier: Modifier = Modifier,
    tabWidth: Dp = 150.dp,
    selectedTabColor: Color = White,
    tabBackgroundColor: Color = Blue,
    onClick: (index: Int) -> Unit,
) {
    val padding = 0.dp

    val indicatorOffset: Dp by animateDpAsState(
        targetValue = (tabWidth * selectedItemIndex) + padding,
        animationSpec = tween(easing = LinearEasing),
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(tabBackgroundColor)
            .padding(padding)
            .height(intrinsicSize = IntrinsicSize.Min),
    ) {
        MyTabIndicator(
            indicatorWidth = tabWidth,
            indicatorOffset = indicatorOffset,
            indicatorColor = selectedTabColor,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clip(RectangleShape),
        ) {
            items.forEachIndexed { index, tab ->
                MyTabItem(
                    isSelected = selectedItemIndex == index,
                    onClick = { onClick(index) },
                    tabWidth = tabWidth,
                    text = tab,
                )
            }
        }
    }
}

@Composable
private fun MyTabItem(
    isSelected: Boolean,
    onClick: () -> Unit,
    tabWidth: Dp,
    text: String,
) {
    val tabTextColor: Color by animateColorAsState(
        targetValue = if (isSelected) {
            White
        } else {
            Black
        },
        animationSpec = tween(easing = LinearEasing),
    )
    Text(
        modifier = Modifier
            .clip(RectangleShape)
            .clickable { onClick() }
            .width(tabWidth)
            .fillMaxHeight()
            .padding(
                vertical = 8.dp,
                horizontal = 12.dp,
            ),
        style = TextStyle(
            fontSize = 14.sp,
        ),
        text = text,
        color = tabTextColor,
        textAlign = TextAlign.Center,
    )
}