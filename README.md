# Sahih Hadith Explorer

An Android Hadith research app designed around topic-wise discovery, transparent grading and source references.

## Implemented in the current starter release
- Native Android interface built with Kotlin, Jetpack Compose and Material 3.
- Home screen with distinct Sahih, Hasan, Da'if and Mawdu entry points.
- Topic catalogue with detailed subtopic navigation, including Salah topics such as obligation, prayer times, Wudu, Adhan, congregation, Qiyam, Ruku, Sujud, Tashahhud, Jumu'ah and voluntary prayers.
- Collection catalogue entry points.
- Search screen prepared for Arabic, transliteration, translations, source and topic search.
- Quran references screen prepared for Surah/Ayah-linked references.
- Saved-items screen and local reader preferences for dark mode and font scaling.
- Offline-first repository interface and a strict empty-corpus implementation.
- GitHub Actions workflow to compile a debug APK on pushes and pull requests.

## Data integrity — important
The repository does **not** ship a complete Hadith or Quran corpus yet. Empty states are intentional. No sample narration, grading, Quran verse or translation is fabricated. A production corpus still needs to be imported from appropriately licensed and authoritative datasets, with exact source edition, book, number, text provenance, translations and attributed grading opinions retained. Disputed scholarly gradings must remain visible.

The app must not be described as a complete Hadith encyclopedia until that data import, validation and review are finished.

## Build
The GitHub Actions workflow runs `gradle assembleDebug` with Gradle 8.9 and Java 17, then publishes the debug APK as a workflow artifact when the build succeeds. You can also open the project in Android Studio and run the app on an Android device or emulator.

## Technology
Kotlin • Jetpack Compose • Material 3 • Android Gradle Plugin 8.7.3
