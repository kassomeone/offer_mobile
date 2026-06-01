package presentation.screen.quotes_screen.payment_form

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import presentation.components.MyCoilImage
import presentation.components.Tabs
import presentation.fragments.ticket.extractDateFromTimestamp
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.mainQuoteViewModel
import presentation.screen.quotes_screen.models.Data
import presentation.screen.quotes_screen.models.Driver
import presentation.screen.quotes_screen.models.Vehicle
import presentation.screen.quotes_screen.quotes_list.CoverageType
import presentation.screen.quotes_screen.quotes_list.PolicyHolderDetailsItem
import utils.AppColors
import utils.GlobalDeviceInfo.isMobile
import utils.Utils
import utils.language.language_manager.LanguageManager

@Composable
fun PolicyDetails(
    reviewInsuranceViewModel: ReviewInsurancePolicyViewModel,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit){
        mainQuoteViewModel
            .isButtonEnabled(
                insuranceType = mainQuoteViewModel.selectedInsuranceType.value
            )
    }

    if (isMobile) {
        Column(modifier = modifier) {

            PolicyDetailSection(reviewInsuranceViewModel)

            PolicyHolderInformationSection()

            VehicleInformationSection(reviewInsuranceViewModel)

            DriverInformationSection(reviewInsuranceViewModel)
        }
    } else {
        PolicyDetailsForDesktop(reviewInsuranceViewModel, modifier)
    }

}

private val myModifier = if (isMobile) Modifier.fillMaxWidth() else Modifier

@Composable
fun PolicyDetailsForDesktop(
    reviewInsuranceViewModel: ReviewInsurancePolicyViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    var parentWidth by remember { mutableStateOf(0.dp) }
    val current = LocalDensity.current

    Card(
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
            .background(Color.Transparent)
            .padding(bottom = 5.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.then(other = myModifier)
                .background(Color.White).padding(20.dp)
                .onGloballyPositioned { coordinates ->
                    parentWidth = with(current) { coordinates.size.width.toDp() }
                }
        ) {

            Tabs(
                items = listOf(
                    LanguageManager.currentStrings.policy,
                    LanguageManager.currentStrings.policyHolder,
                    LanguageManager.currentStrings.vehicle,
                    LanguageManager.currentStrings.drivers
                ),
                onTabChanged = { selectedTab = it },
                parentWidth = parentWidth
            )

            print("parent width= $parentWidth")

            when (selectedTab) {
                0 -> PolicyDetailContent(reviewInsuranceViewModel)

                1 -> PolicyHolderInformationContent(policyHolderData.data!!)

                2 -> VehicleInformationContent(reviewInsuranceViewModel.selectedVehicle)

                else -> {
                    val vehicle = reviewInsuranceViewModel.selectedVehicle
                    val driver = vehicle.drivers

                    DriverInformationContent(driver)
                }
            }
        }
    }

}

@Composable
fun VehicleInformationSection(reviewInsuranceViewModel: ReviewInsurancePolicyViewModel) {
    val vehicle = reviewInsuranceViewModel.selectedVehicle

    DetailsSection(
        title = LanguageManager.currentStrings.vehicleInformation,
        content = { VehicleInformationContent(vehicle) }
    )
}

@Composable
fun VehicleInformationContent(vehicle: Vehicle) {

    Column(
        modifier = Modifier.then(other = myModifier).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        DetailsRow(
            LanguageManager.currentStrings.vehicleMakeSlashModel,
            "${vehicle.vehicleMaker}  ${vehicle.vehicleModel}"
        )

        val title =
            if (vehicle.sequenceNumber == null) LanguageManager.currentStrings.customCard
            else LanguageManager.currentStrings.sequenceNumber

        val value = vehicle.sequenceNumber ?: vehicle.customCard

        DetailsRow(
            title,
            "$value"
        )
        DetailsRow(
            LanguageManager.currentStrings.color,
            "${vehicle.vehicleMajorColorCode}"
        )
        DetailsRow(
            LanguageManager.currentStrings.manufactureYear,
            "${vehicle.vehicleModelYear}"
        )

        Row {

            Column(Modifier) {

                Text(
                    text = LanguageManager.currentStrings.plateNumber,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.Black
                )


                vehicle.let {
                    if (it.vehiclePlateNumber != null)
                        Utils.VehicleNumberPlate(it)
                    else
                        Text("-")
                }
            }

            PolicyHolderDetailsItem(
                "",
                "", Modifier
            )

        }
    }
}

@Composable
fun PolicyHolderInformationSection() {
    val policyHolder = policyHolderData.data!!

    DetailsSection(
        title = LanguageManager.currentStrings.policyHolderInformation,
        content = { PolicyHolderInformationContent(policyHolder) }
    )

}

@Composable
fun PolicyHolderInformationContent(policyHolder: Data) {
    Column(
        modifier = Modifier.then(myModifier).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        DetailsRow(
            "${LanguageManager.currentStrings.policyHolderId}:",
            policyHolder.nationalId
        )
        DetailsRow(
            "${LanguageManager.currentStrings.name}:",
            if (LanguageManager.isEnglishLanguage())
                "${policyHolder.firstNameEn} ${policyHolder.middleNameEn}"
            else
                "${policyHolder.firstNameAr} ${policyHolder.middleNameAr}"
        )
        DetailsRow(
            "${LanguageManager.currentStrings.dateOfBirth}:",
            "${policyHolder.dobMonth} / ${policyHolder.dobYear}"
        )
        DetailsRow(
            "${LanguageManager.currentStrings.address}:",
            "${policyHolder.insuredAddressCity}"
        )
    }
}

@Composable
fun DriverInformationSection(reviewInsuranceViewMode: ReviewInsurancePolicyViewModel) {

    val vehicle = reviewInsuranceViewMode.selectedVehicle
    val driver = vehicle.drivers

    DetailsSection(
        title = LanguageManager.currentStrings.driversInformation,
        content = {
            DriverInformationContent(driver)
        }
    )
}

@Composable
fun DriverInformationContent(driver: List<Driver>?) {
    Column {
        driver?.forEachIndexed { index, it ->
            Column(
                modifier = Modifier.then(myModifier).padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                DetailsRow(
                    "${LanguageManager.currentStrings.driverId}:",
                    it.driverId.toString()
                )
                DetailsRow(
                    "${LanguageManager.currentStrings.name}:",
                    "${if (LanguageManager.isEnglishLanguage()) it.driverFirstNameEn else it.driverFirstNameAr}"
                )
                DetailsRow(
                    "${LanguageManager.currentStrings.dateOfBirth}:",
                    "${it.dobMonth} / ${it.dobYear}"
                )
                DetailsRow(
                    "${LanguageManager.currentStrings.drivingPercentage}:",
                    "${it.driverDrivingPercentage}%"
                )
            }

            // Add dotted divider after each item except the last one
            if (index < driver.size - 1) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color.LightGray, thickness = 1.dp)
                Spacer(modifier = Modifier.height(8.dp))
            }

        }
    }
}


@Composable
fun PolicyDetailSection(reviewInsuranceViewModel: ReviewInsurancePolicyViewModel) {
    DetailsSection(
        title = LanguageManager.currentStrings.policyDetails,
        content = { PolicyDetailContent(reviewInsuranceViewModel) }
    )
}

@Composable
fun PolicyDetailContent(reviewInsuranceViewModel: ReviewInsurancePolicyViewModel) {
    val vehicle = reviewInsuranceViewModel.selectedVehicle
    val policyDetails = policyHolderData.data!!

    Column(
        modifier = Modifier.then(myModifier).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        val selectedQuote = reviewInsuranceViewModel.selectedQuote
        val isTPL = selectedQuote.insuranceType == CoverageType.THIRD_PARTY
        policyHolderData.data?.insuranceEffectiveDate

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            val header = reviewInsuranceViewModel.selectedQuote.header

            Card(
                modifier = Modifier.padding(4.dp),
                elevation = CardDefaults.cardElevation(2.dp),
                shape = RoundedCornerShape(4.dp)
            ) {
                MyCoilImage(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(enabled = true , onClick = {
                            mainQuoteViewModel.companyDetails = true
                        }),
                    contentDescription = "A picture of ${header.companyName}",
                    imageUrl = header.companyImage
                )
            }

            Text(
                text = if (LanguageManager.isEnglishLanguage()) header.companyName else header.companyNameAr.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AppColors.AppColor
            )

        }

        HorizontalDivider(color = Color.LightGray, thickness = 0.5.dp)
        Spacer(modifier = Modifier.height(1.dp))

        DetailsRow(
            "${LanguageManager.currentStrings.policyType}:",
            if (isTPL) LanguageManager.currentStrings.thirdParty else LanguageManager.currentStrings.comprehensive
        )

        DetailsRow(
            "${LanguageManager.currentStrings.refNo}:",
            policyDetails.referenceNo
        )

        if (reviewInsuranceViewModel.selectedQuote.insuranceType == CoverageType.COMPREHENSIVE ||
            reviewInsuranceViewModel.selectedQuote.insuranceType == CoverageType.THIRD_PARTY_PLUS
        ) {

            DetailsRow(
                "${LanguageManager.currentStrings.deductibleValue}:",
                reviewInsuranceViewModel.selectedProduct.deductibleValue.toString(),
                attachCurrency = true
            )

        }

        DetailsRow(
            "${LanguageManager.currentStrings.vehicleValue}:",
            vehicle.vehicleValue.toString(), attachCurrency = true
        )


        DetailsRow(
            "${LanguageManager.currentStrings.policyEffectiveDate}:",
            "${policyDetails.insuranceEffectiveDate}"
        )

        reviewInsuranceViewModel.invoiceResponse.preInvoice?.policyExpiryDate?.let {
            DetailsRow(
                "${LanguageManager.currentStrings.expireDate}:",
                extractDateFromTimestamp(it)
            )
        }

        TextButton(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            onClick = {
                reviewInsuranceViewModel.showMoreContent = !reviewInsuranceViewModel.showMoreContent
            }) {
            Text(
                text = if (reviewInsuranceViewModel.showMoreContent) LanguageManager.currentStrings.showLess
                else LanguageManager.currentStrings.showMore,
                color = AppColors.AppColor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        AnimatedVisibility(visible = !isMobile && reviewInsuranceViewModel.showMoreContent) {

            BenefitsAndDiscountContent(
                reviewInsuranceViewModel.selectedQuote,
                reviewInsuranceViewModel.selectedProductIndex
            )
        }
    }
}


@Composable
fun DetailsRow(
    label: String,
    value: String,
    attachCurrency: Boolean = false
) {

    //if (isMobile){
    Row(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.then(myModifier)
    ) {
        val modifier2 = Modifier.weight(1f)
        val modifier = Modifier.weight(1f)
        val textAlign = if (isMobile) TextAlign.Start else TextAlign.Start

        Text(
            modifier = modifier2,
            text = label,
            fontWeight = FontWeight.Bold
        )

        if (attachCurrency) {
            Utils.GetFormatedAmountCompose(
                input = value,
                contentAlignment = Alignment.CenterStart,
                parentModifier = modifier
            )
        } else {

            Text(
                modifier = modifier,
                text = value,
                textAlign = textAlign
            )
        }
    }
    /*}else{
        Column(
            modifier = Modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val modifier = if (isMobile) Modifier.weight(1f) else Modifier
            val textAlign = if (isMobile) TextAlign.End else TextAlign.Start

            Text(
                text = label,
                fontWeight = FontWeight.Bold
            )

            if (attachCurrency) {
                Utils.GetFormatedAmountCompose(
                    input = value,
                    parentModifier = modifier
                )
            } else {

                Text(
                    modifier = modifier,
                    text = value,
                    textAlign = textAlign,
                    color = Color.Black
                )
            }
        }
    }*/


}