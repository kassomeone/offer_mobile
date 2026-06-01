package presentation.fragments.agent_quotes

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import presentation.components.Tabs
import presentation.screen.quotes_screen.GetQuotes
import utils.Utils.launch
import utils.language.language_manager.LanguageManager


@Composable
fun AgentQuotes() {

    val quoteListModel = remember { AgentUserQuotesViewModel() }
    var selectedTab by remember { mutableStateOf(0) }

    quoteListModel.pendingRefResponse.offerAgent?.let {
        if (it) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth()
            ) {
                Tabs(
                    items = listOf(
                        LanguageManager.currentStrings.validQuotes,
                        LanguageManager.currentStrings.pendingQuotes
                    ),
                    parentWidth = maxWidth,
                    onTabChanged = { index -> selectedTab = index }
                )
            }
        }
    }


    when (selectedTab) {
        0 -> {
            ValidQuotesContent(quoteListModel)
        }

        else -> {
            PendingQuotesContent(quoteListModel)
        }
    }
}

fun moveToQuotes(refNo: String) {

    GetQuotes(
        currentStep = 4,
        refNo = refNo
    ).launch()

}