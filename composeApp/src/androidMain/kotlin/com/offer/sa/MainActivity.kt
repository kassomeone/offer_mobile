package com.offer.sa

import App
import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.webkit.WebView
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.browser.customtabs.CustomTabsIntent
import androidx.browser.customtabs.CustomTabsIntent.SHARE_STATE_OFF
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.net.toUri
import androidx.fragment.app.FragmentActivity
import com.mmk.kmpnotifier.extensions.onCreateOrOnNewIntent
import com.mmk.kmpnotifier.notification.NotifierManager
import com.mmk.kmpnotifier.permission.permissionUtil
import currentDeviceInfo
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.init
import localContext
import models.enums.DeviceInfo
import models.enums.Platforms
import preference.KMMPreference
import utils.AppConstants

class MainActivity : FragmentActivity() {

    private lateinit var cameraLauncher: ActivityResultLauncher<Intent>
    private var onCameraResult: (() -> Unit)? = null
    lateinit var webview: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        @SuppressLint("HardwareIds")
        val androidId: String? =
            Settings
                .Secure
                .getString(
                    contentResolver,
                    Settings.Secure.ANDROID_ID
                )

        currentDeviceInfo = DeviceInfo(
            deviceId = androidId.toString(),
            platform = Platforms.ANDROID,
            model = Build.MODEL,
            serial = "12345123122312",
            osVersion = Build.VERSION.SDK_INT.toString(),
            manufacturer = Build.MANUFACTURER
        )

        val permissionUtil by permissionUtil()
        permissionUtil.askNotificationPermission()
        NotifierManager.onCreateOrOnNewIntent(intent)
        localContext = this

        val pref = KMMPreference(application)
        FileKit.init(activity = this)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT, Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT, Color.TRANSPARENT
            )
        )

        setContent { App(sharedPreference = pref) }
        initializeViews()

        // Log.d(AppConstants.WEB_VIEW_LOGS, " value " + isKioskDevice(this@MainActivity))

    }

    private fun initializeViews() {
        cameraLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == RESULT_OK) {
                    onCameraResult?.invoke()
                }
            }
    }


    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        NotifierManager.onCreateOrOnNewIntent(intent)

        val data: Uri? = intent.data
        if (data != null) {
            val redirectUrl = data.toString()
            Log.d("DeepLink", "Redirect URL = $redirectUrl")
        }
    }


    fun createWebView(): WebView? {
        try {
            return WebView(this@MainActivity)
        } catch (e: Exception) {
            Log.e(AppConstants.WEB_VIEW_LOGS, e.message.toString())
        }

        return null
    }

    override fun onDestroy() {
        super.onDestroy()

        if (::webview.isInitialized) {
            webview.destroy()
        }
    }

    fun finishHyperPayActivityIfLaunched() {
        (application as? MyApplication)?.finishHyperPayActivity()
    }

    fun launchCamera(intent: Intent, onResult: () -> Unit) {
        onCameraResult = onResult
        cameraLauncher.launch(intent)
    }

    fun openCustomTab(
        url: String,
        showTitle: Boolean = true
    ) {
        val builder = CustomTabsIntent.Builder()

        builder.setShowTitle(showTitle)
        builder.setShareState(SHARE_STATE_OFF)

        builder.setDownloadButtonEnabled(false)
        builder.setInstantAppsEnabled(false)
        builder.setBookmarksButtonEnabled(false)
        builder.setUrlBarHidingEnabled(false)
        builder.setShareIdentityEnabled(false)
        builder.setActivitySideSheetMaximizationEnabled(false)
        builder.setSendToExternalDefaultHandlerEnabled(false)


        // Optional: customize close button icon
        // val backIcon = ContextCompat.getDrawable(this, .R.drawable.arrow_back)
        // builder.setCloseButtonIcon(backIcon!!.toBitmap())

        // Optional: animations
        builder.setStartAnimations(
            this,
            android.R.anim.slide_in_left,
            android.R.anim.slide_out_right
        )
        builder.setExitAnimations(
            this,
            android.R.anim.slide_in_left,
            android.R.anim.slide_out_right
        )


        val customTabsIntent = builder.build()
        customTabsIntent.launchUrl(this@MainActivity, url.toUri())
    }

    @Preview
    @Composable
    fun Name(){
        Button(onClick = { /*TODO*/ }) {
            Text(text = "Name")
        }
    }
}
