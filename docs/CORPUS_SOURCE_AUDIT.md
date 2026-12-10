# Hadith corpus source audit

Audit date: 2026-12-10

## Decision

Do not bundle a purportedly complete multilingual corpus until each text edition, translation, grading record, and database layer has a documented redistribution basis. A public API being free to call is not, by itself, proof that all returned text can be repackaged in an offline APK.

## Potential Arabic-text sources

### fawazahmed0/hadith-api

- The Unlicense is stated for the dataset repository; the classical Arabic text is described as public-domain source text.
- It can provide a useful Arabic-text starting point for several major collections.
- It does not supply the required natural Hinglish meanings or a complete Hinglish pronunciation layer.
- Do not assume that third-party English translations or extra metadata in mirrors inherit the Arabic text's status.
- Reference: https://github.com/fawazahmed0/hadith-api

### sahih-al-bukhari.com API

- Its source notes identify the Arabic dataset used and explicitly exclude some records where licensing or provenance is not clear.
- Its page says the English translations are copyrighted publications and not included in its API.
- Its numbering, book/chapter structure, grade labels, topic tags, and search metadata are separately protected; do not copy those metadata fields into this app without permission.
- Reference: https://sahih-al-bukhari.com/api/

### i-muslim downloads

- Its download page distinguishes classical public-domain Arabic from translations authored by i-muslim under CC0 and upstream mirrored translations that are metadata-only.
- Only the CC0-authored translation text is identified as redistributable there; mirrored proprietary translations must not be copied.
- The published counts show that the authored CC0 subset is not a complete translation of Bukhari or Muslim.
- Reference: https://i-muslim.com/ur/downloads

## Bundled Arabic baseline added to this repository

The build runs `scripts/build_arabic_corpus.py` before Gradle. It skips source rows with empty Arabic text/number and rows containing Unicode replacement/object markers rather than packaging visibly corrupted Arabic; the current clean snapshot excludes 77 such records. The script fetches the Arabic edition JSON files for Sahih al-Bukhari, Sahih Muslim, Sunan Abi Dawud, Jami' at-Tirmidhi, Sunan an-Nasa'i, Sunan Ibn Majah and Muwatta Malik from the v1 releases of `fawazahmed0/hadith-api`, maps Arabic text, collection/book/number and any upstream grading observations into the app schema, and bundles the resulting file under Android assets. The upstream project identifies the data as Unlicense; the script retains source attribution and does not add translations, source pronunciation text or guessed grades. Bukhari and Muslim receive an explicitly labelled collection-level Sahih classification; the four Sunan collections rely only on explicit item-level upstream grading observations. Any missing grade remains Unverified.

The reader's Arabic-to-Roman output is a mechanical fallback, not a source-provided or scholarly-verified pronunciation. It is explicitly labelled in the UI. This expands offline access to seven major Arabic source collections but does not satisfy the requirement for a complete, human-reviewed Hinglish pronunciation layer or fully reviewed topic tags. The build log reports the generated record count; the generated file is not committed as a second copy.

References:
- Dataset repository: https://github.com/fawazahmed0/hadith-api
- Unlicense: https://github.com/fawazahmed0/hadith-api/blob/1/LICENSE

## Rasikh API — confirmed limited-use path

The Rasikh API terms dated 2026-11-30 state:
- The API is free for educational and non-commercial use.
- A free app with no ads, subscriptions, in-app purchases or paid features qualifies as non-commercial under those terms.
- Whole-book bulk downloads are explicitly allowed for offline apps, provided each displayed item retains its attribution/credit line and cached material is refreshed when corrections or withdrawn items are announced.
- The terms identify the Arabic and English editions from `fawazahmed0/hadith-api` for the six books and Muwatta as public domain under the Unlicense.
- The terms do not grant rights to other publishers' translations; the Urdu editions listed are no-modification, non-commercial texts with per-item credit requirements.
- The API documentation says `lang=roman` is supported only on some endpoints, and separately documents bulk downloads with a `lang` parameter. It does not enumerate a complete Roman-Urdu bulk edition across every Hadith collection. A Roman-Urdu interface and Roman-Urdu search support are not evidence that every source narration has a complete Roman-Urdu translation or Arabic pronunciation transliteration. Therefore, test each collection/language combination and inspect the actual returned fields before claiming coverage; do not assume complete Roman Urdu/Hinglish coverage. The current source list explicitly identifies Arabic and English for the six books and Muwatta as Unlicense/public-domain material; other books have their own source and attribution conditions.

References:
- Terms: https://rasikh.ai/en/terms?text=en
- API documentation: https://rasikh.ai/roman/docs
- Bulk endpoint: `GET /v1/collections/{collection}/bulk`

This makes Rasikh a promising source for an attributed Arabic/English offline base, not a complete Hinglish dataset. Its terms also require credit to Rasikh itself and the individual source/translator credits; grades must be shown with the named grader and must not be presented as Rasikh's own verdict. The API terms also prohibit republishing Rasikh's text as the app's own API or download dataset. The app may display/cache the source data under the stated conditions; it must not redistribute the source corpus as a standalone dataset.

## Jami'ul Ilm — strongest Roman-Urdu candidate, permission still unconfirmed

The current Jami'ul Ilm Hadith site advertises six parallel editions for the major collections: Arabic, Urdu, Aasan Hindi, Formal Hindi, Latin/Roman Urdu, and English. Its Bukhari reader exposes a Roman-Urdu text for Bukhari #1 and names Maulana Muhammad Dawood Raaz as translator. Its API page advertises 22 collections and 112 editions, and shows JSON endpoints such as `/api/hadith-api/editions/ara-bukhari/1.json`. The site's `Latin / Roman Urdu` edition is a Roman-script language edition, not evidence of a word-by-word phonetic pronunciation guide for the Arabic matn. It therefore cannot automatically fill the app's `hinglish_transliteration` field, which is specifically for reading the Arabic aloud in Roman Hinglish. It may be useful as a separate meaning/translation field only if its rights and translator provenance are cleared.

Important limitations:
- The public pages call the API free/open, but the pages reviewed do not state a clear licence granting redistribution or offline bundling of the Roman-Urdu text and its underlying translation editions.
- Free API access is not the same as permission to copy the database into an APK. Do not import or bundle it until Jami'ul Ilm confirms the exact licence, rights-holder/translator provenance, attribution requirements, and offline-cache/redistribution permission in writing.
- Verify each edition's completeness, exact text, numbering, source, and grading independently. Do not treat the site's aggregate counts or grade claims as proof that every entry meets the app's scope.
- The displayed Bukhari sample and the Mishkat sample establish that Roman-Urdu content exists on the site, but do not prove that every one of the 22 collections has a complete Roman-Urdu edition.

References:
- Hadith API overview: https://jamiulilm.com/api/hadith-api/
- API directory: https://jamiulilm.com/api/
- Bukhari #1 with Roman-Urdu text: https://jamiulilm.com/hadith/bukhari/1/
- Mishkat #13 with Roman-Urdu transliteration: https://jamiulilm.com/hadith/mishkat/13/

## Hinglish requirement

No source verified in this audit supplies a complete, source-attributed, redistribution-cleared Arabic-to-Roman-Hinglish pronunciation guide for all target narrations. A Roman Urdu translation is not interchangeable with phonetic transliteration of the Arabic matn. The app now generates an explicitly unverified mechanical fallback where the source lacks one. Rasikh provides an allowed non-commercial/offline Arabic-English source path and documents limited `roman` support, but does not establish full Roman-Urdu coverage across the complete corpus. Jami'ul Ilm advertises Roman Urdu editions, but redistribution permission for those editions remains unconfirmed. General Roman-Urdu language corpora are not Hadith translations and must not be used to manufacture religious text.

For that reason, this repository intentionally does not ship fabricated Hinglish, machine-generated meanings, guessed grades, or an empty file presented as a populated library. A complete corpus requires either:
1. a complete dataset with explicit rights covering the exact text/translation editions and all required fields; or
2. permission from the relevant rights holders plus a human-reviewed Hinglish editorial process.

## App import contract

The app accepts schema-version-1 JSON only when each record has:
- Arabic original; source-provided Hinglish pronunciation is optional, and the app's fallback is labelled as mechanically generated rather than verified;
- an optional natural Hinglish meaning and its translator attribution when supplied; the pronunciation transliteration remains a distinct required field;
- collection, book, and hadith number;
- item-level source credit and a stable source URL or edition identifier where the source provides one;
- any published grading opinions with the named scholar/authority. A record with no published grading is accepted only into the **Unverified** section; no grade is inferred.

Rejected records remain excluded and reported. Duplicate IDs are rejected. Never infer Sahih solely from the collection name. The importer allows missing source pronunciation; the reader generates a clearly identified mechanical fallback. Natural Hinglish meaning is optional metadata and is not displayed as a substitute for transliteration. Arabic-only records must not be passed off as human-reviewed transliteration records. A corpus release should also include its source manifest, edition identifiers, license texts, revision pins, and validation report.


## Multilingual reader implementation (2026-12-10)

The Android record schema and reader now keep two independent groups of fields:

- **Arabic-matn transliteration:** Urdu script, Hinglish/Roman Urdu, and English/academic Roman, each with its own optional source attribution.
- **Meaning/translation:** Urdu, Hinglish/Roman Urdu, and English, each with its own optional translator/source attribution.

The reader displays all six slots separately and never treats a translation as a pronunciation transliteration. Missing source text is explicitly marked unavailable. The existing Arabic-to-Hinglish mechanical fallback remains labelled as an unverified reading aid; it is not used to fabricate Urdu-script or academic transliterations, nor any translation.

The current seven-collection build script still emits Arabic-only records with an empty translations object. Therefore this code change makes the app capable of displaying verified multilingual content but does **not** populate the Urdu, Hinglish or English translation/transliteration fields across the corpus. Those fields must be filled from a rights-cleared, edition-matched source with per-item attribution and then validated against collection and hadith numbering before a release can claim multilingual completeness.

Rasikh's API documentation describes whole-book bulk endpoints for offline apps and language values including Urdu, English, and Roman Urdu on some endpoints. Roman Urdu is a language/translation edition, not Arabic-matn phonetic transliteration. The app must preserve Rasikh/source attribution on every displayed text and must follow each underlying source's licence and non-commercial restrictions. References: https://rasikh.ai/roman/docs and https://rasikh.ai/en/terms?text=en.
