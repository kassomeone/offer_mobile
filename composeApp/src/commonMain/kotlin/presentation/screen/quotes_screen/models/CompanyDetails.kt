package presentation.screen.quotes_screen.models

import kotlinx.serialization.Serializable

@Serializable
data class CompanyDetails(
    val imageUrl: String? = null,
    val name: String? = null,
    val nameAr: String? = null
)