package presentation.screen.payment_webView

import androidx.compose.runtime.Composable

@Composable
expect fun WebViewScreen(
    initialUrl: String,
    onUrlChanged: (String) -> Unit = {},
    onCallbackUrlReached: (String) -> Unit = {},
    onBackPressed : () -> Unit
)
