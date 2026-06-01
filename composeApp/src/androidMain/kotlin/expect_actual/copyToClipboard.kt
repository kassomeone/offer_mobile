package expect_actual

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.offer.sa.MainActivity
import localContext

actual fun copyToClipboard(text: String) {
    val clipboard = (localContext as MainActivity).getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("promo", text))
}