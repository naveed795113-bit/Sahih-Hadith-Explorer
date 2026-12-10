# Sahih Hadith Explorer

Native Android Hadith research app built with Kotlin and Jetpack Compose. The reader has separate display slots for the Arabic original, Urdu-script transliteration, Hinglish/Roman Urdu transliteration, English/academic transliteration, and Urdu, Hinglish and English meanings/translations. Every supplied translation and transliteration carries its own source attribution. Missing source text is explicitly marked unavailable; the app does not fabricate religious text.

## Current application foundation
- Topic catalogue with Salah and other major subjects and subtopics.
- Distinct Sahih, Hasan, Da'if and Mawdu grade categories.
- Local repository for topic, grade, collection, Quran-reference and text searches.
- Multilingual reader UI with distinct transliteration and translation sections, per-language source attribution, explicit missing-content states, reader preferences, saved items and Android build workflow.
- Strict versioned corpus importer at `HadithCorpusImporter.kt`.

## Corpus status
The Android GitHub Actions build fetches the Unlicense Arabic editions for Sahih al-Bukhari, Sahih Muslim, Sunan Abi Dawud, Jami' at-Tirmidhi, Sunan an-Nasa'i, Sunan Ibn Majah and Muwatta Malik, then bundles the generated JSON as an offline asset. Bukhari and Muslim are placed in Sahih by their canonical collection classification; the four Sunan books and Muwatta Malik use only explicit upstream grading observations, and records without a supplied grade remain Unverified. Composite source wording is retained; Mawquf, Maqtu, Mursal and Shadh reports are not promoted to Sahih. The seven-collection import is not a claim that every Sahih narration in every Hadith collection has been included. The reader displays separate Arabic original, Urdu-script/Hinglish/English transliteration slots and Urdu/Hinglish/English translation slots. The seven-collection importer currently supplies Arabic text only; therefore the other language slots correctly show unavailable states until rights-cleared, attributed source editions are imported. If source-provided Hinglish pronunciation is absent, a generated Arabic-to-Roman transliteration is shown as an unverified mechanical reading aid, never as a verified transliteration or translation. Topic tagging is based on source book/chapter headings and still requires a source-by-source review.

### Verified corpus snapshot
The clean CI corpus contains **35,905 records**: Bukhari 7,564; Muslim 7,344; Abu Dawud 5,261; Tirmidhi 3,911; Nasa'i 5,667; Ibn Majah 4,330; and Muwatta Malik 1,828. **20,307** records have named subject-topic tags; the remaining **15,598** are grouped under **Other source chapters** by their original heading. Topic pages display Sahih narrations only; Hasan, Da'if, Mawdu and Unverified records remain in their separate grading sections. **30,266** records have at least one Sahih grading opinion. Grade sections may overlap when authorities differ: 6,755 Hasan, 5,132 Da'if, 67 Mawdu and 1,214 Unverified records (including 44 with no grading opinions). These are record counts, not grading-opinion counts. Source rows containing Unicode replacement/object markers are excluded rather than showing corrupted Arabic.


## Corpus import format (schema version 1)
A JSON file is imported as a root object with `schema_version: 1`, a non-empty `dataset_id`, and a `records` array. A syntactically valid empty starter file is provided at `docs/hadith-corpus-template.json`; replace the dataset ID and populate it only with records whose text, translation and redistribution rights have been checked; any supplied grading must be source-attributed. Each record requires:
- `id`, `arabic_text`, and `source_attribution`. `hinglish_transliteration` (pronunciation in Roman Urdu/Hinglish) is optional when no source-provided pronunciation exists; the reader then generates a visibly labelled mechanical reading aid.
- `collection_name`, `book_name`, and `hadith_number`; optional `arabic_number` preserves a collection's alternate source numbering.
- `translations.hinglish` (optional natural Hinglish meaning) and `translations.hinglish_attribution` (required only when that meaning is supplied). The Arabic pronunciation transliteration is the separate optional `hinglish_transliteration` field; it is not a translation.
- Optional `grading_opinions`, each with `grade` and `scholar_or_authority`. Allowed grade values: `SAHIH`, `HASAN`, `DAIF`, `MAWDU`, `UNVERIFIED`. If the source provides no grading, omit the array or leave it empty; the app places that record in **Unverified** and never infers a grade.
- Optional Urdu/English translations and their attribution, topic IDs, source URL, edition, chapter and Quran references.

Each Quran reference uses `surah_number`, `surah_name`, `ayah_start`, optional `ayah_end`, and `relationship` (`DIRECT_QUOTATION` or `RELATED_THEME`). Text is retained as supplied. Invalid records are rejected with an index and reason; duplicate IDs are rejected; natural Hinglish meaning is optional. Source-provided pronunciation is preferred; when absent, the reader can display its explicitly labelled mechanical Arabic-letter rendering, never misrepresenting it as a verified scholar's transliteration. The app's Settings screen imports this JSON from device storage and keeps it offline on that device.

## Source and licensing rules
Every record and translation must retain its own source/credit line. Grade opinions must remain attributed to the named scholar or authority; collection membership alone is not used to infer a grade. Check each upstream source's license before redistributing or bundling its data. The Rasikh public API documents bulk Hadith endpoints, but says Roman Urdu is available only on some endpoints and some translations/content are non-commercial only. Commercial distribution requires permission where the source terms require it. See:
- https://rasikh.ai/roman/docs
- https://rasikh.ai/en/about
- https://rasikh.ai/roman/terms?text=en

## Corpus source audit
See [docs/CORPUS_SOURCE_AUDIT.md](docs/CORPUS_SOURCE_AUDIT.md) for the source-by-source licensing and Hinglish coverage assessment. The current research did not identify a complete redistribution-cleared Arabic-to-Hinglish phonetic corpus. The build therefore uses public-domain Arabic source texts and labels generated pronunciation as unverified.

## Build
GitHub Actions builds both debug and installable release APK variants with Java 17, verifies their signatures and bundled corpus. An Android emulator startup/topic-navigation smoke test is available when the workflow is manually dispatched. The CI release APK is signed with the Android debug key for device testing only; configure a private production keystore before publishing to Google Play. Open the repository in Android Studio to build and run on a device.

## Technology
Kotlin • Jetpack Compose • Material 3 • Android Gradle Plugin 8.7.3
