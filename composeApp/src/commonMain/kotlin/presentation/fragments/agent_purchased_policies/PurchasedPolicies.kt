package presentation.fragments.agent_purchased_policies

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.ic_download
import org.jetbrains.compose.resources.painterResource
import presentation.components.CustomButton
import presentation.components.ItemRow
import presentation.components.LoadingScreen
import presentation.components.NoDataFound
import presentation.components.PaginatedList
import presentation.components.RetryScreen
import presentation.components.UiStates
import presentation.fragments.agent_dashboard.models.Policy
import presentation.fragments.ticket.extractDateFromTimestamp
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppColors
import utils.language.language_manager.LanguageManager


@Composable
fun AgentPurchasedPolicies() {

    val viewModel = remember { AgentPurchasedPoliciesViewModel() }
    val state by viewModel.uiState.collectAsState()
    var filterValueSheet by remember { mutableStateOf(false) }

    when (state.apiStatus) {
        UiStates.None -> {}
        UiStates.Loading -> LoadingScreen()
        UiStates.Success -> {
            if (viewModel.purchasedPoliciesByUser.policies.isNullOrEmpty()) {
                NoDataFound()
            } else {
                Column {
                    Spacer(modifier = Modifier.height(spaceBwFields))
                    CustomButton(
                        modifier = Modifier.align(androidx.compose.ui.Alignment.End),
                        text = LanguageManager.currentStrings.filterText,
                        onClick = { filterValueSheet = true }
                    )
                    Spacer(modifier = Modifier.height(spaceBwFields))

                    viewModel.purchasedPoliciesByUser.policies?.let { policies ->
                        PaginatedList(
                            items = policies,
                            paginationState = viewModel.paginationState,
                            onLoadMore = { nextIndex ->
                                viewModel.getPurchasedPolicies(nextIndex)
                            },
                            loadingContent = { CircularProgressIndicator() },
                            itemContent = { policy ->
                                PurchasedPolicyCard(policy, viewModel)
                            }
                        )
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

    if (filterValueSheet) {
        FilterBottomSheet(
            onDismiss = { filterValueSheet = false },
            onSearchClicked = { company, type, referenceNo, startDate, endDate ->
                filterValueSheet = false
                viewModel.getPurchasedPolicies(0)
            },
        )
    }

}

@Composable
fun PurchasedPolicyCard(it: Policy?, purchasedPoliciesViewModel: AgentPurchasedPoliciesViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth()
            .background(Color.Transparent, shape = RoundedCornerShape(16.dp))
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        val isExpired = it?.expired == true
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
                .background(Color.White) // Set background color here
                .padding(12.dp)
        ) {
            ItemRow("${LanguageManager.currentStrings.nationalId}:", it?.nationalId ?: "-")
            ItemRow("${LanguageManager.currentStrings.name}:", it?.name ?: "-")
            ItemRow("${LanguageManager.currentStrings.referenceNo}:", it?.referenceNo ?: "-")
            ItemRow("${LanguageManager.currentStrings.company}:", it?.company ?: "-")
            ItemRow(
                "${LanguageManager.currentStrings.issueDate}:",
                extractDateFromTimestamp(it?.issueDate.toString())
            )
            ItemRow(
                "${LanguageManager.currentStrings.expireDate}:",
                extractDateFromTimestamp(it?.expiryDate.toString())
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

            Row(verticalAlignment = CenterVertically) {

                Text(
                    modifier = Modifier.weight(1f),
                    text = LanguageManager.currentStrings.status,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                        .padding(5.dp)
                        .background(
                            if (isExpired)
                                Color.Yellow else AppColors.ToastSuccess,
                            RoundedCornerShape(5.dp)
                        ),
                    color = Color.White,
                    text = if (isExpired) LanguageManager.currentStrings.EXPIRED else LanguageManager.currentStrings.VALID,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Row(verticalAlignment = CenterVertically) {

                Text(
                    modifier = Modifier.weight(1f),
                    text = LanguageManager.currentStrings.downloadIssuePolicy,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = {
                        if (it?.downloadingPolicy == false)
                            purchasedPoliciesViewModel.download(it)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    if (it?.downloadingPolicy == true) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(20.dp)
                                .align(CenterVertically)
                        )
                    } else {
                        Icon(
                            painter = painterResource(Res.drawable.ic_download),
                            contentDescription = null,
                            tint = AppColors.AppColor
                        )
                    }
                }
            }

            Row(verticalAlignment = CenterVertically) {

                Text(
                    modifier = Modifier.weight(1f),
                    text = LanguageManager.currentStrings.downloadReceipt,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = {
                        if (it?.downloadingReceipt == false)
                            purchasedPoliciesViewModel.downloadErp(it)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    if (it?.downloadingReceipt == true) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            painter = painterResource(Res.drawable.ic_download),
                            contentDescription = null,
                            tint = AppColors.AppColor
                        )
                    }
                }
            }
        }
    }
}

