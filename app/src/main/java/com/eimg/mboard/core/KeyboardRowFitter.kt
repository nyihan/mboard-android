package com.eimg.mboard.core

/**
 * Fits the designed key rows into the height the input method window allows.
 * Rows keep their design height whenever they fit. They are only scaled down
 * when the window is shorter than the natural keyboard, never expanded, so
 * the keyboard cannot grow over the application content.
 */
object KeyboardRowFitter {

    fun fit(
        desired: List<Int>,
        minimum: List<Int>,
        gaps: Int,
        availableHeight: Int
    ): List<Int> {
        if (desired.isEmpty()) return desired
        require(desired.size == minimum.size)
        if (availableHeight <= 0) return desired
        val total = desired.sum()
        if (total <= 0) return desired
        if (total + gaps <= availableHeight) return desired
        val budget = (availableHeight - gaps).coerceAtLeast(0)
        val scale = budget.toDouble() / total
        return desired.indices.map { index ->
            (desired[index] * scale).toInt().coerceAtLeast(minimum[index])
        }
    }
}
