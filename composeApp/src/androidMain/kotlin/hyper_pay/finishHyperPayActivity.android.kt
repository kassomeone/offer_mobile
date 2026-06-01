package hyper_pay

import com.offer.sa.MainActivity
import localContext

actual fun finishHyperPayActivity() {
    val activity = localContext as MainActivity
    activity.finishHyperPayActivityIfLaunched()
}