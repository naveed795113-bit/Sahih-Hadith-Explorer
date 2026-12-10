package org.sahihhadith.explorer.data

enum class HadithGrade {
    SAHIH, HASAN, DAIF, MAWDU, UNVERIFIED
}

data class TranslationSet(
    val urdu: String? = null,
    val hinglish: String? = null,
    val english: String? = null,
    val urduAttribution: String? = null,
    val hinglishAttribution: String? = null,
    val englishAttribution: String? = null
)

data class QuranReference(
    val surahNumber: Int,
    val surahName: String,
    val ayahStart: Int,
    val ayahEnd: Int = ayahStart,
    val relationship: ReferenceRelationship,
    val arabicText: String? = null,
    val translations: TranslationSet = TranslationSet()
) {
    init {
        require(surahNumber in 1..114)
        require(ayahStart > 0 && ayahEnd >= ayahStart)
    }
}

enum class ReferenceRelationship {
    DIRECT_QUOTATION,
    RELATED_THEME
}

data class GradingOpinion(
    val grade: HadithGrade,
    val scholarOrAuthority: String,
    val explanation: String? = null
)

data class HadithRecord(
    val id: String,
    val arabicText: String,
    val hinglishTransliteration: String? = null,
    val translations: TranslationSet = TranslationSet(),
    val collectionName: String,
    val bookName: String,
    val hadithNumber: String,
    val chapterName: String? = null,
    val topics: List<String> = emptyList(),
    val gradingOpinions: List<GradingOpinion>,
    val quranReferences: List<QuranReference> = emptyList(),
    val sourceUrl: String? = null,
    val textEdition: String? = null,
    val sourceAttribution: String? = null
) {
    init {
        require(id.isNotBlank())
        require(arabicText.isNotBlank())
        require(collectionName.isNotBlank() && bookName.isNotBlank() && hadithNumber.isNotBlank())
    }

    /** A record matches a grade only when an attributed grading supports it. */
    fun hasGrade(grade: HadithGrade): Boolean = when (grade) {
        HadithGrade.UNVERIFIED -> gradingOpinions.isEmpty() || gradingOpinions.any { it.grade == HadithGrade.UNVERIFIED }
        else -> gradingOpinions.any { it.grade == grade }
    }
}
