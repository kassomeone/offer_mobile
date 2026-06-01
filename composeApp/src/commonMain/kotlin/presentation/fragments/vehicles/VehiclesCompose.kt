package presentation.fragments.vehicles

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import utils.AppConstants
import utils.language.language_manager.LanguageManager

@Composable
fun VehiclesCompose() {

    val viewModel = remember { ShowVehiclesViewModel() }
    val state by viewModel.uiState.collectAsState()

    when (state.apiStatus) {
        UiStates.None -> {}
        UiStates.Loading -> LoadingScreen()
        UiStates.Success -> {
            if (viewModel.vehicleList.data.isNullOrEmpty()) {
                NoDataFound()
            } else {
                viewModel.vehicleList.data?.let { items ->
                    MyLazyVerticalGrid(
                        data = items
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth()
                                .padding(vertical = 8.dp),
                            shape = RoundedCornerShape(AppConstants.cardCornerRadius),
                            elevation = CardDefaults.cardElevation(3.dp)
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                                    .background(Color.White) // Set background color here
                                    .padding(12.dp)
                            ) {
                                ItemRow(
                                    "${LanguageManager.currentStrings.make}:",
                                    it.make.toString()
                                )
                                ItemRow(
                                    "${LanguageManager.currentStrings.sequenceNo}:",
                                    it.sequenceNo.toString()
                                )
                                ItemRow(
                                    "${LanguageManager.currentStrings.customNumber}:",
                                    it.customNo ?: "-"
                                )
                                ItemRow(
                                    "${LanguageManager.currentStrings.plateNo}:",
                                    it.plateNo.toString()
                                )
                                ItemRow(
                                    "${LanguageManager.currentStrings.manufactureYear}:",
                                    it.manufactureYear.toString()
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