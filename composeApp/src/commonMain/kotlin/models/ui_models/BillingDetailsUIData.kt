package models.ui_models


import kotlinx.serialization.Serializable
import models.InsuranceTypeCodeModel

@Serializable
data class BillingDetailsUIData(

    val customerGivenName: String = "",
    val customerGivenNameError: String? = null,

    val customerSurname: String = "",
    val customerSurnameError: String? = null,

    val customerEmail: String = "",
    val customerEmailError: String? = null,

    val billingMobileNo: String = "",
    val billingMobileNoError: String? = null,

    val billingStreet1: String = "",
    val billingStreet1Error: String? = null,

    val billingCity: String = "",
    val billingCityError: String? = null,

    val billingState: String = "",
    val billingStateError: String? = null,

    val billingCountry: InsuranceTypeCodeModel = InsuranceTypeCodeModel(),
    val billingCountryError: String? = null,

    val billingPostcode: String = "",
    val billingPostcodeError: String? = null,


    val billingIban: String = "",
    val billingIbanVerified: Boolean = false,
    val billingIbanBank: String? = null,
    val billingIbanError: String? = null,

    //val billingVat: String = "",
    //val billingVatError: String? = null,

    val cardType: String = "",
    val cardTypeError: String? = null,

    val otp: String = "",
    val otpError: String? = null,

    var termsAndConditionsAccepted: Boolean = false
)