package models


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SequenceResponse(

    @SerialName("customNo")
    val customNo: String? = null,

    @SerialName("make")
    val make: String? = null,

    @SerialName("manufactureYear")
    val manufactureYear: String? = null,

    @SerialName("plateNo")
    val plateNo: String? = null,

    @SerialName("sequenceNo")
    val sequenceNo: String? = null,

    @SerialName("logoUrl")
    val logoUrl: String? = null

)