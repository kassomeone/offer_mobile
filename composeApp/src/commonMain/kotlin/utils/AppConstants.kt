package utils

import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import isKioskDevice
import kotlinx.serialization.SerializationException
import models.ErrorResponse
import models.GeneralResponse
import navigator
import network.Ktor.BASE_URL
import presentation.screen.ad_screen.AdvertisementScreen
import presentation.screen.login.LoginScreen
import showError
import utils.Utils.fromJson
import utils.language.language_manager.LanguageManager
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class AppConstants {

    companion object {

        const val WEB_VIEW_LOGS = "WEB_VIEW_LOGS"
        const val DEVICE_INFO = "DEVICE_INFO"
        const val NOTIFIER_LOGS = "NOTIFIER_LOGS"

        const val TPL_COMMISSION = "2%"
        const val COMP_COMMISSION = "15%"
        const val VAT_PERCENTAGE = "15%"

        var TERMS_AND_CONDITIONS_URL = "$BASE_URL/${LanguageManager.currentLanguage}/term-condition"
        var PRIVACY_POLICY_URL = "$BASE_URL/${LanguageManager.currentLanguage}/privacy-policy"
        var TERMS_AND_CONDITION = "$BASE_URL/${LanguageManager.currentLanguage}/term-condition"
        var CONTACT_US = "$BASE_URL/${LanguageManager.currentLanguage}/contact"
        var ABOUT_US = "$BASE_URL/${LanguageManager.currentLanguage}/aboutus"
        var REFERRAL = "$BASE_URL/${LanguageManager.currentLanguage}/referral"
        val OtpDialogTimeOut = 2.minutes.inWholeMilliseconds
        val NormalTimeOut = 30.seconds.inWholeMilliseconds
        const val WARNING_DIALOG_TIME = 10 // sec
        val cardCornerRadius = 16.dp
        const val MOBILE_PLACEHOLDER = "5XXXXXXXX"

        suspend fun HttpResponse.getErrorMessage(): String {
            //println("onError ${this.bodyAsText()}")

            if (this.status.value == 401) {
                return LanguageManager.currentStrings.unauthenticated
            } /*else if (this.status.value in listOf(500 , 503)){
                return LanguageManager.currentStrings.serverError
            }*/ else {
                try {
                    val errorResponse = this.fromJson<ErrorResponse>()
                    return errorResponse.errorMessage.toString()
                    /*return when{
                        errorResponse.message != null -> errorResponse.message
                        else -> errorResponse.toString()
                    }*/
                } catch (_: SerializationException) {
                    try {
                        val errorResponse = this.fromJson<GeneralResponse>()
                        return errorResponse.message.toString()

                    } catch (_: SerializationException) {
                        return LanguageManager.currentStrings.unknownErrorOccurred
                    }
                }
            }
        }

        suspend fun onError(response: HttpResponse) {
            println("onError ${response.bodyAsText()}")

            if (response.status.value == 401) {
                logoutAndNavigateToLoginScreen()
            } else {
                try {
                    val errorResponse = response.fromJson<ErrorResponse>()
                    showError(errorResponse.errorMessage.toString())
                } catch (_: SerializationException) {
                    try {
                        val errorResponse = response.fromJson<GeneralResponse>()
                        showError(errorResponse.message.toString())
                    } catch (_: SerializationException) {
                        showError(LanguageManager.currentStrings.serverError)
                    }
                }
            }
        }

        fun logoutAndNavigateToLoginScreen(logoutFromMain : Boolean = false) {
            LogInManager.setLoggedInValue(false)
            LogInManager.clearData()
            println("clear called")
            val currentRoute = navigator?.lastItem
            if (currentRoute !is LoginScreen && !isKioskDevice) {
                Utils.navigate(replaceAll = !logoutFromMain, screen = LoginScreen())
            } else {
                if (currentRoute !is AdvertisementScreen)
                    Utils.navigate(replaceAll = true, screen = AdvertisementScreen())
            }

            println("Data cleared")
            //showError(LanguageManager.currentStrings.unauthenticated)
        }


        @Composable
        fun getOutlineTextFieldColors(): TextFieldColors {
            return OutlinedTextFieldDefaults.colors(
                focusedLabelColor = AppColors.AppColor,
                focusedBorderColor = AppColors.AppColor,
                unfocusedBorderColor = AppColors.AppColor,
                errorBorderColor = AppColors.Red,
                errorLabelColor = AppColors.Red
            )
        }

        @Composable
        fun getCheckBoxColors(): CheckboxColors {
            return CheckboxDefaults.colors(
                checkedColor = AppColors.AppColor,
                uncheckedColor = AppColors.AppColor,
                checkmarkColor = Color.White
            )
        }

        @Composable
        fun getButtonColors(
            bgColor: Color = AppColors.AppColor,
            contentColor: Color = AppColors.textColorOnAppColorBackground
        ): ButtonColors {
            return ButtonDefaults.buttonColors(
                containerColor = bgColor,
                contentColor = contentColor,
                disabledContainerColor = Color.Gray,
                disabledContentColor = Color.LightGray
            )
        }
    }


    enum class RoleType {
        CLIENT
    }

    interface LANGUAGE {
        companion object {
            const val ENGLISH = "en"
            const val ARABIC = "ar"
        }
    }


    interface SharedPreferenceKeys {
        companion object {
            const val LANGUAGE = "LANGUAGE"
            const val LOGGED_IN_USER = "LOGGED_IN_USER"
            const val SETTINGS = "SETTINGS"
            const val BIOMETRIC_LOGIN_ENABLED = "BIOMETRIC_LOGIN_ENABLED"
            const val LOGGED_IN = "LOGGED_IN"
            const val IS_ALREADY_VIEWED = "isAlreadyViewed"
        }
    }

}