package presentation.fragments.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import models.payment_transactions.PaymentTransactionsResponseItem
import presentation.components.MyLazyVerticalGrid
import presentation.components.ItemRow
import presentation.components.LoadingScreen
import presentation.components.NoDataFound
import presentation.components.RetryScreen
import presentation.components.UiStates
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppColors
import utils.language.language_manager.LanguageManager

@Composable
fun Orders() {

    val ordersViewModel = remember { OrdersViewModel() }
    val state by ordersViewModel.uiState.collectAsState()

    when (state.apiStatus) {
        UiStates.None -> {}
        UiStates.Loading -> LoadingScreen()
        UiStates.Success -> {
            if (ordersViewModel.paymentTransactions.isEmpty()) {
                NoDataFound()
            } else {
                Spacer(modifier = Modifier.height(spaceBwFields))
                Column {
                    TransactionList(ordersViewModel.paymentTransactions)
                }
            }
        }

        UiStates.Error -> {
            RetryScreen(
                message = LanguageManager.currentStrings.retry,
                onRetry = {
                    ordersViewModel.retry()
                }
            )
        }
    }
}


@Composable
private fun TransactionList(transactions: MutableList<PaymentTransactionsResponseItem>) {

    MyLazyVerticalGrid(
        data = transactions,
    ) { transaction ->
        TransactionCard(transaction)
    }

    /*LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        items(transactions) { transaction ->
            TransactionCard(transaction)
        }
    }*/
}


@Composable
private fun TransactionCard(transaction: PaymentTransactionsResponseItem) {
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
                .background(Color.White) // Set background color here
                .padding(12.dp)
        ) {

            val paymentPending = transaction.paymentStatus.toString() == "0"
            val policyPending = transaction.policyStatus.toString() == "0"

            ItemRow("${LanguageManager.currentStrings.referenceNo}:", transaction.referenceNo.toString())
            ItemRow("${LanguageManager.currentStrings.nationalID}:", transaction.nationalId.toString())
            ItemRow("${LanguageManager.currentStrings.amount}:", transaction.amount.toString(),true)

            Row(verticalAlignment = Alignment.CenterVertically) {

                Text(
                    modifier = Modifier.weight(1f),
                    text = LanguageManager.currentStrings.paymentStatus,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    modifier = Modifier.weight(1f)
                        .padding(5.dp)
                        .background(
                            if (paymentPending)
                                AppColors.ExpiredButtonColor else AppColors.ToastSuccess,
                            RoundedCornerShape(5.dp)
                        ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    text = if (paymentPending) LanguageManager.currentStrings.PENDING else LanguageManager.currentStrings.SUCCESS,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {

                Text(
                    modifier = Modifier.weight(1f),
                    text = LanguageManager.currentStrings.policyStatus,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    modifier = Modifier.weight(1f)
                        .padding(5.dp)
                        .background(
                            if (policyPending)
                                AppColors.ExpiredButtonColor else AppColors.ToastSuccess,
                            RoundedCornerShape(5.dp)
                        ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    text = if (policyPending) LanguageManager.currentStrings.PENDING else LanguageManager.currentStrings.SUCCESS,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

        }
    }
}


