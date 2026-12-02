package com.eimg.mboard.core

import org.junit.Assert.assertEquals
import org.junit.Test

class KeyboardRowFitterTest {

    @Test
    fun keepsDesignHeightWhenRowsFit() {
        assertEquals(
            listOf(100, 100),
            KeyboardRowFitter.fit(
                desired = listOf(100, 100),
                minimum = listOf(10, 10),
                gaps = 10,
                availableHeight = 260
            )
        )
    }

    @Test
    fun shrinksRowsWhenTheWindowIsShorterThanTheDesign() {
        assertEquals(
            listOf(75, 75),
            KeyboardRowFitter.fit(
                desired = listOf(100, 100),
                minimum = listOf(10, 10),
                gaps = 10,
                availableHeight = 160
            )
        )
    }

    @Test
    fun neverExpandsRowsIntoSpareWindowHeight() {
        assertEquals(
            listOf(100, 100),
            KeyboardRowFitter.fit(
                desired = listOf(100, 100),
                minimum = listOf(10, 10),
                gaps = 10,
                availableHeight = 500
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
                gaps = 10,
                availableHeight = 100
            )
        )
    }

    @Test
    fun shrinksNumberAndLetterRowsProportionally() {
        assertEquals(
            listOf(68, 85, 85),
            KeyboardRowFitter.fit(
                desired = listOf(80, 100, 100),
                minimum = listOf(20, 20, 20),
                gaps = 20,
                availableHeight = 260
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
                gaps = 10,
                availableHeight = 0
            )
        )
    }

    @Test
    fun emptyLayoutStaysEmpty() {
        assertEquals(
            emptyList<Int>(),
            KeyboardRowFitter.fit(emptyList(), emptyList(), 0, 100)
        )
    }
}
