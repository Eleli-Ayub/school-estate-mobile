package com.schoolestate.mobile.security

import android.os.Build
import java.util.TimeZone

actual object DeviceContext {
    actual fun deviceFingerprint(): String {
        val raw = "${Build.BRAND}|${Build.MODEL}|${Build.DEVICE}|${Build.FINGERPRINT}"
        return "android-${raw.hashCode()}"
    }

    actual fun deviceName(): String = "${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE})"

    actual fun timezone(): String = TimeZone.getDefault().id
}
