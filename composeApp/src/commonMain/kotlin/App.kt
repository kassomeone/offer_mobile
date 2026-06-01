
import KoinInitializer.initializeKoin
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.unit.LayoutDirection
import cafe.adriel.voyager.navigator.Navigator
import com.mmk.kmpnotifier.notification.NotifierManager
import data.MongoDB
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.serialization.json.Json
import models.KioskListResponseItem
import models.enums.DeviceInfo
import models.enums.ToastType
import org.koin.core.context.startKoin
import org.koin.dsl.module
import preference.KMMPreference
import presentation.components.CustomToast
import presentation.components.FullScreenLoadingDialog
import presentation.components.InActivityDetector.interactionModifier
import presentation.components.LogoutDialog
import presentation.fragments.added_policy_holders.AddedPHRepo
import presentation.fragments.added_policy_holders.AddedPolicyHoldersViewModel
import presentation.fragments.dashboard.DashboardRepo
import presentation.fragments.dashboard.DashboardViewModel
import presentation.fragments.languageScreen.LanguageViewModel
import presentation.screen.forgot_password.ForgotPasswordRepo
import presentation.screen.forgot_password.ForgotPasswordViewModel
import presentation.screen.login.LoginInViewModel
import presentation.screen.quotes_screen.QuotesViewModel
import presentation.screen.signup_screen.RegistrationViewModel
import presentation.screen.signup_screen.SignupViewModel
import presentation.screen.splash.Splash
import utils.AppColors
import utils.AppConstants
import utils.AppConstants.LANGUAGE
import utils.AppTypography
import utils.DropDownManager
import utils.GlobalDeviceInfo.deviceWidth
import utils.LogInManager
import utils.language.language_manager.LanguageManager

//val darkRedColor = Color(color = 0xFF77000B)

lateinit var SharedHelper: KMMPreference
var layoutDirection: LayoutDirection = LayoutDirection.Rtl
val errorChannel = Channel<Loader>(Channel.BUFFERED)

var isClient : Boolean = true

data class Loader(
    var isToastVisible: Boolean = false,
    var isForBottomSheet: Boolean = false,
    var messageToDisplay: String = "",
    var type: ToastType = ToastType.INFO,
    var duration: Long = 3000L
)

var navigator: Navigator? = null

var loaderData by mutableStateOf(Loader())
var isLoading by mutableStateOf(false)
val dropDownValues = DropDownManager()
const val currency: String = "SAR"
lateinit var uriHandler: UriHandler
lateinit var localContext: Any
val json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}
var logOutDialog by mutableStateOf(false)
lateinit var globalCoroutineScope : CoroutineScope
var currentCorrelationId : String = ""

//device info section
var currentKioskMachine : KioskListResponseItem? = null
var currentDeviceInfo: DeviceInfo? = null
var isKioskDevice: Boolean = false

@Composable
fun App(sharedPreference: KMMPreference) {
    SharedHelper = sharedPreference

    val language = SharedHelper.getString(AppConstants.SharedPreferenceKeys.LANGUAGE)?:LANGUAGE.ARABIC
    language.let { LanguageManager.switchLanguage(it) }

    layoutDirection = if (LanguageManager.isArabicLanguage()) LayoutDirection.Rtl else LayoutDirection.Ltr

    LogInManager.setLoggedInValue(
        SharedHelper.getBool(
            AppConstants.SharedPreferenceKeys.LOGGED_IN,
            false
        )
    )

    LogInManager.setUserRole()
    globalCoroutineScope = rememberCoroutineScope()
    uriHandler = LocalUriHandler.current
    initializeKoin() // Ensure this only runs once

    val lightColors = lightColorScheme(
        primary = AppColors.AppColor,
        onPrimary = Color.White,
        primaryContainer = AppColors.AppColor,
        onPrimaryContainer = Color.White,

        background = Color.White,
        onBackground = Color.Black,

        surface = Color.White,
        onSurface = Color.Black
    )


    /*val darkColors = darkColorScheme(
        primary = lightRedColor,
        onPrimary = darkRedColor,
        primaryContainer = lightRedColor,
        onPrimaryContainer = darkRedColor
    )*/

    val colors by mutableStateOf(
        /*if (isSystemInDarkTheme()) darkColors else*/ lightColors
    )

    MaterialTheme(
        typography = AppTypography,
        colorScheme = colors
    ) {

        BoxWithConstraints(interactionModifier) {

            LaunchedEffect(this.maxWidth) {
                deviceWidth = this@BoxWithConstraints.maxWidth
            }

            Navigator(Splash())/* { navigator ->
            SlideTransition(navigator)
        }*/

            FullScreenLoadingDialog(isLoading)

            CustomToast(
                loader = loaderData,
                onDismiss = {
                    loaderData = Loader(isToastVisible = false, messageToDisplay = "")
                }
            )

            if (logOutDialog) {
                LogoutDialog(
                    onConfirm = {
                        logOutDialog = false
                        AppConstants.logoutAndNavigateToLoginScreen(true)
                    },
                    onCancel = { logOutDialog = false }
                )
            }

        }

    }

    LaunchedEffect(Unit) {

        println("token = " + NotifierManager.getPushNotifier().getToken())
        errorChannel.receiveAsFlow().collect { data ->
            loaderData = Loader(
                isForBottomSheet = data.isForBottomSheet,
                isToastVisible = true,
                messageToDisplay = data.messageToDisplay,
                type = data.type
            )
        }
    }
    dropDownValues.getDropDownValues()
    dropDownValues.getAllKiosks()
}


suspend fun showError(message: String) {
    if (!message.contains("cancelled")) {
        errorChannel.send(
            Loader(
                messageToDisplay = message,
                type = ToastType.ERROR
            )
        )
    }
}

suspend fun showErrorForBottomSheet(message: String) {
    errorChannel.send(
        Loader(
            isForBottomSheet = true,
            messageToDisplay = message,
            type = ToastType.ERROR
        )
    )
}

suspend fun showSuccessMessage(message: String) {
    errorChannel.send(
        Loader(
            messageToDisplay = message,
            type = ToastType.SUCCESS
        )
    )
}

suspend fun showInfoMessage(message: String) {
    errorChannel.send(
        Loader(
            messageToDisplay = message,
            type = ToastType.INFO
        )
    )
}

/*
@Composable
fun ShowToastUsingLaunchEffect(messageToDisplay: String, type: ToastType = ToastType.SUCCESS) {
    LaunchedEffect(Unit) {
        loaderData = Loader(
            isToastVisible = true,
            messageToDisplay = messageToDisplay,
            type = type
        )
    }
}
*/


@Composable
fun ShowToast(messageToDisplay: String, type: ToastType = ToastType.SUCCESS) {
    loaderData = Loader(
        isToastVisible = true,
        messageToDisplay = messageToDisplay,
        type = type
    )
}

fun showLoading() { isLoading = true }

fun hideLoading() { isLoading = false }

object KoinInitializer {
    private var isInitialized = false
    fun initializeKoin() {

        if (!isInitialized) {
            startKoin {
                modules(modules = mongoModule)
            }
            isInitialized = true
        }

    }
}

val mongoModule = module {


    single { MongoDB() }
    single { LoginInViewModel() }
    single { RegistrationViewModel() }
    single { SignupViewModel() }
    single { QuotesViewModel() }
    single { ForgotPasswordRepo() }
    single { AddedPHRepo() }
    single { DashboardRepo() }
    //single { PaymentScreenViewModel() }
    single { ForgotPasswordViewModel(get()) }
    single { AddedPolicyHoldersViewModel(get()) }
    single { DashboardViewModel(get()) }
    single { LanguageViewModel() }


}
