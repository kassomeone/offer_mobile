package presentation.screen.quotes_screen.driver_list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dropDownValues
import presentation.components.DeleteDialog
import presentation.screen.quotes_screen.mainQuoteViewModel
import presentation.screen.quotes_screen.models.Driver
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppColors
import utils.language.language_manager.LanguageManager


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverListSheet(
    driverList: List<Driver>,
    onDismiss: () -> Unit,
    onDeleteDriver: (driverId: Int) -> Unit,
    updatePercentage: () -> Unit,
    onAddNewDriver: () -> Unit,
) {

    var totalPercentage by remember {
        mutableStateOf(driverList.sumOf { driver ->
            driver.driverDrivingPercentage ?: 0
        })
    }


    var showDialog by remember { mutableStateOf(false) }
    var driverIdToDelete = 0

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
//            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Top title
            Text(
                text = LanguageManager.currentStrings.driversList,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 16.dp),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            driverList.forEachIndexed { index , driver ->
                // Driver Information Card
                Spacer(modifier = Modifier.height(spaceBwFields))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Transparent, shape = RoundedCornerShape(16.dp)),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White) // Set background color here
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Driver Icon
                            Icon(
                                imageVector = Icons.Default.Person, // Replace with your driver icon
                                contentDescription = "Driver Icon",
                                modifier = Modifier
                                    .size(20.dp)
                                    .padding(end = 8.dp),
                                tint = Color.Gray
                            )

                            // Driver Name and Info Button
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = driver.fullEnglishName.toString(), // Driver name
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Black
                                )
                            }

                            //val paymentStatusCheckResponse = policyHolderData.paymentStatusCheckResponse
                            //paymentStatusCheckResponse?.let {
                                // old logic if (driverList.size > 1 && it.nationalId != driver.driverId.toString()) {
                                if (index != 0) {
                                    // Delete Icon
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = LanguageManager.currentStrings.deleteDriver,
                                        tint = Color.Red,
                                        modifier = Modifier.clickable {
                                            driverIdToDelete = driver.id
                                            showDialog = true
                                        }
                                    )
                                }
                           // }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Driver Details
                        Text(
                            text = "${LanguageManager.currentStrings.driverId}: ${driver.driverId}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Driving Percentage
                        Text(
                            text = "${LanguageManager.currentStrings.drivingPercentage}:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            var selectedPercentage by remember {
                                mutableStateOf(false)
                            }

                            dropDownValues.driverPercentageList.insuranceTypeCodeModels.forEach { percentage ->
                                selectedPercentage =
                                    percentage.code == driver.driverDrivingPercentage

                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 2.dp, vertical = 4.dp)
                                        .weight(1f)
                                ) {
                                    Text(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                color = if (selectedPercentage) AppColors.ToastSuccess else Color.LightGray, // Change background color
                                                shape = RoundedCornerShape(50)
                                            )
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                            .clickable {
                                                if (driverList.size > 1) {
                                                    selectedPercentage = !selectedPercentage
                                                    driver.driverDrivingPercentage = percentage.code

                                                    totalPercentage =
                                                        driverList.sumOf { driver ->
                                                            driver.driverDrivingPercentage ?: 0
                                                        }

                                                    if (totalPercentage == 100){
                                                        updatePercentage()
                                                    }
                                                }
                                            },
                                        text = "${percentage.code}%",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (selectedPercentage) Color.White else Color.Black // Change text color
                                        ),
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spaceBwFields))
            val text = LanguageManager.currentStrings.maximumDriversFor100Percent(
                noOfDrivers = driverList.size,
                pHNotDriverAndSizeOne = driverList.size == 1,
                totalPercentage = mainQuoteViewModel.driverListViewModel.totalPercentage.value
            )

            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                ),
                color = if (totalPercentage != 100) Color.Red else Color.Black,
                modifier = Modifier.fillMaxWidth().background(
                    AppColors.ToastSuccess.copy(alpha = 0.4f),
                    RoundedCornerShape(10.dp)
                ).padding(10.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))
            if (driverList.size < 4){
                Button(
                    onClick = { onAddNewDriver() },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 45.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.AppColor)
                ) {
                    Text(
                        text = LanguageManager.currentStrings.addNewDriver,
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }


            if (showDialog) {
                DeleteDialog(onDismiss = { showDialog = false }, onConfirm = {
                    showDialog = false
                    onDeleteDriver(driverIdToDelete)
                })
            }
        }
    }
}


