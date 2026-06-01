package presentation.screen.quotes_screen.driver_list.add_new_driver

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.screen.Screen
import dropDownValues
import models.InsuranceTypeCodeModel
import models.ui_models.CreateDriverUiModel
import presentation.bottom_sheets.BottomSheet
import presentation.bottom_sheets.CheckBoxListBottomSheet
import presentation.components.AddErrorText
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
import presentation.screen.quotes_screen.driver_list.onDriverSuccessfullyAdded
import presentation.screen.quotes_screen.spaceBwFields
import presentation.screen.quotes_screen.vehicles.getTitleForSelectedIds
import utils.AppColors
import utils.GlobalDeviceInfo.isDesktop
import utils.GlobalDeviceInfo.isMobile
import utils.Utils
import utils.Utils.conditionalFillMaxWidth
import utils.Utils.isValidNationalId
import utils.language.language_manager.LanguageManager

private lateinit var driver: CreateDriverUiModel
private var addDriverSelectedSheet = AddNewDriverBottomSheetCaller.DOB_MONTH

enum class AddNewDriverBottomSheetCaller {
    DOB_MONTH,
    DOB_YEAR,
    VEHICLE_NIGHT_PARKING,
    DRIVER_RELATION,
    DRIVER_EDUCATION,
    DRIVER_CHILDREN_BELOW_16,
    DRIVER_BUSINESS_CITY,
    DRIVER_NOA_LAST_FIVE_YEARS,
    DRIVER_NOC_LAST_FIVE_YEARS,
    DRIVING_LICENCE_COUNTRY
}

class AddNewDriverScreen() : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {

        val screenModel = rememberScreenModel { AddDriverViewModel() }
        driver = screenModel.createDriverUiData

        var healthSelected by remember { mutableStateOf(false) }

        CustomScaffold(
            title = LanguageManager.currentStrings.addNewDriver,
            content = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = it.calculateTopPadding(),
                        bottom = it.calculateBottomPadding() + 10.dp
                    ).verticalScroll(rememberScrollState())
                        .imePadding()
                ) {

                    Spacer(modifier = Modifier.height(spaceBwFields))

                    CustomFlowLayout(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            // Driver ID
                            CustomOutlinedTextField(
                                enabled = !screenModel.addDriverButtonEnabled,
                                value = driver.driverId,
                                onValueChange = Utils.withMaxLength(isNationalId = true) { newValue ->
                                    screenModel.createDriverUiData = driver.copy(
                                        driverId = newValue,
                                        driverIdError = newValue.isValidNationalId()
                                    )

                                    handleNationalIdChange(screenModel, newValue)
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = driver.driverIdError != null,
                                errorText = driver.driverIdError,
                                label = LanguageManager.currentStrings.driverId,
                                modifier = Modifier,
                            )

                            if (screenModel.verifyingNationalId)
                                CircularProgressIndicator(
                                    modifier = Modifier
                                        .size(20.dp),
                                    color = AppColors.AppColor
                                )
                            else if (driver.driverIdError == null)
                                screenModel.driverIdentityError?.let {
                                    AddErrorText(screenModel.driverIdentityError)
                                }
                        }


                        if (driver.driverIdError == null && driver.driverId.isNotEmpty() || isDesktop) {
                            DropdownField(
                                label = LanguageManager.currentStrings.dobMonth,
                                enabled = !screenModel.addDriverButtonEnabled,
                                onClick = {
                                    if (!screenModel.addDriverButtonEnabled) {
                                        addDriverSelectedSheet =
                                            AddNewDriverBottomSheetCaller.DOB_MONTH
                                        screenModel.vehicleSpecificationsFieldsSheetVisible =
                                            true
                                    }
                                },
                                errorValue = screenModel.createDriverUiData.dobMonthError,
                                modifier = Modifier,
                                value = getTitle(driver.dobMonth),
                            )

                            DropdownField(
                                label = LanguageManager.currentStrings.dobYear,
                                enabled = !screenModel.addDriverButtonEnabled,
                                onClick = {
                                    if (!screenModel.addDriverButtonEnabled) {
                                        addDriverSelectedSheet =
                                            AddNewDriverBottomSheetCaller.DOB_YEAR
                                        screenModel.vehicleSpecificationsFieldsSheetVisible =
                                            true
                                    }
                                },
                                errorValue = screenModel.createDriverUiData.dobYearError,
                                modifier = Modifier,
                                value = getTitle(driver.dobYear),
                            )
                        }
                    }

                    val rotationAngle by animateFloatAsState(
                        targetValue = if (screenModel.showMoreDetails) 180f else 0f,
                        animationSpec = tween(durationMillis = 500)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Text(
                            modifier = Modifier.padding(vertical = 15.dp),
                            text = LanguageManager.currentStrings.otherDetails,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Icon(
                            modifier = Modifier.rotate(rotationAngle)
                                .padding(15.dp)
                                .clickable { screenModel.showMoreDetails = !screenModel.showMoreDetails },
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Menu"
                        )
                    }

                    AnimatedVisibility(
                        visible = screenModel.showMoreDetails,
                        enter = expandVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        ),
                        exit = shrinkVertically(animationSpec = tween(300))
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(16.dp))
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

                                DropdownField(
                                    label = LanguageManager.currentStrings.driverRelationship,
                                    value = getTitle(driver.driverRelationship),
                                    onClick = {
                                        addDriverSelectedSheet =
                                            AddNewDriverBottomSheetCaller.DRIVER_RELATION
                                        screenModel.vehicleSpecificationsFieldsSheetVisible = true
                                    }
                                )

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
                                        screenModel.createDriverUiData =
                                            screenModel.createDriverUiData.copy(driverBusinessCity = it)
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

                            if (isMobile) {
                                Spacer(modifier = Modifier.height(spaceBwFields))
                                Text(
                                    LanguageManager.currentStrings.healthCondition,
                                    modifier = Modifier.align(Alignment.Start),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                CheckboxList(
                                    dropDownValues.healthConditionList,
                                    driver.healthConditions
                                ) { item ->
                                    performActionOnHealthConditionClick(screenModel, item)
                                }

                                Spacer(modifier = Modifier.height(spaceBwFields))
                                Text(
                                    LanguageManager.currentStrings.trafficViolation,
                                    modifier = Modifier.align(Alignment.Start),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                CheckboxList(
                                    dropDownValues.trafficViolationList,
                                    driver.violationCodeIds
                                ) { item ->
                                    performActionOnViolationsClick(screenModel, item)
                                }

                            }


                            Spacer(modifier = Modifier.height(spaceBwFields))
                            HorizontalDivider(modifier = Modifier.height(2.dp))

                            LicensesListSection(driver.driverLicenses) { items ->
                                screenModel.createDriverUiData = driver.copy(
                                    driverLicenses = items
                                )
                            }

                            if (driver.driverLicenses.size < 3) {

                                AddNewDriverSection(
                                    onAddNewLicenseClick = { addedLicense ->
                                        val item =
                                            ArrayList(driver.driverLicenses)
                                        item.add(addedLicense)

                                        screenModel.createDriverUiData = driver.copy(
                                            driverLicenses = item,
                                            licenseCountryCode = InsuranceTypeCodeModel()
                                        )
                                    },
                                    alreadySelected = Utils.getList(driver.driverLicenses)
                                )

                            }
                        }

                    }

                    Spacer(modifier = Modifier.height(spaceBwFields))
                    HorizontalDivider(modifier = Modifier.height(2.dp))

                    Spacer(modifier = Modifier.height(spaceBwFields))
                    CustomButton(
                        text = LanguageManager.currentStrings.addDriver,
                        enabled = screenModel.addDriverButtonEnabled,
                        onClick = {
                            val data = policyHolderData.data
                            data?.let {
                                screenModel.createDriver(
                                    nationalId = driver.driverId,
                                    referenceNo = it.referenceNo,
                                    onSuccess = {
                                        onDriverSuccessfullyAdded(it.referenceNo)
                                    }
                                )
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
                                performActionOnHealthConditionClick(screenModel, item)
                            } else {
                                performActionOnViolationsClick(screenModel, item)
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
                            AddNewDriverBottomSheetCaller.DOB_MONTH -> if (screenModel.createDriverUiData.driverId.startsWith(
                                    "2"
                                )
                            ) dropDownValues.monthsEnglish else dropDownValues.monthsArabic

                            AddNewDriverBottomSheetCaller.DOB_YEAR -> if (screenModel.createDriverUiData.driverId.startsWith(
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
                        onDismiss = { screenModel.vehicleSpecificationsFieldsSheetVisible = false },
                        onSelected = {
                            screenModel.vehicleSpecificationsFieldsSheetVisible = false

                            when (addDriverSelectedSheet) {
                                AddNewDriverBottomSheetCaller.DOB_MONTH ->
                                    screenModel.createDriverUiData =
                                        screenModel.createDriverUiData.copy(
                                            dobMonth = it,
                                            dobMonthError = null
                                        )

                                AddNewDriverBottomSheetCaller.DOB_YEAR ->
                                    screenModel.createDriverUiData =
                                        screenModel.createDriverUiData.copy(
                                            dobYear = it,
                                            dobYearError = null
                                        )

                                AddNewDriverBottomSheetCaller.VEHICLE_NIGHT_PARKING ->
                                    screenModel.createDriverUiData =
                                        screenModel.createDriverUiData.copy(
                                            vehicleNightParking = it
                                        )

                                AddNewDriverBottomSheetCaller.DRIVER_EDUCATION ->
                                    screenModel.createDriverUiData =
                                        screenModel.createDriverUiData.copy(
                                            education = it
                                        )

                                AddNewDriverBottomSheetCaller.DRIVER_CHILDREN_BELOW_16 ->
                                    screenModel.createDriverUiData =
                                        screenModel.createDriverUiData.copy(
                                            childrenBelow16 = it
                                        )

                                AddNewDriverBottomSheetCaller.DRIVER_BUSINESS_CITY -> {}
                                /*screenModel.createDriverUiData =
                                    screenModel.createDriverUiData.copy(
                                        driverBusinessCity = it
                                    )*/

                                AddNewDriverBottomSheetCaller.DRIVER_NOA_LAST_FIVE_YEARS ->
                                    screenModel.createDriverUiData =
                                        screenModel.createDriverUiData.copy(
                                            driverNoaLastFiveYears = it
                                        )

                                AddNewDriverBottomSheetCaller.DRIVER_NOC_LAST_FIVE_YEARS ->
                                    screenModel.createDriverUiData =
                                        screenModel.createDriverUiData.copy(
                                            driverNocLastFiveYears = it
                                        )

                                AddNewDriverBottomSheetCaller.DRIVING_LICENCE_COUNTRY ->
                                    screenModel.createDriverUiData =
                                        screenModel.createDriverUiData.copy(
                                            licenseCountryCode = it
                                        )

                                AddNewDriverBottomSheetCaller.DRIVER_RELATION ->
                                    screenModel.createDriverUiData =
                                        screenModel.createDriverUiData.copy(
                                            driverRelationship = it
                                        )

                            }
                        }
                    )
                }
            }
        )



        if (screenModel.createDriverUiData.driverId.length == 10 &&
            screenModel.createDriverUiData.dobMonth.description.en.isNotEmpty() &&
            screenModel.createDriverUiData.dobYear.description.en.isNotEmpty()
            && !screenModel.addDriverButtonEnabled
        ) {

            screenModel.searchUserByNationalId(
                screenModel.createDriverUiData.driverId,
                screenModel.createDriverUiData.dobMonth.code.toString(),
                screenModel.createDriverUiData.dobYear.description.en
            )

        }
    }
}


private fun performActionOnHealthConditionClick(
    viewModel: AddDriverViewModel,
    item: InsuranceTypeCodeModel
) {

    val list = ArrayList(driver.healthConditions)
    if (!list.contains(item.code)) {
        list.add(item.code)
    } else {
        list.remove(item.code)
    }

    viewModel.createDriverUiData = driver.copy(
        healthConditions = list,
    )
}

private fun performActionOnViolationsClick(
    viewModel: AddDriverViewModel,
    item: InsuranceTypeCodeModel
) {

    val list = ArrayList(driver.violationCodeIds)
    if (!list.contains(item.code)) {
        list.add(item.code)
    } else {
        list.remove(item.code)
    }

    viewModel.createDriverUiData = driver.copy(
        violationCodeIds = list,
    )
}

private fun handleNationalIdChange(viewModel: AddDriverViewModel, it: String) {
    var shouldReset = false

    if (it.startsWith("1")) {
        if (!viewModel.createDriverUiData.isArabicMonths) {
            shouldReset = true
        }
    } else {
        if (viewModel.createDriverUiData.isArabicMonths) {
            shouldReset = true
        }
    }

    if (shouldReset) {
        viewModel.createDriverUiData = viewModel.createDriverUiData.copy(
            dobMonth = if (viewModel.createDriverUiData.driverId.startsWith("1")) {
                dropDownValues.monthsArabic.insuranceTypeCodeModels[0]
            } else {
                dropDownValues.monthsEnglish.insuranceTypeCodeModels[0]
            },
            isArabicMonths = viewModel.createDriverUiData.driverId.startsWith("1"),
            dobYear = if (viewModel.createDriverUiData.driverId.startsWith("1"))
                dropDownValues.arabicYears.insuranceTypeCodeModels[0]
            else dropDownValues.englishYears.insuranceTypeCodeModels[0]
        )
    }
}