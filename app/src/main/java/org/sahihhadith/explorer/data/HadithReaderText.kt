package org.sahihhadith.explorer.data

/**
 * Reader text policy:
 * - The primary Roman-script text is Hinglish transliteration of the Arabic matn.
 * - Natural-language meanings are separate metadata and are not substituted for transliteration.
 * - When no source transliteration exists, the reader uses a clearly labelled mechanical fallback.
 */
data class HadithReaderText(
    val arabicOriginal: String,
    val hinglishMeaning: String?,
    val urduMeaning: String?,
    val englishMeaning: String?,
    val arabicPronunciationGuide: String?,
    val pronunciationGenerated: Boolean
)

fun HadithRecord.readerText(): HadithReaderText = HadithReaderText(
    arabicOriginal = arabicText,
    hinglishMeaning = translations.hinglish?.takeIf { it.isNotBlank() },
    urduMeaning = translations.urdu?.takeIf { it.isNotBlank() },
    englishMeaning = translations.english?.takeIf { it.isNotBlank() },
    arabicPronunciationGuide = hinglishTransliteration?.takeIf { it.isNotBlank() }
        ?: ArabicHinglishTransliterator.transliterate(arabicText).takeIf { it.isNotBlank() },
    pronunciationGenerated = hinglishTransliteration.isNullOrBlank()
)
