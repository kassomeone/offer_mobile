package presentation.fragments.contact_us

import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable
import network.Ktor
import utils.Utils
import utils.language.language_manager.LanguageManager


@Serializable
data class ContactUsRequest(
    val email: String,
    val name: String,
    val mobileNo: String,
    val message: String,
    val subject: String,
    val captcha: Boolean,
    val Active: Boolean
)

class ContactUsRepository() {

    suspend fun submitContact(request: ContactUsRequest): Result<String> {
        return try {
            val response = Ktor.client.post(network.createContactUs) {
                setBody(request)
            }

            if (response.status.isSuccess()){
                Result.success(LanguageManager.currentStrings.thankYourForContacting)
            }else {
                Result.failure(Exception(Utils.getErrorMessage(response)))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}