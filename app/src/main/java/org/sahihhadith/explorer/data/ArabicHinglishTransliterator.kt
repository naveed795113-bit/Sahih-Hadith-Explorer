package org.sahihhadith.explorer.data

/**
 * Offline Arabic-script reading aid for records whose source does not provide
 * an approved Roman transliteration. This is a mechanical letter/harakat
 * rendering, not a scholarly tajwid or recitation guide.
 */
object ArabicHinglishTransliterator {
    private val letters = mapOf(
        'ء' to "'", 'آ' to "aa", 'أ' to "'", 'ؤ' to "'", 'إ' to "'", 'ئ' to "'",
        'ا' to "a", 'ب' to "b", 'ت' to "t", 'ث' to "th", 'ج' to "j",
        'ح' to "h", 'خ' to "kh", 'د' to "d", 'ذ' to "z", 'ر' to "r",
        'ز' to "z", 'س' to "s", 'ش' to "sh", 'ص' to "s", 'ض' to "z",
        'ط' to "t", 'ظ' to "z", 'ع' to "'", 'غ' to "gh", 'ف' to "f",
        'ق' to "q", 'ك' to "k", 'ل' to "l", 'م' to "m", 'ن' to "n",
        'ه' to "h", 'و' to "w", 'ى' to "a", 'ي' to "y", 'ة' to "h",
        'پ' to "p", 'چ' to "ch", 'ژ' to "zh", 'گ' to "g"
    )

    private const val FATHA = '\u064E'
    private const val DAMMA = '\u064F'
    private const val KASRA = '\u0650'
    private const val FATHATAN = '\u064B'
    private const val DAMMATAN = '\u064C'
    private const val KASRATAN = '\u064D'
    private const val SHADDA = '\u0651'
    private const val SUKUN = '\u0652'

    fun transliterate(arabic: String): String {
        val out = StringBuilder()
        var previousBase: Char? = null
        var previousWasLongVowel = false
        var index = 0
        while (index < arabic.length) {
            val ch = arabic[index]
            when {
                ch == SHADDA -> {
                    val base = previousBase
                    if (base != null) out.append(letters[base] ?: "")
                }
                ch == FATHA -> { if (!previousWasLongVowel) out.append('a') }
                ch == DAMMA -> { if (!previousWasLongVowel) out.append('u') }
                ch == KASRA -> { if (!previousWasLongVowel) out.append('i') }
                ch == FATHATAN -> out.append("an")
                ch == DAMMATAN -> out.append("un")
                ch == KASRATAN -> out.append("in")
                ch == SUKUN || ch == '\u0640' || ch in '\u0640'..'\u065F' -> Unit
                ch == 'ا' && previousBase != null -> out.append('a')
                ch == 'و' && previousBase != null && (index + 1 >= arabic.length || arabic[index + 1] !in '\u064B'..'\u0652') -> {
                    out.append('u'); previousWasLongVowel = true
                }
                ch == 'ي' && previousBase != null && (index + 1 >= arabic.length || arabic[index + 1] !in '\u064B'..'\u0652') -> {
                    out.append('i'); previousWasLongVowel = true
                }
                letters.containsKey(ch) -> {
                    out.append(letters.getValue(ch))
                    previousBase = ch
                    previousWasLongVowel = false
                }
                ch.isWhitespace() || ch in "،؛؟.,:()[]{}" -> {
                    out.append(ch)
                    previousBase = null
                    previousWasLongVowel = false
                }
                ch.isDigit() -> out.append(ch)
                else -> out.append(ch)
            }
            index++
        }
        return out.toString().replace(Regex("\\s+"), " ").trim()
    }
}
