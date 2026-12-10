#!/usr/bin/env python3
"""Fetch Unlicense Arabic editions and convert source records to app schema v1.

This deliberately does not invent a translation, pronunciation, topic, or grade.
The Android reader can show a visibly labelled mechanical pronunciation aid.
"""
import json
import pathlib
from collections import Counter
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
    ("ara-malik.min.json", "Muwatta Malik"),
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
        (("qur", "quran", "recitation", "tajweed", "memorisation"), "quran"),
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


def classify_subtopic(title, topic_id):
    value = title.lower()
    maps = {
        "salah": [
            (("time", "times"), "Times of prayer"), (("witr", "tahajjud"), "Witr and Tahajjud"),
            (("jumu", "friday"), "Jumu'ah prayer"), (("eid",), "Eid prayer"),
            (("adhan", "adhaan", "iqamah"), "Adhan and Iqamah"),
            (("congregational", "jama"), "Congregational prayer"),
            (("imam",), "Imam and following the Imam"), (("ruku", "bowing"), "Ruku"),
            (("sujud", "prostration"), "Sujud"), (("travel", "journey"), "Prayer during travel"),
            (("missed", "make up"), "Missed prayers"), (("voluntary", "sunnah"), "Sunnah and voluntary prayers"),
            (("takbir", "recitation", "qiyam"), "Opening Takbir and recitation"),
            (("tashahhud", "sitting"), "Tashahhud and sitting"), (("salam", "salutation"), "Salam"),
            (("obligation",), "Obligation of Salah"), (("virtue", "reward"), "Virtues and rewards"),
        ],
        "purification": [
            (("wudu", "ablution"), "Wudu"), (("ghusl", "bathing"), "Ghusl"),
            (("tayammum",), "Tayammum"), (("footwear", "socks", "wiping over"), "Wiping over footwear"),
            (("menstruation", "postnatal"), "Menstruation and postnatal bleeding"),
            (("impurities", "cleanliness"), "Cleanliness and impurities"), (("siwak",), "Siwak"),
            (("importance",), "Importance of purification"),
        ],
        "iman": [
            (("tawheed", "oneness"), "Tawheed"), (("shirk",), "Shirk and its warnings"),
            (("angel",), "Angels"), (("qadr", "destiny"), "Qadr"),
            (("judgement", "judgment", "resurrection"), "Day of Judgement"),
            (("prophet", "messenger"), "Prophets"), (("revealed book", "scripture"), "Revealed books"),
            (("pillar",), "Pillars of Islam"),
        ],
        "quran": [
            (("recitation", "reading"), "Recitation"), (("memor",), "Memorisation"),
            (("learn", "teach"), "Learning and teaching"), (("virtue",), "Virtues of the Quran"),
            (("tafsir", "reflection"), "Tafsir and reflection"),
        ],
        "fasting": [
            (("ramadan", "ramadaan"), "Obligation of fasting"), (("moon", "sighting"), "Moon sighting"),
            (("suhoor", "pre-dawn", "intention"), "Intention and suhoor"), (("iftar",), "Iftar"),
            (("invalidate", "break fast"), "Things that invalidate fasting"),
            (("laylat", "qadr"), "Laylat al-Qadr"), (("itikaf", "i'tikaf"), "I'tikaf"),
            (("voluntary",), "Voluntary fasts"),
        ],
        "zakat": [
            (("nisab", "wealth"), "Nisab and eligible wealth"), (("recipient", "poor", "needy"), "Recipients of Zakat"),
            (("sadaqah", "charity"), "Sadaqah"), (("endowment", "waqf"), "Endowments and ongoing charity"),
            (("obligation", "zakat"), "Obligation of Zakat"),
        ],
        "hajj": [
            (("ihram",), "Ihram"), (("talbiyah",), "Talbiyah"), (("tawaf",), "Tawaf"),
            (("sa'i", "sai"), "Sa'i"), (("arafah",), "Arafah"), (("muzdalifah", "mina"), "Muzdalifah and Mina"),
            (("sacrifice", "udhiyah"), "Sacrifice"), (("umrah",), "Umrah"),
            (("obligation", "pilgrimage"), "Obligation of Hajj"),
        ],
        "dua": [
            (("etiquette",), "Etiquette of dua"), (("accepted", "acceptance"), "Times when dua is accepted"),
            (("morning", "evening"), "Morning and evening adhkar"),
            (("tasbih", "tahmid", "remembrance"), "Tasbih and tahmid"),
            (("forgiveness", "seeking pardon"), "Seeking forgiveness"), (("ruqyah",), "Ruqyah"),
        ],
        "family": [
            (("marriage", "nikah", "wedlock"), "Marriage"), (("spousal", "wife", "husband"), "Spousal rights"),
            (("divorce",), "Divorce"), (("children", "child", "upbringing"), "Children and upbringing"),
            (("parent",), "Parents' rights"), (("family ties", "kinship"), "Family ties"), (("orphan",), "Orphans"),
        ],
        "trade": [
            (("interest", "riba", "usury"), "Interest (Riba)"), (("debt", "loan", "repayment"), "Debt and repayment"),
            (("contract",), "Contracts"), (("weight", "measure"), "Weights and measures"),
            (("earning", "income"), "Permissible earnings"),
            (("honesty",), "Honesty in trade"),
            (("prohibited", "forbidden"), "Prohibited transactions"),
        ],
        "hereafter": [
            (("funeral", "burial"), "Funerals"), (("grave", "barzakh"), "Grave and Barzakh"),
            (("resurrection", "rising"), "Resurrection"),
            (("account", "judgement", "judgment"), "Accountability"),
            (("paradise", "jannah"), "Paradise"), (("hell", "jahannam"), "Hellfire"),
            (("death", "dying"), "Remembrance of death"),
        ],
        "character": [
            (("truth", "honesty"), "Truthfulness"), (("trust",), "Trustworthiness"),
            (("patience",), "Patience"), (("gratitude",), "Gratitude"), (("humility",), "Humility"),
            (("mercy", "compassion"), "Mercy"), (("neighbour", "neighbor"), "Neighbours"),
            (("parent",), "Parents"), (("kinship", "relatives"), "Maintaining family ties"),
            (("backbiting", "slander"), "Backbiting and slander"),
            (("anger", "forgiveness"), "Anger and forgiveness"),
        ],
    }
    for keywords, subtopic in maps.get(topic_id, []):
        if any(word in value for word in keywords):
            return subtopic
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
    if any(term in compact for term in ("daif", "da'if", "daeef", "da'eef", "weak", "very weak", "munkar")):
        return "DAIF"
    # A Sahih chain for a Mawquf, Maqtu, Mursal or Shadh report does not
    # make it a Sahih Prophetic narration. Keep the source wording, but do
    # not promote these report types into the app's Sahih Hadith section.
    if any(term in compact for term in ("mauquf", "mawquf", "muquf", "maqtu", "mursal", "shadh")):
        return "UNVERIFIED"
    if "hasan" in compact or "good" in compact:
        return "HASAN"
    if "sahih" in compact or "authentic" in compact:
        return "SAHIH"
    return "UNVERIFIED"

def validate_classifier_rules():
    grade_cases = {
        "Sahih": "SAHIH",
        "Sahih Lighairihi": "SAHIH",
        "Hasan Sahih": "HASAN",
        "Isnaad Hasan": "HASAN",
        "Da'if": "DAIF",
        "Very Daif": "DAIF",
        "Mawdu": "MAWDU",
        "Mauquf Sahih": "UNVERIFIED",
        "Sahih Muquf": "UNVERIFIED",
        "Maqtu Sahih": "UNVERIFIED",
        "Mursal Sahih Isnaad": "UNVERIFIED",
        "Shadh, Sahih": "UNVERIFIED",
    }
    for source_wording, expected in grade_cases.items():
        actual = normalize_grade(source_wording)
        if actual != expected:
            raise SystemExit(f"Grade mapping regression for {source_wording!r}: expected {expected}, got {actual}")
    if classify_section("Revelation") is not None:
        raise SystemExit("Generic Revelation heading must not be assigned to the Quran topic.")
    if classify_section("Prayer (Kitab Al-Salat)") != "salah":
        raise SystemExit("Prayer heading must map to the Salah topic.")
    if classify_subtopic("Witr and Tahajjud", "salah") != "Witr and Tahajjud":
        raise SystemExit("Witr chapter heading must map to its Salah subtopic.")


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
    skipped_empty = 0
    skipped_corrupt = 0
    for row in source.get("hadiths") or []:
        arabic = str(row.get("text") or "").strip()
        number = row.get("hadithnumber") or row.get("arabicnumber")
        if not arabic or number is None:
            skipped_empty += 1
            continue
        if "\uFFFD" in arabic or "\uFFFC" in arabic:
            skipped_corrupt += 1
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
        section_topic = classify_section(book_name) or "other"
        section_subtopic = classify_subtopic(book_name, section_topic)
        topic_tags = [section_topic] + ([section_subtopic] if section_subtopic else [])
        record = {
            "id": f"{collection.lower().replace(' ', '-')}-{number}",
            "arabic_text": arabic,
            "collection_name": collection,
            "book_name": book_name,
            "hadith_number": str(row.get("hadithnumber") or number),
            "arabic_number": str(row.get("arabicnumber") or number),
            "chapter_name": book_name,
            "topics": topic_tags,
            "source_attribution": "Arabic text: fawazahmed0/hadith-api, Unlicense (public-domain source text); source edition fetched from the project's v1 Arabic edition.",
            "source_url": f"https://github.com/fawazahmed0/hadith-api/blob/1/editions/{book_file.replace('.min.json', '.json')}",
            "text_edition": f"fawazahmed0/hadith-api v1 {book_file} Arabic edition",
            "translations": {}
        }
        # Bukhari and Muslim are canonical Sahih collections. Their
        # collection-level status is recorded separately from item-level
        # scholar gradings. For the four Sunan collections and Muwatta Malik, retain only
        # explicit upstream grading observations; never infer a grade.
        if collection in ("Sahih al-Bukhari", "Sahih Muslim") and not book_name.strip().lower().startswith("introduction"):
            grades.append({
                "grade": "SAHIH",
                "scholar_or_authority": f"{collection} (collection-level classification)",
                "explanation": "Included in this canonical Sahih collection; this records the collection's classification, not a separately quoted individual grading."
            })
        record["grading_opinions"] = grades
        records.append(record)
    if not records:
        raise SystemExit(f"{book_file}: no usable Hadith records were imported")
    if skipped_empty:
        print(f"{book_file}: skipped {skipped_empty} source rows with no Arabic Hadith text or number.")
    if skipped_corrupt:
        print(f"{book_file}: skipped {skipped_corrupt} source rows containing Unicode replacement/object markers.")
    return records

def main():
    validate_classifier_rules()
    records = []
    for filename, collection in BOOKS:
        imported = convert(filename, collection)
        print(f"Validated {len(imported)} records for {collection}.")
        records.extend(imported)
    ids = [r["id"] for r in records]
    if len(ids) != len(set(ids)):
        raise SystemExit("Duplicate IDs detected in upstream data; refusing to emit corpus.")
    if not records:
        raise SystemExit("No records were imported; refusing to emit an empty corpus.")
    expected_collections = {collection for _, collection in BOOKS}
    actual_collections = {record["collection_name"] for record in records}
    if actual_collections != expected_collections:
        raise SystemExit(f"Collection coverage mismatch: missing={sorted(expected_collections - actual_collections)}, unexpected={sorted(actual_collections - expected_collections)}")
    titled = sum(not r["book_name"].startswith("Book ") for r in records)
    topic_tagged = sum(bool(r["topics"]) for r in records)
    subject_tagged = sum(any(tag != "other" for tag in r["topics"]) for r in records)
    other_chapters = sum("other" in r["topics"] for r in records)
    print(f"Validated section titles on {titled}/{len(records)} records; topic-tagged {topic_tagged}/{len(records)}; subject-classified {subject_tagged}; other source chapters {other_chapters}.")
    print("Collection counts: " + ", ".join(f"{name}={count}" for name, count in Counter(r["collection_name"] for r in records).items()))
    print("Grade-opinion counts: " + ", ".join(f"{grade}={count}" for grade, count in Counter(op["grade"] for r in records for op in r["grading_opinions"]).items()))
    OUT.parent.mkdir(parents=True, exist_ok=True)
    payload = {
        "schema_version": 1,
        "dataset_id": "fawazahmed0-arabic-seven-collections-v1",
        "records": records
    }
    OUT.write_text(json.dumps(payload, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    print(f"Generated {len(records)} Arabic source records from {len(BOOKS)} collections: {OUT}")

if __name__ == "__main__":
    main()
