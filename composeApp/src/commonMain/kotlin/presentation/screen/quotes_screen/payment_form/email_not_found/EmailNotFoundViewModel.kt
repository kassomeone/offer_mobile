package presentation.screen.quotes_screen.payment_form.email_not_found

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import isLoading
import kotlinx.coroutines.launch
import network.Ktor
import network.changeEmail
import network.handleApiCall

class EmailNotFoundViewModel : ScreenModel {

    var errorText by mutableStateOf<String?>(null)

    override fun onDispose() {
        super.onDispose()
        errorText = null
    }

    fun sendVerificationEmail(email: String, onSuccess: () -> Unit, onError: () -> Unit) {

        screenModelScope.launch {
            isLoading = true
            handleApiCall(
                request = {
                    Ktor.client.post(changeEmail) {
                        contentType(ContentType.Text.Plain)
                        setBody(email.encodeToByteArray()) }
                },
                onSuccess = {
                    isLoading = false
                    onSuccess()
                },
                onError = {
                    println(it)
                    isLoading = false
                    onError()
                }
            )
        }

    }
}