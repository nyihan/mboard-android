package com.eimg.mboard.core

/**
 * Chooses the bottom padding for the keyboard window from the system bar
 * insets. Three-button navigation needs the full navigation bar height so the
 * keys stay above the buttons, while gesture navigation only needs a small gap
 * for the gesture handle because the window already reserves the gesture area.
 */
object KeyboardBottomInset {

    fun resolve(
        navigationBarsBottom: Int,
        tappableElementBottom: Int,
        systemGesturesBottom: Int,
        gestureSpacing: Int
    ): Int {
        if (navigationBarsBottom <= 0) return 0
        val threeButton = tappableElementBottom > 0 || systemGesturesBottom <= 0
        return if (threeButton) {
            navigationBarsBottom
        } else {
            gestureSpacing.coerceIn(0, navigationBarsBottom)
        }
    }
}
