package presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import utils.GlobalDeviceInfo.isMobile

@Composable
fun CustomFlowLayout(
    modifier: Modifier = Modifier,
    horizontalArrangement : Arrangement.Horizontal = Arrangement.spacedBy(10.dp),
    verticalArrangement : Arrangement.Vertical= Arrangement.spacedBy(10.dp),
    maxItemsInEachRow : Int = if (isMobile) 1 else 10,
    content: @Composable () -> Unit
) {

    FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement,
        maxItemsInEachRow = maxItemsInEachRow
    ){ content() }

}
