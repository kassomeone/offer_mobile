package presentation.fragments.feed_back.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Answer(
    @SerialName("questionId")
    val questionId: Int? = null,
    @SerialName("rating")
    val rating: Int? = null
)