package presentation.screen.quotes_screen.models

import kotlinx.serialization.Serializable

@Serializable
class PromoResponse(
    val message: String? = null,
    val success: Boolean? = null,
    val data: PromoData? = null
)
