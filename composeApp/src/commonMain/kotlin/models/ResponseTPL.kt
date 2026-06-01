package models


import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import presentation.screen.quotes_screen.quotes_list.CoverageType

@Serializable
data class ResponseTPL(
    @SerialName("errors")
    val errors: List<String?>? = null,
    @SerialName("header")
    val header: Header = Header(),
    @SerialName("selectedProductIndex")
    var selectedProductIndex: Int = 0,
    @SerialName("products")
    val products: ArrayList<Product?> = arrayListOf(),
    @SerialName("responseMetaData")
    val responseMetaData: ResponseMetaData? = null,
    @SerialName("rootErrors")
    val rootErrors: List<String?>? = null,
    @SerialName("statusCode")
    val statusCode: Int? = null,

    var insuranceType : CoverageType = CoverageType.THIRD_PARTY,

    @Transient
    var isExpended: MutableState<Boolean> = mutableStateOf(false)

)