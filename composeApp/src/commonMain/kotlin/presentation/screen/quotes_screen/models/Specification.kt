package presentation.screen.quotes_screen.models

import kotlinx.serialization.Serializable


@Serializable
data class Specification(
    val active: Boolean? = null,
    val createdBy: String? = null,
    val createdDate: String? = null,
    val id: Int? = null,
    val lastModifiedBy: String? = null,
    val lastModifiedDate: String? = null,
    val referenceNo: String? = null,
    val specificationNameAr: String? = null,
    val specificationNameEn: String? = null,
    val vehicleSpecificationCode: Int? = null,
    val version: Int? = null
)