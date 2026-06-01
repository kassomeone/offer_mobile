
import androidx.compose.ui.window.ComposeUIViewController
import models.enums.DeviceInfo
import models.enums.Platforms
import platform.UIKit.UIDevice
import platform.UIKit.UIRectEdgeAll
import platform.UIKit.UIViewController
import preference.IOSContext
import preference.KMMPreference

fun MainViewController() = ComposeUIViewController {

    localContext = UIViewController() // Or relevant context
    val sharedPreference = KMMPreference(IOSContext.preferences)
    val device = UIDevice.currentDevice

    currentDeviceInfo = DeviceInfo(
        deviceId = device.identifierForVendor.toString(),
        platform = Platforms.IOS,
        model = device.model,
        serial = device.systemName,
        osVersion = device.systemVersion,
        manufacturer = "Apple"
    )

    App(sharedPreference)
}