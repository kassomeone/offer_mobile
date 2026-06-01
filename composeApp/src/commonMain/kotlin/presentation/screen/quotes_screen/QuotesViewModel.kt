package presentation.screen.quotes_screen

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import dropDownValues
import hideLoading
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import json
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import models.enums.InsuranceType
import navigator
import network.Ktor
import network.handleApiCall
import network.showPolicyHolderByRefNoEndPoints
import presentation.screen.quotes_screen.client_info_form.ClientInfoViewHolder
import presentation.screen.quotes_screen.driver_list.DriverListViewModel
import presentation.screen.quotes_screen.models.PolicyHolderData
import presentation.screen.quotes_screen.payment_form.ReviewInsurancePolicyViewModel
import presentation.screen.quotes_screen.quotes_list.QuotesListViewModel
import presentation.screen.quotes_screen.quotes_list.QuotesListViewModel.PromoResponse
import presentation.screen.quotes_screen.vehicles.VehiclesViewModel
import showError
import showLoading
import utils.Utils
import utils.Utils.getMonthFromMonthNumber
import utils.Utils.getYearFromYearNumber
import utils.language.language_manager.LanguageManager
import utils.language.language_manager.LanguageManager.currentLanguage


class QuotesViewModel : ScreenModel {


    companion object {
        var policyHolderData by mutableStateOf(PolicyHolderData())
    }


    var promoCodeResponse by mutableStateOf<PromoResponse?>(null)

    var selectedInsuranceType: MutableState<InsuranceType> =
        mutableStateOf(InsuranceType.INSURE_YOUR_VEHICLE)

    init { print("initialized") }

    var clientFormViewModel = ClientInfoViewHolder(
        checkButtonEnabled = { buttonEnabled = it },
        moveNext = { currentStep = 2 }
    )

    var vehiclesViewModel = VehiclesViewModel(
        checkButtonEnabled = { buttonEnabled = it },
        moveNext = {
            currentStep = 3
        }
    )

    var driverListViewModel = DriverListViewModel(
        checkButtonEnabled = { buttonEnabled = it },
        moveNext = { currentStep = 4 }
    )

    var quotesListViewModel = QuotesListViewModel(
        moveNext = {
            currentStep = 5
        }
    )

    var reviewInsurancePolicyViewModel = ReviewInsurancePolicyViewModel()
    var companyDetails by mutableStateOf(false)


    override fun onDispose() {
        reset()
    }

    private fun reset() {
        print("disposed")
        currentStep = 1
        buttonEnabled = false
        clientFormViewModel.onDispose()
        vehiclesViewModel.onDispose()
        driverListViewModel.onDispose()
        quotesListViewModel.onDispose()
        reviewInsurancePolicyViewModel.onDispose()
        policyHolderData = PolicyHolderData()
    }

    // ui model
    var currentStep by mutableStateOf(1)
    var buttonEnabled by mutableStateOf(false)


    @Serializable
    data class CreateDriverResponse(
        val success: Boolean,
        val message: String?
    )


    fun showPolicyHolderByRefNo(refNo: String) {
        screenModelScope.launch {
            try {
                showLoading()
                handleApiCall(
                    request = { Ktor.client.get(showPolicyHolderByRefNoEndPoints(refNo)) },
                    onSuccess = { response ->
                        val responseData = json.decodeFromString(
                            PolicyHolderData.serializer(),
                            response.bodyAsText()
                        )

                        policyHolderData = responseData
                        val data = policyHolderData.data

                        data?.let {
                            clientFormViewModel.policyHolderUiData.customCard =
                                it.vehicle.customCard.toString()


                            it.nationalId.getMonthFromMonthNumber(it.dobMonth.toInt())
                                .let { dobMonth ->
                                    clientFormViewModel.policyHolderUiData.dobMonth = dobMonth
                                }
                            it.nationalId.getYearFromYearNumber(it.dobYear)
                                .let { dobYear ->
                                    clientFormViewModel.policyHolderUiData.dobYear = dobYear
                                }

                            it.selectedTab?.let {
                                clientFormViewModel.policyHolderUiData.selectedTab = it
                            }

                            clientFormViewModel.policyHolderUiData.insuranceEffectiveDate =
                                it.insuranceEffectiveDate.toString()
                            clientFormViewModel.policyHolderUiData.insuranceType =
                                it.vehicle.insuranceType.toString()

                            Utils.getManufactureYearFromYearNumber(it.vehicle.vehicleModelYear)
                                ?.let {
                                    clientFormViewModel.policyHolderUiData.manufactureYear = it
                                }

                            clientFormViewModel.policyHolderUiData.nationalId =
                                it.nationalId
                            clientFormViewModel.policyHolderUiData.sellerNationalId =
                                it.vehicle.sellerNationalId.toString()
                            clientFormViewModel.policyHolderUiData.sequenceNumber =
                                it.vehicle.sequenceNumber.toString()

                            clientFormViewModel.policyHolderUiData.userId = it.id
                            clientFormViewModel.policyHolderUiData.selectedTab =
                                it.selectedTab.toString()

                            selectedInsuranceType.value = when (it.selectedTab.toString()) {
                                "OWNER_INSURANCE" -> InsuranceType.INSURE_YOUR_VEHICLE
                                "TRANSFER_OWNERSHIP" -> InsuranceType.OWNER_TRANSFER
                                else -> InsuranceType.CUSTOM_CARD
                            }

                            it.referenceNo = refNo

                            it.id.let { it2 ->
                                it.id = it2
                            }

                            it.vehicle.vehicleUseCode?.let {
                                val insuranceTypeValue = Utils.getInsuranceTypeValue(
                                    it,
                                    dropDownValues.vehiclePurposeList.insuranceTypeCodeModels
                                )

                                vehiclesViewModel.vehicleUiData =
                                    vehiclesViewModel.vehicleUiData.copy(
                                        vehicleUse = insuranceTypeValue
                                    )
                            }

                            it.vehicle.insuranceType?.let {
                                val insuranceTypeValue = Utils.getInsuranceTypeValue(
                                    it,
                                    dropDownValues.productType.insuranceTypeCodeModels
                                )

                                vehiclesViewModel.vehicleUiData =
                                    vehiclesViewModel.vehicleUiData.copy(
                                        insuranceType = insuranceTypeValue
                                    )
                            }

                            it.vehicle.vehicleValue?.let {
                                vehiclesViewModel.vehicleUiData =
                                    vehiclesViewModel.vehicleUiData.copy(
                                        vehicleValue = it.toString()
                                    )
                            }
                        }

                        clientFormViewModel.policyHolderUiData.isArabicMonths =
                            currentLanguage == "ar"



                        quotesListViewModel.setLoading()
                        currentStep = 4
                    },
                    onError = {}
                )

            } catch (e: Exception) {
                val message =
                    if (e.message == null)
                        LanguageManager.currentStrings.unknownErrorOccurred
                    else e.message!!

                showError(message)
            } finally {
                hideLoading()
            }
        }
    }

    private fun validateForm(insuranceType: InsuranceType): Boolean {

        val isValid: Boolean = when (currentStep) {
            1 -> {
                clientFormViewModel.checkButtonEnabled(insuranceType)
            }

            2 -> {
                vehiclesViewModel.validate()
            }

            3 -> {
                validateDriverForm()
            }

            4 -> {
                true
            }

            else -> {
                validateBillingInfo()
            }
        }

        return isValid
    }

    fun onBackPressed() {
        if (mainQuoteViewModel.currentStep == 1) {
            navigator?.pop()
        } else if (
            mainQuoteViewModel.currentStep != 5 ||
            !mainQuoteViewModel.reviewInsurancePolicyViewModel.userDataValidate
        ) {
            mainQuoteViewModel.currentStep--
        } else {
            mainQuoteViewModel.reviewInsurancePolicyViewModel.userDataValidate = false
        }
    }

    private fun validateDriverForm(): Boolean {
        return mainQuoteViewModel.driverListViewModel.totalPercentage.value == 100
    }

    private fun validateBillingInfo(): Boolean {
        return true
    }


    fun isButtonEnabled(insuranceType: InsuranceType) {
        buttonEnabled = validateForm(insuranceType)
    }

}

