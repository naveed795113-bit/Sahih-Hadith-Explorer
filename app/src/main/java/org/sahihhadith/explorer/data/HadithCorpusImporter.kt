package org.sahihhadith.explorer.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Imports the app's versioned, provenance-preserving corpus format.
 *
 * Strict by design: records without Arabic, item-level source credit,
 * collection/book/number, or a translations object are rejected. Natural
 * Hinglish meaning and source-provided pronunciation are optional; missing
 * grades remain Unverified and are never silently completed or guessed.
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
        val pronunciation = item.optStringOrNull("hinglish_transliteration")
        val sourceCredit = item.requiredString("source_attribution")
        val translationsJson = item.optJSONObject("translations")
            ?: throw IllegalArgumentException("translations object is required.")
        val hinglishMeaning = translationsJson.optStringOrNull("hinglish")
        val hinglishCredit = translationsJson.optStringOrNull("hinglish_attribution")
        require(hinglishMeaning == null || !hinglishMeaning.equals(pronunciation, ignoreCase = true)) {
            "translations.hinglish must be a natural Hinglish meaning, not a copy of Arabic pronunciation."
        }
        require(hinglishMeaning == null || hinglishCredit != null) {
            "translations.hinglish_attribution is required when a natural Hinglish meaning is supplied."
        }
        // Missing/empty grading is valid source data, but it is never treated as Sahih.
        // Such records are placed in the app's explicit Unverified section.
        val gradingJson = item.optJSONArray("grading_opinions") ?: JSONArray()
        val gradings = (0 until gradingJson.length()).map { index ->
            val opinion = gradingJson.getJSONObject(index)
            GradingOpinion(
                grade = HadithGrade.valueOf(opinion.requiredString("grade").uppercase()),
                scholarOrAuthority = opinion.requiredString("scholar_or_authority"),
                explanation = opinion.optStringOrNull("explanation")
            )
        }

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
            val surahNumber = ref.getInt("surah_number")
            val ayahStart = ref.getInt("ayah_start")
            val ayahEnd = ref.optInt("ayah_end", ayahStart)
            require(surahNumber in 1..114) { "quran_references[$index]: surah_number must be 1..114." }
            require(ayahStart > 0 && ayahEnd >= ayahStart) { "quran_references[$index]: invalid ayah range." }
            require(ayahEnd <= surahAyahCounts[surahNumber - 1]) { "quran_references[$index]: ayah exceeds the surah length." }
            QuranReference(
                surahNumber = surahNumber,
                surahName = ref.requiredString("surah_name"),
                ayahStart = ayahStart,
                ayahEnd = ayahEnd,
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

    // Canonical ayah counts in Quran surah order; catches invalid references at import time.
    private val surahAyahCounts = intArrayOf(
        7,286,200,176,120,165,206,75,129,109,123,111,43,52,99,128,111,110,98,135,
        112,78,118,64,77,227,93,88,69,60,34,30,73,54,45,83,182,88,75,85,54,53,
        89,59,37,35,38,29,18,45,60,49,62,55,78,96,29,22,24,13,14,11,11,18,12,
        12,30,52,52,44,28,28,20,56,40,31,50,40,46,42,29,19,36,25,22,17,19,26,
        30,20,15,21,11,8,8,19,5,8,8,11,11,8,3,9,5,4,7,3,6,3,5,4,5,6
    )

    private fun JSONObject.requiredString(key: String): String =
        optString(key).trim().also { require(it.isNotEmpty()) { "$key is required." } }

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (isNull(key)) null else optString(key).trim().takeIf { it.isNotEmpty() }
}
