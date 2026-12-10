package org.sahihhadith.explorer.data

/**
 * Offline-first boundary for the verified corpus.
 * The starter repository intentionally returns no records until a licensed,
 * provenance-preserving dataset is imported. UI must never invent sample narrations.
 */
interface HadithRepository {
    suspend fun search(query: String): List<HadithRecord>
    suspend fun byTopic(topicId: String, subtopic: String? = null): List<HadithRecord>
    suspend fun byGrade(grade: HadithGrade): List<HadithRecord>
    suspend fun byCollection(collection: String): List<HadithRecord>
    suspend fun allQuranReferences(): List<QuranReference>
}

class EmptyHadithRepository : HadithRepository {
    override suspend fun search(query: String) = emptyList<HadithRecord>()
    override suspend fun byTopic(topicId: String, subtopic: String?) = emptyList<HadithRecord>()
    override suspend fun byGrade(grade: HadithGrade) = emptyList<HadithRecord>()
    override suspend fun byCollection(collection: String) = emptyList<HadithRecord>()
    override suspend fun allQuranReferences() = emptyList<QuranReference>()
}
