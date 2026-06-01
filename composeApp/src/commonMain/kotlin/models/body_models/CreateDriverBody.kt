package models.body_models

import kotlinx.serialization.Serializable

@Serializable
data class CreateDriverBody(
    val referenceNo: String = "",
    val nationalId: String = "",
    val dobMonth: String = "",
    val dobYear: String = "",
    val vehicleNightParking: Int = 0,
    val driverRelationship: Int = 0,
    val education: Int = 0,
    val childrenBelow16: Int = 0,
    val healthConditions: List<Int>? = null,
    val violationCodeIds: List<Int>? = null,
    val driverBusinessCity: String = "",
    val driverNoaLastFiveYears: Int = 0,
    val driverNocLastFiveYears: Int = 0,
    val driverLicenses: List<DriverLicense> = listOf(),

/*    val driverAddressCity: String = "",
    val driverFirstNameAr: String = "",
    val driverFirstNameEn: String = "",
    val driverId: String = "",
    val driverLastNameAr: String = "",
    val driverLastNameEn: String = "",
    val driverMiddleNameAr: String? = "",
    val driverMiddleNameEn: String? = "",
    val driverTypeCode: Int = 0,
    val fullArabicName: String = "",
    val fullEnglishName: String = "",
    val id: String = "",
    val isAdditionalDriver: Boolean = false,
    val licenseCountryCode: String = "",
    val licenseNumberYears: String = "",
    val policyHolderId: Int = 0,
    val type: String = "",
    val vehicleId: Int = 0*/
)

