package presentation.screen.profile.sealed_classes

import presentation.screen.profile.OtpVerification

sealed interface TwoFaStep {
    data object Idle : TwoFaStep
    data object SendingSms : TwoFaStep
    data class SmsOtp(val phoneMasked: String, val expiresInSec: Int) : TwoFaStep
    data class QrSetup(val qr: OtpVerification) : TwoFaStep
    data object VerifyingTotp : TwoFaStep
    data object Registered : TwoFaStep
}