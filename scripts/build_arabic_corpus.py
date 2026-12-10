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
    ("ara-abudawud.min.json", "Sunan Abi Dawud"),
    ("ara-tirmidhi.min.json", "Jami' at-Tirmidhi"),
    ("ara-nasai.min.json", "Sunan an-Nasa'i"),
    ("ara-ibnmajah.min.json", "Sunan Ibn Majah"),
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
    raw = str(value or "").strip().lower().replace("’", "'")
    compact = raw.replace("-", " ").replace("_", " ")
    if not compact:
        return "UNVERIFIED"
    # Preserve the original source wording in each opinion's explanation.
    # Composite terms such as "Hasan Sahih" are grouped as Hasan rather than
    # silently promoted to Sahih; "Sahih li-ghairihi" remains in Sahih.
    if "mawdu" in compact or "fabricat" in compact:
        return "MAWDU"
    if any(term in compact for term in ("daif", "da'if", "daeef", "da'eef", "weak", "very weak")):
        return "DAIF"
    if "hasan" in compact or "good" in compact:
        return "HASAN"
    if "sahih" in compact or "authentic" in compact:
        return "SAHIH"
    return "UNVERIFIED"

def convert(book_file, collection):
    source = fetch(book_file)
    metadata = source.get("metadata") or {}
    sections = metadata.get("sections") or {}
    section_details = metadata.get("section_details") or {}
    if not isinstance(sections, (dict, list)) or not sections:
        raise SystemExit(f"{book_file}: upstream metadata has no usable section titles")

    def section_title(book_no, hadith_no):
        key = str(book_no if book_no is not None else "")
        if isinstance(sections, dict):
            title = sections.get(key)
            if title is None:
                try:
                    title = sections.get(int(key))
                except (TypeError, ValueError):
                    title = None
            if title:
                return str(title).strip()
        else:
            try:
                index = int(key)
                if 0 <= index < len(sections) and sections[index]:
                    return str(sections[index]).strip()
                if 1 <= index <= len(sections) and sections[index - 1]:
                    return str(sections[index - 1]).strip()
            except (TypeError, ValueError):
                pass
        try:
            n = float(hadith_no)
            detail_items = section_details.items() if isinstance(section_details, dict) else enumerate(section_details)
            for section_id, detail in detail_items:
                first = detail.get("hadithnumber_first")
                last = detail.get("hadithnumber_last")
                if first is not None and last is not None and float(first) <= n <= float(last):
                    title = sections.get(str(section_id)) if isinstance(sections, dict) else None
                    if title:
                        return str(title).strip()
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
            source_grade = str(opinion.get("grade") or "").strip()
            if not source_grade:
                continue
            grade = normalize_grade(source_grade)
            authority = str(opinion.get("name") or "").strip() or "Grader not named in source"
            grades.append({
                "grade": grade,
                "scholar_or_authority": authority,
                "explanation": f"Source grade wording: {source_grade}"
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
        # Bukhari and Muslim are canonical Sahih collections. Their
        # collection-level status is recorded separately from item-level
        # scholar gradings. For the four Sunan collections, retain only
        # explicit upstream grading observations; never infer a grade.
        if collection in ("Sahih al-Bukhari", "Sahih Muslim"):
            grades.append({
                "grade": "SAHIH",
                "scholar_or_authority": f"{collection} (collection-level classification)",
                "explanation": "Included in this canonical Sahih collection; this records the collection's classification, not a separately quoted individual grading."
            })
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
    if not records:
        raise SystemExit("No records were imported; refusing to emit an empty corpus.")
    titled = sum(not r["book_name"].startswith("Book ") for r in records)
    topical = sum(bool(r["topics"]) for r in records)
    print(f"Validated section titles on {titled}/{len(records)} records; topic-tagged {topical}/{len(records)}.")
    OUT.parent.mkdir(parents=True, exist_ok=True)
    payload = {
        "schema_version": 1,
        "dataset_id": "fawazahmed0-arabic-six-books-v1",
        "records": records
    }
    OUT.write_text(json.dumps(payload, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    print(f"Generated {len(records)} Arabic source records from {len(BOOKS)} collections: {OUT}")

if __name__ == "__main__":
    main()
