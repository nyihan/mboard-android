package com.eimg.mboard.core

import org.junit.Assert.assertEquals
import org.junit.Test

class KeyboardHeightLimitTest {

    @Test
    fun capsTheKeyboardAtJustUnderHalfTheScreen() {
        assertEquals(1152, KeyboardHeightLimit.maxHeight(2400, 2400))
    }

    @Test
    fun keepsTheSmallerWindowHeight() {
        assertEquals(960, KeyboardHeightLimit.maxHeight(2400, 960))
    }

    @Test
    fun capsAnOversizedWindow() {
        assertEquals(1152, KeyboardHeightLimit.maxHeight(2400, 1300))
    }

    @Test
    fun capsDifferentScreenHeights() {
        assertEquals(983, KeyboardHeightLimit.maxHeight(2048, 2048))
        assertEquals(480, KeyboardHeightLimit.maxHeight(1000, 100000))
    }

    @Test
    fun doesNotCapWhenTheScreenHeightIsUnknown() {
        assertEquals(800, KeyboardHeightLimit.maxHeight(0, 800))
    }

    @Test
    fun neverReturnsANegativeHeight() {
        assertEquals(0, KeyboardHeightLimit.maxHeight(0, 0))
        assertEquals(0, KeyboardHeightLimit.maxHeight(-1, -1))
    }
}
