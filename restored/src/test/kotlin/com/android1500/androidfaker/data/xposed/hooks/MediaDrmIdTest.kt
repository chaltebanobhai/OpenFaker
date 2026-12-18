package com.android1500.androidfaker.data.xposed.hooks

import com.android1500.androidfaker.ui.platform.feature.hook.*
import com.androidfaker.data.repository.util.HookConfig
import org.junit.Assert.*
import org.junit.Test

class MediaDrmIdTest {
    private val key = "deviceUniqueId"
    private val original = ByteArray(32) { it.toByte() }

    @Test fun disabledOrDifferentPropertyPassesThrough() {
        assertSame(original, mediaDrmResult(original, key, false, "saved"))
        assertSame(original, mediaDrmResult(original, "vendor", true, "saved"))
    }

    @Test fun missingInputsPassThrough() {
        for (value in listOf(null, "", "   ")) assertSame(original, mediaDrmResult(original, key, true, value))
        for (raw in listOf(null, "unexpected", byteArrayOf())) assertSame(raw, mediaDrmResult(raw, key, true, "id"))
    }

    @Test fun stableAcrossReadsAndBufferSizes() {
        for (size in listOf(1, 16, 32, 64, 129)) {
            val raw = ByteArray(size)
            val first = mediaDrmResult(raw, key, true, "abc") as ByteArray
            val second = mediaDrmResult(raw, key, true, "abc") as ByteArray
            assertEquals(size, first.size)
            assertArrayEquals(first, second)
            assertNotSame(first, second)
            assertArrayEquals(ByteArray(size), raw)
        }
    }

    @Test fun preservesExistingTextIds() {
        val value = "0123456789abcdef".repeat(2)
        assertArrayEquals(value.toByteArray(), mediaDrmResult(original, key, true, value) as ByteArray)
    }

    @Test fun allGeneratedFieldsSurviveToggling() {
        val empty = HookConfig(pkgName = "test.app")
        val fields = listOf("android_id", "wifi_mac", "wifi_ssid", "wifi_bssid", "bluetooth_mac",
            "sim_subscriber_id", "sim_serial", "mobile_no", "hw_serial", "ads_id", "media_drm",
            "gsf_id", "app_set_id", "ip_address", "imei")
        for (id in fields) {
            assertEquals(id, empty, empty.withHookEnabled(id, false))
            val active = empty.withHookEnabled(id, true)
            val saved = active.withHookEnabled(id, false)
            assertNotEquals(id, empty, saved)
            assertEquals(id, active, saved.withHookEnabled(id, true))
        }
    }

    @Test fun initialValuesRespectSlotsAndManualEdits() {
        val single = HookConfig(imei1 = "saved").withHookEnabled("imei", true)
        assertEquals("saved", single.imei1)
        assertFalse(single.imei2Enabled)
        assertNull(single.imei2)
        val dual = single.withHookEnabled("imei2", true)
        assertTrue(dual.imei2Enabled)
        assertEquals("saved", dual.withHookValue("imei2", "second").imei1)
        assertFalse(HookState(simSlotCount = 1).withObservedConfig(null).hookData.any { it.id == "imei2" })
        assertTrue(HookState(simSlotCount = 2).withObservedConfig(dual).hookData.any { it.id == "imei2" && it.checked })
        assertEquals(15, dual.imei2!!.length)
        assertEquals(dual, dual.withHookEnabled("imei2", false).withHookEnabled("imei2", true))
    }

    @Test fun firstEnableGeneratesAndReenableKeepsValue() {
        val config = HookConfig(pkgName = "test.app").withHookEnabled("media_drm", true)
        assertTrue(config.mediaDrm!!.matches(Regex("[0-9a-f]{32}")))
        val off = config.withHookEnabled("media_drm", false)
        assertFalse(off.mediaDrmEnabled)
        assertEquals(config, off.withHookEnabled("media_drm", true))
    }
}
