package presentation.screen.splash

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import currentCorrelationId
import currentDeviceInfo
import currentKioskMachine
import dropDownValues
import isKioskDevice
import kotlinx.coroutines.delay
import navigator
import presentation.components.LogoIcon
import presentation.screen.ad_screen.AdvertisementScreen
import presentation.screen.home_screen.HomeScreen
import utils.AppConstants
import utils.GlobalDeviceInfo.deviceWidth
import utils.GlobalDeviceInfo.isMobile
import utils.LogInManager
import utils.Utils
import utils.Utils.launch
import utils.language.language_manager.LanguageManager
import kotlin.time.Duration.Companion.seconds

class Splash : Screen {

    @Composable
    override fun Content() {

        LaunchedEffect(Unit) {
            if (isMobile) {
                currentCorrelationId = Utils.generateMobileCorrelationId()
            }
        }
        navigator = LocalNavigator.currentOrThrow
        dropDownValues.putDropDownData()

        LogInManager.setLoggedInValue(false) // to make user login every visit

        //val isAlreadyViewed = SharedHelper.getBool(AppConstants.SharedPreferenceKeys.IS_ALREADY_VIEWED, false)

        LaunchedEffect(dropDownValues.kioskListFetched) {
            if (!dropDownValues.kioskListFetched) return@LaunchedEffect
            delay(2.seconds)

            println("deviceWidth $deviceWidth")
            println(AppConstants.WEB_VIEW_LOGS + " " + currentKioskMachine)

            isKioskDevice = /*isKiosk() &&*/ currentKioskMachine != null


            when {
                isKioskDevice -> AdvertisementScreen().launch(replaceCurrent = true)
                //isAlreadyViewed -> LoginScreen()
                //else -> OnboardingScreen()
//                else -> LoginScreen().launch(replaceCurrent = true)
                else -> HomeScreen().launch(replaceCurrent = true)
            }

        }

        Box(
            contentAlignment = Alignment.Companion.Center,
            modifier = Modifier.Companion.fillMaxSize()
        ) {

            Column(
                horizontalAlignment = Alignment.Companion.CenterHorizontally
            ) {
                LogoIcon(modifier = Modifier.width(150.dp))
                Text(text = LanguageManager.currentStrings.tagLine)
            }
        }

        println(AppConstants.DEVICE_INFO + "${currentDeviceInfo}")
    }
}