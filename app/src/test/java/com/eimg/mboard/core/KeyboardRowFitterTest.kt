package com.eimg.mboard.core

import org.junit.Assert.assertEquals
import org.junit.Test

class KeyboardRowFitterTest {

    @Test
    fun shrinksRowsWhenTheWindowIsShorterThanDesired() {
        assertEquals(
            listOf(75, 75),
            KeyboardRowFitter.fit(
                desired = listOf(100, 100),
                minimum = listOf(10, 10),
                maximum = listOf(200, 200),
                gaps = 10,
                availableHeight = 160
            )
        )
    }

    @Test
    fun expandsRowsIntoSpareWindowHeight() {
        assertEquals(
            listOf(120, 120),
            KeyboardRowFitter.fit(
                desired = listOf(100, 100),
                minimum = listOf(10, 10),
                maximum = listOf(200, 200),
                gaps = 10,
                availableHeight = 250
            )
        )
    }

    @Test
    fun neverExpandsBeyondMaximumRowHeight() {
        assertEquals(
            listOf(110, 110),
            KeyboardRowFitter.fit(
                desired = listOf(100, 100),
                minimum = listOf(10, 10),
                maximum = listOf(110, 110),
                gaps = 10,
                availableHeight = 300
            )
        )
    }

    @Test
    fun keepsMinimumTouchHeightWhenTheWindowIsExtremelyShort() {
        assertEquals(
            listOf(60, 60),
            KeyboardRowFitter.fit(
                desired = listOf(100, 100),
                minimum = listOf(60, 60),
                maximum = listOf(200, 200),
                gaps = 10,
                availableHeight = 100
            )
        )
    }

    @Test
    fun scalesNumberAndLetterRowsProportionally() {
        assertEquals(
            listOf(85, 107, 107),
            KeyboardRowFitter.fit(
                desired = listOf(80, 100, 100),
                minimum = listOf(20, 20, 20),
                maximum = listOf(200, 200, 200),
                gaps = 20,
                availableHeight = 320
            )
        )
    }

    @Test
    fun returnsDesiredHeightsWithoutAHeightConstraint() {
        assertEquals(
            listOf(80, 100),
            KeyboardRowFitter.fit(
                desired = listOf(80, 100),
                minimum = listOf(20, 20),
                maximum = listOf(200, 200),
                gaps = 10,
                availableHeight = 0
            )
        )
    }

    @Test
    fun emptyLayoutStaysEmpty() {
        assertEquals(
            emptyList<Int>(),
            KeyboardRowFitter.fit(emptyList(), emptyList(), emptyList(), 0, 100)
        )
    }
}
