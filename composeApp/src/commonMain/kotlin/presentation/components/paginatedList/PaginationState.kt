package presentation.components.paginatedList

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
class PaginationState<T : Any>(
    initialPage: Int = 0,
    pageSize: Int = 10,
    totalItems: Int = 0,
    isLoading: Boolean = false,
) {
    var currentPage by mutableStateOf(initialPage)
    var totalItems by mutableStateOf(totalItems)
    var pageSize by mutableStateOf(pageSize)
    var isLoading by mutableStateOf(isLoading)
    var hasMore by mutableStateOf(true)
    var localError: Throwable? by mutableStateOf(null)
    
    private val _items = mutableListOf<T>()
    val items: List<T> get() = _items
    
    fun addItems(newItems: List<T>) {
        _items.addAll(newItems)
        hasMore = newItems.size == pageSize
        isLoading = false
        localError = null
    }
    
    fun clearItems() {
        _items.clear()
        currentPage = 0
        hasMore = true
        isLoading = false
        localError = null
    }
    
    fun setError(throwable: Throwable) {
        localError = throwable
        isLoading = false
    }
    
    fun startLoading() {
        isLoading = true
        localError = null
    }
    
    fun incrementPage() {
        currentPage++
    }
}