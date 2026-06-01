package presentation.screen.quotes_screen.models

import kotlinx.serialization.Serializable

@Serializable
data class InvoiceModel(
    val `data`: InvoiceData? = InvoiceData(),
    val message: String? = "",
    val success: Boolean? = false,
)