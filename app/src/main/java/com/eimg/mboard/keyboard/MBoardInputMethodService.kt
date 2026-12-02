package com.eimg.mboard.keyboard

import android.content.res.Configuration
import android.inputmethodservice.InputMethodService
import android.os.SystemClock
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.eimg.mboard.R
import com.eimg.mboard.core.BurmeseComposition
import com.eimg.mboard.core.EnglishFieldLayout
import com.eimg.mboard.core.KeyAction
import com.eimg.mboard.core.KeySpec
import com.eimg.mboard.core.KeyboardBottomInset
import com.eimg.mboard.core.KeyboardLayer
import com.eimg.mboard.core.KeyboardPreferences
import com.eimg.mboard.core.KeyboardState
import com.eimg.mboard.core.Language
import java.text.BreakIterator
import java.util.Locale

class MBoardInputMethodService : InputMethodService() {

    private lateinit var prefs: KeyboardPreferences
    private var keyboardView: KeyboardView? = null
    private var state = KeyboardState()
    private var composer = BurmeseComposition()

    private var lastSpaceAt = 0L
    private var lastSpaceQualified = false
    private var lastSpaceLanguage = Language.ENGLISH
    private var lastShiftTapAt = 0L

    override fun onCreate() {
        super.onCreate()
        prefs = KeyboardPreferences(this)
    }

    override fun onCreateInputView(): View {
        val view = KeyboardView(this, ::handleKey, ::insertAlternate)
        ViewCompat.setOnApplyWindowInsetsListener(view) { target, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val tappable = insets.getInsets(WindowInsetsCompat.Type.tappableElement()).bottom
            val gestures = insets.getInsets(WindowInsetsCompat.Type.systemGestures()).bottom
            val bottom = KeyboardBottomInset.resolve(
                navigationBarsBottom = bars.bottom,
                tappableElementBottom = tappable,
                systemGesturesBottom = gestures,
                gestureSpacing = resources.getDimensionPixelSize(R.dimen.keyboard_gesture_bottom_spacing)
            )
            (target as KeyboardView).setSystemBarInsets(bars.left, bars.right, bottom)
            insets
        }
        keyboardView = view
        syncPreferences()
        view.render(state)
        return view
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        render()
        keyboardView?.requestApplyInsets()
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        composer = BurmeseComposition()
        lastSpaceAt = 0L
        val layout = fieldLayout(attribute)
        state = state.copy(
            language = prefs.language,
            layer = if (layout.startsOnSymbols) KeyboardLayer.SYMBOLS_1 else KeyboardLayer.LETTERS,
            shift = false,
            capsLock = false,
            autoShift = false,
            numberRow = prefs.numberRow,
            keyAlternatives = prefs.keyAlternatives,
            fieldLayout = layout,
            enterLabel = enterLabel(attribute)
        )
        updateAutoShift()
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        syncPreferences()
        if (state.layer == KeyboardLayer.LETTERS) updateAutoShift()
        render()
        keyboardView?.requestApplyInsets()
    }

    override fun onFinishInput() {
        commitComposition()
        super.onFinishInput()
    }

    override fun onWindowHidden() {
        commitComposition()
        super.onWindowHidden()
    }

    private fun syncPreferences() {
        state = state.copy(
            language = prefs.language,
            numberRow = prefs.numberRow,
            keyAlternatives = prefs.keyAlternatives
        )
    }

    private fun render() {
        keyboardView?.render(state)
    }

    private fun setState(next: KeyboardState) {
        if (next == state) return
        state = next
        render()
    }

    private fun handleKey(spec: KeySpec) {
        when (val action = spec.action) {
            is KeyAction.Insert -> insert(action.text)
            is KeyAction.Symbols -> {
                commitComposition()
                setState(
                    state.copy(
                        layer = if (action.page == 2) KeyboardLayer.SYMBOLS_2 else KeyboardLayer.SYMBOLS_1,
                        shift = false,
                        autoShift = false
                    )
                )
            }
            KeyAction.Backspace -> backspace()
            KeyAction.Space -> space()
            KeyAction.Enter -> enter()
            KeyAction.Shift -> toggleShift()
            KeyAction.Language -> switchLanguage()
            KeyAction.Letters -> {
                commitComposition()
                setState(state.copy(layer = KeyboardLayer.LETTERS, shift = false, autoShift = false))
                updateAutoShift()
            }
        }
    }

    private fun insert(text: String) {
        if (text.isEmpty()) return
        reconcileComposition()
        val burmeseKey = state.language == Language.BURMESE &&
            text.any { it.code in 0x1000..0x109F } &&
            BurmeseComposition.canCompose(text)
        if (burmeseKey) insertBurmese(text) else insertPlain(text)
    }

    private fun insertBurmese(text: String) {
        val ic = currentInputConnection ?: return
        if (composer.isEmpty && needsWordSpace(text, Language.BURMESE)) {
            ic.commitText(" ", 1)
        }
        if (composer.startsNewSegment(text)) commitComposition()
        composer.append(text)
        ic.setComposingText(composer.text, 1)
        setState(state.copy(shift = false, autoShift = false))
    }

    private fun insertPlain(text: String) {
        commitComposition()
        val ic = currentInputConnection ?: return
        if (state.language == Language.ENGLISH && needsWordSpace(text, Language.ENGLISH)) {
            ic.commitText(" ", 1)
        }
        ic.commitText(text, 1)
        if (!state.capsLock) setState(state.copy(shift = false, autoShift = false))
        updateAutoShift()
    }

    private fun insertAlternate(text: String) {
        reconcileComposition()
        val burmeseKey = state.language == Language.BURMESE &&
            text.any { it.code in 0x1000..0x109F } &&
            BurmeseComposition.canCompose(text)
        if (burmeseKey) insertBurmese(text) else insertPlain(text)
    }

    private fun reconcileComposition() {
        if (composer.isEmpty) return
        val ic = currentInputConnection
        if (ic == null) {
            composer = BurmeseComposition()
            return
        }
        val expected = composer.text
        val actual = ic.getTextBeforeCursor(expected.length, 0)?.toString()
        if (actual != expected) {
            composer = BurmeseComposition()
            ic.finishComposingText()
        }
    }

    private fun commitComposition() {
        if (composer.isEmpty) return
        val ic = currentInputConnection
        val text = composer.text
        if (ic != null) {
            if (text.contains('\u200C')) {
                ic.setComposingText(text.replace("\u200C", ""), 1)
            }
            ic.finishComposingText()
        }
        composer = BurmeseComposition()
    }

    private fun space() {
        reconcileComposition()
        val ic = currentInputConnection ?: return
        commitComposition()
        val now = SystemClock.uptimeMillis()
        val prior = ic.getTextBeforeCursor(1, 0)?.toString()
        val doubleSpace = prior == " " && lastSpaceAt != 0L &&
            now - lastSpaceAt <= 450L && lastSpaceQualified && lastSpaceLanguage == state.language
        if (doubleSpace) {
            ic.deleteSurroundingText(1, 0)
            ic.commitText(if (state.language == Language.BURMESE) "။ " else ". ", 1)
            lastSpaceAt = 0L
        } else {
            ic.commitText(" ", 1)
            lastSpaceAt = now
            lastSpaceLanguage = state.language
            lastSpaceQualified = qualifiesBeforeSpace(prior)
        }
        setState(state.copy(layer = KeyboardLayer.LETTERS, shift = false, autoShift = false))
        updateAutoShift()
    }

    private fun qualifiesBeforeSpace(prior: String?): Boolean {
        val char = prior?.firstOrNull() ?: return false
        return char.isLetterOrDigit() || ")]}’”\"'".contains(char)
    }

    private fun enter() {
        reconcileComposition()
        commitComposition()
        val ic = currentInputConnection
        if (ic != null && !sendDefaultEditorAction(true)) {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
        setState(state.copy(layer = KeyboardLayer.LETTERS, shift = false, autoShift = false))
        updateAutoShift()
    }

    private fun backspace() {
        reconcileComposition()
        lastSpaceAt = 0L
        val ic = currentInputConnection ?: return
        if (!composer.isEmpty) {
            composer.backspace()
            if (composer.isEmpty) {
                ic.finishComposingText()
            } else {
                ic.setComposingText(composer.text, 1)
            }
        } else {
            deleteGrapheme(ic)
        }
    }

    private fun deleteGrapheme(ic: InputConnection) {
        val before = ic.getTextBeforeCursor(64, 0)?.toString().orEmpty()
        if (before.isEmpty()) {
            sendDeleteKey(ic)
            return
        }
        val iterator = BreakIterator.getCharacterInstance(Locale.forLanguageTag("my"))
        iterator.setText(before)
        val end = iterator.last()
        val start = if (end == BreakIterator.DONE) BreakIterator.DONE else iterator.preceding(end)
        if (end == BreakIterator.DONE || start == BreakIterator.DONE) {
            sendDeleteKey(ic)
            return
        }
        val cluster = before.substring(start, end)
        val codePoints = cluster.codePointCount(0, cluster.length)
        if (codePoints <= 0) {
            sendDeleteKey(ic)
            return
        }
        val deleted = ic.deleteSurroundingTextInCodePoints(codePoints, 0)
        if (!deleted) ic.deleteSurroundingText(cluster.length, 0)
    }

    private fun sendDeleteKey(ic: InputConnection) {
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL))
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL))
    }

    private fun toggleShift() {
        commitComposition()
        val now = SystemClock.uptimeMillis()
        if (state.language == Language.ENGLISH) {
            setState(
                when {
                    state.capsLock -> state.copy(capsLock = false, shift = false, autoShift = false)
                    now - lastShiftTapAt <= 350L -> state.copy(capsLock = true, shift = true, autoShift = false)
                    else -> state.copy(shift = !state.shift, autoShift = false)
                }
            )
            lastShiftTapAt = if (state.capsLock) 0L else now
        } else {
            setState(state.copy(shift = !state.shift, capsLock = false, autoShift = false))
            lastShiftTapAt = now
        }
    }

    private fun switchLanguage() {
        commitComposition()
        val next = if (state.language == Language.BURMESE) Language.ENGLISH else Language.BURMESE
        prefs.language = next
        setState(
            state.copy(
                language = next,
                layer = KeyboardLayer.LETTERS,
                shift = false,
                capsLock = false,
                autoShift = false
            )
        )
        updateAutoShift()
    }

    private fun updateAutoShift() {
        if (state.language != Language.ENGLISH) return
        if (state.capsLock) {
            setState(state.copy(shift = true))
            return
        }
        val should = prefs.autoCapitalization &&
            allowsAutoCaps(currentInputEditorInfo) &&
            atSentenceStart()
        setState(state.copy(shift = should, autoShift = should))
    }

    private fun atSentenceStart(): Boolean {
        val before = currentInputConnection?.getTextBeforeCursor(100, 0)?.toString() ?: return false
        if (before.isEmpty()) return true
        if (before.last() == '\n') return true
        val trimmed = before.trimEnd()
        if (trimmed.isEmpty()) return true
        val last = trimmed.last()
        if (last in ".!?။…") return true
        return isMyanmarWordLetter(last)
    }

    private fun allowsAutoCaps(info: EditorInfo?): Boolean {
        if (info == null) return true
        val inputType = info.inputType
        val cls = inputType and InputType.TYPE_MASK_CLASS
        if (cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE) return false
        if (cls == InputType.TYPE_CLASS_TEXT) {
            return when (inputType and InputType.TYPE_MASK_VARIATION) {
                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
                InputType.TYPE_TEXT_VARIATION_URI,
                InputType.TYPE_TEXT_VARIATION_PASSWORD,
                InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
                InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD -> false
                else -> true
            }
        }
        return true
    }

    private fun needsWordSpace(key: String, language: Language): Boolean {
        val first = key.firstOrNull() ?: return false
        val before = currentInputConnection?.getTextBeforeCursor(1, 0)?.toString() ?: return false
        val last = before.firstOrNull() ?: return false
        return when (language) {
            Language.ENGLISH -> isMyanmarWordLetter(last) && isLatinLetter(first)
            Language.BURMESE -> isMyanmarWordLetter(first) && isLatinLetter(last)
        }
    }

    private fun isLatinLetter(char: Char): Boolean = char.isLetter() && !isMyanmarWordLetter(char)

    private fun isMyanmarWordLetter(char: Char): Boolean {
        val value = char.code
        if (value in 0x104C..0x104F) return true
        if (value in 0x1000..0x109F) {
            if (Character.isLetter(char)) return true
            val type = Character.getType(char)
            return type == Character.NON_SPACING_MARK.toInt() ||
                type == Character.COMBINING_SPACING_MARK.toInt() ||
                type == Character.ENCLOSING_MARK.toInt()
        }
        return false
    }

    private fun fieldLayout(info: EditorInfo?): EnglishFieldLayout {
        val inputType = info?.inputType ?: InputType.TYPE_CLASS_TEXT
        return when (inputType and InputType.TYPE_MASK_CLASS) {
            InputType.TYPE_CLASS_NUMBER, InputType.TYPE_CLASS_PHONE ->
                if (inputType and InputType.TYPE_NUMBER_FLAG_DECIMAL != 0) {
                    EnglishFieldLayout.DECIMAL
                } else {
                    EnglishFieldLayout.NUMBERS
                }
            InputType.TYPE_CLASS_TEXT -> when (inputType and InputType.TYPE_MASK_VARIATION) {
                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS -> EnglishFieldLayout.EMAIL
                InputType.TYPE_TEXT_VARIATION_URI -> EnglishFieldLayout.URL
                else -> EnglishFieldLayout.TEXT
            }
            else -> EnglishFieldLayout.TEXT
        }
    }

    private fun enterLabel(info: EditorInfo?): String {
        val action = (info?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
        return when (action) {
            EditorInfo.IME_ACTION_SEARCH -> "Search"
            EditorInfo.IME_ACTION_GO -> "Go"
            EditorInfo.IME_ACTION_SEND -> "Send"
            EditorInfo.IME_ACTION_NEXT -> "Next"
            EditorInfo.IME_ACTION_DONE -> "Done"
            else -> "⏎"
        }
    }
}
