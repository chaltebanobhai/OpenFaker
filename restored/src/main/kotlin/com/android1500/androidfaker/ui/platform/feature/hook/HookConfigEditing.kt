package com.android1500.androidfaker.ui.platform.feature.hook

import com.androidfaker.data.repository.util.HookConfig

/** Fill empty fields on first enable, keeping manually edited and imported values. */
internal fun HookConfig.withHookEnabled(id: String, enabled: Boolean): HookConfig {
    val generator by lazy { HookValueGenerator() }
    fun String?.initial(generate: () -> String) = if (enabled && isNullOrBlank()) generate() else this
    return when (id) {
        "imei" -> copy(imei1Enabled = enabled, imei1 = imei1.initial { generator.imei() })
        "imei2" -> copy(imei2Enabled = enabled, imei2 = imei2.initial { generator.imei() })
        "sim_country" -> copy(simCountryEnabled = enabled)
        "android_id" -> copy(androidIdEnabled = enabled, androidId = androidId.initial { generator.hex(16) })
        "wifi_mac" -> copy(wifiMacEnabled = enabled, wifiMac = wifiMac.initial { generator.mac() })
        "wifi_ssid" -> copy(wifiSsidEnabled = enabled, wifiSsid = wifiSsid.initial { generator.ssid() })
        "wifi_bssid" -> copy(wifiBssidEnabled = enabled, wifiBssid = wifiBssid.initial { generator.mac() })
        "bluetooth_mac" -> copy(bluetoothMacEnabled = enabled, bluetoothMac = bluetoothMac.initial { generator.mac() })
        "sim_subscriber_id" -> copy(simSubscriberIdEnabled = enabled, simSubscriberId = simSubscriberId.initial { generator.decimal(15) })
        "sim_serial" -> copy(simSerialEnabled = enabled, simSerial = simSerial.initial { generator.decimal(20) })
        "mobile_no" -> copy(mobileNoEnabled = enabled, mobileNo = mobileNo.initial { generator.phoneNumber() })
        "hw_serial" -> copy(hwSerialEnabled = enabled, hwSerial = hwSerial.initial { generator.hardwareSerial() })
        "ads_id" -> copy(adsIdEnabled = enabled, adsId = adsId.initial { generator.uuidShape() })
        "media_drm" -> copy(mediaDrmEnabled = enabled, mediaDrm = mediaDrm.initial { generator.hex(32) })
        "gsf_id" -> copy(gsfIdEnabled = enabled, gsfId = gsfId.initial { generator.gsfId() })
        "app_set_id" -> copy(appSetIdEnabled = enabled, appSetId = appSetId.initial { generator.uuidShape() })
        "ip_address" -> copy(ipAddressEnabled = enabled, ipAddress = ipAddress.initial { generator.ipv4() })
        else -> this
    }
}

internal fun HookConfig.withHookValue(id: String, value: String): HookConfig = when (id) {
    "imei" -> copy(imei1 = value)
    "imei2" -> copy(imei2 = value)
    "android_id" -> copy(androidId = value)
    "wifi_mac" -> copy(wifiMac = value)
    "wifi_ssid" -> copy(wifiSsid = value)
    "wifi_bssid" -> copy(wifiBssid = value)
    "bluetooth_mac" -> copy(bluetoothMac = value)
    "sim_subscriber_id" -> copy(simSubscriberId = value)
    "sim_serial" -> copy(simSerial = value)
    "mobile_no" -> copy(mobileNo = value)
    "sim_country" -> copy(simCountryIso = value)
    "hw_serial" -> copy(hwSerial = value)
    "ads_id" -> copy(adsId = value)
    "media_drm" -> copy(mediaDrm = value)
    "gsf_id" -> copy(gsfId = value)
    "app_set_id" -> copy(appSetId = value)
    "ip_address" -> copy(ipAddress = value)
    else -> this
}

internal fun HookConfig.withDeviceModel(model: Model, osVersion: String, enabled: Boolean): HookConfig = copy(
    fingerprintEnabled = enabled,
    buildId = model.buildId, display = model.display, product = model.product, board = model.board,
    device = model.device, manufacturer = model.manufacture, brand = model.brand, model = model.model,
    bootloader = model.bootloader, radio = model.radio, hardware = model.hardware, tag = model.tag,
    type = model.type, fingerprint = model.fingerprint, incremental = model.incremental,
    releaseVersion = osVersion, sdk = model.sdk, host = model.host, user = model.user,
)

internal fun HookState.withObservedConfig(saved: HookConfig?): HookState {
    val config = saved ?: HookConfig()
    val rows = listOfNotNull(
        HookData("imei", if (simSlotCount >= 2) "IMEI · SIM 1" else "IMEI", config.imei1, checked = config.imei1Enabled),
        if (simSlotCount >= 2) HookData("imei2", "IMEI · SIM 2", config.imei2, checked = config.imei2Enabled) else null,
        HookData("android_id", "Android ID", config.androidId, checked = config.androidIdEnabled),
        HookData("wifi_mac", "WiFi MAC", config.wifiMac, checked = config.wifiMacEnabled),
        HookData("wifi_ssid", "WiFi SSID", config.wifiSsid, checked = config.wifiSsidEnabled),
        HookData("wifi_bssid", "WiFi BSSID", config.wifiBssid, checked = config.wifiBssidEnabled),
        HookData("bluetooth_mac", "Bluetooth MAC", config.bluetoothMac, checked = config.bluetoothMacEnabled),
        HookData("sim_subscriber_id", "SIM Subscriber ID", config.simSubscriberId, checked = config.simSubscriberIdEnabled),
        HookData("sim_serial", "SIM Serial", config.simSerial, checked = config.simSerialEnabled),
        HookData("mobile_no", "Mobile Number", config.mobileNo, checked = config.mobileNoEnabled),
        HookData("sim_country", "SIM Country", config.simCountryName ?: config.simCountryIso, checked = config.simCountryEnabled),
        HookData("hw_serial", "Hardware Serial", config.hwSerial, checked = config.hwSerialEnabled),
        HookData("ads_id", "Advertising ID", config.adsId, checked = config.adsIdEnabled),
        HookData("media_drm", "MediaDRM device ID", config.mediaDrm, checked = config.mediaDrmEnabled),
        HookData("gsf_id", "GSF ID", config.gsfId, checked = config.gsfIdEnabled),
        HookData("app_set_id", "App Set ID", config.appSetId, checked = config.appSetIdEnabled),
        HookData("ip_address", "IP Address", config.ipAddress, checked = config.ipAddressEnabled),
    )
    return copy(hookData = rows, isFingerprintSpoofEnabled = config.fingerprintEnabled,
        isSimCountryLocked = config.simCountryLocked)
}
