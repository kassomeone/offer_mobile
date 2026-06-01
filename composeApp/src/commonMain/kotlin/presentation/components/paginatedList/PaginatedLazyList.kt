package presentation.components.paginatedList

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import kotlinx.coroutines.CoroutineScope

@Composable
fun <T : Any> PaginatedLazyList(
    state: PaginationState<T>,
    modifier: Modifier = Modifier,
    lazyListState: LazyListState = rememberLazyListState(),
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
    onLoadPage: suspend (page: Int, pageSize: Int) -> List<T>,
    itemContent: @Composable (T) -> Unit,
    loadingContent: @Composable (() -> Unit)? = null,
    errorContent: @Composable ((Throwable?, () -> Unit) -> Unit)? = null,
    emptyContent: @Composable (() -> Unit)? = null,
    loadThreshold: Int = 5
) {
    val handler = remember(state, coroutineScope) {
        PaginationHandler(state, coroutineScope, onLoadPage)
    }
    
    // Load first page on initial composition
    LaunchedEffect(Unit) {
        if (state.items.isEmpty() && !state.isLoading && state.localError == null) {
            handler.loadFirstPage()
        }
    }
    
    // Detect when to load next page
    LaunchedEffect(lazyListState.layoutInfo.visibleItemsInfo) {
        val layoutInfo = lazyListState.layoutInfo
        val totalItems = layoutInfo.totalItemsCount
        val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
        
        if (lastVisibleItem >= totalItems - loadThreshold &&
            totalItems <= state.totalItems &&
            !state.isLoading && 
            state.hasMore && 
            state.localError == null) {
            handler.loadNextPage()
        }
    }
    
    LazyColumn(
        modifier = modifier,
        state = lazyListState
    ) {
        items(state.items.size) { index ->
            itemContent(state.items[index])
        }
        
        // Loading indicator
        if (state.isLoading) {
            item {
                loadingContent?.invoke() ?: DefaultLoadingIndicator()
            }
        }
        
        // Error state
        state.localError?.let { error ->
            item {
                errorContent?.invoke(error, handler::retry) 
                    ?: DefaultErrorContent(error, handler::retry)
            }
        }
        
        // Empty state
        if (state.items.isEmpty() && !state.isLoading && state.localError == null) {
            item {
                emptyContent?.invoke() ?: DefaultEmptyContent()
            }
        }
    }
}

// Default components
@Composable
private fun DefaultLoadingIndicator() {
    // Your default loading indicator implementation
    Text("Loading...")
}

@Composable
private fun DefaultErrorContent(error: Throwable?, onRetry: () -> Unit) {
    Column {
        Text("Error: ${error?.message ?: "Unknown error"}")
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

@Composable
private fun DefaultEmptyContent() {
    Text("No items found")
}