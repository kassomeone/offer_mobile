package presentation.screen.motorInsuranceHome

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalLayoutDirection
import cafe.adriel.voyager.core.annotation.InternalVoyagerApi
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.internal.BackHandler
import isKioskDevice
import layoutDirection
import navigator
import presentation.components.MainContent
import presentation.components.SlideDrawer
import utils.LogInManager


class MotorInsuranceHome : Screen {

    @OptIn(InternalVoyagerApi::class)
    @Composable
    override fun Content() {
        val navigationState = rememberSaveable(stateSaver = CarNavigationScreenSaver) {
            mutableStateOf(CarInsuranceScreens.MOTOR)
        }

        BackHandler(enabled = true) {
            if(navigationState.value != CarInsuranceScreens.MOTOR)
                navigationState.value = CarInsuranceScreens.MOTOR
            else
                navigator?.pop()
        }

        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            SlideDrawer(
                showDrawer = !isKioskDevice && LogInManager.loggedIn,
                menuContent = { openCloseDrawer ->
                    CarInsuranceHomeDrawerContent(
                        onItemSelected = { selectedScreen ->
                            navigationState.value = selectedScreen
                            openCloseDrawer()
                        }
                    )
                },
                mainContent = { openCloseDrawer ->
                    val item = navigationState.value.getItem()
                    val showIcon = !(isKioskDevice || !LogInManager.loggedIn)

                    MainContent(
                        showMenuIcon = showIcon,
                        item = item,
                        onOpenDrawer = openCloseDrawer
                    )
                }
            )
        }
    }
}
