package com.skyliner2008.jarvis

import kotlinx.datetime.Clock

/**
 * Multiplatform re-entrant mutual-exclusion lock so commonMain does not depend on JVM `synchronized()`.
 * - Android/JVM: delegates to intrinsic monitor synchronization.
 * - iOS: delegates to Foundation `NSRecursiveLock`.
 */
expect class PlatformLock() {
    fun <T> withLock(block: () -> T): T
}

/** Multiplatform wall-clock epoch milliseconds (replaces JVM `System.currentTimeMillis()` in commonMain). */
fun currentTimeMillis(): Long = Clock.System.now().toEpochMilliseconds()
