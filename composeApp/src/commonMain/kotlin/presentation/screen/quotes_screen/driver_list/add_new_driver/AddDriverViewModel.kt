package presentation.screen.quotes_screen.driver_list.add_new_driver

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import dropDownValues
import hideLoading
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import json
import kotlinx.coroutines.launch
import models.body_models.CreateDriverBody
import models.body_models.DriverLicense
import models.ui_models.AddLicenseUiData
import models.ui_models.CreateDriverUiModel
import network.Ktor
import network.createDriverEndPoint
import network.foreignIqamaSearch
import network.handleApiCall
import network.saudiHawiyahSearch
import presentation.screen.quotes_screen.QuotesViewModel.CreateDriverResponse
import showErrorForBottomSheet
import showLoading
import showSuccessMessage
import utils.Utils.isValidNationalId
import utils.language.language_manager.LanguageManager

class AddDriverViewModel() : ScreenModel {

    var driverIdentityError by mutableStateOf<String?>(null)
    var addDriverButtonEnabled by mutableStateOf(false)
    var verifyingNationalId by mutableStateOf(false)
    var showMoreDetails by mutableStateOf(false)
    var createDriverUiData by mutableStateOf(buildDriverUiData())
    var vehicleSpecificationsFieldsSheetVisible by mutableStateOf(false)  // State for dropdown menu
    var healthAndViolationSheet by mutableStateOf(false)  // State for dropdown menu
    private var addNewDriverBody by mutableStateOf(CreateDriverBody())


    fun searchUserByNationalId(driverId: String, dobMonth: String, dobYear: String) {

        val endPoint = if (driverId.startsWith("2"))
            foreignIqamaSearch
        else
            saudiHawiyahSearch

        screenModelScope.launch {
            handleApiCall(
                handleErrorLocally = true,
                request = {
                    verifyingNationalId = true
                    Ktor.client.get("$endPoint${driverId}") {
                        url {
                            parameters.append(
                                "dob",
                                "${dobYear}-${dobMonth.padStart(2, '0')}"
                            )
                        }
                    }
                },
                onSuccess = { response ->
                    verifyingNationalId = false
                    driverIdentityError = null
                    addDriverButtonEnabled = response.status.isSuccess()

                },
                onError = { response ->
                    verifyingNationalId = false
                    driverIdentityError =
                        LanguageManager.currentStrings.invalidNationalIdOrDateOfBirth
                    addDriverButtonEnabled = response.status.isSuccess()
                },
                onException = {
                    verifyingNationalId = false
                }
            )

        }
    }


    fun createDriver(nationalId: String, referenceNo: String, onSuccess: () -> Unit) {

        screenModelScope.launch {
            try {
                showLoading()

                val body = addNewDriverBody.copy(
                    childrenBelow16 = createDriverUiData.childrenBelow16.code,
                    dobMonth = createDriverUiData.dobMonth.code.toString().padStart(2, '0'),
                    dobYear = createDriverUiData.dobYear.description.en,
                    driverBusinessCity = createDriverUiData.driverBusinessCity,
                    driverLicenses = getDriverLicenses(createDriverUiData.driverLicenses),
                    driverNoaLastFiveYears = createDriverUiData.driverNoaLastFiveYears.code,
                    driverNocLastFiveYears = createDriverUiData.driverNocLastFiveYears.code,
                    driverRelationship = createDriverUiData.driverRelationship.code,
                    education = createDriverUiData.education.code,
                    healthConditions = createDriverUiData.healthConditions.ifEmpty { null },
                    nationalId = nationalId,
                    referenceNo = referenceNo,
                    vehicleNightParking = createDriverUiData.vehicleNightParking.code,
                    violationCodeIds = createDriverUiData.violationCodeIds.ifEmpty { null }
                )

                handleApiCall(
                    request = {
                        Ktor.client.post(createDriverEndPoint) {
                            setBody(body)
                        }
                    },
                    onSuccess = { response ->
                        val createDriverResponse: CreateDriverResponse = json.decodeFromString(
                            CreateDriverResponse.serializer(),
                            response.bodyAsText()
                        )

                        if (createDriverResponse.success) {
                            onSuccess()
                            showSuccessMessage(createDriverResponse.message.toString())
                        } else {
                            hideLoading()
                            showErrorForBottomSheet(createDriverResponse.message.toString())
                        }
                    },
                    onError = { response ->
                        hideLoading()
                    }
                )

            } catch (e: Exception) {
                hideLoading()
                val message =
                    if (e.message == null) LanguageManager.currentStrings.empty else e.message!!
                showErrorForBottomSheet(message)
            }
        }
    }

}


private fun buildDriverUiData(): CreateDriverUiModel {

    var data = CreateDriverUiModel(
        //driverId = "1011004031",
        driverId = "",
        driverIdError = "".isValidNationalId(),
        childrenBelow16 = dropDownValues.noOfChildren.insuranceTypeCodeModels[0],
        driverAddressCity = dropDownValues.driverBusinessCityList.insuranceTypeCodeModels[0],
        driverBusinessCity = "",
        driverNoaLastFiveYears = dropDownValues.noaAndNocCount.insuranceTypeCodeModels[0],
        driverNocLastFiveYears = dropDownValues.noaAndNocCount.insuranceTypeCodeModels[0],
        driverRelationship = dropDownValues.driverRelation.insuranceTypeCodeModels[5],
        education = dropDownValues.educationList.insuranceTypeCodeModels[4],
        //licenseCountryCode = dropDownValues.getSaudiArabia(),
        vehicleNightParking = dropDownValues.vehicleParking.insuranceTypeCodeModels[0],
        driverTypeCode = dropDownValues.driverType.insuranceTypeCodeModels[1],
        dobYearError = LanguageManager.currentStrings.yearIsRequired,
        dobMonthError = LanguageManager.currentStrings.monthIsRequired,
    )

    /*paymentStatusCheckResponse = paymentStatusCheckResponse.copy(
        dobMonth = if (paymentStatusCheckResponse.driverId.startsWith("1")) {
            dropDownValues.monthsArabic.insuranceTypeCodeModels[0]
        } else {
            dropDownValues.monthsEnglish.insuranceTypeCodeModels[0]
        },
        dobYear = if (paymentStatusCheckResponse.driverId.startsWith("1"))
            dropDownValues.arabicYears.insuranceTypeCodeModels[0]
        else dropDownValues.englishYears.insuranceTypeCodeModels[0]
    )*/

    return data
}

private fun getDriverLicenses(driverLicenses: List<AddLicenseUiData>): List<DriverLicense> {
    return driverLicenses.map {
        DriverLicense(
            licenseCountryCode = it.licenseCountryCode.code,
            licenseNumberYears = it.licenseNumberYears
        )
    }
}