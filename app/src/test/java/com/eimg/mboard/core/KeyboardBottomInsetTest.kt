package com.eimg.mboard.core

import org.junit.Assert.assertEquals
import org.junit.Test

class KeyboardBottomInsetTest {

    @Test
    fun threeButtonNavigationUsesTheNavigationBarHeight() {
        assertEquals(144, KeyboardBottomInset.resolve(144, 0, 0))
    }

    @Test
    fun gestureNavigationUsesTheGestureBarHeight() {
        assertEquals(63, KeyboardBottomInset.resolve(63, 63, 63))
    }

    @Test
    fun mandatoryGestureInsetIsUsedWhenNavigationBarsReportNothing() {
        assertEquals(48, KeyboardBottomInset.resolve(0, 48, 0))
    }

    @Test
    fun systemGestureInsetIsUsedWhenNothingElseIsReported() {
        assertEquals(56, KeyboardBottomInset.resolve(0, 0, 56))
    }

    @Test
    fun theLargestOverlappingInsetWins() {
        assertEquals(63, KeyboardBottomInset.resolve(48, 56, 63))
    }

    @Test
    fun noNavigationBarNeedsNoPadding() {
        assertEquals(0, KeyboardBottomInset.resolve(0, 0, 0))
    }

    @Test
    fun negativeInsetsAreIgnored() {
        assertEquals(0, KeyboardBottomInset.resolve(-1, -2, 0))
    }
}
