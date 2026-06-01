package presentation.screen.quotes_screen.vehicles

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import dropDownValues
import hideLoading
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import json
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import models.UpdateVehicleBodyDTO
import models.ui_models.VehicleUiData
import network.Ktor
import network.handleApiCall
import network.updateVehicleEndPoint
import presentation.components.UiStates
import presentation.screen.quotes_screen.BottomSheetCaller
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.models.PolicyHolderData
import presentation.screen.quotes_screen.models.VehicleBrandsModel
import showLoading
import utils.Utils
import utils.Utils.getMutableList
import utils.language.language_manager.LanguageManager
import kotlin.time.Duration.Companion.seconds

data class VehiclesUiState(val apiStatus: UiStates = UiStates.Loading)

class VehiclesViewModel(
    val checkButtonEnabled: (enabled: Boolean) -> Unit,
    val moveNext: () -> Unit,
) : ScreenModel {

    var makeModelSheetVisible by mutableStateOf(false)  // State for dropdown menu

    private var searchJob: Job? = null
    var orignalBrandsList by mutableStateOf(emptyList<VehicleBrandsModel>())

    var vehicleOriginalModelList by mutableStateOf(emptyList<VehicleBrandsModel>())

    var filteredMakeList by mutableStateOf(emptyList<VehicleBrandsModel>())
    var filteredModelList by mutableStateOf(emptyList<VehicleBrandsModel>())

    private var updateVehicleBodyData by mutableStateOf(UpdateVehicleBodyDTO())
    var vehicleUiData by mutableStateOf(buildVehicleUiData())
    var selectedSheet by mutableStateOf(BottomSheetCaller.MONTH)
    var isSheetVisible by mutableStateOf(false)
    var otherDetailsSheet by mutableStateOf(false)  // State for dropdown menu
    var showMore by mutableStateOf(false)  // State for dropdown menu
    var vehicleSpecificationFieldsSheetVisible by mutableStateOf(false)  // State for dropdown menu
    var vehicleHealthConditionSheetVisible by mutableStateOf(false)  // State for dropdown menu
    var newSpecificationCodeIds = emptyList<Int>().toMutableStateList()

    private val _apiStates: MutableStateFlow<VehiclesUiState> =
        MutableStateFlow(VehiclesUiState())
    val vehiclesApiStates: StateFlow<VehiclesUiState> = _apiStates


    // Function to reset model search
    fun resetModelSearch() {
        filteredModelList = vehicleOriginalModelList
    }

    // Function to search models without losing original
    fun searchModels(query: String) {
        filteredModelList = if (query.isNotEmpty()) {
            vehicleOriginalModelList.filter {
                it.elmModel?.contains(query, ignoreCase = true) == true
            }
        } else {
            vehicleOriginalModelList
        }
    }


    override fun onDispose() {
        super.onDispose()
        updateVehicleBodyData = UpdateVehicleBodyDTO()
        vehicleUiData = buildVehicleUiData()
        newSpecificationCodeIds = emptyList<Int>().toMutableStateList()
        isSheetVisible = false
        otherDetailsSheet = false
        vehicleSpecificationFieldsSheetVisible = false
        selectedSheet = BottomSheetCaller.MONTH
    }

    fun validateVehicleAmount(): String? {

        val value = vehicleUiData.vehicleValue.toIntOrNull()

        val vehicleValueError = if (vehicleUiData.vehicleValue.isEmpty()) {
            LanguageManager.currentStrings.vehicleValueCantBeEmpty
        } else if (value == null || value < 1000) {
            LanguageManager.currentStrings.vehicleValueMustBeAtLeast1000
        } else {
            null
        }

        checkButtonEnabled(vehicleValueError == null)

        return vehicleValueError
    }


    fun updateVehicle() {

        screenModelScope.launch {
            try {
                showLoading()
                updateVehicleBodyData = updateVehicleBodyData.copy(
                    accidentCount = vehicleUiData.accidentCount.description.en,
                    approved = vehicleUiData.approved,
                    insuranceType = vehicleUiData.insuranceType.code,
                    km = vehicleUiData.km.code,
                    referenceNo = policyHolderData.data!!.referenceNo,
                    specificationCodeIds = ArrayList(newSpecificationCodeIds),
                    transmission = vehicleUiData.transmission.code,
                    vehicleAgencyRepair = if(vehicleUiData.insuranceType.code == 1) 0 else vehicleUiData.vehicleAgencyRepair,
                    vehicleModification = vehicleUiData.vehicleModification.code == 2,
                    vehicleModificationDetails = vehicleUiData.vehicleModificationDetails,
                    vehicleOvernightParkingLocationCode = vehicleUiData.vehicleOvernightParkingLocation.code,
                    vehicleUseCode = vehicleUiData.vehicleUse.code,
                    vehicleValue = vehicleUiData.vehicleValue,

                    //new values
                    vehicleMaker = vehicleUiData.vehicleMake?.elmMake.toString().trim(),
                    vehicleMakerId = vehicleUiData.vehicleMake?.elmMakeId.toString(),
                    vehicleModel = vehicleUiData.vehicleMake?.elmModel.toString().trim(),
                    vehicleModelId = vehicleUiData.vehicleMake?.elmModelId.toString(),
                    vehicleChassis = vehicleUiData.vehicleChassis ?: ""
                )

                handleApiCall(
                    request = {
                        Ktor.client.post(updateVehicleEndPoint) {
                            setBody(updateVehicleBodyData)
                        }
                    },
                    onSuccess = { response ->
                        val data = json.decodeFromString(
                            PolicyHolderData.serializer(),
                            response.bodyAsText()
                        )

                        policyHolderData = data
                        moveNext()
                    },
                    onError = {},
                    onException = {}
                )

                hideLoading()
            } catch (_: Exception) {
                hideLoading()
            }
        }
    }

    fun updateVehicleModel() {
        vehicleUiData = buildVehicleUiData()
    }

    fun getVehicleBrands() {
        screenModelScope.launch {
            handleApiCall(
                handleErrorLocally = true,
                request = {
                    val url = network.getVehicleBrands
                    println("Request getVehicleBrands ${url}")

                    Ktor.client.get(url)
                },
                onSuccess = {
                    orignalBrandsList = it.getMutableList<VehicleBrandsModel>()
                    filteredMakeList = it.getMutableList<VehicleBrandsModel>()
                },
                onError = {}
            )
        }
    }

    fun searchVehicleBrands(query: String) {
        searchJob?.cancel()
        searchJob = screenModelScope.launch {

            /*if (query.isEmpty()) {
                filteredMakeList = orignalBrandsList
                return@launch
            }*/

            delay(1.seconds.inWholeMilliseconds)
            handleApiCall(
                handleErrorLocally = true,
                request = {
                    val url = network.searchByMake(query)
                    Ktor.client.get(url)
                },
                onSuccess = {
                    filteredMakeList = it.getMutableList<VehicleBrandsModel>()
                },
                onError = {}
            )
        }
    }

    fun validate(): Boolean {
        val vehicle = policyHolderData.data!!.vehicle


        return validateVehicleAmount() == null &&
                (vehicle.vehicleMaker != null || vehicleUiData.vehicleMake != null) &&
                (vehicle.vehicleModel != null || vehicleUiData.vehicleModel != null)
    }
}


fun buildVehicleUiData(): VehicleUiData {
    val data = policyHolderData.data

    if (data?.vehicle?.transmission == null)
        data?.vehicle?.transmission = 2
    if (data?.vehicle?.km == null)
        data?.vehicle?.km = 30000.toString()

    return VehicleUiData(
        vehicleValue = if (data?.vehicle?.vehicleValue == null) "" else data.vehicle.vehicleValue.toString(),
        vehicleUse = Utils.getInsuranceTypeValue(
            data?.vehicle?.vehicleUseCode,
            dropDownValues.vehiclePurposeList.insuranceTypeCodeModels
        ),
        insuranceType = Utils.getInsuranceTypeValue(
            data?.vehicle?.insuranceType,
            dropDownValues.productType.insuranceTypeCodeModels
        ),
        km = Utils.getInsuranceTypeValue(
            data?.vehicle?.km?.toIntOrNull(),
            dropDownValues.vehicleMileageExpectedAnnual.insuranceTypeCodeModels
        ),
        vehicleOvernightParkingLocation = Utils.getInsuranceTypeValue(
            data?.vehicle?.vehicleOvernightParkingLocationCode?.toIntOrNull(),
            dropDownValues.vehicleParking.insuranceTypeCodeModels
        ),
        accidentCount = Utils.getInsuranceTypeValue(
            data?.vehicle?.accidentCount?.toIntOrNull(),
            dropDownValues.accidentCount.insuranceTypeCodeModels
        ),
        transmission = Utils.getInsuranceTypeValue(
            data?.vehicle?.transmission,
            dropDownValues.transmissionType.insuranceTypeCodeModels
        ),
        vehicleModificationDetails = data?.vehicle?.vehicleModificationDetails ?: "",
        vehicleModification = Utils.getInsuranceTypeValue(
            if (data?.vehicle?.vehicleModification == true) 1 else 0,
            dropDownValues.modificationTypes.insuranceTypeCodeModels
        ),
        specificationCodeIds = data?.vehicle?.specificationCodeIds?.let {
            it as ArrayList
        } ?: arrayListOf()
    )
}