package com.eimg.mboard.core

/**
 * Port of Core/BurmeseComposition.swift. It keeps one syllable in logical order
 * on a plain string; the input method service displays it as an Android
 * composing region, so the host-editing probes from the iOS extension are not
 * needed here.
 */
class BurmeseComposition {

    var text: String = ""
        private set

    val isEmpty: Boolean get() = text.isEmpty()

    fun startsNewSegment(key: String): Boolean {
        if (text.isEmpty()) return false
        if (key == "ေ") return true
        val first = key.firstOrNull() ?: return false
        if (!isBase(first)) return false
        return text != UNBOUND_E && text.last() != '္' && !text.endsWith("င်္ေ")
    }

    fun append(key: String) {
        if (key.isEmpty()) return
        if (key == "ေ") {
            text += UNBOUND_E
            return
        }
        if (key.length > 1 && text == UNBOUND_E && isBase(key.first())) {
            text = key + "ေ"
            return
        }
        if (key.length > 1 && pendingStackBase() != null) {
            text += key
            return
        }
        for (scalar in key) appendScalar(scalar)
    }

    private fun appendScalar(scalar: Char) {
        val base = isBase(scalar)
        if (base && text == UNBOUND_E) {
            text = (if (scalar == 'ဥ') "ဉ" else scalar.toString()) + "ေ"
            return
        }
        if (base && text.endsWith("င်္ေ")) {
            replaceSuffix(1, scalar.toString() + "ေ")
            return
        }
        if (scalar == '္' && text.length >= 2 && text.last() == 'ေ' &&
            isBase(text[text.length - 2])
        ) {
            replaceSuffix(2, "$UNBOUND_E${text[text.length - 2]}္")
            return
        }
        val pending = pendingStackBase()
        if (base && pending != null) {
            replaceSuffix(4, "$pending္${scalar}ေ")
            return
        }
        if (text == "ဥ") {
            if (scalar == 'ိ' || scalar == 'ီ') {
                text = "ဦ"
                return
            }
            if ("ျြွှဲါာ္်".contains(scalar)) text = "ဉ"
        }
        if (text.isEmpty() || !isBase(text[0])) {
            text += scalar
            return
        }
        val medial = scalar in '\u103B'..'\u103E'
        val closed = text.contains('ါ') || text.contains('ာ') ||
            text.contains("့်") || text.contains("့့")
        val endsSpelling = text.endsWith("့်") || text.endsWith("့့")
        if ((closed && !medial) || endsSpelling) {
            text += scalar
        } else {
            replacedMarks(scalar)?.let { conflicts ->
                var index = text.length
                while (index > 0) {
                    val previous = text[index - 1]
                    if (!EDITABLE_MARKS.contains(previous)) break
                    if (conflicts.contains(previous)) {
                        text = text.removeRange(index - 1, index)
                    }
                    index--
                }
            }
            var position = text.length
            while (position > 0 && movesBefore(scalar, text[position - 1])) position--
            text = text.substring(0, position) + scalar + text.substring(position)
        }

        when (scalar) {
            'ျ', 'ြ' -> {
                val baseLetter = if (scalar == 'ျ') 'စ' else 'သ'
                val index = text.lastIndexOf(scalar)
                if (index > 0 && text[index - 1] == baseLetter) {
                    val letter = if (scalar == 'ျ') "ဈ" else "ဩ"
                    text = text.replaceRange(index - 1, index + 1, letter)
                }
            }
            '်' -> if (text.endsWith("ဩော်")) replaceSuffix(4, "ဪ")
        }
    }

    fun backspace() {
        if (text.isNotEmpty()) text = text.dropLast(1)
        if (text == ZWNJ.toString()) text = ""
    }

    private fun pendingStackBase(): Char? {
        if (text.length < 4 || !text.endsWith("္")) return null
        val tail = text.substring(text.length - 4)
        if (!tail.startsWith(UNBOUND_E)) return null
        val base = tail[2]
        return if (isBase(base)) base else null
    }

    private fun replaceSuffix(count: Int, replacement: String) {
        text = text.dropLast(count) + replacement
    }

    companion object {
        private const val ZWNJ = '\u200C'
        private const val UNBOUND_E = "\u200Cေ"
        private const val EDITABLE_MARKS = "ျြွှိီုူဲံ့ေ်"

        fun canCompose(key: String): Boolean {
            val first = key.firstOrNull() ?: return false
            return first.code in 0x1000..0x103F || first.code in 0x1050..0x1059
        }

        private fun isBase(scalar: Char): Boolean =
            scalar.code in 0x1000..0x102A || scalar.code == 0x103F

        private fun replacedMarks(incoming: Char): String? = when (incoming) {
            'ျ', 'ြ', 'ွ', 'ှ' -> incoming.toString()
            'ိ', 'ီ' -> "ိီဲ်"
            'ု', 'ူ' -> "ုူ"
            'ဲ', '်' -> "ိီဲံ်"
            'ံ' -> "ဲံ်"
            else -> null
        }

        private fun movesBefore(incoming: Char, previous: Char): Boolean = when (incoming) {
            'ျ' -> "ြွှေိီုူဲံ့ါာ".contains(previous)
            'ြ' -> "ွှေိီုူဲံ့ါာ".contains(previous)
            'ွ' -> "ှေိီုူဲံ့ါာ".contains(previous)
            'ှ' -> "ေိီုူဲံ့ါာ်".contains(previous)
            'ိ', 'ီ' -> "ုူံ့".contains(previous)
            'ု', 'ူ' -> "ဲံ့".contains(previous)
            'ဲ', 'ံ' -> previous == '့'
            '့' -> previous == '်'
            '်' -> "ျြွေုူ".contains(previous)
            else -> false
        }
    }
}
