package presentation.fragments.agent_quotes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import presentation.components.ItemRow
import presentation.components.LoadingScreen
import presentation.components.NoDataFound
import presentation.components.PaginatedList
import presentation.components.RetryScreen
import presentation.components.UiStates
import presentation.fragments.agent_quotes.models.Content
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppColors
import utils.Utils.parseDateTime
import utils.language.language_manager.LanguageManager

@Composable
fun PendingQuotesContent(quoteListModel: AgentUserQuotesViewModel) {
    val state by quoteListModel.pendingUiState.collectAsState()

    when (state.apiStatus) {
        UiStates.None -> {}
        UiStates.Loading -> LoadingScreen()
        UiStates.Success -> {
            quoteListModel.pendingRefResponse.quotes?.content?.let {
                if (it.isEmpty()){
                    NoDataFound()
                }else{
                    Spacer(modifier = Modifier.height(spaceBwFields))
                    Column {

                        PaginatedList(
                            items = quoteListModel.pendingRefResponse.quotes?.content!!,
                            paginationState = quoteListModel.paginationState,
                            onLoadMore = { nextIndex ->
                                quoteListModel.searchPendingQuotes(nextIndex)
                            },
                            loadingContent = { CircularProgressIndicator() },
                            itemContent = { policy ->
                                quoteListModel.createPolicyHolder(policy.id) { refNo ->
                                    moveToQuotes(refNo)
                                }
                            }
                        )

                        /*PendingQuotesList(quotes = it, onProceed = { quote ->
                            quoteListModel.createPolicyHolder(quote?.id) { refNo ->
                                moveToQuotes(refNo)
                            }
                        })*/
                    }
                }

            } ?: NoDataFound()

        }

        UiStates.Error -> {
            RetryScreen(
                message = LanguageManager.currentStrings.retry,
                onRetry = {
                    quoteListModel.retry()
                }
            )
        }
    }
}

@Composable
private fun PendingQuotesList(quotes: List<Content?>, onProceed: (Content?) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        items(quotes) { quote ->
            PendingQuoteCard(quote, {
                onProceed(it)
            })
        }
    }
}

@Composable
private fun PendingQuoteCard(
    quote: Content?,
    onProceed: (Content?) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
            .background(Color.Transparent)
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA))
    ) {

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
                .background(Color.White)
                .padding(12.dp)
        ) {
            val date = quote?.createdAt.toString().parseDateTime()
            val formatedDate = "${date?.first} ${date?.second}"

            val effectiveDate = quote?.effectiveDate.toString().parseDateTime()
            val effectiveFormatedDate = "${date?.first} ${date?.second}"


            ItemRow("${LanguageManager.currentStrings.nationalID}:", quote?.nationalId.toString())
            ItemRow("${LanguageManager.currentStrings.createdAt}:", formatedDate)
            ItemRow("${LanguageManager.currentStrings.sequenceNo}:", quote?.sequenceNo.toString())
            ItemRow("${LanguageManager.currentStrings.type}:", quote?.type.toString())
            ItemRow("${LanguageManager.currentStrings.effectiveDate}:", effectiveFormatedDate)
            ItemRow("${LanguageManager.currentStrings.mobile}:", quote?.mobile.toString())

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = "${LanguageManager.currentStrings.refNo}:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                val style = if (quote?.referenceNo == null)
                    MaterialTheme.typography.bodyMedium
                else TextStyle(
                    color = AppColors.AppColor,
                    fontWeight = FontWeight.Normal,
                    textDecoration = TextDecoration.Underline
                )

                Text(
                    modifier = Modifier.weight(1f).clickable {
                        quote?.referenceNo?.let { refNo ->
                            moveToQuotes(refNo)
                        }
                    },
                    text = quote?.referenceNo ?: "---",
                    color = if (quote?.referenceNo == null) Color.Unspecified else AppColors.AppColor,
                    style = style
                )
            }

            Button(modifier = Modifier.fillMaxWidth(), onClick = {
                onProceed(quote)
            }) {
                Text(
                    color = AppColors.textColorOnAppColorBackground,
                    text = LanguageManager.currentStrings.proceed
                )
            }
        }
    }
}