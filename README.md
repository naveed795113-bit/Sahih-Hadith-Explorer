# Sahih Hadith Explorer

Native Android Hadith research app built with Kotlin and Jetpack Compose. The intended reading model separates Arabic original, Hinglish pronunciation, natural Hinglish meaning, Urdu and English translations, source citations, and attributed scholarly grading.

## Current application foundation
- Topic catalogue with Salah and other major subjects and subtopics.
- Distinct Sahih, Hasan, Da'if and Mawdu grade categories.
- Local repository for topic, grade, collection, Quran-reference and text searches.
- Reader preferences, saved-item foundation and Android build workflow.
- Strict versioned corpus importer at `HadithCorpusImporter.kt`.

## Corpus status
The Android GitHub Actions build now fetches the Unlicense Arabic editions for Sahih al-Bukhari and Sahih Muslim and bundles the generated JSON as an offline asset. This is an Arabic-source baseline, not a claim that every Sahih narration across every collection has been included. Source-provided grading is retained when present; missing grading stays Unverified. No natural Hinglish meaning is invented. If a record has no approved pronunciation transliteration, the reader shows a clearly labelled mechanical Arabic-to-Roman reading aid and warns that it is not a scholarly recitation guide. Topic classification and source-by-source completeness review remain outstanding.

## Corpus import format (schema version 1)
A JSON file is imported as a root object with `schema_version: 1`, a non-empty `dataset_id`, and a `records` array. A syntactically valid empty starter file is provided at `docs/hadith-corpus-template.json`; replace the dataset ID and populate it only with records whose text, translation and redistribution rights have been checked; any supplied grading must be source-attributed. Each record requires:
- `id`, `arabic_text`, and `source_attribution`. `hinglish_transliteration` (pronunciation in Roman Urdu/Hinglish) is optional when no source-provided pronunciation exists; the reader then generates a visibly labelled mechanical reading aid.
- `collection_name`, `book_name`, and `hadith_number`.
- `translations.hinglish` (optional natural Hinglish meaning) and `translations.hinglish_attribution` (required only when that meaning is supplied). The Arabic pronunciation transliteration is the separate required `hinglish_transliteration` field; it is not a translation.
- Optional `grading_opinions`, each with `grade` and `scholar_or_authority`. Allowed grade values: `SAHIH`, `HASAN`, `DAIF`, `MAWDU`, `UNVERIFIED`. If the source provides no grading, omit the array or leave it empty; the app places that record in **Unverified** and never infers a grade.
- Optional Urdu/English translations and their attribution, topic IDs, source URL, edition, chapter and Quran references.

Each Quran reference uses `surah_number`, `surah_name`, `ayah_start`, optional `ayah_end`, and `relationship` (`DIRECT_QUOTATION` or `RELATED_THEME`). Text is retained as supplied. Invalid records are rejected with an index and reason; duplicate IDs are rejected; natural Hinglish meaning is optional. Source-provided pronunciation is preferred; when absent, the reader can display its explicitly labelled mechanical Arabic-letter rendering, never misrepresenting it as a verified scholar's transliteration. The app's Settings screen imports this JSON from device storage and keeps it offline on that device.

## Source and licensing rules
Every record and translation must retain its own source/credit line. Grade opinions must remain attributed to the named scholar or authority; collection membership alone is not used to infer a grade. Check each upstream source's license before redistributing or bundling its data. The Rasikh public API documents bulk Hadith endpoints, but says Roman Urdu is available only on some endpoints and some translations/content are non-commercial only. Commercial distribution requires permission where the source terms require it. See:
- https://rasikh.ai/roman/docs
- https://rasikh.ai/en/about
- https://rasikh.ai/roman/terms?text=en

## Corpus source audit
See [docs/CORPUS_SOURCE_AUDIT.md](docs/CORPUS_SOURCE_AUDIT.md) for the source-by-source licensing and Hinglish coverage assessment. The current research did not identify a complete redistribution-cleared Arabic-to-Hinglish phonetic corpus. The build therefore uses a public-domain Arabic source baseline and labels generated pronunciation as unverified.

## Build
GitHub Actions runs the Android debug build with Java 17. Open the repository in Android Studio to build and run on a device.

## Technology
Kotlin • Jetpack Compose • Material 3 • Android Gradle Plugin 8.7.3
