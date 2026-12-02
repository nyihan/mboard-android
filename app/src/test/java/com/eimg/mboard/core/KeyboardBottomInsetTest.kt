package com.eimg.mboard.core

import org.junit.Assert.assertEquals
import org.junit.Test

class KeyboardBottomInsetTest {

    @Test
    fun threeButtonNavigationKeepsFullBarHeight() {
        assertEquals(144, KeyboardBottomInset.resolve(144, 144, 0, 18))
    }

    @Test
    fun threeButtonWithoutGestureInsetStillPadsFully() {
        assertEquals(144, KeyboardBottomInset.resolve(144, 0, 0, 18))
    }

    @Test
    fun gestureNavigationUsesOnlySmallSpacing() {
        assertEquals(18, KeyboardBottomInset.resolve(72, 0, 72, 18))
    }

    @Test
    fun gestureSpacingNeverExceedsTheBarInset() {
        assertEquals(12, KeyboardBottomInset.resolve(12, 0, 12, 18))
    }

    @Test
    fun noNavigationBarNeedsNoPadding() {
        assertEquals(0, KeyboardBottomInset.resolve(0, 0, 0, 18))
    }
}
