package presentation.screen.quotes_screen.models


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SurplusResponse(
    //@SerialName("Errors")
    //val errors: List<Any?>? = null,
    @SerialName("IsValid")
    val isValid: Boolean? = null,
    @SerialName("Value")
    val value: Value? = null
)