package network

import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.okhttp.OkHttpConfig
import network.Ktor.BASE_URL
import okhttp3.Call
import java.io.IOException

internal actual fun HttpClientConfig<*>.configureForPlatform() {

    val isDebuggable = BASE_URL != "https://offer.sa"

    engine {
        this as OkHttpConfig
        config {
            eventListener(eventListener = object : okhttp3.EventListener() {
                override fun secureConnectEnd(call: okhttp3.Call, handshake: okhttp3.Handshake?) {
                    val certs = handshake?.peerCertificates.orEmpty()
                    println("TLS peer certs:")
                    certs.forEachIndexed { i, c ->
                        val x = c as java.security.cert.X509Certificate
                        println("[$i] Subject=${x.subjectX500Principal} Issuer=${x.issuerX500Principal}")
                    }
                }
                override fun secureConnectStart(call: okhttp3.Call) {
                    println("secureConnectStart")
                }
                override fun connectionAcquired(call: okhttp3.Call, connection: okhttp3.Connection) {
                    println("connectionAcquired")
                }
                override fun connectionReleased(call: okhttp3.Call, connection: okhttp3.Connection) {
                    println("connectionReleased")
                }

                override fun callFailed(call: Call, ioe: IOException) {
                    super.callFailed(call, ioe)
                }
            })

            /*if (isDebuggable) {
                val trustAllCert = AllCertsTrustManager()
                val sslContext = SSLContext.getInstance("SSL")
                sslContext.init(null, arrayOf(trustAllCert), SecureRandom())
                sslSocketFactory(sslContext.socketFactory, trustAllCert)
            }*/
        }
    }
}