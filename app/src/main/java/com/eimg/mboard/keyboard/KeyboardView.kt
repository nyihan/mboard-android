package com.eimg.mboard.keyboard

import android.content.Context
import android.content.res.Configuration
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import com.eimg.mboard.R
import com.eimg.mboard.core.KeyboardLayout
import com.eimg.mboard.core.KeyboardPreferences
import com.eimg.mboard.core.KeyboardRow
import com.eimg.mboard.core.KeyboardState

/**
 * Builds the key rows. Android's InputMethodService owns the window and this
 * view only reports the measured keyboard height.
 */
class KeyboardView(
    context: Context,
    private val onAction: (com.eimg.mboard.core.KeySpec) -> Unit,
    private val onAlternate: (String) -> Unit
) : LinearLayout(context) {

    private val density = resources.displayMetrics.density
    private val portrait: Boolean
        get() = resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT
    private val rowHeight: Float
        get() = (if (portrait) 50 else 42) * density
    private val numberRowHeight: Float
        get() = (if (portrait) 38 else 32) * density
    private val keyMargin = (2f * density).toInt()
    private val sidePadding = (4f * density).toInt()
    private val topPadding = (6f * density).toInt()
    private val bottomPadding = (6f * density).toInt()

    init {
        orientation = VERTICAL
        setBackgroundColor(ContextCompat.getColor(context, R.color.keyboard_background))
        setPadding(sidePadding, topPadding, sidePadding, bottomPadding)
    }

    fun setSystemBarInsets(left: Int, right: Int, bottom: Int) {
        setPadding(sidePadding + left, topPadding, sidePadding + right, bottomPadding + bottom)
    }

    fun render(state: KeyboardState) {
        removeAllViews()
        val prefs = KeyboardPreferences(context)
        val haptics = prefs.haptics
        val longPress = prefs.longPressDelay.millis
        val rows = KeyboardLayout.rows(state)
        rows.forEachIndexed { index, row ->
            addView(buildRow(row, index == rows.lastIndex, haptics, longPress))
        }
    }

    private fun buildRow(row: KeyboardRow, last: Boolean, haptics: Boolean, longPress: Long): LinearLayout {
        val container = LinearLayout(context).apply { orientation = HORIZONTAL }
        val params = LayoutParams(
            LayoutParams.MATCH_PARENT,
            if (row.numberRow) numberRowHeight.toInt() else rowHeight.toInt()
        )
        params.bottomMargin = if (last) 0 else (4f * density).toInt()
        container.layoutParams = params

        for (spec in row.keys) {
            val key = KeyView(context, spec, haptics, longPress)
            key.onActivate = onAction
            key.onChooseAlternate = onAlternate
            val keyParams = LayoutParams(0, LayoutParams.MATCH_PARENT, spec.weight)
            keyParams.marginStart = keyMargin
            keyParams.marginEnd = keyMargin
            container.addView(key, keyParams)
        }
        return container
    }
}
