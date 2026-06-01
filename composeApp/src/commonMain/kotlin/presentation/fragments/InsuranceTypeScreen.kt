package presentation.fragments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import models.enums.InsuranceType
import navigator
import presentation.screen.motorInsuranceHome.BottomSheetWithExpandableCards
import presentation.screen.quotes_screen.GetQuotes
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppColors
import utils.GlobalDeviceInfo.isMobile
import utils.GlobalDeviceInfo.isTablet
import utils.Utils
import utils.Utils.launch
import utils.language.language_manager.LanguageManager

@Composable
fun InsuranceTypeScreen(isFromServiceScreen: Boolean = false) {

    var showBottomSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {

        if (!isFromServiceScreen) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                modifier = Modifier.padding(horizontal = 10.dp),
                text = LanguageManager.currentStrings.buyMotorInsurance,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    //fontFamily = FontFamily.Serif
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        MobileView(isFromServiceScreen) {
            GetQuotes(selectedTab = it).launch()
        }


        // Display the bottom sheet if showBottomSheet is true
        if (showBottomSheet) {
            BottomSheetWithExpandableCards(
                onDismissRequest = { showBottomSheet = false }
            )
        }
    }
}

@Composable
private fun MobileView(isFromServiceScreen: Boolean, onClick: (InsuranceType) -> Unit) {


    val modifier = Modifier.then(
        if (isMobile) Modifier
        else Modifier
    )

    Column {
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (isMobile || isFromServiceScreen) 1 else if (isTablet) 2 else 4),
            horizontalArrangement = Arrangement.spacedBy(spaceBwFields),
            verticalArrangement = Arrangement.spacedBy(spaceBwFields),
            modifier = Modifier.fillMaxWidth().heightIn(max = 1000.dp)
        ) {
            item {
                InsuranceCard(
                    modifier = modifier,
                    onCardClick = { onClick(InsuranceType.INSURE_YOUR_VEHICLE) },
                    title = LanguageManager.currentStrings.insureYourVehicle,
                    description = "${LanguageManager.currentStrings.protectYourCarWithComprehensiveInsuranceCoverage}."
                )
            }

            item {
                InsuranceCard(
                    modifier = modifier,
                    title = LanguageManager.currentStrings.ownerTransfer,
                    onCardClick = { onClick(InsuranceType.OWNER_TRANSFER) },
                    description = "${LanguageManager.currentStrings.easilyTransferInsuranceForYourNewlyPurchasedCar}."
                )
            }

            item {
                InsuranceCard(
                    modifier = modifier,
                    title = LanguageManager.currentStrings.customCard,
                    onCardClick = { onClick(InsuranceType.CUSTOM_CARD) },
                    description = "${LanguageManager.currentStrings.getSpecializedCoverageForCustomOrImportedCars}."
                )
            }

            val coOwnerEnable = Utils.getSettings()?.motorCoOwnerType == true
            if (coOwnerEnable) {
                item {
                    InsuranceCard(
                        modifier = modifier,
                        title = LanguageManager.currentStrings.authorizedDriver,
                        onCardClick = { onClick(InsuranceType.AUTHORIZED_DRIVER) },
                        description = "${LanguageManager.currentStrings.coOwnerDesc}."
                    )
                }
            }
        }

        if (!isFromServiceScreen) {
            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally),
                onClick = {
                    navigator?.pop()
                    // showBottomSheet = true
                }
            ) {
                Icon(
                    tint = AppColors.AppColor,
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = ""
                )

                Text(
                    text = LanguageManager.currentStrings.goBack,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = AppColors.AppColor,
                        fontWeight = FontWeight.Bold
                    )
                )

            }
        }
    }
}

@Composable
fun InsuranceCard(
    modifier: Modifier = Modifier,
    title: String = "",
    description: String,
    onCardClick: (String) -> Unit
) {


    val radius = 15.dp
    val shape = RoundedCornerShape(radius)

    Card(
        modifier = modifier
            .padding(top = 1.dp, bottom = 5.dp),
        shape = shape,
        onClick = { onCardClick(title) },
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White) // Set background color here
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Text Content
                Column(modifier = Modifier.padding(horizontal = 5.dp).weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    )
                }

                // Forward Arrow Icon
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Forward",
                    tint = Color.Gray
                )
            }
        }
    }
}
