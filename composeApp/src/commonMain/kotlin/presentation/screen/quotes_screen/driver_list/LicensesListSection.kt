package presentation.screen.quotes_screen.driver_list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import models.ui_models.AddLicenseUiData
import presentation.components.CustomFlowLayout
import presentation.screen.quotes_screen.client_info_form.getTitle
import presentation.screen.quotes_screen.spaceBwFields
import utils.GlobalDeviceInfo.isMobile
import utils.Utils.conditionalFillMaxWidth
import utils.language.language_manager.LanguageManager

@Composable
fun LicensesListSection(
    driverLicenses: ArrayList<AddLicenseUiData>,
    onItemRemoved: (ArrayList<AddLicenseUiData>) -> Unit
) {

    Column(Modifier.fillMaxWidth()) {
        if (driverLicenses.isNotEmpty()) {

            Spacer(modifier = Modifier.height(spaceBwFields))
            Text(
                LanguageManager.currentStrings.licence,
                modifier = Modifier.align(Alignment.Start),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(spaceBwFields))
            CustomFlowLayout(
                modifier = Modifier.conditionalFillMaxWidth(isMobile),
                maxItemsInEachRow = 3
            ) {
                driverLicenses.forEach { license ->
                    if (license.licenseCountryCode.code != 113){
                        Card(
                            elevation = CardDefaults.cardElevation(4.dp),
                            shape = RoundedCornerShape(5.dp),
                            colors = CardDefaults.cardColors(containerColor = White)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {

                                Text(
                                    modifier = Modifier,
                                    text = "${getTitle(license.licenseCountryCode)} - ${license.licenseNumberYears}"
                                )

                                //if (license.licenseCountryCode.description.en != "Saudi Arabia")
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Dropdown",
                                        tint = Color.Red,
                                        modifier = Modifier.clickable {
                                            val items = ArrayList(driverLicenses)
                                            items.remove(license)
                                            onItemRemoved(items)
                                        }
                                    )
                            }
                        }
                    }

                }
            }
        }
    }

}