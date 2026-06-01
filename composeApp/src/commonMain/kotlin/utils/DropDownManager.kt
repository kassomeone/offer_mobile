package utils

import SharedHelper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import currentDeviceInfo
import currentKioskMachine
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import json
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import models.AllDropDownValues
import models.DataXXX
import models.Description
import models.InsuranceTypeCodeModel
import models.KioskListResponseItem
import network.Ktor
import network.handleApiCall
import network.showInsuranceCodeName
import utils.Utils.fromJson
import utils.Utils.getMutableList
import utils.language.language_manager.LanguageManager
import utils.language.languages.ArabicStrings
import utils.language.languages.EnglishStrings

class DropDownManager : ScreenModel {

    private var allDropDownValues by mutableStateOf(AllDropDownValues())

    // Reactive state for UI or dependent logic to observe
    var isDataLoaded by mutableStateOf(false)
        private set

    var kioskListFetched by mutableStateOf(false)

    fun putDropDownData() {
        val oldLookUpData = SharedHelper.getString("dropDownData")
        if (!oldLookUpData.isNullOrEmpty()) {
            oldLookUpData.let {
                try {
                    allDropDownValues = json.decodeFromString(
                        AllDropDownValues.serializer(),
                        it
                    )
                } catch (_: Exception) { }
            }
        }
    }

    // API Call
    fun getDropDownValues() {
        screenModelScope.launch {
            try {
                val response = Ktor.client.get(showInsuranceCodeName)
                if (response.status.isSuccess()) {

                    try {
                        SharedHelper.put("dropDownData", response.bodyAsText())
                    } catch (_: Exception) {
                        println()
                    }

                    allDropDownValues = response.fromJson()
                } else {
                    isDataLoaded = false
                }

                isDataLoaded = true
            } catch (_: Exception) {
                isDataLoaded = false
            } finally {
                getDropDownValuesFromLocalStorage()
            }
        }
    }

    fun getAllKiosks() {
        screenModelScope.launch {
            handleApiCall(
                handleErrorLocally = true,
                request = {
                    kioskListFetched = false
                    network.getAllKioskDevice()
                },
                onSuccess = {
                    val mutableList = it.getMutableList<KioskListResponseItem>()
                    currentKioskMachine =
                        mutableList.find { item -> item.deviceUniqueId == currentDeviceInfo?.deviceId }
                },
                finally = { kioskListFetched = true }
            )
        }
    }

    private fun getDropDownValuesFromLocalStorage() {
        if (!SharedHelper.getString("dropDownData").isNullOrEmpty()) {
            val stringData = SharedHelper.getString("dropDownData")!!
            allDropDownValues = json.decodeFromString(
                AllDropDownValues.serializer(),
                stringData
            )
        }
    }

    // Lookup function to get paymentStatusCheckResponse by ID
    fun getData(id: Int): DataXXX {
        allDropDownValues.data?.let { list ->
            list.forEach { item ->
                if (item.id == id) return item
            }
        }
        return DataXXX() // Return default if not found
    }



    val vehiclePurposeList: DataXXX
        get() = getData(13)

    val monthsEnglish: DataXXX
        get() = getData(39)

    val monthsArabic: DataXXX
        get() = getData(38)

    val arabicYears: DataXXX
        get() = getYear(true)

    val englishYears: DataXXX
        get() = getYear(false)

    fun generateInsuranceYearList(): DataXXX {
        val startYear = 1929
        val currentYear = kotlin.time.Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .year
        val endYear = currentYear + 1


        val list = (startYear..endYear).map { year ->
            InsuranceTypeCodeModel(
                code = year,
                codeString = year.toString(),
                description = Description(
                    ar = year.toString(),
                    en = year.toString()
                ),
                id = year
            )
        }

        val data = DataXXX(
            id = 37,
            name = "Insurance Year",
            insuranceTypeCodeModels = list.reversed()
        )

        return data
    }

    private fun getYear(arabic: Boolean): DataXXX {
        val originalYear = getData(37)
        val yearCopy = originalYear.copy(
            insuranceTypeCodeModels = originalYear.insuranceTypeCodeModels.map { item ->
                item.copy(
                    description = item.description.copy()
                )
            }
        )

        yearCopy.insuranceTypeCodeModels.forEach { item ->
            if (arabic) {
                item.description.en = item.description.ar
            } else {
                item.description.ar = item.description.en
            }
        }

        return yearCopy
    }

    val manufactureYear: DataXXX
        get() = generateInsuranceYearList()

    val vehicleSpecifications: DataXXX
        get() = getData(29)

    val vehicleParking: DataXXX
        get() = getData(25)

    val driverType: DataXXX
        get() = getData(9)

    val vehicleMileageExpectedAnnual: DataXXX
        get() = getData(30)

    val transmissionType: DataXXX
        get() = getData(26)

    val modificationTypes: DataXXX
        get() = getData(40)

    val accidentCount: DataXXX
        get() = DataXXX(
            id = 1,
            name = "Accident Count",
            insuranceTypeCodeModels = getAccidentCountList()
        )

    val noaAndNocCount: DataXXX
        get() = DataXXX(
            id = 1,
            name = "noaAndNocCount",
            insuranceTypeCodeModels = getValuesFrom1To10()
        )

    val ticketTypeForMotor: DataXXX
        get() = DataXXX(
            id = 1,
            name = "Select Ticket Type for motor",
            insuranceTypeCodeModels = getTicketTypeForMotor()
        )

    val ticketTypeForHealth: DataXXX
        get() = DataXXX(
            id = 2,
            name = "Select Ticket Type for health",
            insuranceTypeCodeModels = getTicketTypeForHealth()
        )

    val ticketTypeForMalPractice: DataXXX
        get() = DataXXX(
            id = 3,
            name = "Select Ticket Type for health",
            insuranceTypeCodeModels = getTicketTypeForMalPractice()
        )

    val noOfChildren: DataXXX
        get() = DataXXX(
            id = 1,
            name = "No of children",
            insuranceTypeCodeModels = getChildrenCount()
        )

    val ticketProductType: DataXXX
        get() = DataXXX(
            id = 1,
            name = "Product type",
            insuranceTypeCodeModels = getProductType()
        )

    val driverRelation: DataXXX
        get() = getData(14)

    val healthConditionList: DataXXX
        get() = getData(41)

    val trafficViolationList: DataXXX
        get() = getData(24)

    val driverBusinessCityList: DataXXX
        get() = getData(32)

    val drivingLicenceCountryList: DataXXX
        get() = getData(33)

    val educationList: DataXXX
        get() = getData(12)

    val driverPercentageList: DataXXX
        get() = getData(15)

    val productType: DataXXX
        get() = getData(5).withNormalizedInsuranceDescriptions()

    fun DataXXX.withNormalizedInsuranceDescriptions(): DataXXX {
        val updatedList = insuranceTypeCodeModels.map { model ->
            model.copy(
                description = model.description.copy(
                    en = normalizeInsuranceText(model.description.en, true),
                    ar = normalizeInsuranceText(model.description.en , false)
                )
            )
        }
        return copy(insuranceTypeCodeModels = updatedList)
    }

    fun normalizeInsuranceText(text: String, english: Boolean): String {
        return when {
            text.contains("Third-Party", ignoreCase = true) ->
                if (english) EnglishStrings.thirdParty else ArabicStrings.thirdParty

            text.contains("Comprehensive", ignoreCase = true) ->
                if (english) EnglishStrings.comprehensive else ArabicStrings.comprehensive

            else -> text
        }
    }

    /*
        val paymentMethodsList: DataXXX
            get() = getPaymentStatusCheckResponse(43)
    */

    val paymentMethodsList: DataXXX
        get() = getPaymentMethodList()

    private fun getPaymentMethodList(): DataXXX {
        return DataXXX(
            id = 1,
            name = "Payment Methods",
            insuranceTypeCodeModels = listOf(
                InsuranceTypeCodeModel(
                    code = 1,
                    description = Description(en = "Mada", ar = "Mada")
                ),
                InsuranceTypeCodeModel(
                    code = 3,
                    description = Description(en = "Visa", ar = "Visa")
                ),
                InsuranceTypeCodeModel(
                    code = 2,
                    description = Description(en = "Master", ar = "Master")
                ),
                InsuranceTypeCodeModel(
                    code = 4,
                    description = Description(en = "SADAD", ar = "SADAD")
                ),
            )
        )
    }


    // Static Data
    fun getProductType(): List<InsuranceTypeCodeModel> {
        return listOf(
            InsuranceTypeCodeModel(
                code = 1,
                codeString = "motor",
                description = Description(
                    en = LanguageManager.currentStrings.motorInsurance,
                    ar = LanguageManager.currentStrings.motorInsurance
                )
            ),

            InsuranceTypeCodeModel(
                code = 2,
                codeString = "health",
                description = Description(
                    en = LanguageManager.currentStrings.healthInsurance,
                    ar = LanguageManager.currentStrings.healthInsurance
                )
            ),

            InsuranceTypeCodeModel(
                code = 3,
                codeString = "malpractice",
                description = Description(
                    en = LanguageManager.currentStrings.malPractice,
                    ar = LanguageManager.currentStrings.malPractice
                )
            )
        )
    }

    // Static Data
    fun getChildrenCount(): List<InsuranceTypeCodeModel> {
        return listOf(
            InsuranceTypeCodeModel(code = 1, description = Description(en = "0", ar = "0")),
            InsuranceTypeCodeModel(code = 1, description = Description(en = "1", ar = "1")),
            InsuranceTypeCodeModel(code = 2, description = Description(en = "2", ar = "2")),
            InsuranceTypeCodeModel(code = 3, description = Description(en = "3", ar = "3")),
            InsuranceTypeCodeModel(code = 4, description = Description(en = "4", ar = "4"))
        )
    }

    fun getValuesFrom1To10(): List<InsuranceTypeCodeModel> {
        return listOf(
            InsuranceTypeCodeModel(code = 1, description = Description(en = "1", ar = "1")),
            InsuranceTypeCodeModel(code = 2, description = Description(en = "2", ar = "2")),
            InsuranceTypeCodeModel(code = 3, description = Description(en = "3", ar = "3")),
            InsuranceTypeCodeModel(code = 4, description = Description(en = "4", ar = "4")),
            InsuranceTypeCodeModel(code = 5, description = Description(en = "5", ar = "5")),
            InsuranceTypeCodeModel(code = 6, description = Description(en = "6", ar = "6")),
            InsuranceTypeCodeModel(code = 7, description = Description(en = "7", ar = "7")),
            InsuranceTypeCodeModel(code = 8, description = Description(en = "8", ar = "8")),
            InsuranceTypeCodeModel(code = 9, description = Description(en = "9", ar = "9")),
            InsuranceTypeCodeModel(code = 10, description = Description(en = "10", ar = "10")),
        )
    }

    fun getAccidentCountList(): List<InsuranceTypeCodeModel> {
        return listOf(
            InsuranceTypeCodeModel(code = 1, description = Description(en = "0", ar = "0")),
            InsuranceTypeCodeModel(code = 1, description = Description(en = "1", ar = "1")),
            InsuranceTypeCodeModel(code = 2, description = Description(en = "2", ar = "2")),
            InsuranceTypeCodeModel(code = 3, description = Description(en = "3", ar = "3")),
            InsuranceTypeCodeModel(code = 4, description = Description(en = "4", ar = "4")),
            InsuranceTypeCodeModel(code = 5, description = Description(en = "5", ar = "5")),
            InsuranceTypeCodeModel(code = 6, description = Description(en = "6", ar = "6")),
            InsuranceTypeCodeModel(code = 7, description = Description(en = "7", ar = "7")),
            InsuranceTypeCodeModel(code = 8, description = Description(en = "8", ar = "8")),
            InsuranceTypeCodeModel(code = 9, description = Description(en = "9", ar = "9")),
            InsuranceTypeCodeModel(code = 10, description = Description(en = "10", ar = "10")),
        )
    }

    private fun getTicketTypeForMalPractice(): List<InsuranceTypeCodeModel> {
        return listOf(
            InsuranceTypeCodeModel(
                code = 1,
                description = Description(
                    en = LanguageManager.currentStrings.notLinkWithMPHealth,
                    ar = LanguageManager.currentStrings.notLinkWithMPHealth
                )
            ),
            InsuranceTypeCodeModel(
                code = 2,
                description = Description(
                    en = LanguageManager.currentStrings.paymentFailure,
                    ar = LanguageManager.currentStrings.paymentFailure
                )
            ),
            InsuranceTypeCodeModel(
                code = 3,
                description = Description(
                    en = LanguageManager.currentStrings.paymentSuccessButPolicyNotCreated,
                    ar = LanguageManager.currentStrings.paymentSuccessButPolicyNotCreated,
                )
            ),
            InsuranceTypeCodeModel(
                code = 4, description = Description(
                    en = LanguageManager.currentStrings.other,
                    ar = LanguageManager.currentStrings.other
                )
            ),
        )
    }

    private fun getTicketTypeForHealth(): List<InsuranceTypeCodeModel> {
        return listOf(
            InsuranceTypeCodeModel(
                code = 1,
                description = Description(
                    en = LanguageManager.currentStrings.notLinkWithHealthAssociation,
                    ar = LanguageManager.currentStrings.notLinkWithHealthAssociation
                )
            ),
            InsuranceTypeCodeModel(
                code = 2,
                description = Description(
                    en = LanguageManager.currentStrings.paymentFailure,
                    ar = LanguageManager.currentStrings.paymentFailure
                )
            ),
            InsuranceTypeCodeModel(
                code = 3,
                description = Description(
                    en = LanguageManager.currentStrings.paymentSuccessButPolicyNotCreated,
                    ar = LanguageManager.currentStrings.paymentSuccessButPolicyNotCreated,
                )
            ),
            InsuranceTypeCodeModel(
                code = 4, description = Description(
                    en = LanguageManager.currentStrings.other,
                    ar = LanguageManager.currentStrings.other
                )
            ),
        )
    }

    private fun getTicketTypeForMotor(): List<InsuranceTypeCodeModel> {
        return listOf(
            InsuranceTypeCodeModel(
                code = 1,
                description = Description(
                    en = LanguageManager.currentStrings.notLinkWithNajam,
                    ar = LanguageManager.currentStrings.notLinkWithNajam
                )
            ),
            InsuranceTypeCodeModel(
                code = 2,
                description = Description(
                    en = LanguageManager.currentStrings.paymentFailure,
                    ar = LanguageManager.currentStrings.paymentFailure
                )
            ),
            InsuranceTypeCodeModel(
                code = 3,
                description = Description(
                    en = LanguageManager.currentStrings.paymentSuccessButPolicyNotCreated,
                    ar = LanguageManager.currentStrings.paymentSuccessButPolicyNotCreated,
                )
            ),
            InsuranceTypeCodeModel(
                code = 4, description = Description(
                    en = LanguageManager.currentStrings.other,
                    ar = LanguageManager.currentStrings.other
                )
            ),
        )
    }

    fun getSaudiArabia(): InsuranceTypeCodeModel = getCountryByName("Saudi Arabia")

    fun getCountryByName(name: String): InsuranceTypeCodeModel =
        drivingLicenceCountryList.insuranceTypeCodeModels.find {
            it.description.en.equals(name, ignoreCase = true)
        } ?: drivingLicenceCountryList.insuranceTypeCodeModels[0]


}
