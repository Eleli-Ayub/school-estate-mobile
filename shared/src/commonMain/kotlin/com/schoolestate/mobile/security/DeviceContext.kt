package com.schoolestate.mobile.security

expect object DeviceContext {
    fun deviceFingerprint(): String
    fun deviceName(): String
    fun timezone(): String
}
