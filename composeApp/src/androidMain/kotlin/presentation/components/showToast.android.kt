package presentation.components

import Loader
import android.widget.Toast
import com.offer.sa.MainActivity
import localContext

actual fun showToast(loader: Loader) {
    val context = localContext as MainActivity
    Toast.makeText(context, loader.messageToDisplay, Toast.LENGTH_SHORT).show()
}