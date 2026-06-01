package presentation.screen.quotes_screen.models

import kotlinx.serialization.Serializable


@Serializable
data class Driver(
    val additionalDriver: Boolean? = null,
    val childrenBelow16: String = "0",
    val dobMonth: String? = null,
    val dobYear: String? = null,
    val driverAddressCity: String? = null,
    val driverBirthDateG: String? = null,
    val driverBirthDateH: String? = null,
    val driverBusinessCity: String? = null,
    var driverDrivingPercentage: Int? = null,
    val driverEducationCode: String? = null,
    val driverFirstNameAr: String? = null,
    val driverFirstNameEn: String? = null,
    val driverId: Long = 1,
    val driverIdTypeCode: Int? = null,
    val driverLicenses: List<DriverLicense>? = null,
    val driverNoaLastFiveYears: Int? = null,
    val driverNocLastFiveYears: Int? = null,
    val driverRelationship: String? = null,
    val driverTypeCode: Int? = null,
    val education: String? = null,
    val fullArabicName: String? = null,
    val fullEnglishName: String? = null,
    //val healthConditions: String? = null,
    val healthConditionsValue: List<Int>? = null,
    val id: Int = 0,
    val referenceNo: String? = null,
    val restrictions: String? = null,
    val type: String? = null,
    val vehicleNightParking: String? = null,
    val violationCodeIds: List<Int>? = null
)