package presentation.components

import Loader
import models.enums.ToastType
import platform.Foundation.NSTimer
import platform.UIKit.NSTextAlignmentCenter
import platform.UIKit.UIApplication
import platform.UIKit.UIColor
import platform.UIKit.UIFont
import platform.UIKit.UILabel


actual fun showToast(loader: Loader) {
    val window = UIApplication.sharedApplication.keyWindow ?: return

    val toastView = UILabel().apply {
        text = loader.messageToDisplay
        textAlignment = NSTextAlignmentCenter
        backgroundColor = when (loader.type) {
            ToastType.SUCCESS -> UIColor.greenColor
            ToastType.ERROR -> UIColor.redColor
            ToastType.INFO -> UIColor.blueColor
        }
        textColor = UIColor.whiteColor
        numberOfLines = 0
        font = UIFont.systemFontOfSize(14.0)
        alpha = 0.9
        layer.cornerRadius = 8.0
        clipsToBounds = true
    }

    window.addSubview(toastView)

    NSTimer.scheduledTimerWithTimeInterval(2.5, repeats = false) {
        toastView.removeFromSuperview()
    }
}