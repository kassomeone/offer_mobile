package presentation.fragments.policy_holder

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import presentation.components.MyLazyVerticalGrid
import presentation.components.ItemRow
import presentation.components.LoadingScreen
import presentation.components.NoDataFound
import presentation.components.RetryScreen
import presentation.components.UiStates
import presentation.screen.quotes_screen.spaceBwFields
import utils.language.language_manager.LanguageManager

@Composable
fun PolicyHolderCompose() {

    val viewModel = remember { PolicyHolderViewModel() }
    val state by viewModel.uiState.collectAsState()

    when (state.apiStatus) {
        UiStates.None -> {}
        UiStates.Loading -> LoadingScreen()
        UiStates.Success -> {
            if (viewModel.policyHolder.data.isNullOrEmpty()) {
                NoDataFound()
            } else {

                Spacer(modifier = Modifier.height(spaceBwFields))

                viewModel.policyHolder.data?.let { items ->
                    MyLazyVerticalGrid(data = items) { it ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                                .background(
                                    Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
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
                                    "${LanguageManager.currentStrings.nationalId}:",
                                    it.nationalId.toString()
                                )
                                ItemRow(
                                    "${LanguageManager.currentStrings.dateOfBirth}:",
                                    it.dob.toString()
                                )
                                ItemRow(
                                    "${LanguageManager.currentStrings.fullName}:",
                                    it.fullName.toString()
                                )
                                ItemRow(
                                    "${LanguageManager.currentStrings.mobile}:",
                                    it.mobile ?: "-"
                                )
                            }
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



