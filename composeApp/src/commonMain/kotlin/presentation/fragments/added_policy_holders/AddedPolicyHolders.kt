package presentation.fragments.added_policy_holders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import isClient
import org.koin.compose.koinInject
import presentation.components.ItemRow
import presentation.components.LoadingScreen
import presentation.components.MyLazyVerticalGrid
import presentation.components.NoDataFound
import presentation.components.RetryScreen
import presentation.components.UiStates
import presentation.fragments.added_policy_holders.models.PolicyHolderResponseItem
import utils.AppColors
import utils.Utils.parseDateTime
import utils.language.language_manager.LanguageManager

@Composable
fun AddedPolicyHolders() {


    val viewModel = koinInject<AddedPolicyHoldersViewModel>()
    val state by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(top = 20.dp)) {

        Box(modifier = Modifier.weight(1f)) {
            when (state.apiStatus) {
                UiStates.None -> {}
                UiStates.Loading -> LoadingScreen()
                UiStates.Success -> {
                    if (viewModel.policyHoldersList.isEmpty()) {
                        NoDataFound()
                    } else {

                        MyLazyVerticalGrid(
                            data = viewModel.policyHoldersList,
                        ) { policyHolder ->
                            PolicyHolderItem(policyHolder)
                        }

                    }
                }

                UiStates.Error -> {
                    RetryScreen(
                        message = LanguageManager.currentStrings.retry,
                        onRetry = { viewModel.retry() }
                    )
                }
            }
        }

        /*FloatingActionButton(
            modifier = Modifier.align(androidx.compose.ui.Alignment.End),
            onClick = { viewModel.showDialog = true },
            shape = CircleShape
        ) {
            Icon(
                imageVector = Icons.Default.Add, tint = Color.White, contentDescription = "Edit Icon"
            )
        }*/

        /*Button(
            modifier = Modifier.fillMaxWidth().align(Alignment.CenterHorizontally),
            onClick = { viewModel.showDialog = true }
        ) {
            Text(
                text = LanguageManager.currentStrings.addPolicyHolder,
                color = AppColors.textColorOnAppColorBackground
            )
        }*/
    }


    /*if (viewModel.showDialog) {
        AddPolicyHolderDialog(
            onDismiss = { viewModel.showDialog = false },
            onPolicyHolderAdded = {
                viewModel.retry()
            }
        )
    }*/
}

@Composable
fun PolicyHolderItem(item: PolicyHolderResponseItem) {
    Card(
        modifier = Modifier.fillMaxWidth()
            .background(Color.Transparent)
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.cardBackgroundColor)
    ) {

        val date = item.createdDate.toString().parseDateTime()
        val formatedDate = "${date?.first} ${date?.second}"


        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
                .background(Color.White)
                .padding(12.dp)
        ) {
            ItemRow("${LanguageManager.currentStrings.addedAt}:", formatedDate)
            ItemRow(
                "${LanguageManager.currentStrings.nationalId}:",
                item.clientNationalId.toString()
            )
            ItemRow("${LanguageManager.currentStrings.mobile}:", item.clientMobile.toString())

            if (!isClient) {
                val date = item.validUntil.toString().parseDateTime()
                val formatedDate = "${date?.first} ${date?.second}"

                ItemRow(
                    "${LanguageManager.currentStrings.validUntil}:",
                    formatedDate,
                    isError = item.expired == true
                )
            }
        }
    }
}
