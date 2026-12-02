package com.eimg.mboard.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BurmeseCompositionTest {

    private fun run(keys: List<String>): List<Int> {
        var committed = ""
        var core = BurmeseComposition()
        for (key in keys) {
            if (core.startsNewSegment(key)) {
                committed += core.text
                core = BurmeseComposition()
            }
            core.append(key)
        }
        return (committed + core.text).map { it.code }
    }

    @Test
    fun referenceSequencesMatchIosFixture() {
        assertEquals(
            listOf(0x1000, 0x103B, 0x1031, 0x102C, 0x1004, 0x103A, 0x1038),
            run(listOf("ေ", "က", "ျ", "ာ", "င", "်", "း"))
        )
        assertEquals(listOf(0x1004, 0x103A, 0x1039, 0x1000), run(listOf("င", "်", "္", "က")))
        assertEquals(listOf(0x1004, 0x103A, 0x1039, 0x1000), run(listOf("င်္", "က")))
        assertEquals(listOf(0x1000, 0x200C, 0x1031, 0x103A), run(listOf("က", "ေ", "်")))
        assertEquals(listOf(0x1000, 0x1039, 0x1000), run(listOf("က", "္", "က")))
    }

    @Test
    fun backspaceRemovesOneScalarAndClearsStrayJoiner() {
        val core = BurmeseComposition()
        core.append("ေ")
        assertEquals(listOf(0x200C, 0x1031), core.text.map { it.code })
        core.append("က")
        core.backspace()
        assertEquals("က", core.text)
        core.backspace()
        assertTrue(core.isEmpty)
    }

    @Test
    fun combiningOrdersProduceIdenticalScalars() {
        for (marks in listOf(
            listOf("ိ", "ု", "့"),
            listOf("ိ", "့", "ု"),
            listOf("ု", "ိ", "့"),
            listOf("ု", "့", "ိ"),
            listOf("့", "ိ", "ု"),
            listOf("့", "ု", "ိ")
        )) {
            assertEquals(listOf(0x1000, 0x102D, 0x102F, 0x1037), run(listOf("က") + marks))
        }
        for ((keys, word) in listOf(
            listOf("က", "ိ", "ု") to "ကို",
            listOf("က", "ု", "ိ") to "ကို",
            listOf("ခ", "ြ", "ံ", "ု") to "ခြုံ",
            listOf("ခ", "ြ", "ုံ") to "ခြုံ",
            listOf("ေ", "က", "ွ", "ြ", "း") to "ကြွေး",
            listOf("ေ", "က", "ြ", "ွ", "း") to "ကြွေး",
            listOf("ပ", "ု", "ေ", "ဏ", "္", "ဏ", "း", "မ") to "ပုဏ္ဏေးမ",
            listOf("က", "ှ", "ွ", "ျ") to "ကျွှ",
            listOf("က", "်", "့") to "က့်",
            listOf("က", "ု", "မ", "ိ") to "ကုမိ",
            listOf("က", "ု", "ု", "ိ") to "ကို"
        )) {
            assertEquals(word.map { it.code }, run(keys))
        }
    }

    @Test
    fun myanSanLetterConversionsMatchReference() {
        assertEquals(listOf(0x1008), run(listOf("စ", "ျ")))
        assertEquals(listOf(0x1008, 0x1031), run(listOf("ေ", "စ", "ျ")))
        assertEquals(listOf(0x1026), run(listOf("ဥ", "ီ")))
        assertEquals(listOf(0x102A), run(listOf("ေ", "သ", "ြ", "ာ", "်")))
        assertEquals(listOf(0x1008), run(listOf("ဈ")))
        assertEquals(listOf(0x1026), run(listOf("ဦ")))
        assertEquals(listOf(0x102A), run(listOf("ဪ")))
    }

    @Test
    fun segmentsSplitAtNewBaseLetters() {
        assertTrue(BurmeseComposition().let { it.append("က"); it.startsNewSegment("ခ") })
        assertTrue(BurmeseComposition().let { it.append("က"); it.startsNewSegment("ေ") })
        assertFalse(BurmeseComposition().let { it.append("က"); it.startsNewSegment("ျ") })
        assertFalse(BurmeseComposition().let { it.append("င"); it.append("်"); it.append("္"); it.startsNewSegment("က") })
    }

    @Test
    fun onlyMyanmarScalarsCompose() {
        assertTrue(BurmeseComposition.canCompose("က"))
        assertTrue(BurmeseComposition.canCompose("ုံ"))
        assertFalse(BurmeseComposition.canCompose("။"))
        assertFalse(BurmeseComposition.canCompose("၁"))
        assertFalse(BurmeseComposition.canCompose("a"))
    }
}
