package hyper_pay

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.oppwa.mobile.connect.checkout.meta.CheckoutActivityResultContract
import com.oppwa.mobile.connect.checkout.meta.CheckoutSettings
import com.oppwa.mobile.connect.provider.Connect
import models.enums.PaymentMethods
import network.Ktor.BASE_URL


@Composable
actual fun StartPaymentActivity(
    context: Any,
    paymentMode: PaymentMethods,
    checkoutID: String,
    onResult: (String) -> Unit,
    onCancelled: () -> Unit
) {
    val hyperPayLauncher = rememberLauncherForActivityResult(
        contract = CheckoutActivityResultContract()
    ) { result ->
        if (!result.isCanceled && !result.isErrored && result.transaction != null) {
            onResult.invoke("Success")
        }else {
            onCancelled()
        }
    }

    LaunchedEffect(checkoutID) {
        //val isDebuggable = (activity.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

        val isDebuggable = BASE_URL != "https://offer.sa"
        val env = if (isDebuggable) Connect.ProviderMode.TEST else Connect.ProviderMode.LIVE

        val paymentBrands = hashSetOf(paymentMode.toString())
        val checkoutSettings = CheckoutSettings(checkoutID, paymentBrands, env)

        hyperPayLauncher.launch(checkoutSettings)
    }
}