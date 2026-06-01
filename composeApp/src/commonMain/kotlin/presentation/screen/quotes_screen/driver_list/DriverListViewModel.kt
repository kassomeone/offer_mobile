package presentation.screen.quotes_screen.driver_list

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
import json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import models.body_models.DriverLicense
import models.ui_models.AddLicenseUiData
import models.ui_models.CreateDriverUiModel
import network.Ktor
import network.deleteDriverEndPoint
import network.handleApiCall
import network.showPolicyHolderByRefNoEndPoints
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.models.Driver
import presentation.screen.quotes_screen.models.PolicyHolderData
import showError
import showErrorForBottomSheet
import showLoading
import utils.Utils.fromJson
import utils.language.language_manager.LanguageManager

class DriverListViewModel(
    val checkButtonEnabled: (enabled: Boolean) -> Unit,
    val moveNext: () -> Unit,
) : ScreenModel {

    var driverListSheetVisible by mutableStateOf(false)  // State for dropdown menu

    private val _driverList = MutableStateFlow<List<Driver>>(emptyList())
    val driverList = _driverList.asStateFlow()

    private val _totalPercentage = MutableStateFlow(0)
    val totalPercentage = _totalPercentage.asStateFlow()

    fun setDrivers(drivers: List<Driver>) {
        _driverList.value = drivers.toList()
        _totalPercentage.value = _driverList.value.sumOf { it.driverDrivingPercentage ?: 0 }
    }

    fun updatePolicyHolderNotDriver(isChecked: Boolean) {
        val current = _driverList.value
        if (current.isEmpty()) return

        val new0 = current[0].copy(
            driverDrivingPercentage = if (isChecked) 0 else {
                if (current.size == 1) 100 else (current[0].driverDrivingPercentage ?: 0)
            }
        )

        val updated = current.toMutableList().apply { this[0] = new0 }.toList()
        setDrivers(updated)
    }

    fun updateDriverPercentageByIndex(index: Int, percentage: Int) {
        val current = _driverList.value
        if (index !in current.indices) return

        val updated = current.toMutableList().apply {
            this[index] = this[index].copy(driverDrivingPercentage = percentage)
        }.toList()

        setDrivers(updated)
    }

    override fun onDispose() {
        super.onDispose()
        driverListSheetVisible = false
    }

    fun updateDriverPercentage(refNo: String) {

        screenModelScope.launch {
            try {
                handleApiCall(
                    request = {
                        Ktor.client.post(network.updateDriverPercentage(refNo)) {
                            setBody(
                                driverList.value.associate {
                                    it.driverId.toString() to it.driverDrivingPercentage
                                }
                            )
                        }
                    },
                    onSuccess = { policyHolderData.data?.vehicle?.drivers = driverList.value },
                    onError = {}
                )
            } catch (e: Exception) {
                val message =
                    if (e.message == null) LanguageManager.currentStrings.unknownErrorOccurred else e.message!!
                showError(message)
            }
        }
    }

    fun deleteDriver(driverId: Int) {

        screenModelScope.launch {
            try {
                showLoading()
                handleApiCall(
                    request = { Ktor.client.get(deleteDriverEndPoint(driverId)) },
                    onSuccess = { response ->
                        policyHolderData = response.fromJson()

                        if (!policyHolderData.success) {
                            showErrorForBottomSheet(policyHolderData.message.toString())
                        }
                    },
                    onError = {}
                )

            } catch (e: Exception) {
                val message = if (e.message == null)
                    LanguageManager.currentStrings.unknownErrorOccurred
                else e.message!!
                showError(message)
            } finally {
                hideLoading()
            }
        }

    }


    fun showPolicyHolderByRefNo(refNo: String, onSuccess: () -> Unit = {}) {
        screenModelScope.launch {
            try {

                showLoading()

                handleApiCall(
                    request = { Ktor.client.get(showPolicyHolderByRefNoEndPoints(refNo)) },
                    onSuccess = { response ->
                        policyHolderData = json.decodeFromString(
                            PolicyHolderData.serializer(),
                            response.bodyAsText()
                        )

                        _driverList.value = policyHolderData.data?.vehicle?.drivers?.toList().orEmpty()
                        _totalPercentage.value = _driverList.value.sumOf { it.driverDrivingPercentage ?: 0 }

                        onSuccess()
                        if (!policyHolderData.success) {
                            showErrorForBottomSheet(policyHolderData.message.toString())
                        }
                    },
                    onError = {}
                )
            } catch (e: Exception) {
                val message = if (e.message == null)
                    LanguageManager.currentStrings.unknownErrorOccurred
                else e.message!!

                showError(message)
            } finally {
                hideLoading()
            }
        }
    }
}

private fun buildDriverUiData(): CreateDriverUiModel {

    var data = CreateDriverUiModel(
        //driverId = "1011004031",
        driverId = "",
        childrenBelow16 = dropDownValues.noOfChildren.insuranceTypeCodeModels[0],
        driverAddressCity = dropDownValues.driverBusinessCityList.insuranceTypeCodeModels[0],
        driverBusinessCity = "",
        driverNoaLastFiveYears = dropDownValues.noaAndNocCount.insuranceTypeCodeModels[0],
        driverNocLastFiveYears = dropDownValues.noaAndNocCount.insuranceTypeCodeModels[0],
        driverRelationship = dropDownValues.driverRelation.insuranceTypeCodeModels[0],
        education = dropDownValues.educationList.insuranceTypeCodeModels[0],
        vehicleNightParking = dropDownValues.vehicleParking.insuranceTypeCodeModels[0],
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

private fun getDriverLicenses(driverLicenses: List<AddLicenseUiData>): List<DriverLicense> {
    return driverLicenses.map {
        DriverLicense(
            licenseCountryCode = it.licenseCountryCode.code,
            licenseNumberYears = it.licenseNumberYears
        )
    }
}