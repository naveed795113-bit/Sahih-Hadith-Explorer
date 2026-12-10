package org.sahihhadith.explorer.data

/**
 * Arabic-to-Roman Urdu/Hinglish reading aid.
 * Uses familiar South Asian spellings (aa, ee, oo, kh, gh, sh, ch, q).
 * Arabic without vowel marks does not encode short vowels, so this fallback
 * is an approximation and is not a scholar-reviewed recitation guide.
 */
object ArabicHinglishTransliterator {
    private val consonants = mapOf(
        'ء' to "'", 'أ' to "'", 'إ' to "'", 'ؤ' to "'", 'ئ' to "'",
        'ب' to "b", 'ت' to "t", 'ث' to "s", 'ج' to "j", 'ح' to "h",
        'خ' to "kh", 'د' to "d", 'ذ' to "z", 'ر' to "r", 'ز' to "z",
        'س' to "s", 'ش' to "sh", 'ص' to "s", 'ض' to "z", 'ط' to "t",
        'ظ' to "z", 'ع' to "'", 'غ' to "gh", 'ف' to "f", 'ق' to "q",
        'ك' to "k", 'ل' to "l", 'م' to "m", 'ن' to "n", 'ه' to "h",
        'و' to "w", 'ي' to "y", 'پ' to "p", 'چ' to "ch", 'ژ' to "zh",
        'گ' to "g"
    )

    private const val FATHA = '\u064E'
    private const val DAMMA = '\u064F'
    private const val KASRA = '\u0650'
    private const val FATHATAN = '\u064B'
    private const val DAMMATAN = '\u064C'
    private const val KASRATAN = '\u064D'
    private const val SHADDA = '\u0651'
    private const val SUKUN = '\u0652'
    private const val DAGGER_ALIF = '\u0670'

    fun transliterate(arabic: String): String {
        val out = StringBuilder(arabic.length * 2)
        var previousVowel: Char? = null
        var previousWasFathatan = false
        var lastConsonant = ""

        fun appendLongVowel(value: String, shortVowel: Char) {
            if (previousVowel == shortVowel && out.isNotEmpty()) out.setLength(out.length - 1)
            out.append(value)
            previousVowel = null
            previousWasFathatan = false
        }

        for (index in arabic.indices) {
            val ch = arabic[index]
            when (ch) {
                FATHA -> { out.append('a'); previousVowel = FATHA; previousWasFathatan = false }
                DAMMA -> { out.append('u'); previousVowel = DAMMA; previousWasFathatan = false }
                KASRA -> { out.append('i'); previousVowel = KASRA; previousWasFathatan = false }
                FATHATAN -> { out.append("an"); previousVowel = null; previousWasFathatan = true }
                DAMMATAN -> { out.append("un"); previousVowel = null; previousWasFathatan = false }
                KASRATAN -> { out.append("in"); previousVowel = null; previousWasFathatan = false }
                SHADDA -> if (lastConsonant.isNotEmpty()) out.append(lastConsonant)
                SUKUN, '\u0640' -> Unit
                DAGGER_ALIF -> appendLongVowel("aa", FATHA)
                'ا', 'آ', 'ٱ' -> {
                    if (ch == 'آ' || ch == 'ٱ' || previousVowel == FATHA) {
                        if (!previousWasFathatan) appendLongVowel("aa", FATHA)
                    } else if (previousVowel == null && out.isEmpty()) out.append('a')
                    else if (!previousWasFathatan) out.append('a')
                    previousVowel = null
                    previousWasFathatan = false
                    lastConsonant = ""
                }
                'و' -> {
                    if (previousVowel == DAMMA) appendLongVowel("oo", DAMMA)
                    else { out.append('w'); previousVowel = null; previousWasFathatan = false; lastConsonant = "w" }
                }
                'ي', 'ى' -> {
                    if (ch == 'ى') { out.append('a'); previousVowel = null }
                    else if (previousVowel == KASRA) appendLongVowel("ee", KASRA)
                    else { out.append('y'); previousVowel = null; lastConsonant = "y" }
                    previousWasFathatan = false
                }
                'ة' -> {
                    val isWordEnd = index == arabic.lastIndex || arabic[index + 1].isWhitespace() ||
                        arabic[index + 1] in "،؛؟.,:()[]{}"
                    out.append(if (isWordEnd) "ah" else "t")
                    previousVowel = null
                    previousWasFathatan = false
                    lastConsonant = if (isWordEnd) "h" else "t"
                }
                else -> {
                    val mapped = consonants[ch]
                    when {
                        mapped != null -> {
                            out.append(mapped)
                            lastConsonant = mapped
                            previousVowel = null
                            previousWasFathatan = false
                        }
                        ch.isWhitespace() || ch in "،؛؟.,:()[]{}" -> {
                            out.append(ch)
                            previousVowel = null
                            previousWasFathatan = false
                            lastConsonant = ""
                        }
                        ch.isDigit() -> out.append(ch)
                        ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' ||
                            ch in '\u08A0'..'\u08FF' || ch in '\u0640'..'\u065F' -> Unit
                        else -> out.append(ch)
                    }
                }
            }
        }
        return out.toString().replace(Regex("\\s+"), " ").trim()
    }
}
