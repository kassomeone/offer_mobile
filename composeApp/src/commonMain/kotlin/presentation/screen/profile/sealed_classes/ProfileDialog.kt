package presentation.screen.profile.sealed_classes

sealed interface ProfileDialog {
    data object ChangeEmail : ProfileDialog
    data object ChangePassword : ProfileDialog
    data object ChangePhone : ProfileDialog
    data object SmsOtp : ProfileDialog
    data object QrSetup : ProfileDialog
    data object DeactivateAccount : ProfileDialog
}
