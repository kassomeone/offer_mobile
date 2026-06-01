package presentation.BioMatricAuth// androidMain/kotlin/FingerprintAuth.android.kt
// androidMain/kotlin/FingerprintAuth.android.kt

// androidMain/kotlin/FingerprintAuth.android.kt
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.offer.sa.MainActivity
import kotlinx.coroutines.suspendCancellableCoroutine
import localContext
import utils.language.language_manager.LanguageManager
import kotlin.coroutines.resume

actual class FingerprintAuth actual constructor() {
    private var biometricPrompt: BiometricPrompt? = null
    private var isAuthenticating = false

    actual fun isFingerprintAvailable(): Boolean {
        val context = localContext as MainActivity
        val biometricManager = BiometricManager.from(context)
        return when (biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL)
        ) {
            BiometricManager.BIOMETRIC_SUCCESS -> true
            else -> false
        }
    }

    actual suspend fun authenticate(): AuthResult = suspendCancellableCoroutine { continuation ->
        if (isAuthenticating) {
            continuation.resume(AuthResult.Error("Authentication already in progress"))
            return@suspendCancellableCoroutine
        }

        isAuthenticating = true

        val activity = localContext as? FragmentActivity ?: run {
            isAuthenticating = false
            continuation.resume(AuthResult.Error("Activity is not a FragmentActivity"))
            return@suspendCancellableCoroutine
        }

        val executor = ContextCompat.getMainExecutor(activity)
        var alreadyResumed = false

        fun safeResume(result: AuthResult) {
            if (!alreadyResumed && continuation.isActive) {
                alreadyResumed = true
                isAuthenticating = false
                continuation.resume(result)
            }
        }

        biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    when (errorCode) {
                        BiometricPrompt.ERROR_USER_CANCELED,
                        BiometricPrompt.ERROR_CANCELED -> safeResume(AuthResult.Cancelled)
                        else -> safeResume(AuthResult.Error(errString.toString(), errorCode))
                    }
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    safeResume(AuthResult.Success)
                }

                override fun onAuthenticationFailed() {}
            }
        )

        // Handle coroutine cancellation
        continuation.invokeOnCancellation {
            if (!alreadyResumed) {
                alreadyResumed = true
                isAuthenticating = false
                biometricPrompt?.cancelAuthentication()
            }
        }

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(LanguageManager.currentStrings.AuthenticationRequired)
            .setSubtitle(LanguageManager.currentStrings.pleaseUseYourFingerprintToLoginToOfferAccount)
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()

        biometricPrompt?.authenticate(promptInfo)
    }


    actual fun cancelAuthentication() {
        isAuthenticating = false
        biometricPrompt?.cancelAuthentication()
        biometricPrompt = null
    }

}