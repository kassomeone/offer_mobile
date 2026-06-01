package presentation.fragments.feed_back.model


import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FeedbackResponseItem(
    @SerialName("active")
    val active: Boolean? = null,
    @SerialName("createdBy")
    val createdBy: String? = null,
    @SerialName("createdDate")
    val createdDate: String? = null,
    @SerialName("id")
    val id: Int? = null,
    @SerialName("lastModifiedBy")
    val lastModifiedBy: String? = null,
    @SerialName("lastModifiedDate")
    val lastModifiedDate: String? = null,
    @SerialName("questionAr")
    val questionAr: String? = null,
    @SerialName("questionEn")
    val questionEn: String? = null,
    @SerialName("version")
    val version: Int? = null,

    var selectedValue: MutableState<Int> = mutableStateOf(0)
)