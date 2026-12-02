package com.eimg.mboard.core

/** A character key and the choices offered by a long press. */
data class LetterKey(
    val text: String,
    val alternatives: List<String> = emptyList(),
    val defaultIndex: Int = 0
) {
    val label: String get() = labelFor(text)

    companion object {
        fun labelFor(value: String): String {
            val first = value.firstOrNull() ?: return value
            val type = Character.getType(first)
            val nonBase = type == Character.NON_SPACING_MARK.toInt() ||
                type == Character.COMBINING_SPACING_MARK.toInt() ||
                type == Character.ENCLOSING_MARK.toInt()
            return if (nonBase) "◌$value" else value
        }
    }
}

enum class KeyStyle {
    LETTER,
    MODIFIER,
    LANGUAGE,
    ACTION
}

sealed class KeyAction {
    data class Insert(val text: String) : KeyAction()
    data class Symbols(val page: Int) : KeyAction()
    object Shift : KeyAction()
    object Backspace : KeyAction()
    object Space : KeyAction()
    object Enter : KeyAction()
    object Language : KeyAction()
    object Letters : KeyAction()
}

data class KeySpec(
    val label: String,
    val action: KeyAction,
    val weight: Float = 1f,
    val style: KeyStyle = KeyStyle.LETTER,
    val repeatable: Boolean = false,
    val alternatives: List<String> = emptyList(),
    val defaultAlternative: Int = 0,
    val hint: String? = null,
    val contentDescription: String? = null
)

data class KeyboardRow(
    val keys: List<KeySpec>,
    val numberRow: Boolean = false
)

data class KeyboardState(
    val language: Language = Language.BURMESE,
    val layer: KeyboardLayer = KeyboardLayer.LETTERS,
    val shift: Boolean = false,
    val capsLock: Boolean = false,
    val autoShift: Boolean = false,
    val numberRow: Boolean = false,
    val keyAlternatives: Boolean = false,
    val fieldLayout: EnglishFieldLayout = EnglishFieldLayout.TEXT,
    val enterLabel: String = "⏎",
    val returnKeyEnabled: Boolean = true
)

enum class EnglishFieldLayout {
    TEXT,
    EMAIL,
    URL,
    SOCIAL,
    NUMBERS,
    DECIMAL;

    val startsOnSymbols: Boolean get() = this == NUMBERS || this == DECIMAL

    val letterPunctuation: Pair<String, LetterKey>
        get() = when (this) {
            EMAIL -> "@" to KeyboardLayout.period
            URL -> "/" to KeyboardLayout.period
            SOCIAL -> "@" to LetterKey("#")
            else -> "," to KeyboardLayout.period
        }
}

object KeyboardLayout {

    val base = listOf(
        listOf("ဈ", "ဝ", "ဋ", "ုံ", "ော", "ဪ", "ရ", "ဂ", "ဟ", "၏"),
        listOf("ဆ", "တ", "န", "မ", "အ", "ပ", "က", "င", "သ", "စ"),
        listOf("ေ", "ျ", "ိ", "်", "ါ", "့", "ြ", "ု", "ူ", "း"),
        listOf("ဖ", "ထ", "ခ", "လ", "ဘ", "ည", "ာ", "ယ")
    )

    val shifted = listOf(
        listOf("၁", "၂", "၃", "၄", "၅", "၆", "၇", "၈", "၉", "၀"),
        listOf("ဍ", "ဏ္ဍ", "ဣ", "၎င်း", "ဤ", "၌", "ဥ", "၍", "ဿ", "ဏ"),
        listOf("ဗ", "ှ", "ီ", "္", "ွ", "ံ", "ဲ", "ဒ", "ဓ", "ဏ္ဌ"),
        listOf("ဇ", "ဌ", "ဃ", "ဠ", "ဎ", "ဉ", "ဦ", "ဧ")
    )

    private val topHolds = listOf(
        listOf("ဍ္ဎ"), listOf("ကျပ်"), listOf("ဋ္ဌ"), listOf("င်္"), listOf("ေါ"),
        listOf("ဩ"), listOf("ၒ"), listOf("ၔ"), listOf("ၐ"), emptyList()
    )

    private val additionalBurmeseHolds = mapOf(
        "ဈ" to listOf("ဍ္ဍ"), "ဋ" to listOf("ဋ္ဋ"), "ဂ" to listOf("ဂ္ဂ", "ဂ္ဃ"),
        "ဆ" to listOf("ဍ္ဍ", "ဍ္ဎ"), "တ" to listOf("တ္တ", "တ္ထ"),
        "န" to listOf("န္တ", "န္ထ", "န္ဒ", "န္ဓ", "န္န"),
        "မ" to listOf("မ္ပ", "မ္ဗ", "မ္ဘ", "မ္မ"), "ပ" to listOf("ပ္ပ", "ပ္ဖ"),
        "က" to listOf("က္က", "က္ခ"), "င" to listOf("င်္"),
        "စ" to listOf("စ္စ", "စ္ဆ", "ဏ္ဋ", "ဏ္ဍ", "ဏ္ဌ", "ဏ္ဎ", "ဏ္ဏ"),
        "ေ" to listOf("ဗ္ဗ", "ဗ္ဘ"), "ု" to listOf("ဒ္ဒ", "ဒ္ဓ"),
        "ဖ" to listOf("ဇ္ဇ", "ဇ္ဈ"), "လ" to listOf("လ္လ"),
        "ည" to listOf("ဉ္စ", "ဉ္ဆ", "ဉ္ဇ", "ဉ္ဈ")
    )

    val period = LetterKey(
        ".", alternatives = listOf(
            "&", "%", "+", "\"", "-", ":", "'", "@", ";", "/", "(", ")", "#", "!", ",", "?"
        ), defaultIndex = 14
    )

    val burmesePeriod = LetterKey(
        "။", alternatives = listOf(";", ":", "!", "?", ",", "."), defaultIndex = 5
    )

    private val englishAccents = mapOf(
        'a' to "æãåāàáâäǎăą", 'c' to "çćčċ", 'd' to "ďð", 'e' to "ēêëèéěẽėę",
        'g' to "ğġ", 'h' to "ħ", 'i' to "ìíîïǐĩīıį", 'k' to "ķ", 'l' to "łļľ",
        'n' to "ñńņň", 'o' to "òóôöǒœøõōő", 'r' to "ř", 's' to "ßşșśš",
        't' to "țťþ", 'u' to "ùúûüǔũūűůų", 'w' to "ŵ", 'y' to "ýŷÿ", 'z' to "źžż"
    )

    private fun englishKey(char: Char, shift: Boolean): LetterKey {
        var choices = (englishAccents[char] ?: "").map { it.toString() }
        val index = when (char) {
            'a' -> choices.indexOf("à").coerceAtLeast(0)
            'e' -> choices.indexOf("é").coerceAtLeast(0)
            else -> 0
        }
        if (shift) {
            choices = choices.map {
                when (it) {
                    "ß" -> "ẞ"
                    "ı" -> "İ"
                    else -> it.uppercase()
                }
            }
        }
        return LetterKey(
            if (shift) char.uppercaseChar().toString() else char.toString(),
            alternatives = choices,
            defaultIndex = index
        )
    }

    fun letters(language: Language, shift: Boolean, numberRow: Boolean = false): List<List<LetterKey>> {
        if (language == Language.ENGLISH) {
            return listOf("qwertyuiop", "asdfghjkl", "zxcvbnm").map { row ->
                row.map { englishKey(it, shift) }
            }
        }
        return base.indices.map { row ->
            base[row].indices.map { col ->
                val letter = base[row][col]
                if (shift) {
                    if (row == 0 && numberRow) {
                        LetterKey(topHolds[col].firstOrNull() ?: letter)
                    } else {
                        LetterKey(shifted[row][col])
                    }
                } else {
                    val existing = if (row == 0) topHolds[col] else listOf(shifted[row][col])
                    val additions = additionalBurmeseHolds[letter] ?: emptyList()
                    LetterKey(letter, alternatives = existing + additions)
                }
            }
        }
    }

    private fun numberKeys(language: Language, punctuation: Boolean): List<LetterKey> {
        if (punctuation) return "!@#$%^&*()".map { LetterKey(it.toString()) }
        if (language == Language.BURMESE) {
            return shifted[0].mapIndexed { index, myanmar ->
                LetterKey(myanmar, alternatives = listOf(if (index == 9) "0" else (index + 1).toString()))
            }
        }
        return "1234567890".map { LetterKey(it.toString()) }
    }

    fun symbols(language: Language, second: Boolean): List<List<LetterKey>> {
        val rows = if (second) {
            listOf(
                "~`±•√π÷×§∆",
                "£¢€¥^°=≠…—",
                "%©®™✓[]"
            )
        } else {
            listOf(
                if (language == Language.BURMESE) "၁၂၃၄၅၆၇၈၉၀" else "1234567890",
                "@#\$_&-+()/",
                "*\"':;!?"
            )
        }.toMutableList()
        if (!second) rows.add(2, "=%<>[]{}\\|")
        return rows.map { row -> row.map { LetterKey(it.toString()) } }
    }

    fun rows(state: KeyboardState): List<KeyboardRow> {
        val result = mutableListOf<KeyboardRow>()
        if (state.layer == KeyboardLayer.LETTERS) {
            if (state.numberRow) {
                val punctuation = state.shift && !state.capsLock && !state.autoShift
                val keys = numberKeys(state.language, punctuation).map { letterSpec(it, state) }
                result.add(KeyboardRow(keys, numberRow = true))
            }
            val letterRows = letters(state.language, state.shift, state.numberRow)
            for ((index, row) in letterRows.withIndex()) {
                val keys = row.map { letterSpec(it, state) }
                val lastLetterRow = index == letterRows.lastIndex
                result.add(KeyboardRow(if (lastLetterRow) {
                    listOf(shiftKey(state)) + keys + backspaceKey()
                } else {
                    keys
                }))
            }
            result.add(KeyboardRow(bottomRow(state, letterMode = true)))
        } else {
            for (row in symbols(state.language, second = state.layer == KeyboardLayer.SYMBOLS_2)) {
                result.add(KeyboardRow(row.map { letterSpec(it, state) }))
            }
            result.add(KeyboardRow(bottomRow(state, letterMode = false)))
        }
        return result
    }

    private fun letterSpec(key: LetterKey, state: KeyboardState, style: KeyStyle = KeyStyle.LETTER): KeySpec {
        val firstAlternative = key.alternatives.getOrNull(key.defaultIndex)
        return KeySpec(
            label = key.label,
            action = KeyAction.Insert(key.text),
            style = style,
            alternatives = key.alternatives,
            defaultAlternative = key.defaultIndex.coerceAtLeast(0),
            hint = if (state.keyAlternatives && firstAlternative != null) {
                LetterKey.labelFor(firstAlternative)
            } else {
                null
            },
            contentDescription = key.text
        )
    }

    private fun shiftKey(state: KeyboardState): KeySpec {
        val label = when {
            state.language == Language.ENGLISH && state.capsLock -> "⇪"
            state.shift -> "⇧"
            else -> "⇧"
        }
        return KeySpec(
            label = label,
            action = KeyAction.Shift,
            weight = 1.5f,
            style = KeyStyle.MODIFIER,
            contentDescription = "Shift"
        )
    }

    private fun backspaceKey(): KeySpec = KeySpec(
        label = "⌫",
        action = KeyAction.Backspace,
        weight = 1.5f,
        style = KeyStyle.MODIFIER,
        repeatable = true,
        contentDescription = "Backspace"
    )

    private fun bottomRow(state: KeyboardState, letterMode: Boolean): List<KeySpec> {
        val blueLang = KeySpec(
            label = if (state.language == Language.BURMESE) "abc" else "ကခ",
            action = KeyAction.Language,
            weight = 1.3f,
            style = KeyStyle.LANGUAGE,
            contentDescription = "Switch language"
        )
        val space = KeySpec(
            label = "",
            action = KeyAction.Space,
            weight = 3.4f,
            style = KeyStyle.ACTION,
            contentDescription = "Space"
        )
        val enter = KeySpec(
            label = state.enterLabel,
            action = KeyAction.Enter,
            weight = 1.6f,
            style = KeyStyle.MODIFIER,
            contentDescription = "Enter"
        )
        if (letterMode) {
            val symbols = KeySpec(
                label = if (state.language == Language.BURMESE) "?၁၂၃" else "?123",
                action = KeyAction.Symbols(1),
                weight = 1.4f,
                style = KeyStyle.MODIFIER,
                contentDescription = "Numbers and symbols"
            )
            val (leadingText, trailing) = punctuation(state)
            val leading = KeySpec(
                label = leadingText,
                action = KeyAction.Insert(leadingText),
                style = KeyStyle.LETTER,
                contentDescription = leadingText
            )
            val trailingKey = KeySpec(
                label = trailing.label,
                action = KeyAction.Insert(trailing.text),
                style = KeyStyle.LETTER,
                alternatives = trailing.alternatives,
                defaultAlternative = trailing.defaultIndex,
                hint = if (state.keyAlternatives) {
                    trailing.alternatives.getOrNull(trailing.defaultIndex)?.let { LetterKey.labelFor(it) }
                } else {
                    null
                },
                contentDescription = trailing.text
            )
            return listOf(symbols, leading, blueLang, space, trailingKey, enter)
        }

        val letters = KeySpec(
            label = "abc",
            action = KeyAction.Letters,
            weight = 1.4f,
            style = KeyStyle.MODIFIER,
            contentDescription = "Letters"
        )
        val comma = KeySpec(",", KeyAction.Insert(","))
        val dot = KeySpec(".", KeyAction.Insert("."))
        val extra = if (state.layer == KeyboardLayer.SYMBOLS_1) {
            KeySpec(
                label = "÷×",
                action = KeyAction.Symbols(2),
                style = KeyStyle.MODIFIER,
                contentDescription = "More symbols"
            )
        } else {
            KeySpec(
                label = if (state.language == Language.BURMESE) "?၁၂၃" else "?123",
                action = KeyAction.Symbols(1),
                style = KeyStyle.MODIFIER,
                contentDescription = "First symbols"
            )
        }
        return listOf(letters, comma, blueLang, space, dot, extra, enter)
    }

    private fun punctuation(state: KeyboardState): Pair<String, LetterKey> {
        if (state.language == Language.BURMESE) return "၊" to burmesePeriod
        return state.fieldLayout.letterPunctuation
    }
}
