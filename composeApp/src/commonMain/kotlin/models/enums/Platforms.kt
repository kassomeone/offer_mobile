package models.enums

import kotlin.time.Clock
import kotlin.time.ExperimentalTime

enum class Platforms {
    ANDROID,
    IOS;
}

data class DeviceInfo @OptIn(ExperimentalTime::class) constructor(
    val deviceId: String,       // The Unique Token you generated/retrieved
    val platform: Platforms,       // "Android" or "iOS"
    val model: String,          // e.g., "Samsung Galaxy Tab A8"
    val serial: String,
    val osVersion: String,      // e.g., "13.0.0"
    val manufacturer: String,   // e.g., "Samsung"
    val registeredAt: Long = Clock.System.now().toEpochMilliseconds()
) {
    // Helper to check if it's an Android tablet (common kiosk logic)
    val isAndroid: Boolean get() = platform == Platforms.ANDROID
    val isIos: Boolean get() = platform == Platforms.IOS
}