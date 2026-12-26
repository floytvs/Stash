package com.stash.feature.settings

import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.stash.feature.settings.components.SettingsKey

/**
 * Keep all shared playback, storage and preferences intact. A leanback device only hides
 * controls that cannot normally act on it: the phone's cellular controls without telephony,
 * the phone-to-computer USB/MTP handoff, and cropping controls for Full Art's TV fit layout.
 * Data Saver is deliberately independent of this: a TV can use metered Wi-Fi.
 */
internal data class SettingsDeviceUi(
    val isTv: Boolean = false,
    val hasTelephony: Boolean = false,
) {
    val showCellular: Boolean get() = !isTv || hasTelephony
    val showPhoneUsbExport: Boolean get() = !isTv
    val showFullArtCrop: Boolean get() = !isTv

    fun allowsSearchKey(key: SettingsKey?): Boolean = when (key) {
        SettingsKey.STREAM_ON_CELLULAR, SettingsKey.STREAMING_ON_CELLULAR -> showCellular
        SettingsKey.SEND_TO_COMPUTER -> showPhoneUsbExport
        else -> true
    }
}

@Composable
internal fun rememberSettingsDeviceUi(): SettingsDeviceUi {
    val context = LocalContext.current
    return remember(context) {
        val pm = context.packageManager
        SettingsDeviceUi(
            isTv = pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK),
            hasTelephony = pm.hasSystemFeature(PackageManager.FEATURE_TELEPHONY) ||
                pm.hasSystemFeature(PackageManager.FEATURE_TELEPHONY_DATA),
        )
    }
}
