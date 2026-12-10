package org.sahihhadith.explorer.data

/**
 * Reader separates phonetic transliteration from translation/meaning.
 * Source-provided text is never silently replaced with an invented translation.
 */
data class HadithReaderText(
    val arabicOriginal: String,
    val urduTransliteration: String?,
    val hinglishTransliteration: String?,
    val englishTransliteration: String?,
    val hinglishTransliterationGenerated: Boolean
)

fun HadithRecord.readerText(): HadithReaderText {
    val sourceHinglish = transliterations.hinglish
        ?: hinglishTransliteration?.takeIf { it.isNotBlank() }
    return HadithReaderText(
        arabicOriginal = arabicText,
        urduTransliteration = transliterations.urdu,
        hinglishTransliteration = sourceHinglish?.takeIf { it.isNotBlank() }
            ?: ArabicHinglishTransliterator.transliterate(arabicText).takeIf { it.isNotBlank() },
        englishTransliteration = transliterations.english,
        hinglishTransliterationGenerated = sourceHinglish.isNullOrBlank()
    )
}
