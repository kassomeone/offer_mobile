package network

import currentCorrelationId
import currentKioskMachine
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.takeFrom
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import network.Ktor.API_END_POINTS
import utils.GlobalDeviceInfo.isTablet
import utils.LogInManager
import utils.language.language_manager.LanguageManager

object Ktor {
    //const val BASE_URL = "https://offer.sa"
    const val BASE_URL = "https://uat.offer.sa"
    const val API_END_POINTS = "$BASE_URL/portal-api"

    val client: HttpClient = HttpClient {
        installLogging()
        contentNegotiation()
        configuration()
    }

    val multiPartClient: HttpClient = HttpClient {
        installLogging()
        configuration()
    }

    private fun HttpClientConfig<*>.installLogging() {
        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    println("HTTP: $message")
                }
            }
            level = LogLevel.ALL
        }

        /*// Custom Logging configuration
        install(Logging) {
            logger = Logger.DEFAULT
            level = LogLevel.ALL // Log everything
        }*/

    }
}


fun HttpClientConfig<*>.contentNegotiation() {
    // JSON configuration
    install(ContentNegotiation) {
        json(
            Json {
                encodeDefaults = true
                prettyPrint = true
                ignoreUnknownKeys = true // Ignore extra keys in JSON
                isLenient = true // Allow lenient JSON parsing
            }
        )
    }
}

fun HttpClientConfig<*>.configuration() {
    //configure()

    install(HttpTimeout) {
        requestTimeoutMillis = 40_000  // 30 seconds
        connectTimeoutMillis = 15_000  // 15 seconds
        socketTimeoutMillis = 40_000   // 30 seconds
    }

    // Default request setup
    defaultRequest {
        url { takeFrom(API_END_POINTS) }
        header("User-Language", LanguageManager.currentLanguage)
        header(HttpHeaders.ContentType, ContentType.Application.Json)
        header(HttpHeaders.Accept, ContentType.Application.Json)
        header("X-Correlation-Id", currentCorrelationId)

        currentKioskMachine?.let {
            header("device-type", "KIOSK")
            header("kiosk-device-id", it.deviceId)
        }

        header("device-type", if (isTablet) "TABLET" else "MOBILE")
        LogInManager.getLoggedInUser()?.token?.let { token ->
            header(HttpHeaders.Authorization, "Bearer $token")
            println("access_token $token")
        }
    }
}
