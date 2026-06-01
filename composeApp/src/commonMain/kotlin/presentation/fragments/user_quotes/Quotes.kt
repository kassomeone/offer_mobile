package presentation.fragments.user_quotes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import presentation.components.ItemRow
import presentation.components.LoadingScreen
import presentation.components.MyLazyVerticalGrid
import presentation.components.NoDataFound
import presentation.components.RetryScreen
import presentation.components.UiStates
import presentation.screen.quotes_screen.GetQuotes
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppColors
import utils.Utils.launch
import utils.Utils.parseDateTime
import utils.language.language_manager.LanguageManager


@Composable
fun Quotes() {

    val quoteListModel = remember { UserQuotesViewModel() }
    val state by quoteListModel.uiState.collectAsState()

    when (state.apiStatus) {
        UiStates.None -> {}
        UiStates.Loading -> LoadingScreen()
        UiStates.Success -> {
            if (quoteListModel.quotesList.data.isNullOrEmpty()) {
                NoDataFound()
            } else {
                Spacer(modifier = Modifier.height(spaceBwFields))
                Column {
                    QuotesList(quoteListModel.quotesList.data!!)
                }
            }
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
private fun QuotesList(quotes: List<models.user_quotes_list.Data>) {

    MyLazyVerticalGrid(data = quotes) { quote ->
        QuoteCard(quote)
    }

    /*LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        items(quotes) { driver ->
            QuoteCard(driver!!)
        }
    }*/
}

@Composable
private fun QuoteCard(quote: models.user_quotes_list.Data?) {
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
            val date = quote?.expiresIn.toString().parseDateTime()
            val formatedDate = "${date?.first} ${date?.second}"


            ItemRow("${LanguageManager.currentStrings.quotesRefId}:", quote?.referenceNo.toString())
            ItemRow("${LanguageManager.currentStrings.expiredIn}:", formatedDate)
            ItemRow("${LanguageManager.currentStrings.nationalID}:", quote?.nationalId.toString())
            ItemRow("${LanguageManager.currentStrings.vehicle}:", quote?.vehicle.toString())
            ItemRow("${LanguageManager.currentStrings.type}:", quote?.insuranceType.toString())

            Button(modifier = Modifier.fillMaxWidth(), onClick = {

                GetQuotes(
                    currentStep = 4,
                    refNo = quote?.referenceNo
                ).launch()

            }) {
                Text(
                    color = AppColors.textColorOnAppColorBackground,
                    text = LanguageManager.currentStrings.goToQuote
                )
            }
        }
    }
}
