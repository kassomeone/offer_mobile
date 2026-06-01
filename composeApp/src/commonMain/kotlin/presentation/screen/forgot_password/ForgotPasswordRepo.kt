package presentation.screen.forgot_password

import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import models.GeneralResponse
import network.Ktor
import network.forgotPassword

class ForgotPasswordRepo {

    suspend fun sendResetLink(isByEmail: Boolean, uiValues: UiValues): GeneralResponse {
        return Ktor.client.post(urlString = forgotPassword(isByEmail = isByEmail)) {
            setBody(
                mapOf(
                    "nationalId" to uiValues.nationalId,
                    "role" to ""
                )
            )
        }.body<GeneralResponse>()
    }

}