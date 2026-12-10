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

## Rasikh API — confirmed limited-use path

The Rasikh API terms dated 2026-11-30 state:
- The API is free for educational and non-commercial use.
- A free app with no ads, subscriptions, in-app purchases or paid features qualifies as non-commercial under those terms.
- Whole-book bulk downloads are explicitly allowed for offline apps, provided each displayed item retains its attribution/credit line and cached material is refreshed when corrections or withdrawn items are announced.
- The terms identify the Arabic and English editions from `fawazahmed0/hadith-api` for the six books and Muwatta as public domain under the Unlicense.
- The terms do not grant rights to other publishers' translations; the Urdu editions listed are no-modification, non-commercial texts with per-item credit requirements.
- The documentation describes `roman` as available on only some endpoints, not as a complete language edition for every collection. The published collection/source catalogue lists Arabic, Urdu and English for Hadith books; it does not identify a complete Roman-Urdu Hadith translation edition. Earlier direct endpoint checks in this project also did not confirm Roman support for bulk collection downloads. The Roman-Urdu interface and search support described by Rasikh are not evidence that the underlying Hadith texts have a complete Roman-Urdu translation. Therefore, do not assume a complete bulk Roman Urdu/Hinglish edition exists. The current source list explicitly identifies Arabic and English for the six books and Muwatta as Unlicense/public-domain material; other books have their own source and attribution conditions.

References:
- Terms: https://rasikh.ai/en/terms?text=en
- API documentation: https://rasikh.ai/roman/docs
- Bulk endpoint: `GET /v1/collections/{collection}/bulk`

This makes Rasikh a promising source for an attributed Arabic/English offline base, not a complete Hinglish dataset. Its terms also require credit to Rasikh itself and the individual source/translator credits; grades must be shown with the named grader and must not be presented as Rasikh's own verdict. The API terms also prohibit republishing Rasikh's text as the app's own API or download dataset. The app may display/cache the source data under the stated conditions; it must not redistribute the source corpus as a standalone dataset.

## Hinglish requirement

No source verified in this audit supplies a complete, source-attributed, redistribution-cleared Hinglish pronunciation and natural Hinglish meaning for all target narrations. General Roman-Urdu language corpora are not Hadith translations and must not be used to manufacture religious text.

For that reason, this repository intentionally does not ship fabricated Hinglish, machine-generated meanings, guessed grades, or an empty file presented as a populated library. A complete corpus requires either:
1. a complete dataset with explicit rights covering the exact text/translation editions and all required fields; or
2. permission from the relevant rights holders plus a human-reviewed Hinglish editorial process.

## App import contract

The app accepts schema-version-1 JSON only when each record has:
- Arabic original and Hinglish pronunciation;
- a separate natural Hinglish meaning and its attribution;
- collection, book, and hadith number;
- source credit and at least one attributed grading opinion.

Rejected records remain excluded. Never infer Sahih solely from the collection name. A corpus release should also include its source manifest, edition identifiers, license texts, revision pins, and validation report.
