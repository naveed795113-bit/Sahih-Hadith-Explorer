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
