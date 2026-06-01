package models


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OfferProducts(
    @SerialName("active")
    val active: Boolean? = null,
    @SerialName("createdBy")
    val createdBy: String? = null,
    @SerialName("createdDate")
    val createdDate: String? = null,
    @SerialName("icon")
    val icon: String? = null,
    @SerialName("id")
    val id: Int? = null,
    @SerialName("isDisable")
    val isDisable: Boolean? = null,
    @SerialName("lastModifiedBy")
    val lastModifiedBy: String? = null,
    @SerialName("lastModifiedDate")
    val lastModifiedDate: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("nameAr")
    val nameAr: String? = null,
    @SerialName("productId")
    val productId: String? = null,
    @SerialName("version")
    val version: Int? = null
)