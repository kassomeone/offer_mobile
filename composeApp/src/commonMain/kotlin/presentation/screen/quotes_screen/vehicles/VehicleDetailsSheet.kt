package presentation.screen.quotes_screen.vehicles

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dropDownValues
import models.InsuranceTypeCodeModel
import presentation.bottom_sheets.BottomSheet
import presentation.bottom_sheets.CheckBoxListBottomSheet
import presentation.components.CheckboxList
import presentation.components.CustomFlowLayout
import presentation.components.CustomOutlinedTextField
import presentation.components.DropdownField
import presentation.screen.quotes_screen.client_info_form.getTitle
import utils.GlobalDeviceInfo.isMobile
import utils.language.language_manager.LanguageManager

enum class SpecificationBottomSheetCaller {
    EXPECTED_KM, VEHICLE_PARKED_AT_NIGHT, ACCIDENT_COUNT, TRANSMISSION_TYPE, ANY_MODIFICATION
}

private var selectedSheet = SpecificationBottomSheetCaller.EXPECTED_KM

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleSpecificationsBottomSheet(
    quoteViewModel: VehiclesViewModel,
    onDismiss: () -> Unit,
    onSelected: (selectedMonth: String) -> Unit
) {

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 45.dp)
                .fillMaxHeight(0.8f)
                .verticalScroll(rememberScrollState())
        ) {
            MoreDetailSection(quoteViewModel)
        }

    }
}

@Composable
fun MoreDetailSection(quoteViewModel: VehiclesViewModel) {


    if (isMobile){

        Text(
            LanguageManager.currentStrings.otherDetails,
            fontSize = 18.sp,
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

    }

    CustomFlowLayout(
        modifier = Modifier.fillMaxWidth()
    ) {
        DropdownField(
            label = LanguageManager.currentStrings.expectedKMPerYear,
            onClick = {
                selectedSheet = SpecificationBottomSheetCaller.EXPECTED_KM
                quoteViewModel.vehicleSpecificationFieldsSheetVisible = true
            },
            modifier = Modifier,
            value = getTitle(quoteViewModel.vehicleUiData.km),
        )

        DropdownField(
            label = LanguageManager.currentStrings.vehicleParkedAtNight,
            onClick = {
                selectedSheet = SpecificationBottomSheetCaller.VEHICLE_PARKED_AT_NIGHT
                quoteViewModel.vehicleSpecificationFieldsSheetVisible = true
            },
            modifier = Modifier,
            value = getTitle(quoteViewModel.vehicleUiData.vehicleOvernightParkingLocation),
        )

        DropdownField(
            label = LanguageManager.currentStrings.accidentCount,
            onClick = {
                selectedSheet = SpecificationBottomSheetCaller.ACCIDENT_COUNT
                quoteViewModel.vehicleSpecificationFieldsSheetVisible = true
            },
            modifier = Modifier,
            value = getTitle(quoteViewModel.vehicleUiData.accidentCount),
        )

        DropdownField(
            label = LanguageManager.currentStrings.transmissionType,
            onClick = {
                selectedSheet = SpecificationBottomSheetCaller.TRANSMISSION_TYPE
                quoteViewModel.vehicleSpecificationFieldsSheetVisible = true
            },
            modifier = Modifier,
            value = getTitle(quoteViewModel.vehicleUiData.transmission),
        )

        DropdownField(
            label = LanguageManager.currentStrings.anyModification,
            onClick = {
                selectedSheet = SpecificationBottomSheetCaller.ANY_MODIFICATION
                quoteViewModel.vehicleSpecificationFieldsSheetVisible = true
            },
            modifier = Modifier,
            value = getTitle(quoteViewModel.vehicleUiData.vehicleModification),
        )

        if (quoteViewModel.vehicleUiData.vehicleModification.code == 2) {
            CustomOutlinedTextField(
                value = quoteViewModel.vehicleUiData.vehicleModificationDetails,
                onValueChange = {
                    quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
                        vehicleModificationDetails = it
                    )
                },
                label = LanguageManager.currentStrings.modificationReason,
                modifier = Modifier,
            )
        }

        if (!isMobile){

            DropdownField(
                label = LanguageManager.currentStrings.vehicleSpecification,
                onClick = {
                    quoteViewModel.vehicleHealthConditionSheetVisible = true
                },
                modifier = Modifier,
                value = getTitleForSelectedIds(
                    quoteViewModel.vehicleUiData.specificationCodeIds,
                    dropDownValues.vehicleSpecifications.insuranceTypeCodeModels
                ),
            )

        }
    }


    Spacer(modifier = Modifier.height(16.dp))

    //Text(LanguageManager.currentStrings.vehicleSpecification)

    if (isMobile) {
        CheckboxList(
            list = dropDownValues.vehicleSpecifications,
            addedList = ArrayList(quoteViewModel.newSpecificationCodeIds),
            onClick = { item ->
                processCheckChange(quoteViewModel, item)
            }
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    /*CustomOutlinedTextField(
        value = quoteViewModel.vehicleUiData.approved,
        onValueChange = {
            quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
                approved = it
            )
        },
        label = LanguageManager.currentStrings.inCaseOfAccidentAndClaimWakalaFixOfApprovedWarshas,
        modifier = Modifier.fillMaxWidth(),
    )*/


    if (quoteViewModel.vehicleHealthConditionSheetVisible) {
        CheckBoxListBottomSheet(
            title = LanguageManager.currentStrings.vehicleSpecification,
            list = dropDownValues.vehicleSpecifications,
            onDismiss = { quoteViewModel.vehicleHealthConditionSheetVisible = false },
            addedList = ArrayList(quoteViewModel.newSpecificationCodeIds),
            onClick = { item ->
                processCheckChange(quoteViewModel, item)
            },
        )
    }

    if (quoteViewModel.vehicleSpecificationFieldsSheetVisible) {
        BottomSheet(
            title = LanguageManager.currentStrings.vehicleSpecification,
            data = when (selectedSheet) {
                SpecificationBottomSheetCaller.EXPECTED_KM -> dropDownValues.vehicleMileageExpectedAnnual
                SpecificationBottomSheetCaller.VEHICLE_PARKED_AT_NIGHT -> dropDownValues.vehicleParking
                SpecificationBottomSheetCaller.ANY_MODIFICATION -> dropDownValues.modificationTypes
                SpecificationBottomSheetCaller.TRANSMISSION_TYPE -> dropDownValues.transmissionType
                else -> dropDownValues.accidentCount
            },
            onDismiss = {
                quoteViewModel.vehicleSpecificationFieldsSheetVisible = false
            },
            onSelected = {
                when (selectedSheet) {
                    SpecificationBottomSheetCaller.EXPECTED_KM -> {
                        quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
                            km = it
                        )
                    }

                    SpecificationBottomSheetCaller.VEHICLE_PARKED_AT_NIGHT -> {
                        quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
                            vehicleOvernightParkingLocation = it
                        )
                    }

                    SpecificationBottomSheetCaller.ANY_MODIFICATION -> {
                        quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
                            vehicleModification = it
                        )
                    }

                    SpecificationBottomSheetCaller.TRANSMISSION_TYPE -> {
                        quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
                            transmission = it
                        )
                    }

                    SpecificationBottomSheetCaller.ACCIDENT_COUNT -> {
                        quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
                            accidentCount = it
                        )
                    }
                }

                quoteViewModel.vehicleSpecificationFieldsSheetVisible = false
            }
        )
    }

}

fun processCheckChange(quoteViewModel: VehiclesViewModel, item: InsuranceTypeCodeModel) {
    item.code.let { code ->
        if (quoteViewModel.newSpecificationCodeIds.contains(code)) {
            quoteViewModel.newSpecificationCodeIds.remove(code)
        } else {
            quoteViewModel.newSpecificationCodeIds.add(code)
        }
        // Assign updated list to vehicleData
        quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
            specificationCodeIds = ArrayList(quoteViewModel.newSpecificationCodeIds)
        )
    }
}

fun getTitleForSelectedIds(
    selectedIds: List<Int>,
    listToCheck: List<InsuranceTypeCodeModel>
): String {

    return listToCheck
        .filter { it.code in selectedIds }.joinToString(", ") {
            if (LanguageManager.isArabicLanguage()) it.description.ar
            else it.description.en
        }
}




