package presentation.fragments.agent_dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import presentation.components.ItemRow
import presentation.components.LoadingScreen
import presentation.components.NoDataFound
import presentation.components.PaginatedList
import presentation.components.RetryScreen
import presentation.components.UiState
import presentation.components.UiStates
import presentation.fragments.agent_dashboard.models.Policy
import presentation.fragments.ticket.extractDateFromTimestamp
import presentation.screen.quotes_screen.spaceBwFields
import utils.language.language_manager.LanguageManager

@Composable
fun DataSection(viewModel: AgentDashboardViewModel, state: UiState) {

    when (state.apiStatus) {
        UiStates.None -> {}
        UiStates.Loading -> LoadingScreen()
        UiStates.Success -> {
            Column(modifier = Modifier.fillMaxSize()) {

                Spacer(modifier = Modifier.height(spaceBwFields * 2))

                if (viewModel.dashboardData.policies?.isEmpty() == true) {
                    NoDataFound()
                } else {
                    viewModel.dashboardData.policies?.let {
                        Column {

                            PaginatedList(
                                items = viewModel.dashboardData.policies!!,
                                paginationState = viewModel.paginationState,
                                onLoadMore = { nextIndex ->
                                    viewModel.getDashboard(nextIndex)
                                },
                                loadingContent = { CircularProgressIndicator() },
                                itemContent = { policy ->
                                    PolicyCardDashboard(policy)
                                }
                            )

                            /*it.forEachIndexed { index, policy ->
                                PolicyCardDashboard(policy)
                            }*/
                        }
                    }

                }
            }
        }

        UiStates.Error -> {
            RetryScreen(
                message = LanguageManager.currentStrings.retry,
                onRetry = {
                    viewModel.retry()
                }
            )
        }
    }
}

@Composable
fun PolicyCardDashboard(it: Policy?) {
    Card(
        modifier = Modifier.fillMaxWidth()
            .background(Color.Transparent, shape = RoundedCornerShape(16.dp))
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
                .background(Color.White) // Set background color here
                .padding(12.dp)
        ) {
            ItemRow(
                "${LanguageManager.currentStrings.refNo} :",
                it?.referenceNo.toString()
            )
            ItemRow(
                "${LanguageManager.currentStrings.policyEffectiveDate} :",
                extractDateFromTimestamp(it?.expiryDate.toString())
            )
            ItemRow(
                "${LanguageManager.currentStrings.type} :",
                it?.type.toString()
            )
            ItemRow(
                "${LanguageManager.currentStrings.amount} (SAR) :",
                it?.amount.toString()
            )
            ItemRow(
                "${LanguageManager.currentStrings.commission} %:",
                it?.agentCommissionReport?.commission.toString() + "%"
            )
            ItemRow(
                "${LanguageManager.currentStrings.commission} (SAR):",
                it?.agentCommissionReport?.commissionAmount.toString()
            )
        }
    }
}
