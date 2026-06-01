package presentation.screen.quotes_screen.models

import kotlinx.serialization.Serializable

@Serializable
data class UpdateDriverModel(
    val childrenBelow16: Int? = null,
    val driverBusinessCity: String? = null,
    val driverLicenses: List<DriverLicense>? = null,
    val driverNoaLastFiveYears: Int? = null,
    val driverNocLastFiveYears: Int? = null,
    val driverRelationship: Int? = null,
    val education: Int? = null,
    val healthConditions: List<Int>? = null,
    val id: Int? = null,
    val vehicleNightParking: Int? = null,
    val violationCodeIds: List<Int>? = null
)