package models.body_models

import kotlinx.serialization.Serializable

@Serializable
data class CreateInvoiceBody(
    val companyCode: String = "",
    val deductibleValue: String? = null,
    val insuranceTypeId: Int? = null,
    val quotationNo: String? = null,
    val referenceNo: String = "",
    val selectedBenifitIds: List<String> = listOf(),
    val userid: Int = 0,
    val surplusUsed: Boolean ,
)