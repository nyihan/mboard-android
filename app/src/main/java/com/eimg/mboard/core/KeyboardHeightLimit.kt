package com.eimg.mboard.core

/**
 * Caps the keyboard height so it never covers more than a fraction of the
 * screen even if the input method window offers more room.
 */
object KeyboardHeightLimit {

    const val SCREEN_FRACTION = 0.48f

    fun maxHeight(screenHeight: Int, windowHeight: Int): Int {
        if (screenHeight <= 0) return windowHeight.coerceAtLeast(0)
        val screenCap = (screenHeight * SCREEN_FRACTION).toInt()
        return if (windowHeight <= 0) screenCap else minOf(windowHeight, screenCap)
    }
}
