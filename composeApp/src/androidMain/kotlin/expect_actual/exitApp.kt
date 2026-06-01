package expect_actual

import com.offer.sa.MainActivity
import localContext

actual fun exitApp() {
    (localContext as MainActivity).finishAffinity()
}