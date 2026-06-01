package presentation.fragments.feed_back.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SubmitFeedbackBody(
    @SerialName("answers")
    val answers: List<Answer?>? = null,
    @SerialName("referenceNo")
    val referenceNo: String? = null,
    @SerialName("suggestion")
    val suggestion: String? = null,
    @SerialName("userId")
    val userId: Int? = null
)