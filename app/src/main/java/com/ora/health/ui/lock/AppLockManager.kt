package com.ora.health.ui.lock

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Tracks whether the app is currently locked. Lives in the Hilt singleton scope so
 * state survives configuration changes.
 *
 * Lock policy: app is locked when it returns to the foreground after being backgrounded
 * for more than [LOCK_AFTER_MS]. On first install the app is not locked (no data yet).
 */
@Singleton
class AppLockManager @Inject constructor() {

    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private var backgroundedAt: Long? = null

    /** Called from Activity.onStop */
    fun onAppBackground() {
        if (_isLocked.value) return // already locked, don't reset the timer
        backgroundedAt = System.currentTimeMillis()
    }

    /**
     * Called from Activity.onResume. If the app was backgrounded longer than
     * [LOCK_AFTER_MS] and lock is enabled, this sets [isLocked] to true.
     */
    fun onAppForeground(lockEnabled: Boolean) {
        if (!lockEnabled) {
            _isLocked.value = false
            return
        }
        val at = backgroundedAt ?: return
        val elapsed = System.currentTimeMillis() - at
        if (elapsed >= LOCK_AFTER_MS) {
            _isLocked.value = true
        }
    }

    fun lock() { _isLocked.value = true }

    fun unlock() {
        _isLocked.value = false
        backgroundedAt = null
    }

    companion object {
        /** Lock if app is in background for more than 30 s */
        private const val LOCK_AFTER_MS = 30_000L
    }
}
