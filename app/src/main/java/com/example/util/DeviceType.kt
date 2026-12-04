package com.example.util

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

enum class DeviceFormFactor {
    PHONE,
    TABLET,
    TV
}

@Composable
fun rememberDeviceFormFactor(windowSizeClass: WindowSizeClass): DeviceFormFactor {
    val context = LocalContext.current
    val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    val isTvMode = uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
        (context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK) &&
            !context.packageManager.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN))

    return when {
        isTvMode -> DeviceFormFactor.TV
        windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded -> DeviceFormFactor.TABLET
        windowSizeClass.widthSizeClass == WindowWidthSizeClass.Medium -> DeviceFormFactor.TABLET
        else -> DeviceFormFactor.PHONE
    }
}

fun formatDurationMinutes(minutes: Int, minSuffix: String): String {
    val hrs = minutes / 60
    val mins = minutes % 60
    return if (hrs > 0) "${hrs}h ${mins}$minSuffix" else "${mins} $minSuffix"
}

fun formatMillisToTimestamp(millis: Long): String {
    val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}
