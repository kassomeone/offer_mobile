package hyper_pay

import androidx.compose.runtime.Composable
import models.enums.PaymentMethods

@Composable
expect fun StartPaymentActivity(
    context: Any,
    paymentMode: PaymentMethods,
    checkoutID: String,
    onResult: (String) -> Unit,
    onCancelled: () -> Unit
)
