package presentation.screen.quotes_screen.driver_list.updateDriver

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import dropDownValues
import hideLoading
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import json
import kotlinx.coroutines.launch
import models.ui_models.AddLicenseUiData
import models.ui_models.CreateDriverUiModel
import network.Ktor
import network.handleApiCall
import network.updateDriverEndPoint
import presentation.screen.quotes_screen.QuotesViewModel.CreateDriverResponse
import presentation.screen.quotes_screen.models.DriverLicense
import presentation.screen.quotes_screen.models.UpdateDriverModel
import showErrorForBottomSheet
import showLoading
import showSuccessMessage
import utils.Utils

class UpdateScreenModel(val driver: presentation.screen.quotes_screen.models.Driver) :
    ScreenModel {

    var vehicleSpecificationsFieldsSheetVisible by mutableStateOf(false)  // State for dropdown menu
    var updateDriverUiModel by mutableStateOf(buildDriverUiData(driver))
    private var updateDriver by mutableStateOf(UpdateDriverModel())
    var healthAndViolationSheet by mutableStateOf(false)  // State for dropdown menu

    override fun onDispose() {
        super.onDispose()
        vehicleSpecificationsFieldsSheetVisible = false
    }

    private fun buildDriverUiData(driver: presentation.screen.quotes_screen.models.Driver): CreateDriverUiModel {

        var data = CreateDriverUiModel(
            id = driver.id,
            driverId = driver.driverId.toString(),

            vehicleNightParking = Utils.getInsuranceTypeValue(
                driver.vehicleNightParking?.toIntOrNull(),
                dropDownValues.vehicleParking.insuranceTypeCodeModels
            ),

            childrenBelow16 = Utils.getInsuranceTypeValue(
                driver.childrenBelow16.toInt(),
                dropDownValues.noOfChildren.insuranceTypeCodeModels
            ),
            driverAddressCity = Utils.getInsuranceTypeValue(
                driver.driverBusinessCity?.toIntOrNull(),
                dropDownValues.driverBusinessCityList.insuranceTypeCodeModels
            ),
            driverBusinessCity = "",
            driverRelationship = Utils.getInsuranceTypeValue(
                driver.driverRelationship?.toIntOrNull(),
                dropDownValues.driverRelation.insuranceTypeCodeModels
            ),
            education = Utils.getInsuranceTypeValue(
                driver.education?.toIntOrNull(),
                dropDownValues.educationList.insuranceTypeCodeModels
            ),

            driverNoaLastFiveYears = Utils.getInsuranceTypeValue(
                driver.driverNoaLastFiveYears,
                dropDownValues.noaAndNocCount.insuranceTypeCodeModels
            ),
            driverNocLastFiveYears = Utils.getInsuranceTypeValue(
                driver.driverNocLastFiveYears,
                dropDownValues.noaAndNocCount.insuranceTypeCodeModels
            ),

            healthConditions = driver.healthConditionsValue?.let { it as ArrayList<Int> }
                ?: arrayListOf(),
            violationCodeIds = driver.violationCodeIds?.let { it as ArrayList<Int> }
                ?: arrayListOf(),

            driverLicenses = driver.driverLicenses?.let { getDriverLicenses2(it) } ?: arrayListOf(),
            //licenseCountryCode = dropDownValues.getSaudiArabia(),
            driverTypeCode = dropDownValues.driverType.insuranceTypeCodeModels[1]
        )

        data = data.copy(
            dobMonth = if (data.driverId.startsWith("1")) {
                dropDownValues.monthsArabic.insuranceTypeCodeModels[0]
            } else {
                dropDownValues.monthsEnglish.insuranceTypeCodeModels[0]
            },
            dobYear = if (data.driverId.startsWith("1"))
                dropDownValues.arabicYears.insuranceTypeCodeModels[0]
            else dropDownValues.englishYears.insuranceTypeCodeModels[0]
        )
        return data
    }


    fun updateDriver(
        driverToEdit: presentation.screen.quotes_screen.models.Driver?,
        onUpdateSuccess: () -> Unit
    ) {

        showLoading()
        screenModelScope.launch {
            try {

                val body = updateDriver.copy(
                    id = driverToEdit?.id,
                    vehicleNightParking = updateDriverUiModel.vehicleNightParking.code,
                    driverRelationship = updateDriverUiModel.driverRelationship.code,
                    education = updateDriverUiModel.education.code,
                    childrenBelow16 = updateDriverUiModel.childrenBelow16.code,
                    healthConditions = updateDriverUiModel.healthConditions.ifEmpty { null },
                    violationCodeIds = updateDriverUiModel.violationCodeIds.ifEmpty { null },
                    driverBusinessCity = updateDriverUiModel.driverBusinessCity,
                    driverNoaLastFiveYears = updateDriverUiModel.driverNoaLastFiveYears.code,
                    driverNocLastFiveYears = updateDriverUiModel.driverNocLastFiveYears.code,
                    driverLicenses = getDriverLicenses(updateDriverUiModel.driverLicenses),
                )

                handleApiCall(
                    request = {
                        Ktor.client.post(updateDriverEndPoint) {
                            setBody(body)
                        }
                    },
                    onSuccess = {
                        val createDriverResponse: CreateDriverResponse =
                            json.decodeFromString(CreateDriverResponse.serializer(),
                                it.bodyAsText())

                        if (createDriverResponse.success) {
                            onUpdateSuccess()
                            showSuccessMessage(createDriverResponse.message.toString())
                        } else {
                            showErrorForBottomSheet(createDriverResponse.message.toString())
                        }
                    }
                )

                hideLoading()
            } catch (_: Exception) {
                hideLoading()
            }
        }
    }


    private fun getDriverLicenses(driverLicenses: List<AddLicenseUiData>): List<DriverLicense> {
        return driverLicenses.map {
            DriverLicense(
                licenseCountryCode = it.licenseCountryCode.code,
                licenseNumberYears = it.licenseNumberYears.toIntOrNull()
            )
        }
    }

    private fun getDriverLicenses2(driverLicenses: List<DriverLicense>): ArrayList<AddLicenseUiData> {
        return driverLicenses.map {
            AddLicenseUiData(
                licenseCountryCode = Utils.getInsuranceTypeValue(
                    it.licenseCountryCode,
                    dropDownValues.drivingLicenceCountryList.insuranceTypeCodeModels
                ),
                licenseNumberYears = it.licenseNumberYears.toString()
            )
        } as ArrayList
    }
}