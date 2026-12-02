package com.eimg.mboard.core

import android.content.Context
import android.content.SharedPreferences

enum class Language {
    BURMESE,
    ENGLISH
}

enum class KeyboardLayer {
    LETTERS,
    SYMBOLS_1,
    SYMBOLS_2
}

enum class LongPressDelay(val millis: Long) {
    SHORT(200L),
    NORMAL(350L),
    LONG(500L)
}

/**
 * Android counterpart of the iOS App Group preferences. The keyboard and the
 * settings screen live in one process, so plain SharedPreferences is enough.
 */
class KeyboardPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    var language: Language
        get() = if (prefs.getString(KEY_LANGUAGE, "my") == "my") Language.BURMESE else Language.ENGLISH
        set(value) {
            prefs.edit().putString(KEY_LANGUAGE, if (value == Language.BURMESE) "my" else "en").apply()
        }

    var numberRow: Boolean
        get() = prefs.getBoolean(KEY_NUMBER_ROW, false)
        set(value) {
            prefs.edit().putBoolean(KEY_NUMBER_ROW, value).apply()
        }

    var keyAlternatives: Boolean
        get() = prefs.getBoolean(KEY_KEY_ALTERNATIVES, false)
        set(value) {
            prefs.edit().putBoolean(KEY_KEY_ALTERNATIVES, value).apply()
        }

    var autoCapitalization: Boolean
        get() = prefs.getBoolean(KEY_AUTO_CAPITALIZATION, true)
        set(value) {
            prefs.edit().putBoolean(KEY_AUTO_CAPITALIZATION, value).apply()
        }

    var haptics: Boolean
        get() = prefs.getBoolean(KEY_HAPTICS, true)
        set(value) {
            prefs.edit().putBoolean(KEY_HAPTICS, value).apply()
        }

    var longPressDelay: LongPressDelay
        get() = when (prefs.getString(KEY_LONG_PRESS, null)) {
            "normal" -> LongPressDelay.NORMAL
            "long" -> LongPressDelay.LONG
            else -> LongPressDelay.SHORT
        }
        set(value) {
            val stored = when (value) {
                LongPressDelay.SHORT -> "short"
                LongPressDelay.NORMAL -> "normal"
                LongPressDelay.LONG -> "long"
            }
            prefs.edit().putString(KEY_LONG_PRESS, stored).apply()
        }

    private companion object {
        const val FILE_NAME = "mboard-preferences"
        const val KEY_LANGUAGE = "language"
        const val KEY_NUMBER_ROW = "numberRow"
        const val KEY_KEY_ALTERNATIVES = "keyAlternatives"
        const val KEY_AUTO_CAPITALIZATION = "autoCapitalization"
        const val KEY_HAPTICS = "haptics"
        const val KEY_LONG_PRESS = "longPressDelay"
    }
}
