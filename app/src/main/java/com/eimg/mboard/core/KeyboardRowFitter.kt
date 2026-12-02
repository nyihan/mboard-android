package com.eimg.mboard.core

/**
 * Fits the fixed-size key rows into the height the input method window hands
 * to the keyboard. The system may cap the IME window below the height the
 * rows ask for, which used to clip the bottom row. Rows are scaled down to fit
 * and gently expanded when the window has spare room, so the keyboard neither
 * clips nor leaves a large empty strip.
 */
object KeyboardRowFitter {

    fun fit(
        desired: List<Int>,
        minimum: List<Int>,
        maximum: List<Int>,
        gaps: Int,
        availableHeight: Int
    ): List<Int> {
        if (desired.isEmpty()) return desired
        require(desired.size == minimum.size && desired.size == maximum.size)
        if (availableHeight <= 0) return desired
        val budget = (availableHeight - gaps).coerceAtLeast(0)
        val total = desired.sum()
        if (total <= 0) return desired
        val scale = budget.toDouble() / total
        return desired.indices.map { index ->
            (desired[index] * scale).toInt()
                .coerceIn(minimum[index], maximum[index])
        }
    }
}
