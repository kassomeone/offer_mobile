package expect_actual

import androidx.compose.runtime.Composable

@Composable
expect fun PlatformOtpRetriever(onOtpReceived: (String) -> Unit)
