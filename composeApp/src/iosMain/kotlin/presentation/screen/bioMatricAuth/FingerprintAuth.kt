package presentation.BioMatricAuth// iosMain/kotlin/FingerprintAuth.ios.kt

// iosMain/kotlin/FingerprintAuth.ios.kt

// iosMain/kotlin/FingerprintAuth.ios.kt
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import platform.Foundation.NSError
import platform.LocalAuthentication.LAContext
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

actual class FingerprintAuth actual constructor() {
    private val laContext = LAContext()

    @OptIn(ExperimentalForeignApi::class)
    actual fun isFingerprintAvailable(): Boolean {
        var error: CPointer<ObjCObjectVar<NSError?>>? = null
        val result = laContext.canEvaluatePolicy(
            policy = 1L, // LAPolicyDeviceOwnerAuthenticationWithBiometrics raw value
            error = error
        )
        return result
    }

    actual suspend fun authenticate(): AuthResult = suspendCoroutine { continuation ->
        laContext.evaluatePolicy(
            policy = 1L, // LAPolicyDeviceOwnerAuthenticationWithBiometrics raw value
            localizedReason = "Authenticate with biometrics"
        ) { success, error ->
            if (success) {
                continuation.resume(AuthResult.Success)
            } else {
                val nsError = error
                val errorMessage = nsError?.localizedDescription ?: "Authentication failed"
                continuation.resume(AuthResult.Error(errorMessage))
            }
        }
    }

    actual fun cancelAuthentication() {
        // iOS handles cancellation automatically
    }
}