package presentation.screen.kiosk_language

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import presentation.components.CustomButton
import presentation.components.CustomScaffold
import presentation.components.InActivityDetector
import presentation.components.LogoIcon
import presentation.screen.home_screen.HomeScreen
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppConstants
import utils.Utils
import utils.language.language_manager.LanguageManager

class KioskLanguageScreen : Screen {
    @Composable
    override fun Content() {

        LaunchedEffect(Unit) {
            InActivityDetector.setInactivityTimeout(AppConstants.NormalTimeOut)
        }

        CustomScaffold(title = "", showLogo = false , navigationIcon = null){

            Box(Modifier.fillMaxSize()) {

                Column(
                    Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // Logo
                    LogoIcon(modifier = Modifier.fillMaxWidth(0.4f))

                    Spacer(Modifier.height(spaceBwFields))
                    Text(
                        text = LanguageManager.currentStrings.offerForInsurance,
                        style = MaterialTheme.typography.titleLarge
                    )


                    Spacer(Modifier.height(spaceBwFields * 2))
                    Text(
                        text = "Select your language",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "اختر لغتك",
                        style = MaterialTheme.typography.titleLarge
                    )


                    Spacer(Modifier.height(spaceBwFields * 2))
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {

                        CustomButton(
                            modifier = Modifier.height(60.dp).width(250.dp),
                            fontSize = 30.sp,
                            text = "English",
                            onClick = {
                                Utils.changeLanguage(0)
                                Utils.navigate(HomeScreen())
                            }
                        )

                        CustomButton(
                            modifier = Modifier.height(60.dp).width(250.dp),
                            fontSize = 30.sp,
                            text = "العربية",
                            onClick = {
                                Utils.changeLanguage(1)
                                Utils.navigate(HomeScreen())
                            }
                        )
                    }
                }
            }
        }
    }
}