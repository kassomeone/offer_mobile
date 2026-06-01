package network

import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import json
import kotlinx.serialization.Serializable
import models.LoggedUser
import utils.AppConstants
import utils.LogInManager
import utils.LogInManager.saveUser

suspend fun handleApiCall(
    request: suspend () -> HttpResponse,
    onSuccess: suspend (HttpResponse) -> Unit,
    onError: suspend (HttpResponse) -> Unit = {},
    onException: suspend (e: Exception) -> Unit = {},
    handleErrorLocally: Boolean = false,
    finally : ()-> Unit = {}
) {

    try {
        val response = request()
        //logHttpDetails(response)

        if (response.status.isSuccess()) {
            onSuccess(response)
        } else {
            if (response.status.value == 401) {
                val user = LogInManager.getLoggedInUser()
                user?.let {
                    getRefreshToken(
                        loggedInUser = it,
                        onSuccess = {
                            handleApiCall(request, onSuccess, onError, onException)
                        }
                    )
                } ?: onError(response)
            } else{
                onError(response)
                if (!handleErrorLocally)
                    AppConstants.onError(response)
            }

        }
    } catch (e: Exception) {
        onException(e)
        logException(e)
    }finally {
        finally()
    }
}

@Serializable
data class RefreshTokenResponse(
    val token: String?,
    val refreshToken: String?
)

suspend fun getRefreshToken(loggedInUser: LoggedUser, onSuccess: suspend () -> Unit) {

    val response = Ktor.client.post(refreshToken) {
        setBody(
            RefreshTokenResponse(
               refreshToken = loggedInUser.refreshToken,
               token = loggedInUser.token
            )
        )
    }

    if (response.status.isSuccess()) {
        val refreshResponse = json.decodeFromString(
            RefreshTokenResponse.serializer(),
            response.bodyAsText()
        )


        loggedInUser.token = refreshResponse.token
        loggedInUser.refreshToken = refreshResponse.refreshToken
        loggedInUser.saveUser()

        onSuccess()
    } else {
        AppConstants.onError(response)
    }
}

private fun logException(e: Exception) {
    println("====================================")
    println("❌ EXCEPTION OCCURRED")
    println("Message: ${e.message}")
    println("Stacktrace:")
    e.printStackTrace()
    println("====================================")
}
