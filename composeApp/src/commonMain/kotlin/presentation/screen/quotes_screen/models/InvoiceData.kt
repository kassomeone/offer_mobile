package presentation.screen.quotes_screen.models

import kotlinx.serialization.Serializable
import models.DataXXXXXX

@Serializable
data class InvoiceData(
    val companyDetails: CompanyDetails? = null,
    val preInvoice: DataXXXXXX? = null,
    val iban : String? = null
)