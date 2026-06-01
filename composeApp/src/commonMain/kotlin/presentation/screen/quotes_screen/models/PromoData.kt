package presentation.screen.quotes_screen.models

import kotlinx.serialization.Serializable

@Serializable
data class PromoData(
    val id: Int? = null,
    val insuranceType: String? = null,
    val discountType: String? = null,
    val discountValue: Double = 0.0,
    val endDate: String? = null,
    val promoCode: String? = null,
)
