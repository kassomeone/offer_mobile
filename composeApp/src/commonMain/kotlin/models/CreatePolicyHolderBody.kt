package models

import kotlinx.serialization.Serializable

@Serializable
data class CreatePolicyHolderBody(
    val nationalId: String = "",
    val sellerNationalId: String? = null,
    val dobMonth: String = "",
    val dobYear: String = "",
    val sequenceNumber: String? = "",
    var clientId: String? = null,
    var agentId: String? = null,
    val insuranceEffectiveDate: String = "",
    val customCard: String? = null,
    val manufactureYear: Int? = null,
    val referenceNo: String? = null,
    val iban: String? = null,
    val selectedTab: String = "",
    val selectedCity: String? = "",
    val cityId: Int? = null,


    //var captchaCode: String = "",
    //var captchaId: String = "",
    //val insuranceType: String = "",
    //val userId: Int = 0
)
