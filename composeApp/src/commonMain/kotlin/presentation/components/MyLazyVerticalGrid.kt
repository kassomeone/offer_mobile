package presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import utils.GlobalDeviceInfo.isMobile

@Composable
fun <T : Any> MyLazyVerticalGrid(
    data: List<T>,
    columns: GridCells = GridCells.Adaptive(350.dp),
    modifier: Modifier = Modifier.fillMaxSize(),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(5.dp),
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(5.dp),
    contentPadding: PaddingValues = PaddingValues(if (isMobile) 0.dp else 8.dp),
    gridState: LazyGridState = rememberLazyGridState(),
    itemContent: @Composable (T) -> Unit,
) {
    LazyVerticalGrid(
        columns = columns,
        state = gridState,
        modifier = modifier,
        verticalArrangement = verticalArrangement,
        horizontalArrangement = horizontalArrangement,
        contentPadding = contentPadding
    ) {
        itemsIndexed(data, key = { index, _ -> index }) { _, item ->
            itemContent(item)
        }
    }
}
