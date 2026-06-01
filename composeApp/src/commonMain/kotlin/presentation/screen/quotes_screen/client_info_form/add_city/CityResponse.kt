package presentation.screen.quotes_screen.client_info_form.add_city

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class City(
    @SerialName("id")
    val id: Int,
    @SerialName("cityEn")
    val cityEn: String,
    @SerialName("cityAr")
    val cityAr: String,
    @SerialName("cityCode")
    val cityCode: String? = null,
    @SerialName("street")
    val street: String? = null,
    @SerialName("buildingNumber")
    val buildingNumber: String? = null,
    @SerialName("additionalNumber")
    val additionalNumber: String? = null,
    @SerialName("district")
    val district: String? = null,
    @SerialName("postCode")
    val postCode: String? = null,
    @SerialName("default")
    val default: Boolean? = false
)

typealias CityResponse = List<City>