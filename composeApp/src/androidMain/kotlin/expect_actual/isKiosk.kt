package expect_actual

import android.os.Build

actual fun isKiosk() : Boolean{
    return Build.MANUFACTURER.equals("rockchip", ignoreCase = true)
            || Build.BRAND.equals("rockchip", ignoreCase = true)
            || Build.HARDWARE.contains("rk", ignoreCase = true)
}