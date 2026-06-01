package presentation.screen.quotes_screen.quotes_list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import models.QuotesListResponse
import models.ResponseTPL
import presentation.components.Tabs
import presentation.screen.quotes_screen.spaceBwFields
import utils.GlobalDeviceInfo.isMobile
import utils.GlobalDeviceInfo.isTablet
import utils.language.language_manager.LanguageManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListOfAllCompanies(
    onDismiss: () -> Unit,
    data: QuotesListResponse?,
    onSelected: (ResponseTPL) -> Unit
) {

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var parentWidth by remember { mutableStateOf(0.dp) }
    val current = LocalDensity.current
    var selectedTab by remember { mutableStateOf(0) }

    ModalBottomSheet(
        modifier = Modifier.fillMaxWidth(),
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        val tabWidth =
            if (isMobile) parentWidth else if (isTablet) parentWidth / 2 else parentWidth / 4

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 10.dp)
                .onGloballyPositioned { coordinates ->
                    parentWidth = with(current) { coordinates.size.width.toDp() }
                }
        ) {

            Tabs(
                items = listOf(
                    LanguageManager.currentStrings.thirdParty,
                    LanguageManager.currentStrings.comprehensive
                ),
                parentWidth = tabWidth,
                onTabChanged = { index -> selectedTab = index }
            )

            Spacer(modifier = Modifier.height(20.dp))

            val width = 220.dp
            val height = 240.dp

            data?.let { quote ->

                val allItem = when (selectedTab) {
                    0 -> quote.responseTPL
                    else -> quote.responseComp
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(if (isMobile) 1 else if (isTablet) 3 else 5),
                    horizontalArrangement = Arrangement.spacedBy(spaceBwFields),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(max = 9000.dp)
                ) {
                    items(allItem) { quote ->
                        quote?.let {
                            CompanyCard(
                                removeCloseButton = true,
                                quote = quote,
                                modifier = Modifier.fillMaxWidth().then(
                                    other = if (isMobile) Modifier
                                    else Modifier.height(height)
                                ).clickable {
                                    onSelected(quote)
                                })
                        }
                    }
                }
            }
        }
    }
}