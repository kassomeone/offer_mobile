package presentation.screen.quotes_screen.driver_list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dropDownValues
import models.InsuranceTypeCodeModel
import presentation.screen.quotes_screen.models.Driver
import utils.AppColors
import utils.GlobalDeviceInfo.isMobile
import utils.language.language_manager.LanguageManager

@Composable
fun DriverCardNew(
    driver: Driver,
    index: Int,
    isOnlyDriver: Boolean,
    policyHolderIsNotADriver: Boolean,
    onPercentageClick: (InsuranceTypeCodeModel) -> Unit,
    onEditClick: () -> Unit,
    onDeleteDriver: () -> Unit,
    onMeasured: (Int) -> Unit
) {
    var selectedPercentage by remember(driver) { mutableStateOf(driver.driverDrivingPercentage) }
    val isLockedPolicyHolder = (policyHolderIsNotADriver && index == 0)
    val textColor = if (isLockedPolicyHolder) Color.Gray else AppColors.myTextColor

    Card(
        modifier = Modifier.fillMaxWidth().padding(4.dp)
            .onGloballyPositioned { cords ->
                onMeasured(cords.size.height)
            },
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.background(Color.White).padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, null, Modifier.size(20.dp), tint = Color.Gray)

                Text(
                    text = if (LanguageManager.isEnglishLanguage())
                        driver.fullEnglishName.orEmpty() else driver.fullArabicName.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor,
                    modifier = Modifier.weight(1f).padding(start = 8.dp)
                )

                if (index != 0) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        tint = Color.Red,
                        modifier = Modifier.clickable { onDeleteDriver() }
                    )
                }

                TextButton(enabled = !isLockedPolicyHolder, onClick = onEditClick) {
                    if (isMobile) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    } else {
                        Text(LanguageManager.currentStrings.edit)
                    }
                }
            }

            // Driver Details
            Text(
                text = "${LanguageManager.currentStrings.driverId}: ${driver.driverId}",
                style = MaterialTheme.typography.bodyMedium,
                color = textColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Driving Percentage
            Text(
                text = "${LanguageManager.currentStrings.drivingPercentage}:",
                style = MaterialTheme.typography.bodyMedium,
                color = textColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                dropDownValues.driverPercentageList.insuranceTypeCodeModels.forEach { percentage ->
                    val isSelected = percentage.code == selectedPercentage

                    Box(modifier = Modifier.weight(1f).padding(2.dp)) {
                        Text(
                            text = "${percentage.code}%",
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (isSelected)
                                        (if (isLockedPolicyHolder) Color.Gray else AppColors.ToastSuccess)
                                    else Color.LightGray,
                                    shape = RoundedCornerShape(50)
                                )
                                .clickable(/*enabled = !isLockedPolicyHolder*/) {
                                    selectedPercentage = percentage.code
                                    onPercentageClick(percentage)
                                }
                                .padding(vertical = 4.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isSelected) Color.White else Color.Black
                            )
                        )
                    }
                }
            }
        }
    }
}