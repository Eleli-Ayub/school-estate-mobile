package com.schoolestate.mobile.storage

import com.schoolestate.mobile.model.LoginResponse
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

/**
 * Manages mobile session state:
 * - Access tokens live up to 1 hour.
 * - Mobile sessions stay valid up to 24 hours (1 day) using rotating refresh tokens
 *   that revalidate every 1 hour against the backend device-bound session.
 */
class TokenStore {
    var currentSession: LoginResponse? = null
        private set

    fun save(session: LoginResponse) {
        currentSession = session
    }

    fun updateTokens(accessToken: String, refreshToken: String, expiresAt: String, refreshExpiresAt: String?) {
        currentSession = currentSession?.copy(
            accessToken = accessToken,
            refreshToken = refreshToken,
            expiresAt = expiresAt,
            refreshExpiresAt = refreshExpiresAt ?: currentSession?.refreshExpiresAt,
        )
    }

    fun clear() {
        currentSession = null
    }

    fun needsHourlyRevalidation(): Boolean {
        val sess = currentSession ?: return false
        if (sess.expiresAt.isBlank()) return false
        return try {
            val exp = Instant.parse(sess.expiresAt)
            val now = Clock.System.now()
            // Revalidate when within 2 minutes of 1-hour expiry
            (exp - now).inWholeSeconds <= 120
        } catch (_: Exception) {
            false
        }
    }

    fun isDailySessionExpired(): Boolean {
        val sess = currentSession ?: return true
        val refExpStr = sess.refreshExpiresAt ?: return false
        return try {
            Clock.System.now() >= Instant.parse(refExpStr)
        } catch (_: Exception) {
            false
        }
    }
}
