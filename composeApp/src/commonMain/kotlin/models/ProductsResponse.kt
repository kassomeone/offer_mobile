package models


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductsResponse(
    @SerialName("addressEnable")
    val addressEnable: Boolean? = false,
    @SerialName("agentEnable")
    val agentEnable: Boolean? = false,
    @SerialName("products")
    val products: List<OfferProducts>? = listOf(),
    @SerialName("softLaunchMessage")
    val softLaunchMessage: Boolean? = false,
    @SerialName("ibanCheckEnable")
    val ibanCheckEnable: Boolean? = false,
    @SerialName("motorCoOwnerType")
    val motorCoOwnerType: Boolean? = false
)