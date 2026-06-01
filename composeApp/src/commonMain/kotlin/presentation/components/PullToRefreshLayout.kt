package presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
fun PullToRefreshLayout(
    modifier: Modifier = Modifier.fillMaxWidth(),
    onRefresh: (onDataRefreshed: () -> Unit) -> Unit,
    content: @Composable () -> Unit
) {
    var refreshing by remember { mutableStateOf(false) }
    val state = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = {
            refreshing = true
            onRefresh {
                refreshing = false
            }
        },
        state = state,
        modifier = modifier
    ) {
        content()
    }
}

