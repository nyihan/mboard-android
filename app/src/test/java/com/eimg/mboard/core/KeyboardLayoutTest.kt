package com.eimg.mboard.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardLayoutTest {

    @Test
    fun englishRowsKeepGboardPositions() {
        val rows = KeyboardLayout.letters(Language.ENGLISH, shift = false)
        assertEquals(listOf(10, 9, 7), rows.map { it.size })
        assertEquals("é", rows[0][2].alternatives[rows[0][2].defaultIndex])
        assertEquals("à", rows[1][0].alternatives[rows[1][0].defaultIndex])
        assertEquals(",", KeyboardLayout.period.alternatives[KeyboardLayout.period.defaultIndex])
        assertTrue(rows[0][2].alternatives.contains("é"))
    }

    @Test
    fun englishShiftUppercasesAccentsAndKeepsSpecialForms() {
        for (shift in listOf(false, true)) {
            val rows = KeyboardLayout.letters(Language.ENGLISH, shift = shift)
            assertTrue(rows[0][6].alternatives.contains(if (shift) "Ü" else "ü"))
            assertTrue(rows[1][1].alternatives.contains(if (shift) "ẞ" else "ß"))
            assertTrue(rows[0][7].alternatives.contains(if (shift) "İ" else "ı"))
        }
    }

    @Test
    fun burmeseBaseShiftAndHoldsFollowReference() {
        val base = KeyboardLayout.letters(Language.BURMESE, shift = false)
        assertEquals(listOf(10, 10, 10, 8), base.map { it.size })
        assertEquals("ဈ", base[0][0].text)
        assertEquals("၏", base[0][9].text)
        assertTrue(base[0][0].alternatives.contains("ဍ္ဎ"))
        assertTrue(base[1][6].alternatives.contains("ဥ"))
        assertTrue(base[0][3].alternatives.contains("င်္"))

        val shifted = KeyboardLayout.letters(Language.BURMESE, shift = true)
        assertEquals("၁", shifted[0][0].text)
        assertEquals("ဍ", shifted[1][0].text)
        assertEquals("္", shifted[2][3].text)
        assertEquals("ဇ", shifted[3][0].text)

        val shiftedWithNumberRow = KeyboardLayout.letters(Language.BURMESE, shift = true, numberRow = true)
        assertEquals("ဍ္ဎ", shiftedWithNumberRow[0][0].text)
        assertEquals("၏", shiftedWithNumberRow[0][9].text)
    }

    @Test
    fun letterRowsEndWithShiftAndBackspace() {
        for (language in Language.values()) {
            val rows = KeyboardLayout.rows(KeyboardState(language = language))
            val lastLetters = rows[rows.size - 2]
            assertEquals(KeyAction.Shift, lastLetters.keys.first().action)
            assertEquals(KeyAction.Backspace, lastLetters.keys.last().action)
            assertTrue(lastLetters.keys.last().repeatable)
            assertEquals(KeyAction.Space, rows.last().keys[3].action)
            assertEquals(KeyAction.Language, rows.last().keys[2].action)
        }
    }

    @Test
    fun languageSwitchShowsDestinationLabel() {
        val burmese = KeyboardLayout.rows(KeyboardState(language = Language.BURMESE))
        assertEquals("abc", burmese.last().keys[2].label)
        val english = KeyboardLayout.rows(KeyboardState(language = Language.ENGLISH))
        assertEquals("ကခ", english.last().keys[2].label)
    }

    @Test
    fun numberRowAndSymbolsMatchReference() {
        val english = KeyboardLayout.rows(KeyboardState(language = Language.ENGLISH, numberRow = true))
        assertEquals(5, english.size)
        assertTrue(english.first().numberRow)
        assertEquals("1", english.first().keys.first().label)

        val burmese = KeyboardLayout.rows(KeyboardState(language = Language.BURMESE, numberRow = true))
        assertEquals("၁", burmese.first().keys.first().label)
        assertEquals(listOf("1"), burmese.first().keys.first().alternatives)

        val symbols = KeyboardLayout.rows(KeyboardState(language = Language.ENGLISH, layer = KeyboardLayer.SYMBOLS_1))
        assertEquals(listOf(10, 10, 10, 7), symbols.dropLast(1).map { it.keys.size })
        assertEquals("=", symbols[2].keys.first().label)

        val pageTwo = KeyboardLayout.rows(KeyboardState(language = Language.ENGLISH, layer = KeyboardLayer.SYMBOLS_2))
        assertEquals("~", pageTwo[0].keys.first().label)
        assertEquals(KeyAction.Symbols(1), pageTwo.last().keys[5].action)
    }

    @Test
    fun burmesePunctuationUsesHoldAlternatives() {
        val rows = KeyboardLayout.rows(KeyboardState(language = Language.BURMESE))
        val period = rows.last().keys[4]
        assertEquals("။", period.label)
        assertEquals(".", period.alternatives[period.defaultAlternative])
        assertEquals("၊", rows.last().keys[1].label)
    }

    @Test
    fun emailAndUrlFieldsAdaptBottomPunctuation() {
        val email = KeyboardLayout.rows(
            KeyboardState(language = Language.ENGLISH, fieldLayout = EnglishFieldLayout.EMAIL)
        )
        assertEquals("@", email.last().keys[1].label)
        val url = KeyboardLayout.rows(
            KeyboardState(language = Language.ENGLISH, fieldLayout = EnglishFieldLayout.URL)
        )
        assertEquals("/", url.last().keys[1].label)
        assertFalse(EnglishFieldLayout.NUMBERS.letterPunctuation.first == "@")
    }

    @Test
    fun alternativesHintOnlyWhenPreferenceIsOn() {
        val off = KeyboardLayout.rows(KeyboardState(language = Language.ENGLISH))
        val on = KeyboardLayout.rows(KeyboardState(language = Language.ENGLISH, keyAlternatives = true))
        assertEquals(null, off[0].keys[2].hint)
        assertEquals("é", on[0].keys[2].hint)
    }
}
