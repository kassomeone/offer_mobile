package presentation.screen.ad_screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import currentCorrelationId
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.logo
import org.jetbrains.compose.resources.painterResource
import presentation.components.CustomButton
import presentation.components.CustomScaffold
import presentation.screen.kiosk_language.KioskLanguageScreen
import utils.AppConstants
import utils.Utils
import utils.Utils.navigate
import utils.language.language_manager.LanguageManager

class AdvertisementScreen : Screen {

    @Composable
    override fun Content() {

        LaunchedEffect(Unit) {
            currentCorrelationId = Utils.generateMobileCorrelationId()
            AppConstants.logoutAndNavigateToLoginScreen()
        }

        CustomScaffold(
            title = "",
            showLogo = false,
            navigationIcon = null,
            showInActivityTimer = false
        ) {
            Box(
                Modifier.fillMaxSize()
                    .padding(
                        start = 10.dp,
                        end = 10.dp,
                        top = it.calculateTopPadding(),
                        bottom = it.calculateBottomPadding()
                    )
            ) {

                Column(
                    Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.Companion.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(Res.drawable.logo),
                        contentDescription = "Splash Logo",
                        modifier = Modifier.Companion
                            .width(140.dp)
                            .height(90.dp)
                    )

                    Text(text = LanguageManager.currentStrings.tagLine)
                }

                CustomButton(
                    fontSize = 30.sp,
                    text = LanguageManager.currentStrings.getStarted,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
                    onClick = { navigate(screen = KioskLanguageScreen()) }
                )
            }
        }
    }
}