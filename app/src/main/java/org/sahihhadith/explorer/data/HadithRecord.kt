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

/** Source-provided phonetic renderings of the Arabic matn, kept distinct from meanings. */
data class TransliterationSet(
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
    val transliterations: TransliterationSet = TransliterationSet(),
    val translations: TranslationSet = TranslationSet(),
    val collectionName: String,
    val bookName: String,
    val hadithNumber: String,
    val arabicNumber: String? = null,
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

    /** Collection-level Sahih classification is kept distinct from individual scholar opinions. */
    fun isSahihCollectionEntry(): Boolean =
        (collectionName.equals("Sahih al-Bukhari", true) || collectionName.equals("Sahih Muslim", true)) &&
            !bookName.equals("Introduction", true) && gradingOpinions.isEmpty()

    fun hasGrade(grade: HadithGrade): Boolean {
        // The introductory material in the two Sahih collections is not part
        // of the Prophetic Hadith corpus and must never enter the Sahih list.
        val canonicalIntroduction =
            (collectionName.equals("Sahih al-Bukhari", true) ||
                collectionName.equals("Sahih Muslim", true)) &&
                bookName.equals("Introduction", true)
        if (canonicalIntroduction && grade == HadithGrade.SAHIH) return false
        return when (grade) {
            HadithGrade.SAHIH ->
                gradingOpinions.any { it.grade == HadithGrade.SAHIH } || isSahihCollectionEntry()
            HadithGrade.UNVERIFIED ->
                (gradingOpinions.isEmpty() && !isSahihCollectionEntry()) ||
                    gradingOpinions.any { it.grade == HadithGrade.UNVERIFIED }
            else -> gradingOpinions.any { it.grade == grade }
        }
    }
}
