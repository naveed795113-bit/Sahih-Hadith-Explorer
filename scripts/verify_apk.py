#!/usr/bin/env python3
"""Verify that both APK variants contain the complete, validated offline corpus."""
import collections
import json
import pathlib
import sys
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[1]
APK_PATHS = [
    ROOT / "app/build/outputs/apk/debug/app-debug.apk",
    ROOT / "app/build/outputs/apk/release/app-release.apk",
]
EXPECTED_COLLECTIONS = {
    "Sahih al-Bukhari",
    "Sahih Muslim",
    "Sunan Abi Dawud",
    "Jami' at-Tirmidhi",
    "Sunan an-Nasa'i",
    "Sunan Ibn Majah",
    "Muwatta Malik",
}
ALLOWED_GRADES = {"SAHIH", "HASAN", "DAIF", "MAWDU", "UNVERIFIED"}


def inspect_apk(path):
    if not path.is_file():
        raise SystemExit(f"Missing APK: {path}")
    with zipfile.ZipFile(path) as apk:
        names = set(apk.namelist())
        if "classes.dex" not in names:
            raise SystemExit(f"{path.name}: classes.dex is missing")
        if "assets/hadith-corpus.json" not in names:
            raise SystemExit(f"{path.name}: bundled Hadith corpus is missing")
        with apk.open("assets/hadith-corpus.json") as stream:
            corpus = json.load(stream)

    if corpus.get("schema_version") != 1:
        raise SystemExit(f"{path.name}: unsupported corpus schema")
    if corpus.get("dataset_id") != "fawazahmed0-arabic-seven-collections-v1":
        raise SystemExit(f"{path.name}: unexpected corpus dataset ID")
    records = corpus.get("records")
    if not isinstance(records, list) or not records:
        raise SystemExit(f"{path.name}: no Hadith records")
    ids = [record.get("id") for record in records]
    if None in ids or len(ids) != len(set(ids)):
        raise SystemExit(f"{path.name}: missing or duplicate record IDs")

    collections_counter = collections.Counter(
        record.get("collection_name") for record in records
    )
    if set(collections_counter) != EXPECTED_COLLECTIONS:
        raise SystemExit(
            f"{path.name}: collection coverage mismatch: "
            f"{sorted(set(collections_counter))}"
        )

    grade_counts = collections.Counter()
    topic_count = 0
    subject_count = 0
    other_count = 0
    for record in records:
        if "\\uFFFD" in record["arabic_text"] or "\\uFFFC" in record["arabic_text"]:
            raise SystemExit(f"{path.name}: corrupted Unicode in {record.get('id')}")
        for required in ("arabic_text", "source_attribution", "source_url",
                         "collection_name", "book_name", "hadith_number", "arabic_number"):
            if not str(record.get(required, "")).strip():
                raise SystemExit(f"{path.name}: {record.get('id')} missing {required}")
        tags = record.get("topics") or []
        if tags:
            topic_count += 1
        if any(tag != "other" for tag in tags):
            subject_count += 1
        if "other" in tags:
            other_count += 1
        for opinion in record.get("grading_opinions", []):
            grade = opinion.get("grade")
            if grade not in ALLOWED_GRADES:
                raise SystemExit(f"{path.name}: invalid grade {grade!r}")
            if not str(opinion.get("scholar_or_authority", "")).strip():
                raise SystemExit(f"{path.name}: grading opinion has no authority")
            grade_counts[grade] += 1

    if topic_count != len(records) or subject_count + other_count != len(records):
        raise SystemExit(f"{path.name}: some records are not assigned to a subject or source-chapter group")

    return {
        "file": path.name,
        "records": len(records),
        "topic_tagged": topic_count,
        "subject_tagged": subject_count,
        "other_chapter_tagged": other_count,
        "collections": dict(collections_counter),
        "grade_opinions": dict(grade_counts),
    }


def main():
    reports = [inspect_apk(path) for path in APK_PATHS]
    if reports[0]["records"] != reports[1]["records"]:
        raise SystemExit("Debug and release APK corpus counts do not match")
    if reports[0]["collections"] != reports[1]["collections"]:
        raise SystemExit("Debug and release APK collection counts do not match")
    for report in reports:
        print(json.dumps(report, ensure_ascii=False, sort_keys=True))


if __name__ == "__main__":
    main()
