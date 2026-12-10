#!/usr/bin/env python3
"""Fetch Unlicense Arabic editions and convert source records to app schema v1.

This deliberately does not invent a translation, pronunciation, topic, or grade.
The Android reader can show a visibly labelled mechanical pronunciation aid.
"""
import json
import pathlib
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parents[1]
OUT = ROOT / "app" / "src" / "main" / "assets" / "hadith-corpus.json"
BASE = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions"
BOOKS = [
    ("ara-bukhari.min.json", "Sahih al-Bukhari"),
    ("ara-muslim.min.json", "Sahih Muslim"),
]

def fetch(filename):
    url = f"{BASE}/{filename}"
    request = urllib.request.Request(url, headers={"User-Agent": "Sahih-Hadith-Explorer/1.0"})
    with urllib.request.urlopen(request, timeout=90) as response:
        return json.loads(response.read().decode("utf-8"))

def classify_section(title):
    value = title.lower()
    rules = [
        (("wudu", "ablution", "purification", "tayammum", "ghusl", "menstruation", "postnatal", "impurities", "siwak"), "purification"),
        (("prayer", "salat", "salah", "mosque", "adhan", "adhaan", "prostration", "witr", "tahajjud", "jumu"), "salah"),
        (("fast", "sawm", "ramadan", "ramadaan", "iftar", "suhoor", "itikaf"), "fasting"),
        (("zakat", "charity", "sadaqah", "sadaqa"), "zakat"),
        (("hajj", "pilgrim", "umrah", "ihram", "tawaf", "sacrifice"), "hajj"),
        (("faith", "belief", "iman", "tawheed", "oneness", "angels", "destiny", "qadar"), "iman"),
        (("qur", "quran", "recitation", "reading", "revelation"), "quran"),
        (("invocation", "supplication", "remembrance", "dhikr", "dua", "forgiveness"), "dua"),
        (("marriage", "nikah", "wedlock", "divorce", "family", "children", "suckling"), "family"),
        (("sales", "trade", "transaction", "business", "loan", "debt", "interest", "riba", "hiring", "wages"), "trade"),
        (("funeral", "death", "grave", "paradise", "hell", "judgment day", "resurrection"), "hereafter"),
        (("manners", "etiquette", "character", "greetings", "parents", "neighbour", "neighbor", "kinship", "truthfulness", "humility"), "character"),
    ]
    for keywords, topic_id in rules:
        if any(word in value for word in keywords):
            return topic_id
    return None


def normalize_grade(value):
    value = str(value).strip().lower().replace("’", "'")
    mapping = {
        "sahih": "SAHIH", "authentic": "SAHIH",
        "hasan": "HASAN", "good": "HASAN",
        "daif": "DAIF", "daeef": "DAIF", "weak": "DAIF",
        "mawdu": "MAWDU", "fabricated": "MAWDU",
    }
    return mapping.get(value)

def convert(book_file, collection):
    source = fetch(book_file)
    metadata = source.get("metadata") or {}
    sections = metadata.get("sections") or {}
    section_details = metadata.get("section_details") or {}

    def section_title(book_no, hadith_no):
        key = str(book_no or "")
        title = sections.get(key) if isinstance(sections, dict) else None
        if title:
            return str(title)
        if isinstance(sections, list):
            try:
                index = int(key)
                if 0 <= index < len(sections) and sections[index]:
                    return str(sections[index])
                if 1 <= index <= len(sections) and sections[index - 1]:
                    return str(sections[index - 1])
            except (TypeError, ValueError):
                pass
        try:
            n = float(hadith_no)
            detail_items = section_details.items() if isinstance(section_details, dict) else enumerate(section_details)
            for section_id, detail in detail_items:
                first = detail.get("hadithnumber_first")
                last = detail.get("hadithnumber_last")
                if first is not None and last is not None and float(first) <= n <= float(last):
                    return str(sections.get(str(section_id)) or sections.get(section_id) or "")
        except (TypeError, ValueError, AttributeError):
            pass
        return ""

    records = []
    for row in source.get("hadiths") or []:
        arabic = str(row.get("text") or "").strip()
        number = row.get("hadithnumber") or row.get("arabicnumber")
        if not arabic or number is None:
            continue
        ref = row.get("reference") or {}
        book_no = str(ref.get("book") or "")
        book_name = section_title(book_no, number)
        if not book_name:
            book_name = "Introduction" if book_no == "0" else f"Book {book_no or 'unspecified'}"
        grades = []
        for opinion in row.get("grades") or []:
            grade = normalize_grade(opinion.get("grade"))
            authority = str(opinion.get("name") or "").strip()
            if grade and authority:
                grades.append({
                    "grade": grade,
                    "scholar_or_authority": authority,
                    "explanation": None
                })
        section_topic = classify_section(book_name)
        record = {
            "id": f"{collection.lower().replace(' ', '-')}-{number}",
            "arabic_text": arabic,
            "collection_name": collection,
            "book_name": book_name,
            "hadith_number": str(number),
            "chapter_name": book_name,
            "topics": [section_topic] if section_topic else [],
            "source_attribution": "Arabic text: fawazahmed0/hadith-api, Unlicense (public-domain source text); source edition fetched from the project's v1 Arabic edition.",
            "source_url": f"https://github.com/fawazahmed0/hadith-api",
            "text_edition": "fawazahmed0/hadith-api v1 Arabic edition",
            "translations": {}
        }
        if grades:
            record["grading_opinions"] = grades
        records.append(record)
    return records

def main():
    records = []
    for filename, collection in BOOKS:
        records.extend(convert(filename, collection))
    ids = [r["id"] for r in records]
    if len(ids) != len(set(ids)):
        raise SystemExit("Duplicate IDs detected in upstream data; refusing to emit corpus.")
    OUT.parent.mkdir(parents=True, exist_ok=True)
    payload = {
        "schema_version": 1,
        "dataset_id": "fawazahmed0-arabic-sahihayn-v1",
        "records": records
    }
    OUT.write_text(json.dumps(payload, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    print(f"Generated {len(records)} Arabic source records from {len(BOOKS)} collections: {OUT}")

if __name__ == "__main__":
    main()
