package com.android1500.androidfaker.data.xposed.hooks

import com.android1500.androidfaker.data.xposed.base.BaseHookItem
import com.android1500.androidfaker.data.xposed.base.HookLogSink

class DeviceHooker(private val logger: HookLogSink) : BaseHookItem() {
    override fun entry(classLoader: ClassLoader) {
        super.entry(classLoader)
        applyFields()
        runCatching {
            bridge.hook(classLoader.loadClass("android.os.Build").getDeclaredMethod("getRadioVersion"))
                .intercept { chain ->
                    val original = chain.proceed()
                    if (!config.fingerprintEnabled || config.radio.isNullOrEmpty() || original == config.radio) original else {
                        logger.log("RadioVersion", original as? String, config.radio)
                        config.radio
                    }
                }
        }.onFailure { logFailure("Hook failed [Build.getRadioVersion]", it) }
    }

    private val originals = mutableMapOf<java.lang.reflect.Field, Any?>()

    @Synchronized fun applyFields() {
        if (!config.fingerprintEnabled) {
            originals.forEach { (field, value) -> runCatching { field.set(null, value) } }
            originals.clear()
            return
        }
        val fields = linkedMapOf(
            "ID" to config.buildId, "DISPLAY" to config.display, "PRODUCT" to config.product,
            "BOARD" to config.board, "DEVICE" to config.device, "MANUFACTURER" to config.manufacturer,
            "BRAND" to config.brand, "MODEL" to config.model, "BOOTLOADER" to config.bootloader,
            "RADIO" to config.radio, "HARDWARE" to config.hardware, "TAGS" to config.tag,
            "TYPE" to config.type, "FINGERPRINT" to config.fingerprint, "HOST" to config.host,
            "USER" to config.user, "SERIAL" to config.hwSerial,
        )
        updateFields(android.os.Build::class.java, fields, "Build")
        updateFields(android.os.Build.VERSION::class.java, mapOf("INCREMENTAL" to config.incremental,
            "RELEASE" to config.releaseVersion, "SDK" to config.sdk), "Version")
    }

    private fun updateFields(type: Class<*>, values: Map<String, String?>, prefix: String) {
        for ((name, value) in values) runCatching {
            val field = type.getDeclaredField(name).apply { isAccessible = true }
            val previous = field.get(null)
            val next = value?.takeIf { it.isNotBlank() } ?: originals[field] ?: return@runCatching
            if (next != previous) {
                field.set(null, next)
                originals.putIfAbsent(field, previous)
                logger.log("$prefix.$name", previous?.toString(), next.toString())
            }
        }.onFailure { logFailure("$prefix.$name", it) }
    }
}
