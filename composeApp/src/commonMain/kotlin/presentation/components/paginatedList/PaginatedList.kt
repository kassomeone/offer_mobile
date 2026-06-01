package presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import presentation.components.paginatedList.PaginationState

@Composable
fun <T : Any> PaginatedList(
    items: List<T>,
    paginationState: PaginationState<T>,
    columns: Int = 2,
    onLoadMore: (nextPage: Int) -> Unit,
    itemContent: @Composable (T) -> Unit,
    loadingContent: @Composable () -> Unit,
    errorContent: @Composable (T) -> Unit = {}
) {
    var currentPage by remember { mutableIntStateOf(paginationState.currentPage) }

    val gridState = rememberLazyGridState()

    val shouldLoadMore = remember(items.size) {
        derivedStateOf {
            val lastVisibleItem =
                gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0

            lastVisibleItem >= items.size - 3 &&
                    items.size < paginationState.totalItems
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && !paginationState.isLoading) {
            if (items.size < paginationState.totalItems) {
                onLoadMore(currentPage)
                currentPage++
            }
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(350.dp),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        contentPadding = PaddingValues(8.dp)
    ) {
        items(items) { item ->
            itemContent(item)
        }

        if (paginationState.isLoading) {
            item(
                span = { GridItemSpan(columns) } // 👈 full width loader
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    loadingContent()
                }
            }
        }
    }
}

/*

@Composable
fun <T : Any> PaginatedList(
    items: List<T>,
    paginationState: PaginationState<T>,
    onLoadMore: (nextPage: Int) -> Unit,
    itemContent: @Composable (T) -> Unit,
    loadingContent: @Composable () -> Unit,
    errorContent: @Composable (T) -> Unit = {}
) {
    var currentPage = remember { paginationState.currentPage }
    val listState = rememberLazyListState()

    val shouldLoadMore = remember(items.size) {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            println("sizeDifferenceCheck item size = ${items.size}")
            lastVisible >= items.size - 3 && items.size < paginationState.totalItems
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && !paginationState.isLoading) {
            //val nextPage = (items.size / 10)
            if (items.size < paginationState.totalItems) {
                onLoadMore(currentPage)
                currentPage++
            }
        }
    }


    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        items(items) { item ->
            itemContent(item)
        }

        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    loadingContent()
                }
            }
        }
    }
}*/
