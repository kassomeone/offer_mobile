package network

import io.ktor.client.HttpClientConfig

internal fun HttpClientConfig<*>.configure() {
    configureForPlatform()
}

internal expect fun HttpClientConfig<*>.configureForPlatform()