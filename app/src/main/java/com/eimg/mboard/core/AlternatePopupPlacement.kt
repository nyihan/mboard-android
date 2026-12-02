package com.eimg.mboard.core

/** Screen-space position of the long-press alternate row. */
data class PopupPlacement(val left: Int, val top: Int)

/**
 * Geometry for the alternate row shown while a key is held. Positions are in
 * screen coordinates; the caller translates them into its window space because
 * popup windows attached to an input method are placed relative to that window.
 */
object AlternatePopupPlacement {

    fun cellWidth(
        columns: Int,
        screenWidth: Int,
        padding: Int,
        margin: Int,
        preferred: Int
    ): Int {
        if (columns <= 0) return preferred
        val usable = screenWidth - 2 * margin - 2 * padding
        val fitted = usable / columns
        return if (fitted < preferred) fitted.coerceAtLeast(1) else preferred
    }

    fun position(
        anchorLeft: Int,
        anchorTop: Int,
        anchorWidth: Int,
        anchorHeight: Int,
        popupWidth: Int,
        popupHeight: Int,
        frameLeft: Int,
        frameTop: Int,
        frameRight: Int,
        frameBottom: Int,
        gap: Int,
        margin: Int
    ): PopupPlacement {
        val minLeft = frameLeft + margin
        val maxLeft = (frameRight - popupWidth - margin).coerceAtLeast(minLeft)
        val left = (anchorLeft + anchorWidth / 2 - popupWidth / 2).coerceIn(minLeft, maxLeft)

        val top = if (anchorTop - popupHeight - gap >= frameTop + margin) {
            anchorTop - popupHeight - gap
        } else {
            anchorTop + anchorHeight + gap
        }
        val minTop = frameTop + margin
        val maxTop = (frameBottom - popupHeight - margin).coerceAtLeast(minTop)
        return PopupPlacement(left, top.coerceIn(minTop, maxTop))
    }
}
