package org.sahihhadith.explorer.data

/**
 * Reader text policy:
 * - Hinglish means the meaning/translation written naturally in Roman Urdu/Hindi.
 * - It is not a letter-by-letter Roman rendering of the Arabic original.
 * - Never silently substitute Arabic transliteration when Hinglish meaning is absent.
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
