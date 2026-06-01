package presentation.screen.quotes_screen.models

import kotlinx.serialization.Serializable


@Serializable
data class Data(
    val additionalNumber: String? = null,
    val buildingNumber: String? = null,
    val dateOfBirth: String? = null,
    val district: String? = null,
    val dobMonth: String = "0",
    val dobYear: String = "0",
    val firstNameAr: String? = null,
    val firstNameEn: String? = null,
    val fullNameAr: String? = null,
    val fullNameEn: String? = null,
    var id: Int = 0,
    val insuranceEffectiveDate: String? = null,
    val insuredAddressCity: String? = null,
    val insuredBirthDateH: String? = null,
    val insuredNationalityCode: String? = null,
    val middleNameEn: String? = null,
    val middleNameAr: String? = null,
    val nationalId: String = "",
    val nationality: String? = null,
    val postCode: String? = null,
    var referenceNo: String = "",
    val selectedTab: String? = null,
    val street: String? = null,
    val vehicle: Vehicle = Vehicle()
)