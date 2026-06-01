package presentation.screen.quotes_screen.models

data class PreInvoice(
    val additionalBenefits: Double? = null,
    val basicPremium: Double? = null,
    val benefitsObject: List<BenefitsObject?>? = null,
    val companyCode: String? = null,
    val deductibleValue: Any? = null,
    val insuranceTypeId: Int? = null,
    val isMobileOnly: Boolean? = null,
    val loyaltyDiscount: Double? = null,
    val ncdDiscount: Double? = null,
    val occasionDiscount: Double? = null,
    val policyExpiryDate: String? = null,
    val promoDiscount: Double? = null,
    val quoteCreationTime: String? = null,
    val subTotal: Double? = null,
    val totalAmountWithVat: Double? = null,
    val totalVat: Double? = null
)