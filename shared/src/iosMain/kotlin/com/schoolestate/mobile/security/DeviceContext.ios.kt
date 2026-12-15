package com.schoolestate.mobile.security

import platform.Foundation.NSTimeZone
import platform.Foundation.localTimeZone
import platform.UIKit.UIDevice

actual object DeviceContext {
    actual fun deviceFingerprint(): String {
        val id = UIDevice.currentDevice.identifierForVendor?.UUIDString ?: "ios-sim"
        return "ios-$id"
    }

    actual fun deviceName(): String {
        val d = UIDevice.currentDevice
        return "${d.model} (${d.systemName} ${d.systemVersion})"
    }

    actual fun timezone(): String = NSTimeZone.localTimeZone.name
}
