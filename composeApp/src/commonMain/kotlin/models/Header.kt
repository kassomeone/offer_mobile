package models


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Header(
    @SerialName("companyCode")
    val companyCode: String? = "",
    @SerialName("address")
    val address: String? = "",
    @SerialName("email")
    val email: String? = "",
    @SerialName("websiteLink")
    val websiteLink: String? = "",
    @SerialName("helpLineNumber")
    val helpLineNumber: String? = "",
    @SerialName("surplus")
    val surplus: Boolean? = null,
    @SerialName("companyImage")
    val companyImage: String = "",
    @SerialName("companyName")
    val companyName: String = "",
    @SerialName("companyNameAr")
    val companyNameAr: String? = null,
    @SerialName("termsAndConditions")
    val termsAndConditions: String? = null,
    @SerialName("termsAndConditionsAr")
    val termsAndConditionsAr: String? = null,
    @SerialName("totalScore")
    val totalScore: Double? = 0.0,
    @SerialName("mobileOnly")
    val mobileOnly: Boolean? = null
)