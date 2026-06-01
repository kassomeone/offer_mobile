package presentation.components.paginatedList

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class PaginationHandler<T : Any>(
    private val state: PaginationState<T>,
    private val coroutineScope: CoroutineScope,
    private val onLoadPage: suspend (page: Int, pageSize: Int) -> List<T>
) {
    fun loadFirstPage() {
        if (state.isLoading) return

        coroutineScope.launch {
            try {
                state.clearItems()
                state.startLoading()
                val items = onLoadPage(0, state.pageSize)
                state.addItems(items)
            } catch (e: Exception) {
                state.setError(e)
            }
        }
    }

    fun loadNextPage() {
        if (state.isLoading || !state.hasMore) return

        coroutineScope.launch {
            try {
                state.startLoading()
                val items = onLoadPage(state.currentPage + 1, state.pageSize)
                state.addItems(items)
                state.incrementPage()
            } catch (e: Exception) {
                state.setError(e)
            }
        }
    }

    fun retry() {
        if (state.localError != null) {
            loadNextPage()
        } else {
            loadFirstPage()
        }
    }
}