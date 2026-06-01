package presentation.screen.quotes_screen.driver_list.updateDriver

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.screen.Screen
import dropDownValues
import models.InsuranceTypeCodeModel
import presentation.bottom_sheets.BottomSheet
import presentation.bottom_sheets.CheckBoxListBottomSheet
import presentation.components.CheckboxList
import presentation.components.CustomButton
import presentation.components.CustomFlowLayout
import presentation.components.CustomOutlinedTextField
import presentation.components.CustomScaffold
import presentation.components.DropdownField
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.client_info_form.getTitle
import presentation.screen.quotes_screen.driver_list.AddNewDriverSection
import presentation.screen.quotes_screen.driver_list.LicensesListSection
import presentation.screen.quotes_screen.driver_list.add_new_driver.AddNewDriverBottomSheetCaller
import presentation.screen.quotes_screen.driver_list.onDriverUpdatedSuccessfully
import presentation.screen.quotes_screen.spaceBwFields
import presentation.screen.quotes_screen.vehicles.getTitleForSelectedIds
import utils.GlobalDeviceInfo.isMobile
import utils.Utils
import utils.Utils.conditionalFillMaxWidth
import utils.Utils.isMainDriver
import utils.language.language_manager.LanguageManager

private var addDriverSelectedSheet = AddNewDriverBottomSheetCaller.DOB_MONTH

class UpdateDriverCompose(val driverId: Int) : Screen {

    @Composable
    override fun Content() {

        val driverToEdit = policyHolderData.data?.vehicle?.drivers?.find {
            it.id == driverId
        }

        val screenModel = rememberScreenModel { UpdateScreenModel(driverToEdit!!) }
        val driver = screenModel.updateDriverUiModel
        var healthSelected by remember { mutableStateOf(false) }

        CustomScaffold(
            title = LanguageManager.currentStrings.updateDriver,
            content = {
                Column(
                    modifier = Modifier.fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            top = it.calculateTopPadding(),
                            bottom = it.calculateBottomPadding() + 10.dp,
                            start = 20.dp,
                            end = 20.dp
                        )
                        .imePadding()
                ) {

                    Spacer(modifier = Modifier.height(spaceBwFields))
                    Text(
                        "${LanguageManager.currentStrings.updateDriver} ${driver.driverId}",
                        modifier = Modifier.fillMaxWidth(),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Start
                        )
                    )

                    Spacer(modifier = Modifier.height(spaceBwFields))
                    CustomFlowLayout(modifier = Modifier.fillMaxWidth()) {

                        DropdownField(
                            label = LanguageManager.currentStrings.vehicleNightParking,
                            value = getTitle(driver.vehicleNightParking),
                            onClick = {
                                addDriverSelectedSheet =
                                    AddNewDriverBottomSheetCaller.VEHICLE_NIGHT_PARKING
                                screenModel.vehicleSpecificationsFieldsSheetVisible = true
                            },
                            modifier = Modifier,
                        )

                        if (!driver.driverId.isMainDriver(policyHolderData.data?.nationalId)) {
                            DropdownField(
                                label = LanguageManager.currentStrings.driverRelationship,
                                value = getTitle(driver.driverRelationship),
                                onClick = {
                                    addDriverSelectedSheet =
                                        AddNewDriverBottomSheetCaller.DRIVER_RELATION
                                    screenModel.vehicleSpecificationsFieldsSheetVisible = true
                                }
                            )
                        }


                        DropdownField(
                            label = LanguageManager.currentStrings.education,
                            value = getTitle(driver.education),
                            onClick = {
                                addDriverSelectedSheet =
                                    AddNewDriverBottomSheetCaller.DRIVER_EDUCATION
                                screenModel.vehicleSpecificationsFieldsSheetVisible = true
                            }
                        )

                        DropdownField(
                            label = LanguageManager.currentStrings.noOfChildrenBelow16,
                            value = getTitle(driver.childrenBelow16),
                            onClick = {
                                addDriverSelectedSheet =
                                    AddNewDriverBottomSheetCaller.DRIVER_CHILDREN_BELOW_16
                                screenModel.vehicleSpecificationsFieldsSheetVisible = true
                            }
                        )

                        CustomOutlinedTextField(
                            singleLine = true,
                            value = driver.driverBusinessCity,
                            errorText = driver.driverBusinessCityError,
                            onValueChange = {
                                screenModel.updateDriverUiModel =
                                    screenModel.updateDriverUiModel.copy(
                                        driverBusinessCity = it,
                                        driverBusinessCityError = if (it.isEmpty()) LanguageManager.currentStrings.cityIsRequired else null
                                    )
                            },
                            label = LanguageManager.currentStrings.driverBusinessCity
                        )

                        DropdownField(
                            label = LanguageManager.currentStrings.driverNOALastFiveYears,
                            value = getTitle(driver.driverNoaLastFiveYears),
                            onClick = {
                                addDriverSelectedSheet =
                                    AddNewDriverBottomSheetCaller.DRIVER_NOA_LAST_FIVE_YEARS
                                screenModel.vehicleSpecificationsFieldsSheetVisible = true
                            }
                        )

                        DropdownField(
                            label = LanguageManager.currentStrings.driverNOCLastFiveYears,
                            value = getTitle(driver.driverNocLastFiveYears),
                            onClick = {
                                addDriverSelectedSheet =
                                    AddNewDriverBottomSheetCaller.DRIVER_NOC_LAST_FIVE_YEARS
                                screenModel.vehicleSpecificationsFieldsSheetVisible = true
                            }
                        )

                        if (!isMobile){
                            DropdownField(
                                label = LanguageManager.currentStrings.healthCondition,
                                onClick = {
                                    healthSelected = true
                                    screenModel.healthAndViolationSheet = true
                                },
                                modifier = Modifier,
                                value = getTitleForSelectedIds(
                                    driver.healthConditions,
                                    dropDownValues.vehicleSpecifications.insuranceTypeCodeModels
                                )
                            )

                            DropdownField(
                                label = LanguageManager.currentStrings.trafficViolation,
                                onClick = {
                                    healthSelected = false
                                    screenModel.healthAndViolationSheet = true
                                },
                                modifier = Modifier,
                                value = getTitleForSelectedIds(
                                    driver.violationCodeIds,
                                    dropDownValues.trafficViolationList.insuranceTypeCodeModels
                                )
                            )
                        }


                    }



                    if (isMobile){
                        Spacer(modifier = Modifier.height(spaceBwFields * 2))
                        Text(
                            LanguageManager.currentStrings.healthCondition,
                            modifier = Modifier.fillMaxWidth(),
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Start
                            )
                        )

                        CheckboxList(
                            dropDownValues.healthConditionList,
                            screenModel.updateDriverUiModel.healthConditions
                        ) { item ->
                            performActionOnHealthConditionClick(item, screenModel)
                        }

                        Spacer(modifier = Modifier.height(spaceBwFields))
                        Text(
                            LanguageManager.currentStrings.trafficViolation,
                            modifier = Modifier.fillMaxWidth(),
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Start
                            )
                        )

                        CheckboxList(
                            dropDownValues.trafficViolationList,
                            screenModel.updateDriverUiModel.violationCodeIds
                        ) { item ->
                            performActionOnViolationsClick(item, screenModel)
                        }
                    }

                    Spacer(modifier = Modifier.height(spaceBwFields * 2))
                    HorizontalDivider(modifier = Modifier.height(2.dp))

                    LicensesListSection(driver.driverLicenses) { items ->
                        screenModel.updateDriverUiModel = driver.copy(
                            driverLicenses = items
                        )
                    }

                    if (driver.driverLicenses.size < 3) {
                        AddNewDriverSection(
                            onAddNewLicenseClick = { addedLicense ->
                                val item = ArrayList(driver.driverLicenses)
                                item.add(addedLicense)

                                screenModel.updateDriverUiModel = driver.copy(
                                    driverLicenses = item,
                                    licenseCountryCode = InsuranceTypeCodeModel()
                                )
                            },
                            alreadySelected = Utils.getList(driver.driverLicenses),
                        )
                    }

                    Spacer(modifier = Modifier.height(spaceBwFields))
                    HorizontalDivider(modifier = Modifier.height(2.dp))

                    Spacer(modifier = Modifier.height(spaceBwFields))
                    CustomButton(
                        text = LanguageManager.currentStrings.updateDriver,
                        enabled = true,
                        onClick = {

                            val data = policyHolderData.data
                            data?.let {
                                screenModel.updateDriver(driverToEdit) {
                                    onDriverUpdatedSuccessfully(it.referenceNo)
                                }
                            }

                        },
                        modifier = Modifier.conditionalFillMaxWidth(isMobile).align(Alignment.End)
                    )
                }

                if (screenModel.healthAndViolationSheet) {
                    val title = if (healthSelected)
                        LanguageManager.currentStrings.healthCondition
                    else LanguageManager.currentStrings.trafficViolation

                    val list = if (healthSelected)
                        dropDownValues.healthConditionList
                    else
                        dropDownValues.trafficViolationList

                    val alreadyAdded = if (healthSelected)
                        driver.healthConditions
                    else driver.violationCodeIds


                    CheckBoxListBottomSheet(
                        title = title,
                        list = list,
                        onDismiss = { screenModel.healthAndViolationSheet = false },
                        addedList = ArrayList(alreadyAdded),
                        onClick = { item ->
                            if (healthSelected) {
                                performActionOnHealthConditionClick(
                                    screenModel = screenModel,
                                    item = item
                                )
                            } else {
                                performActionOnViolationsClick(
                                    screenModel = screenModel,
                                    item = item
                                )
                            }
                        },
                    )
                }

                if (screenModel.vehicleSpecificationsFieldsSheetVisible) {

                    val keyboardType = when (addDriverSelectedSheet){
                        AddNewDriverBottomSheetCaller.DOB_YEAR ,
                        AddNewDriverBottomSheetCaller.DRIVER_NOA_LAST_FIVE_YEARS ,
                        AddNewDriverBottomSheetCaller.DRIVER_NOC_LAST_FIVE_YEARS ,
                        AddNewDriverBottomSheetCaller.DRIVER_CHILDREN_BELOW_16 -> KeyboardType.Number
                        else -> KeyboardType.Text
                    }

                    BottomSheet(
                        keyboardOptions = KeyboardOptions.Default.copy(
                            keyboardType = keyboardType
                        ),
                        alreadySelected = Utils.getList(driver.driverLicenses),
                        title = LanguageManager.currentStrings.vehicleSpecification,
                        data = when (addDriverSelectedSheet) {
                            AddNewDriverBottomSheetCaller.DOB_MONTH -> if (screenModel.updateDriverUiModel.driverId.startsWith(
                                    "2"
                                )
                            ) dropDownValues.monthsEnglish else dropDownValues.monthsArabic

                            AddNewDriverBottomSheetCaller.DOB_YEAR -> if (screenModel.updateDriverUiModel.driverId.startsWith(
                                    "2"
                                )
                            ) dropDownValues.englishYears else dropDownValues.arabicYears

                            AddNewDriverBottomSheetCaller.VEHICLE_NIGHT_PARKING -> dropDownValues.vehicleParking
                            AddNewDriverBottomSheetCaller.DRIVER_EDUCATION -> dropDownValues.educationList
                            AddNewDriverBottomSheetCaller.DRIVER_CHILDREN_BELOW_16 -> dropDownValues.noOfChildren
                            AddNewDriverBottomSheetCaller.DRIVER_BUSINESS_CITY -> dropDownValues.driverBusinessCityList
                            AddNewDriverBottomSheetCaller.DRIVER_NOA_LAST_FIVE_YEARS -> dropDownValues.noaAndNocCount
                            AddNewDriverBottomSheetCaller.DRIVER_NOC_LAST_FIVE_YEARS -> dropDownValues.noaAndNocCount
                            AddNewDriverBottomSheetCaller.DRIVING_LICENCE_COUNTRY -> dropDownValues.drivingLicenceCountryList
                            AddNewDriverBottomSheetCaller.DRIVER_RELATION -> dropDownValues.driverRelation
                        },
                        onDismiss = {
                            screenModel.vehicleSpecificationsFieldsSheetVisible = false
                        },
                        onSelected = {
                            screenModel.vehicleSpecificationsFieldsSheetVisible = false

                            when (addDriverSelectedSheet) {
                                AddNewDriverBottomSheetCaller.DOB_MONTH -> screenModel.updateDriverUiModel =
                                    screenModel.updateDriverUiModel.copy(
                                        dobMonth = it
                                    )

                                AddNewDriverBottomSheetCaller.DOB_YEAR -> screenModel.updateDriverUiModel =
                                    screenModel.updateDriverUiModel.copy(
                                        dobYear = it
                                    )

                                AddNewDriverBottomSheetCaller.VEHICLE_NIGHT_PARKING -> screenModel.updateDriverUiModel =
                                    screenModel.updateDriverUiModel.copy(
                                        vehicleNightParking = it
                                    )

                                AddNewDriverBottomSheetCaller.DRIVER_EDUCATION -> screenModel.updateDriverUiModel =
                                    screenModel.updateDriverUiModel.copy(
                                        education = it
                                    )

                                AddNewDriverBottomSheetCaller.DRIVER_CHILDREN_BELOW_16 -> screenModel.updateDriverUiModel =
                                    screenModel.updateDriverUiModel.copy(
                                        childrenBelow16 = it
                                    )

                                AddNewDriverBottomSheetCaller.DRIVER_BUSINESS_CITY -> {} /*screenModel.updateDriverUiModel =
                                    screenModel.updateDriverUiModel.copy(
                                        driverBusinessCity = it
                                    )*/

                                AddNewDriverBottomSheetCaller.DRIVER_NOA_LAST_FIVE_YEARS -> screenModel.updateDriverUiModel =
                                    screenModel.updateDriverUiModel.copy(
                                        driverNoaLastFiveYears = it
                                    )

                                AddNewDriverBottomSheetCaller.DRIVER_NOC_LAST_FIVE_YEARS -> screenModel.updateDriverUiModel =
                                    screenModel.updateDriverUiModel.copy(
                                        driverNocLastFiveYears = it
                                    )

                                AddNewDriverBottomSheetCaller.DRIVING_LICENCE_COUNTRY -> screenModel.updateDriverUiModel =
                                    screenModel.updateDriverUiModel.copy(
                                        licenseCountryCode = it
                                    )

                                AddNewDriverBottomSheetCaller.DRIVER_RELATION -> screenModel.updateDriverUiModel =
                                    screenModel.updateDriverUiModel.copy(
                                        driverRelationship = it
                                    )
                            }
                        })
                }
            }
        )
    }


    private fun performActionOnHealthConditionClick(
        item: InsuranceTypeCodeModel,
        screenModel: UpdateScreenModel
    ) {

        val list = ArrayList(screenModel.updateDriverUiModel.healthConditions)
        if (!list.contains(item.code)) {
            list.add(item.code)
        } else {
            list.remove(item.code)
        }

        screenModel.updateDriverUiModel = screenModel.updateDriverUiModel.copy(
            healthConditions = list,
        )
    }

    private fun performActionOnViolationsClick(
        item: InsuranceTypeCodeModel, screenModel: UpdateScreenModel
    ) {

        val list = ArrayList(screenModel.updateDriverUiModel.violationCodeIds)
        if (!list.contains(item.code)) {
            list.add(item.code)
        } else {
            list.remove(item.code)
        }

        screenModel.updateDriverUiModel = screenModel.updateDriverUiModel.copy(
            violationCodeIds = list,
        )
    }

}