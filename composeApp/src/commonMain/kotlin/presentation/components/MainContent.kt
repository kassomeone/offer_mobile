package presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import presentation.screen.home_screen.SingleNavItem

@Composable
fun MainContent(
    showMenuIcon : Boolean = true,
    item: SingleNavItem,
    onOpenDrawer: () -> Unit
) {

    val backIcon =
        if (showMenuIcon) Icons.Default.Menu
        else Icons.AutoMirrored.Filled.KeyboardArrowLeft

    CustomScaffold(
        title = item.title,
        navigationIcon = backIcon,
        onBackPressed = if (showMenuIcon) onOpenDrawer else null,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    start = 16.dp,
                    end = 16.dp,
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                ).imePadding()
        )
        { item.content() }
    }
}