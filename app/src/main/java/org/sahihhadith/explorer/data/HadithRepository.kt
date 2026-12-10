package org.sahihhadith.explorer.data

/**
 * Offline-first boundary for the verified corpus.
 * Every query is local so search and topic browsing continue to work offline.
 */
interface HadithRepository {
    suspend fun search(query: String): List<HadithRecord>
    suspend fun byTopic(topicId: String, subtopic: String? = null): List<HadithRecord>
    suspend fun byGrade(grade: HadithGrade): List<HadithRecord>
    suspend fun byCollection(collection: String): List<HadithRecord>
    suspend fun allQuranReferences(): List<QuranReference>
    suspend fun all(): List<HadithRecord>
}

/**
 * Validates provenance before a record enters the reader. It deliberately does
 * not infer a grade from a collection name: a Sahih collection may contain
 * chapter headings or repeated/variant reports and external grades are opinions.
 */
class LocalHadithRepository(records: List<HadithRecord> = emptyList()) : HadithRepository {
    private val records: List<HadithRecord> = records.filter { record ->
        record.id.isNotBlank() &&
            record.arabicText.isNotBlank() &&
            record.collectionName.isNotBlank() &&
            record.bookName.isNotBlank() &&
            record.hadithNumber.isNotBlank()
    }

    override suspend fun search(query: String): List<HadithRecord> {
        if (query.isBlank()) return emptyList()
        val needle = query.trim()
        return records.filter { record ->
            searchableText(record).contains(needle, ignoreCase = true)
        }
    }

    override suspend fun byTopic(topicId: String, subtopic: String?): List<HadithRecord> =
        records.filter { record ->
            val topicMatch = record.topics.any { it.equals(topicId, true) }
            if (subtopic.isNullOrBlank()) topicMatch
            else {
                val requested = subtopic.lowercase().split(Regex("[^a-z0-9]+"))
                    .filter { it.length > 2 && it !in setOf("the", "and", "for", "with", "from", "prayer", "book") }
                val chapter = listOfNotNull(record.chapterName, record.bookName)
                    .joinToString(" ").lowercase()
                val chapterMatch = requested.any { chapter.contains(it) }
                topicMatch && (chapterMatch || record.topics.any { it.equals(subtopic, true) })
            }
        }

    override suspend fun byGrade(grade: HadithGrade): List<HadithRecord> =
        records.filter { it.hasGrade(grade) }

    override suspend fun byCollection(collection: String): List<HadithRecord> =
        records.filter { it.collectionName.equals(collection, true) }

    override suspend fun allQuranReferences(): List<QuranReference> =
        records.flatMap { it.quranReferences }.distinct()

    override suspend fun all(): List<HadithRecord> = records

    private fun searchableText(record: HadithRecord): String = listOfNotNull(
        record.id,
        record.arabicText,
        record.hinglishTransliteration ?: ArabicHinglishTransliterator.transliterate(record.arabicText),
        record.translations.urdu,
        record.translations.hinglish,
        record.translations.english,
        record.collectionName,
        record.bookName,
        record.hadithNumber,
        record.chapterName,
        record.topics.joinToString(" "),
        record.gradingOpinions.joinToString(" ") { opinion ->
            listOfNotNull(opinion.grade.name, opinion.scholarOrAuthority, opinion.explanation)
                .joinToString(" ")
        },
        record.quranReferences.joinToString(" ") { ref ->
            "${ref.surahName} ${ref.surahNumber}:${ref.ayahStart}-${ref.ayahEnd}"
        }
    ).joinToString(" ")
}

/** Empty state used until a licensed corpus has actually been imported. */
class EmptyHadithRepository : HadithRepository {
    override suspend fun search(query: String) = emptyList<HadithRecord>()
    override suspend fun byTopic(topicId: String, subtopic: String?) = emptyList<HadithRecord>()
    override suspend fun byGrade(grade: HadithGrade) = emptyList<HadithRecord>()
    override suspend fun byCollection(collection: String) = emptyList<HadithRecord>()
    override suspend fun allQuranReferences() = emptyList<QuranReference>()
    override suspend fun all() = emptyList<HadithRecord>()
}
