package presentation.screen.payment_webView

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.offer.sa.MainActivity
import localContext
import presentation.components.CustomButton
import presentation.components.LoadingScreen
import utils.AppConstants
import utils.language.language_manager.LanguageManager

@SuppressLint("SetJavaScriptEnabled")
@Composable
actual fun WebViewScreen(
    initialUrl: String,
    onUrlChanged: (String) -> Unit,
    onCallbackUrlReached: (String) -> Unit,
    onBackPressed: () -> Unit
) {
    val mainActivity = localContext as MainActivity

    var isLoading by remember { mutableStateOf(true) }
    var webViewError by remember { mutableStateOf<String?>(null) }
    var isVisible by remember { mutableStateOf(false) }

    val webView = mainActivity.createWebView()

    webView?.let {
        val webView = remember {
            it.apply {
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    builtInZoomControls = true
                    displayZoomControls = false
                    setSupportZoom(true)
                    javaScriptCanOpenWindowsAutomatically = true
                    allowFileAccess = true
                    allowContentAccess = true
                    // For mixed content and modern web
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

                    // Cache settings
                    cacheMode = WebSettings.LOAD_DEFAULT

                }

                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView, newProgress: Int) {
                        isLoading = newProgress < 100
                    }
                }

                webViewClient = object : WebViewClient() {
                    override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                        isLoading = true
                        webViewError = null
                        url?.let { currentUrl ->
                            onUrlChanged(currentUrl)
                            if (currentUrl.contains(paymentCallback))
                                onCallbackUrlReached(currentUrl)
                        }
                    }

                    override fun onPageFinished(view: WebView, url: String?) {
                        isLoading = false
                    }

                    override fun onReceivedError(
                        view: WebView,
                        request: WebResourceRequest,
                        error: WebResourceError
                    ) {

                        println("${AppConstants.WEB_VIEW_LOGS} Error loading page: ${error.description}")

                        if (request.isForMainFrame) {
                            webViewError =
                                "${AppConstants.WEB_VIEW_LOGS} Error loading page: ${error.description}"
                            isLoading = false
                        }
                    }
                }

                loadUrl(initialUrl)
            }
        }

        BackHandler {
            if (webView.canGoBack()) webView.goBack() else onBackPressed()
        }

        Box(modifier = Modifier.fillMaxSize()) {

            AndroidView(
                factory = {
                    FrameLayout(it).apply {
                        if (webView.parent != null) {
                            (webView.parent as ViewGroup).removeView(webView)
                        }
                        addView(webView)
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
            )

            if (isLoading && webViewError == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingScreen()
                }
            }

            webViewError?.let { error ->
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            LanguageManager.currentStrings.error,
                            color = Color.Red,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(error, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(16.dp))
                        CustomButton(
                            onClick = {
                                webViewError = null
                                webView.reload()
                            },
                            text = LanguageManager.currentStrings.retry
                        )
                    }
                }
            }
        }

        DisposableEffect(Unit) {
            onDispose {
                webView.destroy()
            }
        }
    } ?: mainActivity.openCustomTab(initialUrl)


    /*(localContext as MainActivity).openCustomTab(
        AppConstants.CONTACT_US
    )*/


    /* val cookieManager = CookieManager.getInstance()
     cookieManager.setAcceptCookie(true)
     cookieManager.setAcceptThirdPartyCookies(webView, true)
     CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)

     WebView.setWebContentsDebuggingEnabled(true)
     webView.settings.userAgentString = "Mozilla/5.0 (Linux; Android 10; " +
             Build.MODEL + ") AppleWebKit/537.36 (KHTML, like Gecko) " +
             "Chrome/91.0.4472.120 Mobile Safari/537.36"
*/
    // Handle system back

}