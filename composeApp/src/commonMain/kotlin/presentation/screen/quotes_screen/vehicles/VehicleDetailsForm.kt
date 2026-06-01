package presentation.screen.quotes_screen.vehicles

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dropDownValues
import kotlinx.coroutines.delay
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.ic_car
import offer.composeapp.generated.resources.riyal_symbol
import org.jetbrains.compose.resources.painterResource
import presentation.bottom_sheets.BottomSheet
import presentation.components.CustomFlowLayout
import presentation.components.CustomOutlinedTextField
import presentation.components.DropdownField
import presentation.components.IconType
import presentation.components.MyRadioButton
import presentation.screen.quotes_screen.BottomSheetCaller
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.client_info_form.getTitle
import presentation.screen.quotes_screen.models.Vehicle
import presentation.screen.quotes_screen.spaceBwFields
import presentation.screen.quotes_screen.vehicles.missingInformation.MissingInformationSheet
import utils.AppColors
import utils.GlobalDeviceInfo.isMobile
import utils.Utils
import utils.Utils.conditionalFillMaxWidth
import utils.language.language_manager.LanguageManager


@Composable
fun VehicleDetailsForm(quoteViewModel: VehiclesViewModel) {

    if (isMobile) {
        VehicleMobileForm(quoteViewModel)

        if (quoteViewModel.otherDetailsSheet) {
            VehicleSpecificationsBottomSheet(quoteViewModel, onDismiss = {
                quoteViewModel.otherDetailsSheet = false
            }, onSelected = {})
        }
    } else {
        VehicleDesktopForm(quoteViewModel)
    }

    if (quoteViewModel.isSheetVisible) {

        when (quoteViewModel.selectedSheet) {
            BottomSheetCaller.PURPOSE , BottomSheetCaller.INSURANCE_TYPE -> {
                BottomSheet(
                    title = LanguageManager.currentStrings.selectAOption, onDismiss = {
                        quoteViewModel.isSheetVisible = false
                    }, onSelected = {
                        if (quoteViewModel.selectedSheet == BottomSheetCaller.PURPOSE){
                            quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData
                                .copy(vehicleUse = it)
                        }else{
                            val repair = quoteViewModel.vehicleUiData.vehicleAgencyRepair

                            quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData
                                .copy(insuranceType = it)
                        }

                        quoteViewModel.isSheetVisible = false
                    }, data = when (quoteViewModel.selectedSheet) {
                        BottomSheetCaller.PURPOSE -> dropDownValues.vehiclePurposeList
                        else -> dropDownValues.productType
                    }
                )
            }

            else -> {
                val filteredMakeList = quoteViewModel.filteredMakeList
                val filteredModelList = quoteViewModel.filteredModelList

                val isMakeSheet = quoteViewModel.selectedSheet == BottomSheetCaller.VEHICLE_MAKE

                val currentList = when (quoteViewModel.selectedSheet) {
                    BottomSheetCaller.VEHICLE_MAKE -> {
                        filteredMakeList
                    }

                    else -> {
                        filteredModelList
                    }
                }

                val title = when (quoteViewModel.selectedSheet) {
                    BottomSheetCaller.VEHICLE_MAKE -> {
                        LanguageManager.currentStrings.vehicleMake
                    }

                    else -> {
                        LanguageManager.currentStrings.vehicleModel
                    }
                }

                MissingInformationSheet(
                    title = title,
                    onDismiss = {
                        quoteViewModel.isSheetVisible = false
                    },
                    items = if (isMakeSheet)
                        filteredMakeList.distinctBy { it.elmMakeId }
                    else
                        filteredModelList,

                    onItemSelected = {
                        quoteViewModel.isSheetVisible = false

                        quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
                            vehicleMake = if (isMakeSheet) it else quoteViewModel.vehicleUiData.vehicleMake,
                            vehicleModel = if (isMakeSheet) null else it
                        )

                        if (isMakeSheet) {
                            quoteViewModel.vehicleOriginalModelList =
                                filteredMakeList.filter { model -> model.elmMakeId == it.elmMakeId }
                                    .toList()

                            quoteViewModel.filteredModelList =
                                filteredMakeList.filter { model -> model.elmMakeId == it.elmMakeId }
                                    .toList()

                            quoteViewModel.filteredMakeList = quoteViewModel.orignalBrandsList
                        } else
                            quoteViewModel.filteredModelList =
                                quoteViewModel.vehicleOriginalModelList

                    },
                    onSearch = { query ->
                        if (isMakeSheet) {
                            quoteViewModel.searchVehicleBrands(query)
                        } else
                            quoteViewModel.filteredModelList = filteredModelList.filter {
                                it.elmModel?.contains(query) == true
                            }
                    },
                    itemLabel = { if (isMakeSheet) it.elmMake.toString() else it.elmModel.toString() },
                )
            }
        }

    }
}

@Composable
fun VehicleDesktopForm(quoteViewModel: VehiclesViewModel) {

    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spaceBwFields),
            verticalAlignment = Alignment.Top
        ) {
            CarDetailSection(
                modifier = Modifier.weight(1f),
                quoteViewModel = quoteViewModel,
                onShowMore = { quoteViewModel.showMore = !quoteViewModel.showMore })
            Spacer(modifier = Modifier.height(16.dp))


            val vehicle = policyHolderData.data!!.vehicle
            CarCard(vehicle, modifier = Modifier/*.weight(0.5f)*/, quoteViewModel)

        }

        Spacer(modifier = Modifier.height(spaceBwFields))

        val rotationAngle by animateFloatAsState(
            targetValue = if (quoteViewModel.showMore) 180f else 0f,
            animationSpec = tween(durationMillis = 500)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier

        ) {
            Text(
                modifier = Modifier.padding(vertical = 15.dp),
                text = LanguageManager.currentStrings.otherDetails,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Icon(
                modifier = Modifier.rotate(rotationAngle).padding(15.dp)
                    .clickable {
                        quoteViewModel.showMore = !quoteViewModel.showMore
                        if (quoteViewModel.showMore)
                            keyboardController?.hide()
                    },
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Menu"
            )
        }

        AnimatedVisibility(
            visible = quoteViewModel.showMore,
            enter = expandVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
            exit = shrinkVertically(animationSpec = tween(300))
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            MoreDetailSection(quoteViewModel)
        }

    }

}

@Composable
fun CarDetailSection(
    quoteViewModel: VehiclesViewModel,
    onShowMore: () -> Unit = {},
    modifier: Modifier = Modifier
) {

    Column(modifier = modifier) {

        /*val make = policyHolderData.data?.vehicle?.vehicleMaker
        val model = policyHolderData.data?.vehicle?.vehicleModel
        val showMissingInfoForm = make == null || model == null

        if (showMissingInfoForm) {
            Text(
                text = LanguageManager.currentStrings.missingVehicleData,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            Spacer(modifier = Modifier.height(5.dp))

            CustomFlowLayout(
                modifier = Modifier.fillMaxWidth()
            ) {
                val filteredMakeList = quoteViewModel.filteredMakeList
                val filteredModelList = quoteViewModel.filteredModelList

                if (isMobile) {

                    DropdownField(
                        label = LanguageManager.currentStrings.vehicleMake,
                        onClick = {
                            quoteViewModel.selectedSheet = BottomSheetCaller.VEHICLE_MAKE
                            quoteViewModel.isSheetVisible = true
                        },
                        modifier = Modifier,
                        value = quoteViewModel.vehicleUiData.vehicleMake?.elmMake ?: ""
                    )

                    DropdownField(
                        label = LanguageManager.currentStrings.vehicleModel,
                        onClick = {
                            quoteViewModel.selectedSheet = BottomSheetCaller.VEHICLE_MODEL
                            quoteViewModel.isSheetVisible = true
                        },
                        modifier = Modifier,
                        value = quoteViewModel.vehicleUiData.vehicleModel?.elmModel ?: ""
                    )

                } else {
                    SearchableMenuBox(
                        label = LanguageManager.currentStrings.vehicleMake,
                        items = filteredMakeList.distinctBy { it.elmMakeId },
                        selectedItem = quoteViewModel.vehicleUiData.vehicleMake,
                        itemLabel = { it.elmMake.toString() },
                        onItemSelected = {
                            quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
                                vehicleMake = it,
                                vehicleModel = null
                            )
                            quoteViewModel.vehicleOriginalModelList =
                                filteredMakeList.filter { model -> model.elmMakeId == it.elmMakeId }
                                    .toList()

                            quoteViewModel.filteredModelList =
                                filteredMakeList.filter { model -> model.elmMakeId == it.elmMakeId }
                                    .toList()

                            quoteViewModel.filteredMakeList = quoteViewModel.orignalBrandsList
                        },
                        onValueChanged = {
                            quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
                                vehicleModel = null
                            )
                        },
                        onSearch = { query ->
                            quoteViewModel.searchVehicleBrands(query)
                        }
                    )

                    SearchableMenuBox(
                        enabled = quoteViewModel.vehicleUiData.vehicleMake != null,
                        label = LanguageManager.currentStrings.vehicleModel,
                        items = filteredModelList,
                        selectedItem = quoteViewModel.vehicleUiData.vehicleModel,
                        itemLabel = { it.elmModel.toString() },
                        onItemSelected = {
                            quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
                                vehicleModel = it
                            )

                            quoteViewModel.filteredModelList =
                                quoteViewModel.vehicleOriginalModelList
                        },
                        onValueChanged = {
                            quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
                                vehicleModel = null
                            )
                        },
                        onSearch = { query ->
                            quoteViewModel.filteredModelList = filteredModelList.filter {
                                it.elmModel?.contains(query) == true
                            }
                        }
                    )
                }


            }

            Spacer(modifier = Modifier.height(10.dp))
        }*/


        LaunchedEffect(quoteViewModel.vehicleUiData.vehicleValue) {
            delay(200)
            quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
                vehicleValueError = quoteViewModel.validateVehicleAmount()
            )
        }

        Text(
            text = LanguageManager.currentStrings.carDetails,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(5.dp))

       /* if (isMobile){
            Content(quoteViewModel , Modifier)
        }else{
            Row(horizontalArrangement = Arrangement.spacedBy(spaceBwFields)) { Content(quoteViewModel,Modifier.weight(1f)) }
        }*/

        CustomFlowLayout(
            modifier = Modifier.fillMaxWidth()
        ) {
            Content(quoteViewModel , Modifier)
        }
    }

}

@Composable
fun Content(quoteViewModel: VehiclesViewModel , modifier : Modifier) {
    DropdownField(
        label = LanguageManager.currentStrings.purposeOfUse,
        onClick = {
            quoteViewModel.selectedSheet = BottomSheetCaller.PURPOSE
            quoteViewModel.isSheetVisible = true
        },
        modifier = modifier,
        value = getTitle(quoteViewModel.vehicleUiData.vehicleUse)
    )

    CustomOutlinedTextField(
        value = quoteViewModel.vehicleUiData.vehicleValue,
        onValueChange = Utils.withMaxLength(7) {
            quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
                vehicleValue = it,
            )
        },
        label = LanguageManager.currentStrings.vehicleValue,
        isError = quoteViewModel.vehicleUiData.vehicleValueError != null,
        errorText = quoteViewModel.vehicleUiData.vehicleValueError,
        singleLine = true,
        trailingIcon = IconType.Resource(res = Res.drawable.riyal_symbol),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
    )

    Column(modifier) {

        DropdownField(
            label = LanguageManager.currentStrings.insuranceType,
            onClick = {
                quoteViewModel.selectedSheet = BottomSheetCaller.INSURANCE_TYPE
                quoteViewModel.isSheetVisible = true
            },
            modifier = Modifier,
            value = getTitle(quoteViewModel.vehicleUiData.insuranceType)
        )

        if (quoteViewModel.vehicleUiData.insuranceType.code  == 2){

            Spacer(modifier = Modifier.height(16.dp))

            val repairMethod = quoteViewModel.vehicleUiData.vehicleAgencyRepair

            Text(
                text = LanguageManager.currentStrings.repairAgency,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MyRadioButton(
                    modifier = Modifier,
                    isSelected = repairMethod == 1,
                    onClick = {
                        quoteViewModel.vehicleUiData =
                            quoteViewModel.vehicleUiData.copy(vehicleAgencyRepair = 1)
                    },
                    text = LanguageManager.currentStrings.yes
                )

                MyRadioButton(
                    modifier = Modifier,
                    isSelected = repairMethod == 0,
                    onClick = {
                        quoteViewModel.vehicleUiData =
                            quoteViewModel.vehicleUiData.copy(vehicleAgencyRepair = 0)
                    },
                    text = LanguageManager.currentStrings.no
                )
            }
        }
    }


}

@Composable
fun CarCard(
    vehicle: Vehicle,
    modifier: Modifier = Modifier.fillMaxWidth(),
    quoteViewModel: VehiclesViewModel
) {
    val make = vehicle.vehicleMaker ?: quoteViewModel.vehicleUiData.vehicleMake?.elmMake
    val model = vehicle.vehicleModel ?: quoteViewModel.vehicleUiData.vehicleModel?.elmModel

    val shouldShowCard = make != null && model != null

    if (!shouldShowCard) return

    Card(
        elevation = CardDefaults.cardElevation(4.dp),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
            .padding(vertical = 4.dp)
            .background(Color.Transparent)
    ) {
        Row(
            modifier = Modifier.conditionalFillMaxWidth(isMobile)
                .background(AppColors.cardBackgroundColor)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            println("testingRecomposition vehicle page ")
            // Car Logo
            Image(
                painter = painterResource(Res.drawable.ic_car),
                contentDescription = "Car Logo",
                modifier = Modifier
                    .size(50.dp)
                    .padding(end = 16.dp)
            )

            // Car Info
            Column(modifier = Modifier.then(
                if (isMobile)
                    Modifier.weight(1f)
                else
                    Modifier
            )) {
                Text(
                    text = vehicle.vehicleModelYear.toString() + " " /*+ vehicle.vehicleMaker*/ + model,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                val title =
                    if (vehicle.sequenceNumber == null) LanguageManager.currentStrings.customCard
                    else LanguageManager.currentStrings.sequenceNumber

                val value = vehicle.sequenceNumber ?: vehicle.customCard


                Text(
                    text = "${title}: \n${value}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            if (vehicle.vehiclePlateNumber != null)
                Utils.VehicleNumberPlate(
                    modifier = Modifier,
                    vehicle = vehicle
                )
        }
    }
}

@Composable
fun VehicleMobileForm(quoteViewModel: VehiclesViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
        //.verticalScroll(rememberScrollState())
        //.imePadding()
    ) {

        //val selectedCoverageType = quoteViewModel.vehicleUiData.insuranceType
        // val selectedRepairOption = quoteViewModel.vehicleUiData.vehicleAgencyRepair

        val vehicle = policyHolderData.data!!.vehicle

        CarCard(vehicle, quoteViewModel = quoteViewModel)
        Spacer(modifier = Modifier.height(16.dp))
        CarDetailSection(quoteViewModel)


        /*Spacer(modifier = Modifier.height(spaceBwFields * 2))
        Text(
            text = LanguageManager.currentStrings.chooseYourCoverageType,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 5.dp)
        )

        // Third-Party Card
        CoverageOptionCard(
            title = LanguageManager.currentStrings.thirdDashPartyInsurance,
            description = LanguageManager.currentStrings.thirdPartyDescription,
            isSelected = selectedCoverageType == dropDownValues.productType.insuranceTypeCodeModels[0],
            onClick = {
                quoteViewModel.vehicleUiData =
                    quoteViewModel.vehicleUiData.copy(
                        insuranceType = dropDownValues.productType.insuranceTypeCodeModels[0]
                    )
            },
            showRepairOptions = false
        )

        Spacer(modifier = Modifier.height(spaceBwFields))

        // Comprehensive Card
        CoverageOptionCard(
            title = LanguageManager.currentStrings.comprehensive,
            description = LanguageManager.currentStrings.comprehensiveDescription,
            isSelected = selectedCoverageType == dropDownValues.productType.insuranceTypeCodeModels[1],
            onClick = {
                quoteViewModel.vehicleUiData =
                    quoteViewModel.vehicleUiData.copy(
                        insuranceType = dropDownValues.productType.insuranceTypeCodeModels[1]
                    )
            },
            showRepairOptions = selectedCoverageType == dropDownValues.productType.insuranceTypeCodeModels[1],
            selectedRepairOption = selectedRepairOption,
            onRepairOptionClick = {
                quoteViewModel.vehicleUiData =
                    quoteViewModel.vehicleUiData.copy(vehicleAgencyRepair = it)
            }
        )
*/

        Spacer(modifier = Modifier.height(spaceBwFields))

        Text(
            text = LanguageManager.currentStrings.otherDetails,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )


        Card(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Transparent, shape = RoundedCornerShape(16.dp))
                .padding(vertical = 8.dp),
            onClick = {
                quoteViewModel.otherDetailsSheet = true
            },
            elevation = CardDefaults.cardElevation(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(12.dp)
            ) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.Blue,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Column {
                    Text(
                        text = LanguageManager.currentStrings.otherDetails,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = LanguageManager.currentStrings.moreDetailsDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}


@Composable
fun CoverageOptionCard(
    title: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    showRepairOptions: Boolean = false,
    selectedRepairOption: Int? = null,
    onRepairOptionClick: ((Int) -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                if (isSelected) 1.dp else 0.dp,
                color = AppColors.AppColor,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White//if (isSelected) Color(0xFFE6F7EE) else Color.White
        )
    ) {
        Row {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .padding(10.dp)
                    .align(Alignment.CenterVertically)
            ) {
                Icon(
                    modifier = Modifier
                        .background(
                            Color(0xFFDDEFFF),
                            shape = CircleShape
                        ).align(
                            Alignment.Center
                        ),
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = Color(0xFF4CAF50)
                )
            }


            Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 5.dp).weight(1f)) {

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFF4CAF50)
                        )
                    }
                }

                Text(
                    text = description,
                    fontSize = 10.sp,
                    style = MaterialTheme.typography.bodySmall.copy(
                        lineHeight = 15.sp // Adjust the line height as needed
                    ),
                    color = Color.Gray
                )

                if (selectedRepairOption != null && onRepairOptionClick != null) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.SpaceBetween) {
                        RepairOptionChip(
                            label = LanguageManager.currentStrings.workshop,
                            isSelected = selectedRepairOption == 0,
                            onClick = { onRepairOptionClick(0) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        RepairOptionChip(
                            label = LanguageManager.currentStrings.agency,
                            isSelected = selectedRepairOption == 1,
                            onClick = { onRepairOptionClick(1) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RepairOptionChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clickable { onClick() }
            .background(
                color = if (isSelected) Color(0xFF4CAF50) else Color(0xFFE0E0E0),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else Color.Black,
            fontSize = 10.sp
        )
    }
}
