package org.sahihhadith.explorer.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Imports the app's versioned, provenance-preserving corpus format.
 *
 * Strict by design: records without Arabic, natural Roman-Urdu/Hinglish
 * pronunciation, a Hinglish meaning, item-level source credit, or an
 * attributed grade are rejected rather than silently completed or guessed.
 */
object HadithCorpusImporter {
    data class ImportResult(
        val records: List<HadithRecord>,
        val rejected: List<String>,
        val datasetId: String
    )

    fun parse(json: String): ImportResult {
        val root = JSONObject(json)
        require(root.optInt("schema_version") == 1) { "Unsupported corpus schema_version." }
        val datasetId = root.optString("dataset_id").trim()
        require(datasetId.isNotEmpty()) { "dataset_id is required." }
        val input = root.optJSONArray("records")
            ?: throw IllegalArgumentException("records array is required.")
        val accepted = mutableListOf<HadithRecord>()
        val rejected = mutableListOf<String>()

        for (index in 0 until input.length()) {
            val item = input.optJSONObject(index)
            if (item == null) {
                rejected += "records[$index]: not an object"
                continue
            }
            try {
                accepted += parseRecord(item)
            } catch (error: Exception) {
                rejected += "records[$index] (${item.optString("id", "unknown")}): ${error.message ?: "invalid record"}"
            }
        }
        val unique = mutableListOf<HadithRecord>()
        val seenIds = mutableSetOf<String>()
        accepted.forEach { record ->
            if (seenIds.add(record.id)) unique += record
            else rejected += "duplicate id: " + record.id + " — duplicate record rejected"
        }
        return ImportResult(unique, rejected, datasetId)
    }

    private fun parseRecord(item: JSONObject): HadithRecord {
        val id = item.requiredString("id")
        val arabic = item.requiredString("arabic_text")
        val pronunciation = item.requiredString("hinglish_transliteration")
        val sourceCredit = item.requiredString("source_attribution")
        val translationsJson = item.optJSONObject("translations")
            ?: throw IllegalArgumentException("translations object is required.")
        val hinglishMeaning = translationsJson.requiredString("hinglish")
        val hinglishCredit = translationsJson.requiredString("hinglish_attribution")
        require(!hinglishMeaning.equals(pronunciation, ignoreCase = true)) {
            "translations.hinglish must be a natural Hinglish meaning, not a copy of Arabic pronunciation."
        }
        val gradingJson = item.optJSONArray("grading_opinions")
            ?: throw IllegalArgumentException("grading_opinions array is required.")
        val gradings = (0 until gradingJson.length()).map { index ->
            val opinion = gradingJson.getJSONObject(index)
            GradingOpinion(
                grade = HadithGrade.valueOf(opinion.requiredString("grade").uppercase()),
                scholarOrAuthority = opinion.requiredString("scholar_or_authority"),
                explanation = opinion.optStringOrNull("explanation")
            )
        }
        require(gradings.isNotEmpty()) { "at least one attributed grading is required" }

        val topicsArray = item.optJSONArray("topics") ?: JSONArray()
        val topics = (0 until topicsArray.length()).map { topicsArray.getString(it) }

        return HadithRecord(
            id = id,
            arabicText = arabic,
            hinglishTransliteration = pronunciation,
            translations = TranslationSet(
                urdu = translationsJson.optStringOrNull("urdu"),
                hinglish = hinglishMeaning,
                english = translationsJson.optStringOrNull("english"),
                urduAttribution = translationsJson.optStringOrNull("urdu_attribution"),
                hinglishAttribution = hinglishCredit,
                englishAttribution = translationsJson.optStringOrNull("english_attribution")
            ),
            collectionName = item.requiredString("collection_name"),
            bookName = item.requiredString("book_name"),
            hadithNumber = item.requiredString("hadith_number"),
            chapterName = item.optStringOrNull("chapter_name"),
            topics = topics,
            gradingOpinions = gradings,
            quranReferences = parseQuranReferences(item.optJSONArray("quran_references")),
            sourceUrl = item.optStringOrNull("source_url"),
            textEdition = item.optStringOrNull("text_edition"),
            sourceAttribution = sourceCredit
        )
    }

    private fun parseQuranReferences(array: JSONArray?): List<QuranReference> {
        if (array == null) return emptyList()
        return (0 until array.length()).map { index ->
            val ref = array.getJSONObject(index)
            QuranReference(
                surahNumber = ref.getInt("surah_number"),
                surahName = ref.requiredString("surah_name"),
                ayahStart = ref.getInt("ayah_start"),
                ayahEnd = ref.optInt("ayah_end", ref.getInt("ayah_start")),
                relationship = ReferenceRelationship.valueOf(ref.requiredString("relationship").uppercase()),
                arabicText = ref.optStringOrNull("arabic_text"),
                translations = TranslationSet(
                    urdu = ref.optStringOrNull("urdu"),
                    hinglish = ref.optStringOrNull("hinglish"),
                    english = ref.optStringOrNull("english"),
                    urduAttribution = ref.optStringOrNull("urdu_attribution"),
                    hinglishAttribution = ref.optStringOrNull("hinglish_attribution"),
                    englishAttribution = ref.optStringOrNull("english_attribution")
                )
            )
        }
    }

    private fun JSONObject.requiredString(key: String): String =
        optString(key).trim().also { require(it.isNotEmpty()) { "$key is required." } }

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (isNull(key)) null else optString(key).trim().takeIf { it.isNotEmpty() }
}
