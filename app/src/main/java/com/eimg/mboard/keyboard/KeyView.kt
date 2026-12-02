package com.eimg.mboard.keyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.eimg.mboard.R
import com.eimg.mboard.core.AlternatePopupPlacement
import com.eimg.mboard.core.KeySpec
import com.eimg.mboard.core.KeyStyle
import com.eimg.mboard.core.LetterKey
import kotlin.math.floor

/**
 * One keycap. Keys with character alternatives open a non-touchable popup on
 * hold and pick the choice under the finger on release, mirroring the iOS
 * alternate menu.
 */
class KeyView(
    context: Context,
    private val spec: KeySpec,
    private val hapticsEnabled: Boolean,
    private val longPressMillis: Long
) : View(context) {

    var onActivate: ((KeySpec) -> Unit)? = null
    var onChooseAlternate: ((String) -> Unit)? = null

    private val density = resources.displayMetrics.density
    private val handler = Handler(Looper.getMainLooper())

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.DEFAULT
        textAlign = Paint.Align.CENTER
        color = ContextCompat.getColor(context, R.color.key_text)
    }
    private val hintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.RIGHT
        color = ContextCompat.getColor(context, R.color.key_hint)
    }
    private val rect = RectF()

    private val colorLetter = ContextCompat.getColor(context, R.color.key_letter)
    private val colorModifier = ContextCompat.getColor(context, R.color.key_modifier)
    private val colorLanguage = ContextCompat.getColor(context, R.color.key_language)
    private val colorPressed = ContextCompat.getColor(context, R.color.key_pressed)
    private val colorPopupSurface = ContextCompat.getColor(context, R.color.key_popup_surface)
    private val colorPopupSelected = ContextCompat.getColor(context, R.color.key_popup_selected)

    private var pressed = false
    private var popup: PopupWindow? = null
    private var popupItems: List<TextView> = emptyList()
    private var popupColumns = 0
    private var popupLeft = 0
    private var popupTop = 0
    private var cellWidth = 0
    private var cellHeight = 0
    private var selected = 0
    private var showingAlternates = false

    private var longPressRunnable: Runnable? = null
    private var repeatRunnable: Runnable? = null

    init {
        isClickable = true
        isFocusable = true
        contentDescription = spec.contentDescription ?: spec.label
    }

    override fun onDraw(canvas: Canvas) {
        val radius = 6f * density
        backgroundPaint.color = when {
            pressed -> colorPressed
            spec.style == KeyStyle.LANGUAGE -> colorLanguage
            spec.style == KeyStyle.MODIFIER -> colorModifier
            else -> colorLetter
        }
        rect.set(0f, 0f, width.toFloat(), height.toFloat())
        canvas.drawRoundRect(rect, radius, radius, backgroundPaint)

        if (spec.label.isNotEmpty()) {
            val maxWidth = width - 6f * density
            labelPaint.textSize = fitTextSize(labelPaint, spec.label, maxWidth, baseTextSize())
            val metrics = labelPaint.fontMetrics
            val baseline = height / 2f - (metrics.ascent + metrics.descent) / 2f
            canvas.drawText(spec.label, width / 2f, baseline, labelPaint)
        }

        spec.hint?.let { hint ->
            hintPaint.textSize = fitTextSize(hintPaint, hint, width * 0.55f, 10f * density)
            canvas.drawText(hint, width - 4f * density, 14f * density, hintPaint)
        }
    }

    private fun baseTextSize(): Float {
        val label = spec.label
        return when {
            spec.style == KeyStyle.LETTER && label.any { it.code in 0x1000..0x109F } -> 22f * density
            spec.style == KeyStyle.LETTER -> 21f * density
            label.length <= 2 -> 20f * density
            else -> 13f * density
        }
    }

    private fun fitTextSize(paint: Paint, text: String, maxWidth: Float, start: Float): Float {
        var size = start
        paint.textSize = size
        while (size > 9f * density && paint.measureText(text) > maxWidth) {
            size -= 0.5f * density
            paint.textSize = size
        }
        return size
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                pressed = true
                invalidate()
                if (spec.repeatable) {
                    fire(haptic = true)
                    scheduleRepeat()
                }
                if (spec.alternatives.isNotEmpty()) scheduleLongPress()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (showingAlternates) updateSelection(event.rawX, event.rawY)
                return true
            }
            MotionEvent.ACTION_UP -> {
                cancelLongPressTimer()
                pressed = false
                invalidate()
                if (showingAlternates) {
                    choose(selected)
                    dismissAlternates()
                } else if (!spec.repeatable) {
                    performClick()
                }
                stopRepeat()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                cancelLongPressTimer()
                stopRepeat()
                pressed = false
                invalidate()
                dismissAlternates()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        fire(haptic = true)
        return true
    }

    private fun fire(haptic: Boolean) {
        if (haptic && hapticsEnabled) {
            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
        onActivate?.invoke(spec)
    }

    private fun scheduleLongPress() {
        val runnable = Runnable { showAlternates() }
        longPressRunnable = runnable
        handler.postDelayed(runnable, longPressMillis)
    }

    private fun cancelLongPressTimer() {
        longPressRunnable?.let(handler::removeCallbacks)
        longPressRunnable = null
    }

    private fun scheduleRepeat() {
        val runnable = object : Runnable {
            override fun run() {
                fire(haptic = false)
                handler.postDelayed(this, 55L)
            }
        }
        repeatRunnable = runnable
        handler.postDelayed(runnable, 420L)
    }

    private fun stopRepeat() {
        repeatRunnable?.let(handler::removeCallbacks)
        repeatRunnable = null
    }

    private fun showAlternates() {
        if (popup != null || spec.alternatives.isEmpty()) return
        showingAlternates = true
        selected = spec.defaultAlternative.coerceIn(0, spec.alternatives.lastIndex)
        val count = spec.alternatives.size
        popupColumns = if (count > 8) 8 else count
        val margin = (4f * density).toInt()
        val padding = (4f * density).toInt()
        cellHeight = (46f * density).toInt()

        val frame = Rect()
        rootView.getWindowVisibleDisplayFrame(frame)
        val screenWidth = if (frame.width() > 0) frame.width() else resources.displayMetrics.widthPixels
        cellWidth = AlternatePopupPlacement.cellWidth(
            columns = popupColumns,
            screenWidth = screenWidth,
            padding = padding,
            margin = margin,
            preferred = cellHeight
        )

        val column = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val rows = (count + popupColumns - 1) / popupColumns
        popupItems = spec.alternatives.mapIndexed { index, value ->
            TextView(context).apply {
                text = LetterKey.labelFor(value)
                gravity = Gravity.CENTER
                setTextColor(ContextCompat.getColor(context, R.color.key_text))
                textSize = 19f
                maxLines = 1
                layoutParams = LinearLayout.LayoutParams(cellWidth, cellHeight)
            }
        }
        for (row in 0 until rows) {
            val line = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
            for (col in 0 until popupColumns) {
                val index = row * popupColumns + col
                if (index < popupItems.size) line.addView(popupItems[index])
            }
            column.addView(line)
        }
        column.setPadding(padding, padding, padding, padding)
        column.background = GradientDrawable().apply {
            cornerRadius = 9f * density
            setColor(colorPopupSurface)
        }

        column.measure(
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        )
        val popupWidth = column.measuredWidth
        val popupHeight = column.measuredHeight
        val location = IntArray(2)
        getLocationOnScreen(location)
        val placement = AlternatePopupPlacement.position(
            anchorLeft = location[0],
            anchorTop = location[1],
            anchorWidth = width,
            anchorHeight = height,
            popupWidth = popupWidth,
            popupHeight = popupHeight,
            frameLeft = frame.left,
            frameTop = frame.top,
            frameRight = frame.right,
            frameBottom = frame.bottom,
            gap = (6f * density).toInt(),
            margin = margin
        )
        popupLeft = placement.left
        popupTop = placement.top

        val window = PopupWindow(column, popupWidth, popupHeight, false).apply {
            isTouchable = false
            isOutsideTouchable = false
            isFocusable = false
            inputMethodMode = PopupWindow.INPUT_METHOD_NOT_NEEDED
            elevation = 8f * density
        }
        val rootLocation = IntArray(2)
        rootView.getLocationOnScreen(rootLocation)
        try {
            window.showAtLocation(
                rootView,
                Gravity.NO_GRAVITY,
                popupLeft - rootLocation[0],
                popupTop - rootLocation[1]
            )
        } catch (error: RuntimeException) {
            showingAlternates = false
            popupItems = emptyList()
            return
        }
        popup = window
        updateSelection(selected)
    }

    private fun updateSelection(index: Int) {
        if (popupItems.isEmpty()) return
        val target = index.coerceIn(0, popupItems.lastIndex)
        if (target != selected || popupItems[target].background == null) {
            selected = target
            popupItems.forEachIndexed { itemIndex, item ->
                item.background = GradientDrawable().apply {
                    cornerRadius = 6f * density
                    setColor(if (itemIndex == selected) colorPopupSelected else colorPopupSurface)
                }
            }
        }
    }

    private fun updateSelection(rawX: Float, rawY: Float) {
        val padding = (4f * density)
        val col = floor((rawX - popupLeft - padding) / cellWidth).toInt()
        val row = floor((rawY - popupTop - padding) / cellHeight).toInt()
        if (col !in 0 until popupColumns || row < 0) return
        val index = row * popupColumns + col
        if (index < popupItems.size) updateSelection(index)
    }

    private fun choose(index: Int) {
        val value = spec.alternatives.getOrNull(index.coerceIn(0, spec.alternatives.lastIndex)) ?: return
        if (hapticsEnabled) performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        onChooseAlternate?.invoke(value)
    }

    private fun dismissAlternates() {
        showingAlternates = false
        popup?.dismiss()
        popup = null
        popupItems = emptyList()
    }

    override fun onDetachedFromWindow() {
        cancelLongPressTimer()
        stopRepeat()
        dismissAlternates()
        super.onDetachedFromWindow()
    }
}
