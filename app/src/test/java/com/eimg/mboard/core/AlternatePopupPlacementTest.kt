package com.eimg.mboard.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AlternatePopupPlacementTest {

    private fun position(
        anchorLeft: Int = 500,
        anchorTop: Int = 1500,
        anchorWidth: Int = 300,
        anchorHeight: Int = 120,
        popupWidth: Int = 300,
        popupHeight: Int = 200,
        frameLeft: Int = 0,
        frameTop: Int = 0,
        frameRight: Int = 1080,
        frameBottom: Int = 2400,
        gap: Int = 8,
        margin: Int = 4
    ) = AlternatePopupPlacement.position(
        anchorLeft, anchorTop, anchorWidth, anchorHeight,
        popupWidth, popupHeight,
        frameLeft, frameTop, frameRight, frameBottom,
        gap, margin
    )

    @Test
    fun popupSitsAboveTheKeyAndIsCentered() {
        val placement = position()
        assertEquals(500, placement.left)
        assertEquals(1292, placement.top)
    }

    @Test
    fun popupFlipsBelowWhenThereIsNoRoomAbove() {
        val placement = position(anchorTop = 100)
        assertEquals(228, placement.top)
    }

    @Test
    fun popupStaysInsideTheLeftEdge() {
        val placement = position(anchorLeft = 0, anchorWidth = 100, popupWidth = 400)
        assertEquals(4, placement.left)
    }

    @Test
    fun popupStaysInsideTheRightEdge() {
        val placement = position(anchorLeft = 1000, anchorWidth = 80, popupWidth = 400)
        assertEquals(676, placement.left)
    }

    @Test
    fun popupIsClampedToTheBottomWhenNeitherSideFits() {
        val placement = position(anchorTop = 20, popupHeight = 2390)
        assertEquals(6, placement.top)
    }

    @Test
    fun cellsShrinkSoWideAlternateRowsFitTheScreen() {
        assertEquals(129, AlternatePopupPlacement.cellWidth(8, 1080, 12, 12, 138))
    }

    @Test
    fun cellsKeepPreferredWidthWhenTheyFit() {
        assertEquals(138, AlternatePopupPlacement.cellWidth(3, 1080, 12, 12, 138))
    }
}
