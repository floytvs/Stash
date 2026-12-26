package com.stash.feature.settings

import com.google.common.truth.Truth.assertThat
import com.stash.feature.settings.components.SettingsKey
import org.junit.Test

class SettingsDeviceUiTest {
    private val keys = settingsSearchIndex { "string-$it" }
    private val cellularKeys = setOf(SettingsKey.STREAM_ON_CELLULAR, SettingsKey.STREAMING_ON_CELLULAR)

    @Test fun phoneKeepsAllControlsEvenWithoutATelephonyFeature() {
        val phone = SettingsDeviceUi(isTv = false, hasTelephony = false)
        assertThat(phone.showCellular).isTrue()
        assertThat(phone.showPhoneUsbExport).isTrue()
        assertThat(phone.showFullArtCrop).isTrue()
        assertThat(searchableIndex(keys, yourStash = true, deviceUi = phone)).isEqualTo(keys)
    }

    @Test fun tvWithoutModemHidesOnlyTheApprovedMobileSearchEntries() {
        val tv = SettingsDeviceUi(isTv = true, hasTelephony = false)
        assertThat(tv.showCellular).isFalse()
        assertThat(tv.showPhoneUsbExport).isFalse()
        assertThat(tv.showFullArtCrop).isFalse()
        val expectedHidden = cellularKeys + SettingsKey.SEND_TO_COMPUTER
        val visible = searchableIndex(keys, yourStash = true, deviceUi = tv)
        val hidden = keys.filterNot { it in visible }.map { it.key }
        assertThat(hidden).containsExactlyElementsIn(expectedHidden)
        // Unlike TRANSPORT_CELLULAR, a metered Wi-Fi network is possible on any TV.
        assertThat(visible.map { it.key }).contains(SettingsKey.SAVE_DATA)
        assertThat(visible.map { it.key }).contains(SettingsKey.DOWNLOAD_LOCATION)
        assertThat(visible.map { it.key }).contains(SettingsKey.HEADPHONE_RESUME)
    }

    @Test fun tvWithTelephonyCanStillConfigureCellularPlaybackAndQuality() {
        val tv = SettingsDeviceUi(isTv = true, hasTelephony = true)
        assertThat(tv.showCellular).isTrue()
        assertThat(tv.showPhoneUsbExport).isFalse()
        assertThat(tv.showFullArtCrop).isFalse()
        val visible = searchableIndex(keys, yourStash = true, deviceUi = tv)
        assertThat(visible).isEqualTo(keys.filter { it.key != SettingsKey.SEND_TO_COMPUTER })
    }

    @Test fun yourStashGateStillAppliesAlongsideTvFilter() {
        val tv = SettingsDeviceUi(isTv = true, hasTelephony = false)
        val result = searchableIndex(keys, yourStash = false, deviceUi = tv)
        assertThat(result).isEqualTo(keys.filter {
            it.page != SettingsPage.YOUR_STASH &&
                it.key !in cellularKeys &&
                it.key != SettingsKey.SEND_TO_COMPUTER
        })
    }
}
