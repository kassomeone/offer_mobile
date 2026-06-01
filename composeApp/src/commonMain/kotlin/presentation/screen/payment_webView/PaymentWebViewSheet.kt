package presentation.screen.payment_webView

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import com.multiplatform.webview.web.LoadingState
import com.multiplatform.webview.web.WebView
import com.multiplatform.webview.web.rememberWebViewNavigator
import com.multiplatform.webview.web.rememberWebViewState
import currentDeviceInfo
import navigator
import presentation.components.CustomScaffold
import presentation.components.InActivityDetector.interactionModifier
import presentation.screen.quotes_screen.payment_form.onPaymentResult
import utils.language.language_manager.LanguageManager

//const val paymentCallback = "$BASE_URL/#/motor/client/insurance/payment-callback?paymentid="
const val paymentCallback = "payment-callback"

//https://securepayments.alrajhibank.com.sa/pg/paymentrouter.htm
class PaymentWebViewSheet(val paymentId: String) : Screen {


    @Composable
    override fun Content() {

        val state = rememberWebViewState(paymentId)
        val myNavigator = rememberWebViewNavigator()

        val cancelUrl = "insurance/payment?referenceNo"

        CustomScaffold(
            title = LanguageManager.currentStrings.payment,
            onBackPressed = {
                when {
                    myNavigator.canGoBack -> myNavigator.navigateBack()
                    else -> navigator?.pop()
                }
            },
            content = {
                Column(
                    modifier = interactionModifier.padding(top = it.calculateTopPadding())
                        .fillMaxSize()
                ) {
                    if (currentDeviceInfo?.isAndroid == true) {
                        WebViewScreen(
                            initialUrl = paymentId,
                            onUrlChanged = { currentUrl ->
                                if (currentUrl.contains(cancelUrl)) //cancelled
                                    navigator?.pop()

                                println("WebviewTest Navigated to: $currentUrl")
                            },
                            onCallbackUrlReached = { callbackUrl ->
                                println("WebviewTest  Callback URL reached: $callbackUrl")
                                println("paymentID $paymentId")
                                // Handle auth success or token extraction here
                                onPaymentResult(true, paymentId)
                            },
                            onBackPressed = {
                                navigator?.pop()
                            }
                        )
                    } else {
                        Box(Modifier.Companion.fillMaxSize()) {
                            val loadingState = state.loadingState
                            if (loadingState is LoadingState.Loading) {
                                LinearProgressIndicator(
                                    progress = { loadingState.progress },
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    color = ProgressIndicatorDefaults.linearColor,
                                    trackColor = ProgressIndicatorDefaults.linearTrackColor,
                                    strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
                                )
                            }

                            state.lastLoadedUrl?.let { url ->
                                if (url.contains(paymentCallback) || url.contains("paymentrouter")) {
                                    onPaymentResult(true, paymentId)
                                } else if (url.contains(cancelUrl)) { //cancelled
                                    navigator?.pop()
                                }
                            }

                            WebView(
                                modifier = Modifier.fillMaxSize(),
                                state = state,
                                navigator = myNavigator
                            )
                        }
                    }
                }
            }
        )
    }
}