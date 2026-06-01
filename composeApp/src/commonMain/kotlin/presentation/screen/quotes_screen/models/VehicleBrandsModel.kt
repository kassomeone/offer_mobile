package presentation.screen.quotes_screen.models


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VehicleBrandsModel(
    @SerialName("elmMake")
    val elmMake: String? = null,
    @SerialName("elmMakeId")
    val elmMakeId: String? = null,
    @SerialName("elmModel")
    val elmModel: String? = null,
    @SerialName("elmModelId")
    val elmModelId: String? = null,
    @SerialName("id")
    val id: Int? = null
)