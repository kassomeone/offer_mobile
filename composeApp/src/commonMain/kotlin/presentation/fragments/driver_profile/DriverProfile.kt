package presentation.fragments.driver_profile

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
import models.show_driver_list_by_userId.Data
import presentation.components.MyLazyVerticalGrid
import presentation.components.ItemRow
import presentation.components.LoadingScreen
import presentation.components.NoDataFound
import presentation.components.RetryScreen
import presentation.components.UiStates
import presentation.screen.quotes_screen.spaceBwFields
import utils.language.language_manager.LanguageManager

@Composable
fun driverProfile() {

    val viewModel = remember { DriverProfileViewModel() }
    val state by viewModel.uiState.collectAsState()

    when (state.apiStatus) {
        UiStates.None -> {}
        UiStates.Loading -> LoadingScreen()
        UiStates.Success -> {
            if (viewModel.driverList.data.isNullOrEmpty()) {
                NoDataFound()
            } else {
                Spacer(modifier = Modifier.height(spaceBwFields))
                Column {
                    if (viewModel.driverList.data != null) {
                        DriverInfoList(viewModel.driverList.data!!)
                    } else
                        NoDataFound()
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
private fun DriverInfoList(drivers: List<Data>) {

    MyLazyVerticalGrid(
        data = drivers,
    ) { driver ->
        TransactionCard(driver)
    }

    /*LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        items(drivers) { driver ->
            TransactionCard(driver!!)
        }
    }*/
}


@Composable
private fun TransactionCard(driverInfo: Data) {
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
            ItemRow("${LanguageManager.currentStrings.fullName}:", driverInfo.fullName.toString())
            ItemRow("${LanguageManager.currentStrings.driverId}:", driverInfo.driverId.toString())
            ItemRow("${LanguageManager.currentStrings.type}:", driverInfo.type.toString())
            ItemRow("${LanguageManager.currentStrings.dateOfBirth}:", driverInfo.dob.toString())
        }
    }
}