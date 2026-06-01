package models


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KioskListResponseItem(
    @SerialName("address")
    val address: String? = null,
    @SerialName("city")
    val city: String? = null,
    @SerialName("deviceId")
    val deviceId: String? = null,
    @SerialName("deviceType")
    val deviceType: String? = null,
    @SerialName("deviceUniqueId")
    val deviceUniqueId: String? = null,
    @SerialName("id")
    val id: Int? = null,
    @SerialName("isActive")
    val isActive: Boolean? = null,
    @SerialName("lastMaintenanceDate")
    val lastMaintenanceDate: String? = null,
    @SerialName("lat")
    val lat: String? = null,
    @SerialName("lng")
    val lng: String? = null,
    @SerialName("orgName")
    val orgName: String? = null
)