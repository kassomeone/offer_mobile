package presentation.fragments.dashboard

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import models.Policy
import org.koin.compose.koinInject
import presentation.components.ItemRow
import presentation.components.LoadingScreen
import presentation.components.MyLazyVerticalGrid
import presentation.components.NoDataFound
import presentation.components.RetryScreen
import presentation.components.UiStates
import presentation.fragments.ticket.extractDateFromTimestamp
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppColors
import utils.GlobalDeviceInfo.isMobile
import utils.Utils.conditionalFillMaxWidth
import utils.language.language_manager.LanguageManager


@Composable
fun Dashboard() {

    val viewModel = koinInject<DashboardViewModel>()
    val state by viewModel.uiState.collectAsState()

    when (state.apiStatus) {
        UiStates.None -> {}
        UiStates.Loading -> LoadingScreen()
        UiStates.Success -> {


            Column(modifier = Modifier.fillMaxSize()) {

                Spacer(modifier = Modifier.height(spaceBwFields * 2))

                Card(
                    modifier = Modifier.conditionalFillMaxWidth(isMobile = isMobile)
                        .background(Color.Transparent, shape = RoundedCornerShape(16.dp))
                        .padding(vertical = 8.dp)
                        .then(
                            if (isMobile) Modifier
                            else Modifier.width(300.dp)
                        ),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.conditionalFillMaxWidth(isMobile = isMobile)
                            .background(Color.White) // Set background color here
                            .padding(12.dp)
                    ) {
                        ItemRow(
                            LanguageManager.currentStrings.activePolicies,
                            viewModel.dashboardData.activePolicies.toString()
                        )
                        ItemRow(
                            LanguageManager.currentStrings.expiredPolicies,
                            viewModel.dashboardData.expiredPolicies.toString()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spaceBwFields * 2))

                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = LanguageManager.currentStrings.purchasedPolicies,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(spaceBwFields))
                if (viewModel.dashboardData.policies.isEmpty()) {
                    NoDataFound()
                } else {
                    Column {

                        MyLazyVerticalGrid(data = viewModel.dashboardData.policies) {
                            PurchasedPolicyCardDashboard(it)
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
private fun PurchasedPolicyCardDashboard(it: Policy) {

    var progress by remember { mutableStateOf(0f) }
    val targetProgress = it.expiryPercentage?.let { percentage ->
        (percentage / 100f).coerceAtMost(1f)
    } ?: 0.0f

    LaunchedEffect(Unit) {
        progress = targetProgress
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(
            durationMillis = 1000,
            easing = FastOutSlowInEasing
        )
    )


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
            ItemRow("${LanguageManager.currentStrings.policyNumber} :", it.policyNo.toString())
            ItemRow("${LanguageManager.currentStrings.sequenceNo} :", it.sequence.toString())
            ItemRow(
                "${LanguageManager.currentStrings.expireOn} :",
                extractDateFromTimestamp(it.expiryDate.toString())
            )


            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.LightGray)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .background(AppColors.AppColor)
                )
            }
        }
    }
}

