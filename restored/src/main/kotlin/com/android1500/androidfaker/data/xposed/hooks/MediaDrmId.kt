package com.android1500.androidfaker.data.xposed.hooks

import android.media.MediaDrm
import java.security.MessageDigest

/** Keep legacy UTF-8 bytes and use stable padding for shorter values. Never mutate platform buffers. */
internal fun mediaDrmResult(original: Any?, property: Any?, enabled: Boolean, value: String?): Any? {
    if (!enabled || property != MediaDrm.PROPERTY_DEVICE_UNIQUE_ID || value.isNullOrBlank() ||
        original !is ByteArray || original.isEmpty()) return original

    val seed = value.toByteArray(Charsets.UTF_8)
    val result = seed.copyOf(original.size)
    if (seed.size < result.size) {
        val digest = MessageDigest.getInstance("SHA-256")
        var block = seed
        var offset = seed.size
        while (offset < result.size) {
            block = digest.digest(block)
            val count = minOf(block.size, result.size - offset)
            block.copyInto(result, offset, 0, count)
            offset += count
        }
    }
    return if (result.contentEquals(original)) original else result
}
