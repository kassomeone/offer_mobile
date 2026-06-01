package presentation.screen.home_screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import cafe.adriel.voyager.core.annotation.InternalVoyagerApi
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.internal.BackHandler
import expect_actual.exitApp
import isClient
import isKioskDevice
import layoutDirection
import logOutDialog
import navigator
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.about_us
import offer.composeapp.generated.resources.contact_us
import offer.composeapp.generated.resources.dashboard_icon
import offer.composeapp.generated.resources.ic_change_language
import offer.composeapp.generated.resources.ic_ticket
import offer.composeapp.generated.resources.list_icon
import offer.composeapp.generated.resources.logout
import offer.composeapp.generated.resources.privacy_icon
import offer.composeapp.generated.resources.settings
import offer.composeapp.generated.resources.terms_and_condition_icon
import org.jetbrains.compose.resources.DrawableResource
import presentation.components.ExitConfirmationDialog
import presentation.components.MainContent
import presentation.components.SlideDrawer
import presentation.fragments.Settings
import presentation.fragments.agent_settings.AgentSettings
import presentation.fragments.contact_us.ContactUsScreen
import presentation.fragments.languageScreen.Language
import presentation.fragments.services.ServicesScreen
import presentation.fragments.ticket.TicketCompose
import utils.AppConstants
import utils.Utils.openInWebView
import utils.language.language_manager.LanguageManager


interface NavigationItem {
    fun getItem(): SingleNavItem
}

data class SingleNavItem(
    val title: String,
    val icon: DrawableResource = Res.drawable.list_icon,
    val content: @Composable () -> Unit
)

enum class HomeNavScreens : NavigationItem {
    SERVICES,
    TICKETS,
    CHANGE_LANGUAGE,
    SETTINGS,
    CONTACT_US,
    //REFERRAL,
    PRIVACY,
    TERMS_AND_CONDITIONS,
    ABOUT,
    LOGOUT;

    override
    fun getItem(): SingleNavItem {
        return when (this) {
            SERVICES -> {
                SingleNavItem(
                    icon = Res.drawable.dashboard_icon,
                    title = LanguageManager.currentStrings.products,
                    content = { ServicesScreen() }
                )
            }

            SETTINGS -> {
                SingleNavItem(
                    icon = Res.drawable.settings,
                    title = LanguageManager.currentStrings.settings,
                    content = { if (isClient) Settings() else AgentSettings() }
                )
            }

            TICKETS -> {
                SingleNavItem(
                    icon = Res.drawable.ic_ticket,
                    title = LanguageManager.currentStrings.tickets,
                    content = { TicketCompose() }
                )
            }

            CHANGE_LANGUAGE -> {
                SingleNavItem(
                    icon = Res.drawable.ic_change_language,
                    title = LanguageManager.currentStrings.changeLanguage,
                    content = { Language() }
                )
            }

            CONTACT_US -> {
                SingleNavItem(
                    icon = Res.drawable.contact_us,
                    title = LanguageManager.currentStrings.contactUs,
                    content = { ContactUsScreen() }
                )
            }

            /*REFERRAL -> {
                SingleNavItem(
                    icon = Res.drawable.referral_icon,
                    title = LanguageManager.currentStrings.referral,
                    content = { }
                )
            }*/

            PRIVACY -> {
                SingleNavItem(
                    icon = Res.drawable.privacy_icon,
                    title = LanguageManager.currentStrings.privacyPolicy,
                    content = { }
                )
            }

            TERMS_AND_CONDITIONS -> {
                SingleNavItem(
                    icon = Res.drawable.terms_and_condition_icon,
                    title = LanguageManager.currentStrings.termsAndConditions,
                    content = { }
                )
            }

            ABOUT -> {
                SingleNavItem(
                    icon = Res.drawable.about_us,
                    title = LanguageManager.currentStrings.aboutUs,
                    content = { }
                )
            }

            LOGOUT -> {
                SingleNavItem(
                    icon = Res.drawable.logout,
                    title = LanguageManager.currentStrings.logout,
                    content = { }
                )
            }
        }
    }

}

lateinit var navigationState: MutableState<HomeNavScreens>

class HomeScreen : Screen {

    /**
     * The main entry point for the Home Screen UI.
     *
     * This composable function:
     * - Initializes and persists the navigation state using [rememberSaveable].
     * - Implements custom [BackHandler] logic to navigate back to the Services screen or show an [ExitConfirmationDialog].
     */
    @OptIn(InternalVoyagerApi::class)
    @Composable
    override fun Content() {

        navigationState = rememberSaveable(stateSaver = HomeNavScreenSaver) {
            mutableStateOf(HomeNavScreens.SERVICES)
        }

        var showExitDialog by rememberSaveable { mutableStateOf(false) }

        BackHandler(enabled = true) {
            if (navigationState.value != HomeNavScreens.SERVICES)
                navigationState.value = HomeNavScreens.SERVICES
            else if (isKioskDevice)
                navigator?.pop()
            else
                showExitDialog = true
        }

        if (showExitDialog) {
            ExitConfirmationDialog(
                onConfirmExit = { exitApp() },
                onDismiss = { showExitDialog = false }
            )
        }




        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            SlideDrawer(
                showDrawer = !isKioskDevice,
                menuContent = { toggleDrawer ->
                    DrawerContent(
                        onItemSelected = { selectedScreen ->
                            when (selectedScreen) {

                                HomeNavScreens.LOGOUT -> { logOutDialog = true }

                                HomeNavScreens.CONTACT_US -> {
                                    AppConstants.CONTACT_US.openInWebView(
                                        title = selectedScreen.getItem().title,
                                        showLogo = false
                                    )
                                }

                                /*HomeNavScreens.REFERRAL -> {
                                    AppConstants.REFERRAL.openInWebView(
                                        title = selectedScreen.getItem().title,
                                        showLogo = false
                                    )
                                }*/

                                HomeNavScreens.PRIVACY -> {
                                    AppConstants.PRIVACY_POLICY_URL.openInWebView(
                                        title = selectedScreen.getItem().title,
                                        showLogo = false
                                    )
                                }

                                HomeNavScreens.TERMS_AND_CONDITIONS -> {
                                    AppConstants.TERMS_AND_CONDITION.openInWebView(
                                        title = selectedScreen.getItem().title,
                                        showLogo = false
                                    )
                                }
                                HomeNavScreens.ABOUT -> {
                                    AppConstants.ABOUT_US.openInWebView(
                                        title = selectedScreen.getItem().title,
                                        showLogo = false
                                    )
                                }

                                else -> {
                                    navigationState.value = selectedScreen
                                }
                            }

                            toggleDrawer()
                        }
                    )
                },
                mainContent = { openCloseDrawer ->
                    val item = navigationState.value.getItem()
                    MainContent(
                        showMenuIcon = true,
                        item = item,
                        onOpenDrawer = openCloseDrawer
                    )
                }
            )
        }
    }
}


fun moveToInsuranceType() {
    if (::navigationState.isInitialized) {
        navigationState.value = HomeNavScreens.SERVICES
    }
}

val HomeNavScreenSaver = Saver<HomeNavScreens, String>(
    save = { it.name },
    restore = { value ->
        HomeNavScreens.entries.find { it.name == value } ?: HomeNavScreens.SERVICES
    }
)


@Composable
private fun ScreenContent(currentScreen: NavigationItem) {
    when (currentScreen) {
        HomeNavScreens.SERVICES -> ServicesScreen()
        HomeNavScreens.SETTINGS -> if (isClient) Settings() else AgentSettings()
        HomeNavScreens.TICKETS -> TicketCompose()
        HomeNavScreens.CHANGE_LANGUAGE -> Language()
        HomeNavScreens.CONTACT_US -> ContactUsScreen()
        HomeNavScreens.LOGOUT -> { /* No content for logout */
        }
    }
}



