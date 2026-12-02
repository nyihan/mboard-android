package com.eimg.mboard.core

/**
 * Chooses the bottom padding for the keyboard window from the system bar
 * insets. The IME window is edge-to-edge on Android 15, so the padding must
 * cover whatever part of the navigation/gesture bar actually overlaps it.
 * Three-button navigation reports a full navigation bar, gesture navigation
 * reports only the gesture handle strip, and both are used as-is instead of
 * guessing from the navigation mode.
 */
object KeyboardBottomInset {

    fun resolve(
        navigationBarsBottom: Int,
        mandatorySystemGesturesBottom: Int,
        systemGesturesBottom: Int
    ): Int {
        return maxOf(navigationBarsBottom, mandatorySystemGesturesBottom, systemGesturesBottom)
            .coerceAtLeast(0)
    }
}
