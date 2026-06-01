package utils

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp


object GlobalDeviceInfo {
    var deviceWidth by mutableStateOf(0.dp)
    val isMobile by derivedStateOf { deviceWidth < 600.dp }
    val isTablet by derivedStateOf { deviceWidth in 600.dp..1100.dp }
    val isDesktop by derivedStateOf { deviceWidth > 1100.dp }
}