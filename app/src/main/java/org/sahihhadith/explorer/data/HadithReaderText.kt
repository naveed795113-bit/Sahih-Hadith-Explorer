package org.sahihhadith.explorer.data

/**
 * Reader output is deliberately transliteration-only:
 * Arabic original, Hinglish transliteration, and whether the transliteration
 * was generated from the Arabic vowel marks.
 */
data class HadithReaderText(
    val arabicOriginal: String,
    val hinglishTransliteration: String?,
    val transliterationGenerated: Boolean
)

fun HadithRecord.readerText(): HadithReaderText = HadithReaderText(
    arabicOriginal = arabicText,
    hinglishTransliteration = hinglishTransliteration?.takeIf { it.isNotBlank() }
        ?: ArabicHinglishTransliterator.transliterate(arabicText).takeIf { it.isNotBlank() },
    transliterationGenerated = hinglishTransliteration.isNullOrBlank()
)
