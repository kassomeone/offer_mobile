package models.ui_models


import kotlinx.serialization.Serializable
import models.InsuranceTypeCodeModel

@Serializable
data class CreateDriverUiModel(
    var id: Int = 0,
    var driverId: String = "",
    var driverIdError: String? = null,
    var isArabicMonths: Boolean = false,
    val childrenBelow16: InsuranceTypeCodeModel = InsuranceTypeCodeModel(),
    val dobMonth: InsuranceTypeCodeModel = InsuranceTypeCodeModel(),
    var dobMonthError: String? = "",
    val dobYear: InsuranceTypeCodeModel = InsuranceTypeCodeModel(),
    var dobYearError: String? = "",
    val driverAddressCity: InsuranceTypeCodeModel = InsuranceTypeCodeModel(),
    val driverBusinessCity: String = "",
    val driverBusinessCityError: String? = null,
    val driverLicenses: ArrayList<AddLicenseUiData> = arrayListOf(),
    val driverNoaLastFiveYears: InsuranceTypeCodeModel = InsuranceTypeCodeModel(),
    val driverNocLastFiveYears: InsuranceTypeCodeModel = InsuranceTypeCodeModel(),
    val driverRelationship: InsuranceTypeCodeModel = InsuranceTypeCodeModel(),
    val education: InsuranceTypeCodeModel = InsuranceTypeCodeModel(),
    val healthConditions: ArrayList<Int> = arrayListOf(),
    var licenseCountryCode: InsuranceTypeCodeModel = InsuranceTypeCodeModel(),
    val vehicleNightParking: InsuranceTypeCodeModel = InsuranceTypeCodeModel(),
    val violationCodeIds: ArrayList<Int> = arrayListOf(),
    var driverLicense: String = "",
    val licenseNumberYears: String? = "",
    val driverTypeCode: InsuranceTypeCodeModel = InsuranceTypeCodeModel()
)