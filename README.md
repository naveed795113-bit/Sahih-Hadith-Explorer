# Sahih Hadith Explorer

An offline-first Android app for researching Hadith by topic and collection, with separate Sahih, Hasan, Da'if and Mawdu sections.

## Planned capabilities
- Topic-wise discovery and collection/book/chapter browsing.
- Arabic source, Hinglish transliteration, Urdu, Hinglish and English translations.
- Source, book name, Hadith number, grading authority and grading notes.
- Quran section with verified Surah/Ayah references.
- Search, bookmarks and offline reading.

## Data integrity
No invented or unverified narrations are shipped. Every narration must retain its source and grading provenance. Scholarly grading differences are attributed rather than silently resolved. Quranic references are labelled as direct quotations or related references.

The initial commit establishes the Android app foundation. A comprehensive multilingual corpus must be imported from licensed, authoritative datasets before the library can be described as complete.

## Build
Open in Android Studio, sync Gradle, then select Build > Build Bundle(s) / APK(s) > Build APK(s).

## Stack
Kotlin, Jetpack Compose, Material 3 and Navigation Compose.