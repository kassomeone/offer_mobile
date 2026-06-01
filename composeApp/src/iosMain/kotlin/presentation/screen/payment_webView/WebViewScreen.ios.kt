package presentation.screen.payment_webView

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCSignatureOverride
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSError
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequest
import platform.WebKit.WKNavigation
import platform.WebKit.WKNavigationAction
import platform.WebKit.WKNavigationActionPolicy
import platform.WebKit.WKNavigationDelegateProtocol
import platform.WebKit.WKUIDelegateProtocol
import platform.WebKit.WKWebView
import platform.WebKit.WKWebViewConfiguration
import platform.WebKit.WKWebsiteDataStore
import platform.WebKit.WKWindowFeatures
import platform.WebKit.javaScriptEnabled
import platform.darwin.NSObject
import utils.AppConstants


@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun WebViewScreen(
    initialUrl: String,
    onUrlChanged: (String) -> Unit,
    onCallbackUrlReached: (String) -> Unit,
    onBackPressed: () -> Unit
) {

    /*  UIKitView(
          factory = {
              val config = WKWebViewConfiguration().apply {
                  preferences.javaScriptEnabled = true
              }
              WKWebView(frame = CGRectZero.readValue(), configuration = config).apply {
                  navigationDelegate = object : NSObject(), WKNavigationDelegateProtocol {

                      @ObjCSignatureOverride
                      override fun webView(webView: WKWebView, didStartProvisionalNavigation: WKNavigation?) {
                          isLoading = true
                      }

                      @ObjCSignatureOverride
                      override fun webView(webView: WKWebView, didFinishNavigation: WKNavigation?) {
                          isLoading = false
                      }
                  }
                  loadRequest(NSURLRequest(NSURL(string = url)))
              }
          },
          modifier = Modifier.fillMaxSize()
      )
     */

    Box(modifier = Modifier.fillMaxSize()) {

        var isLoading by remember { mutableStateOf(true) }

        Box(modifier = Modifier.fillMaxSize()) {

            UIKitView(
                modifier = Modifier.fillMaxSize(),
                factory = {

                    val config = WKWebViewConfiguration().apply {
                        preferences.javaScriptEnabled = true
                        allowsInlineMediaPlayback = true
                        preferences.javaScriptCanOpenWindowsAutomatically = true
                        websiteDataStore =
                            WKWebsiteDataStore.defaultDataStore() // persistent cookies
                    }

                    val webView = WKWebView(
                        frame = CGRectMake(0.0, 0.0, 0.0, 0.0),
                        configuration = config
                    )

                    // ✅ Add UI delegate for popups (important for payment buttons)
                    webView.UIDelegate = object : NSObject(), WKUIDelegateProtocol {

                        override fun webView(
                            webView: WKWebView,
                            createWebViewWithConfiguration: WKWebViewConfiguration,
                            forNavigationAction: WKNavigationAction,
                            windowFeatures: WKWindowFeatures
                        ): WKWebView? {
                            // Open popups in same webview
                            webView.loadRequest(forNavigationAction.request)
                            return null
                        }
                    }

                    webView.navigationDelegate = object : NSObject(), WKNavigationDelegateProtocol {

                            @ObjCSignatureOverride
                            override fun webView(
                                webView: WKWebView,
                                didStartProvisionalNavigation: WKNavigation?
                            ) {
                                isLoading = true
                                print("WEBVIEW START: $didStartProvisionalNavigation")
                            }

                            @ObjCSignatureOverride
                            override fun webView(
                                webView: WKWebView,
                                didFinishNavigation: WKNavigation?
                            ) {
                                isLoading = false
                                print("WEBVIEW FINISH: $didFinishNavigation")
                            }

                            @ObjCSignatureOverride
                            override fun webView(
                                webView: WKWebView,
                                didFailNavigation: WKNavigation?,
                                withError: NSError
                            ) {
                                isLoading = false
                                print("WEBVIEW FAIL: $withError")
                            }

                            @ObjCSignatureOverride
                            override fun webView(
                                webView: WKWebView,
                                didFailProvisionalNavigation: WKNavigation?,
                                withError: NSError
                            ) {
                                isLoading = false
                                print("WEBVIEW PROVISIONAL FAIL: $withError")
                            }

                            override fun webView(
                                webView: WKWebView,
                                decidePolicyForNavigationAction: WKNavigationAction,
                                decisionHandler: (WKNavigationActionPolicy) -> Unit
                            ) {
                                val url =
                                    decidePolicyForNavigationAction.request.URL?.absoluteString.orEmpty()
                                onUrlChanged(url)

                                if (url.contains(paymentCallback)) {
                                    onCallbackUrlReached(url)
                                }

                                // ✅ Always allow navigation
                                decisionHandler(WKNavigationActionPolicy.WKNavigationActionPolicyAllow)
                            }
                        }

                    webView.loadRequest(NSURLRequest(NSURL(string = initialUrl)))

                    webView
                }
            )

            // 🔄 Loading Overlay
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

    }

}



