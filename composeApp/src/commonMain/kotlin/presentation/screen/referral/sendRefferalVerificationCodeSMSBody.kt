package presentation.screen.referral


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class sendRefferalVerificationCodeSMSBody(
    @SerialName("mobileNo")
    val mobileNo: String? = null,
    @SerialName("nationalId")
    val nationalId: String? = null
)