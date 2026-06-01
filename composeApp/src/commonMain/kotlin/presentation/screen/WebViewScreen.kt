package presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import navigator
import presentation.components.CustomScaffold
import presentation.components.InActivityDetector
import presentation.screen.payment_webView.WebViewScreen
import utils.AppConstants

class WebViewScreen(
    val link: String,
    val title: String,
    val showLogo : Boolean = false
) : Screen {

    @Composable
    override fun Content() {


        CustomScaffold(
            title = title,
            showLogo = showLogo,
            contentBackgroundColor = Color.White,
            appBarBackgroundColor = Color.White,
            modifier = Modifier.background(Color.White),
        ) {


            Column(
                modifier = InActivityDetector.interactionModifier.fillMaxSize()
                    .padding(
                        start = 10.dp,
                        end = 10.dp,
                        top = it.calculateTopPadding(),
                        bottom = it.calculateBottomPadding()
                    )
            ) {


                WebViewScreen(
                    initialUrl = link,
                    onUrlChanged = { currentUrl ->
                        println("${AppConstants.WEB_VIEW_LOGS} Navigated to: $currentUrl")
                    },
                    onCallbackUrlReached = { callbackUrl -> },
                    onBackPressed = { navigator?.pop() }
                )


            }
        }
    }
}