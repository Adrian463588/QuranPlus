"""Fail-closed validation for the bundled Quran and word-by-word corpus."""

from __future__ import annotations

import argparse
import hashlib
import json
import re
import sqlite3
import unicodedata
from collections import Counter, defaultdict
from pathlib import Path


EXPECTED_AYAHS = 6236
EXPECTED_WORDS = 77429
KNOWN_TAGS = set("hsl npmqocfwi audbg".replace(" ", ""))
WAQAF_MARKERS = {
    "ۘ": "م",
    "ۙ": "لا",
    "ۚ": "ج",
    "ۖ": "صلى",
    "ۗ": "قلى",
    "ۛ": "muanaqah",
    "ۜ": "saktah",
}
TAG_START = re.compile(r"\[([a-zA-Z])(?::([0-9]+))?\[")


def normalize_source_content(value: str) -> str:
    return (
        value.replace("ـ", "")
        .replace("\u200c", "")
        .replace("\u0672", "\u0670")
        .replace("\u066e", "\u0649")
        .replace("\u06e7", "\u06e6")
    )


def normalize_for_alignment(value: str) -> str:
    value = normalize_source_content(value)
    value = value.replace("أ", "ءا").replace("ئ", "ى").replace("ؤ", "و")
    return "".join(
        char
        for char in value
        if unicodedata.category(char)[0] != "M"
        and char not in {" ", "ى", "۝", "ۘ", "ۙ", "ۚ", "ۖ", "ۗ", "ۛ", "ۜ"}
    )


def remove_known_bismillah_prefix(value: str) -> str:
    prefix = "بِّسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ "
    return value[len(prefix) :] if value.startswith(prefix) else value


def parse_markup(
    value: str,
) -> tuple[str, set[str], bool, Counter[str], list[tuple[str, int, int]]]:
    plain: list[str] = []
    tags: set[str] = set()
    counts: Counter[str] = Counter()
    open_tags: list[tuple[str, int]] = []
    spans: list[tuple[str, int, int]] = []
    cursor = 0
    malformed = False
    while cursor < len(value):
        match = TAG_START.search(value, cursor)
        if match is not None and match.start() == cursor:
            tag = match.group(1).lower()
            open_tags.append((tag, len("".join(plain))))
            tags.add(tag)
            counts[tag] += 1
            cursor = match.end()
        elif value[cursor] == "[" and value.find("]", cursor + 1) > cursor:
            literal_end = value.find("]", cursor + 1)
            literal = value[cursor + 1 : literal_end]
            if literal == "ٮٰ":
                plain.append(normalize_source_content(literal))
                cursor = literal_end + 1
            else:
                malformed = True
                plain.append(value[cursor])
                cursor += 1
        elif value[cursor] == "]":
            if not open_tags:
                malformed = True
            else:
                tag, start = open_tags.pop()
                spans.append((tag, start, len("".join(plain))))
            cursor += 1
        else:
            plain.append(normalize_source_content(value[cursor]))
            cursor += 1
    if open_tags:
        malformed = True
    return "".join(plain), tags, malformed, counts, spans


def is_alignment_gap(value: str) -> bool:
    return all(
        char.isspace()
        or char in {"ـ", "\u200c", "۞", "۝", "۩", "ۘ", "ۙ", "ۚ", "ۖ", "ۗ", "ۛ", "ۜ"}
        or "٠" <= char <= "٩"
        or "0" <= char <= "9"
        for char in value
    )


WORD_MARKERS = set("ۘۙۚۖۗۛۜ")


def normalize_word_char(char: str) -> str:
    if char in {"ـ", "۞", "۝", "۩"} or char in WORD_MARKERS:
        return ""
    if unicodedata.category(char)[0] == "M":
        return ""
    return {"ٱ": "ا", "أ": "ا", "إ": "ا", "آ": "ا", "ئ": "ى", "ؤ": "و"}.get(char, char)


def normalize_word(value: str) -> str:
    return "".join(normalize_word_char(char) for char in value)


def is_word_character(char: str) -> bool:
    return (
        not char.isspace()
        and char not in {"\u200c", "\u06e9", "۞", "۝", "۩"}
        and char not in WORD_MARKERS
        and not ("٠" <= char <= "٩" or "0" <= char <= "9")
    )


def adjacent_word_character(value: str, index: int, direction: int) -> str | None:
    cursor = index + direction
    while 0 <= cursor < len(value):
        char = value[cursor]
        if unicodedata.category(char)[0] == "M" or char == "ـ":
            cursor += direction
            continue
        return char if is_word_character(char) else None
    return None


def is_word_separator_at(value: str, index: int) -> bool:
    char = value[index]
    if char in WORD_MARKERS:
        return adjacent_word_character(value, index, -1) is None or adjacent_word_character(value, index, 1) is None
    return (
        char.isspace()
        or char in {"\u200c", "\u06e9", "۞", "۝", "۩"}
        or "٠" <= char <= "٩"
        or "0" <= char <= "9"
    )


def skip_known_bismillah_prefix(value: str) -> int:
    prefix = "بِّسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
    return len(prefix) if value.startswith(prefix) and (
        len(value) == len(prefix) or value[len(prefix)].isspace()
    ) else 0


def align_word_rows(display_text: str, words: list[str]) -> bool:
    if not display_text or not words:
        return False
    cursor = skip_known_bismillah_prefix(display_text)
    for source_word in words:
        source_parts = source_word.split()
        if not source_parts:
            return False
        for source_part in source_parts:
            while cursor < len(display_text) and is_word_separator_at(display_text, cursor):
                cursor += 1
            candidate_end = cursor
            while candidate_end < len(display_text) and not is_word_separator_at(display_text, candidate_end):
                candidate_end += 1
            if normalize_word(display_text[cursor:candidate_end]) != normalize_word(source_part):
                return False
            cursor = candidate_end
    return is_alignment_gap(display_text[cursor:])


def utf16_span_is_safe(value: str, start: int, end: int) -> bool:
    if not 0 <= start < end <= len(value):
        return False
    utf16_start = len(value[:start].encode("utf-16-le")) // 2
    utf16_end = len(value[:end].encode("utf-16-le")) // 2
    utf16_length = len(value.encode("utf-16-le")) // 2
    return 0 <= utf16_start < utf16_end <= utf16_length


def validate_surah_mapper_meanings(surah_counts: dict[int, int]) -> tuple[int, list[dict[str, object]]]:
    mapper_path = Path(__file__).resolve().parents[1] / "app/src/main/java/com/quranplus/app/core/utils/SurahMapper.kt"
    issues: list[dict[str, object]] = []
    if not mapper_path.is_file():
        return 0, [{"type": "surah_mapper_missing", "path": str(mapper_path)}]

    src = mapper_path.read_text(encoding="utf-8")
    pattern = re.compile(r'SurahRef\(\s*(\d+)\s*,\s*"((?:[^"\\]|\\.)*)"\s*,\s*(\d+)\s*,\s*"((?:[^"\\]|\\.)*)"\s*\)')
    entries = [(int(n), lat, int(cnt), m.strip()) for n, lat, cnt, m in pattern.findall(src)]

    seen: set[int] = set()
    for num, _, cnt, meaning in entries:
        if num in seen:
            issues.append({"type": "duplicate_surah_number", "surah": num})
        seen.add(num)
        if not meaning:
            issues.append({"type": "empty_surah_meaning_id", "surah": num})
        if surah_counts.get(num) != cnt:
            issues.append({"type": "surah_ayah_count_mismatch", "surah": num, "mapper": cnt, "db": surah_counts.get(num)})

    if len(entries) != 114 or seen != set(range(1, 115)):
        issues.append({"type": "surah_meaning_coverage_mismatch", "count": len(entries), "unique": len(seen)})

    fixtures = {
        1: "Pembukaan",
        2: "Sapi Betina",
        3: "Keluarga Imran",
        4: "Perempuan",
        5: "Hidangan",
        6: "Binatang Ternak",
        7: "Tempat yang Tertinggi",
        8: "Rampasan Perang",
        9: "Pengampunan",
        10: "Yunus",
        12: "Yusuf",
        14: "Ibrahim",
        19: "Maryam",
        47: "Muhammad",
        114: "Manusia",
    }
    by_num = {num: meaning for num, _, _, meaning in entries}
    for num, expected in fixtures.items():
        if by_num.get(num) != expected:
            issues.append({"type": "surah_meaning_fixture_mismatch", "surah": num, "expected": expected, "actual": by_num.get(num)})

    return len(entries), issues


def validate(database_path: Path) -> dict[str, object]:
    connection = sqlite3.connect(database_path)
    connection.row_factory = sqlite3.Row
    try:
        ayahs = connection.execute(
            "SELECT surah_id, ayah_number, text_arabic, tajwid_tags "
            "FROM ayahs ORDER BY surah_id, ayah_number"
        ).fetchall()
        surah_counts = dict(
            connection.execute("SELECT number, ayah_count FROM surahs ORDER BY number").fetchall()
        )
        word_count, word_ayah_count, word_english_count, word_indonesian_count = connection.execute(
            "SELECT COUNT(*), COUNT(DISTINCT surah_id || '-' || ayah_number), "
            "SUM(length(translation_en) > 0), SUM(length(translation_id) > 0) "
            "FROM word_by_word"
        ).fetchone()
        word_sequences = connection.execute(
            "SELECT surah_id, ayah_number, word_index, text_arabic "
            "FROM word_by_word ORDER BY surah_id, ayah_number, word_index"
        ).fetchall()
    finally:
        connection.close()

    issues: list[dict[str, object]] = []
    tag_counts: Counter[str] = Counter()
    waqaf_counts: Counter[str] = Counter()
    malformed_count = 0
    alignment_failures = 0
    utf16_span_failures = 0
    ayah_keys = {(row["surah_id"], row["ayah_number"]) for row in ayahs}
    word_rows_by_ayah: defaultdict[tuple[int, int], list[sqlite3.Row]] = defaultdict(list)
    for word in word_sequences:
        word_rows_by_ayah[(word["surah_id"], word["ayah_number"])].append(word)
    tajwid_source_ayah_count = 0

    for row in ayahs:
        if not row["text_arabic"] or not row["tajwid_tags"]:
            issues.append({"type": "empty_ayah_field", "surah": row["surah_id"], "ayah": row["ayah_number"]})
            continue
        parsed, tags, malformed, counts, spans = parse_markup(row["tajwid_tags"])
        if tags:
            tajwid_source_ayah_count += 1
        tag_counts.update(counts)
        unknown = sorted(tags - KNOWN_TAGS)
        if malformed or unknown:
            malformed_count += int(malformed)
            issues.append({
                "type": "invalid_tajwid_markup",
                "surah": row["surah_id"],
                "ayah": row["ayah_number"],
                "unknown_tags": unknown,
                "malformed": malformed,
            })
        for _, start, end in spans:
            if not utf16_span_is_safe(parsed, start, end):
                utf16_span_failures += 1
        display_text = remove_known_bismillah_prefix(row["text_arabic"])
        if normalize_for_alignment(parsed) != normalize_for_alignment(display_text):
            alignment_failures += 1
            if len([item for item in issues if item["type"] == "tajwid_alignment"]) < 10:
                issues.append({
                    "type": "tajwid_alignment",
                    "surah": row["surah_id"],
                    "ayah": row["ayah_number"],
                    "parsed_length": len(parsed),
                    "display_length": len(display_text),
                })
        for char in row["text_arabic"]:
            if char in WAQAF_MARKERS:
                waqaf_counts[WAQAF_MARKERS[char]] += 1

    sequence_issues = 0
    current_key: tuple[int, int] | None = None
    expected_index = 1
    for row in word_sequences:
        key = (row["surah_id"], row["ayah_number"])
        if key != current_key:
            current_key = key
            expected_index = 1
        if key not in ayah_keys or row["word_index"] != expected_index or not row["text_arabic"]:
            sequence_issues += 1
            if sequence_issues <= 10:
                issues.append({"type": "word_alignment", "surah": row["surah_id"], "ayah": row["ayah_number"], "word_index": row["word_index"], "expected_index": expected_index})
        expected_index += 1

    word_alignment_failures = 0
    for row in ayahs:
        key = (row["surah_id"], row["ayah_number"])
        words = word_rows_by_ayah.get(key, [])
        if not align_word_rows(row["text_arabic"], [word["text_arabic"] for word in words]):
            word_alignment_failures += 1
            if word_alignment_failures <= 10:
                issues.append({
                    "type": "word_text_alignment",
                    "surah": row["surah_id"],
                    "ayah": row["ayah_number"],
                })

    surah_meaning_count, meaning_issues = validate_surah_mapper_meanings(surah_counts)
    issues.extend(meaning_issues)
    expected_ayah_count = sum(surah_counts.values())
    valid = (
        len(surah_counts) == 114
        and surah_meaning_count == 114
        and not meaning_issues
        and expected_ayah_count == EXPECTED_AYAHS
        and len(ayahs) == EXPECTED_AYAHS
        and len(ayah_keys) == EXPECTED_AYAHS
        and word_count == EXPECTED_WORDS
        and word_ayah_count == EXPECTED_AYAHS
        and word_english_count == EXPECTED_WORDS
        and malformed_count == 0
        and alignment_failures == 0
        and utf16_span_failures == 0
        and sequence_issues == 0
        and word_alignment_failures == 0
    )
    return {
        "status": "valid" if valid else "blocked",
        "ayah_count": len(ayahs),
        "surah_count": len(surah_counts),
        "surah_meaning_count": surah_meaning_count,
        "expected_ayah_count": expected_ayah_count,
        "word_count": word_count,
        "word_ayah_count": word_ayah_count,
        "word_english_count": word_english_count,
        "word_indonesian_count": word_indonesian_count,
        "tajwid_tag_counts": dict(sorted(tag_counts.items())),
        "tajwid_source_ayah_count": tajwid_source_ayah_count,
        "ayahs_without_tajwid_source": len(ayahs) - tajwid_source_ayah_count,
        "waqaf_marker_counts": dict(sorted(waqaf_counts.items())),
        "ayah_end_marker_source_count": sum("۝" in row["text_arabic"] for row in ayahs),
        "ayah_end_marker_rendered_count": len(ayahs),
        "alignment_failures": alignment_failures,
        "utf16_span_failures": utf16_span_failures,
        "sequence_issues": sequence_issues,
        "word_alignment_failures": word_alignment_failures,
        "issues": issues[:50],
    }


def is_non_waqaf_combining(ch: str) -> bool:
    return unicodedata.category(ch)[0] == "M" and ch not in {"ۖ", "ۗ", "ۘ", "ۙ", "ۚ", "ۛ", "ۜ", "۩", "۝", "۞", "\u06E9", "\u08D6"}


def snap_range_to_grapheme_cluster(value: str, raw_start: int, raw_end: int) -> tuple[int, int] | None:
    if not value:
        return None
    start = max(0, min(raw_start, len(value)))
    end = max(start, min(raw_end, len(value)))
    if start >= end:
        return None
    has_base = any(
        not is_non_waqaf_combining(ch) and not ch.isspace() and ch != "\u200c"
        for ch in value[start:end]
    )
    if has_base:
        while start < end and (is_non_waqaf_combining(value[start]) or value[start].isspace()):
            start += 1
    else:
        while (
            start > 0
            and is_non_waqaf_combining(value[start])
            and not value[start - 1].isspace()
            and value[start - 1] not in {"ۖ", "ۗ", "ۘ", "ۙ", "ۚ", "ۛ", "ۜ", "۩", "۝", "۞", "\u06E9", "\u08D6"}
        ):
            start -= 1
    while end < len(value) and is_non_waqaf_combining(value[end]):
        end += 1
    return (start, end) if start < end else None


def validate_arabic_integrity(database_path: Path) -> dict[str, object]:
    root = Path(__file__).resolve().parents[1]
    font_path = root / "app/src/main/res/font/noto_naskh_arabic_ui.ttf"
    type_kt = root / "app/src/main/java/com/quranplus/app/core/ui/theme/Type.kt"
    connection = sqlite3.connect(database_path)
    connection.row_factory = sqlite3.Row
    try:
        ayahs = connection.execute(
            "SELECT surah_id, ayah_number, text_arabic, tajwid_tags "
            "FROM ayahs ORDER BY surah_id, ayah_number"
        ).fetchall()
        wbw_2_285 = connection.execute(
            "SELECT word_index, text_arabic FROM word_by_word "
            "WHERE surah_id = 2 AND ayah_number = 285 ORDER BY word_index"
        ).fetchall()
    finally:
        connection.close()

    issues: list[dict[str, object]] = []
    expected_font_sha = "61e022fdf23df726b4fdf2e5022c166c97ec4b3846c5dbb76fc0922798a2083a"
    if not font_path.is_file():
        issues.append({"type": "missing_arabic_font", "path": str(font_path)})
    elif hashlib.sha256(font_path.read_bytes()).hexdigest() != expected_font_sha:
        issues.append({"type": "arabic_font_checksum_mismatch", "path": str(font_path)})
    if not type_kt.is_file() or "noto_naskh_arabic_ui" not in type_kt.read_text(encoding="utf-8"):
        issues.append({"type": "type_kt_font_mismatch", "path": str(type_kt)})

    replacement_chars = 0
    bidi_controls = 0
    vowel_before_shadda = 0
    snapped_cluster_failures = 0
    total_snapped_spans = 0
    golden_checks = {
        (2, 285): False,
        (3, 193): False,
        (3, 195): False,
        (3, 199): False,
        (40, 27): False,
    }

    for row in ayahs:
        text = row["text_arabic"] or ""
        tags = row["tajwid_tags"] or ""
        if "\ufffd" in text:
            replacement_chars += 1
        for i, ch in enumerate(text):
            if ord(ch) in (0x200E, 0x200F, 0x202A, 0x202B, 0x202C, 0x202D, 0x202E):
                bidi_controls += 1
            if i > 0 and ch == "\u0651" and text[i - 1] in "\u064E\u064F\u0650\u064B\u064C\u064D\u0670":
                vowel_before_shadda += 1
        key = (row["surah_id"], row["ayah_number"])
        if key == (2, 285):
            golden_checks[key] = ("رَّبِّهِۦ" in text and "نُفَرِّقُ" in text)
        elif key == (3, 193):
            golden_checks[key] = all(w in text for w in ("بِرَبِّكُمْ", "وَكَفِّرْ", "سَيِّـَٔاتِنَا"))
        elif key == (3, 195):
            golden_checks[key] = ("سَيِّـَٔاتِهِمْ" in text and "ثَوَابًۭا" in text)
        elif key == (3, 199):
            golden_checks[key] = ("رَبِّهِمْ" in text)
        elif key == (40, 27):
            golden_checks[key] = all(w in text for w in ("بِرَبِّى", "وَرَبِّكُم", "كُلِّ"))
        if tags:
            parsed, _, malformed, _, spans = parse_markup(tags)
            if malformed:
                issues.append({"type": "malformed_markup", "surah": row["surah_id"], "ayah": row["ayah_number"]})
            for _, raw_s, raw_e in spans:
                snapped = snap_range_to_grapheme_cluster(parsed, raw_s, raw_e)
                if snapped is None:
                    snapped_cluster_failures += 1
                else:
                    s, e = snapped
                    total_snapped_spans += 1
                    if is_non_waqaf_combining(parsed[s]) or (e < len(parsed) and is_non_waqaf_combining(parsed[e])):
                        snapped_cluster_failures += 1

    wbw_words = [r["text_arabic"] for r in wbw_2_285]
    if not any("رَّبِّهِۦ" == w for w in wbw_words) or not any("نُفَرِّقُ" == w for w in wbw_words):
        issues.append({"type": "wbw_2_285_target_missing"})
    for gkey, ok in golden_checks.items():
        if not ok:
            issues.append({"type": "golden_arabic_target_missing", "surah": gkey[0], "ayah": gkey[1]})

    valid = (
        len(ayahs) == EXPECTED_AYAHS
        and not issues
        and replacement_chars == 0
        and bidi_controls == 0
        and vowel_before_shadda == 0
        and snapped_cluster_failures == 0
        and all(golden_checks.values())
    )
    return {
        "arabic_integrity_status": "valid" if valid else "blocked",
        "ayah_count": len(ayahs),
        "total_snapped_spans": total_snapped_spans,
        "snapped_cluster_failures": snapped_cluster_failures,
        "replacement_chars": replacement_chars,
        "bidi_controls": bidi_controls,
        "vowel_before_shadda": vowel_before_shadda,
        "baqarah_285_verified": golden_checks[(2, 285)],
        "golden_verses_verified": {f"{s}:{a}": ok for (s, a), ok in golden_checks.items()},
        "issues": issues,
    }


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("database", type=Path, nargs="?", default=Path("app/src/main/assets/databases/quranplus.db"))
    parser.add_argument("--surah-meanings-only", action="store_true")
    parser.add_argument("--arabic-integrity", action="store_true")
    args = parser.parse_args()
    db_path = args.database.resolve()
    if args.surah_meanings_only:
        connection = sqlite3.connect(db_path)
        try:
            surah_counts = dict(connection.execute("SELECT number, ayah_count FROM surahs ORDER BY number").fetchall())
        finally:
            connection.close()
        count, meaning_issues = validate_surah_mapper_meanings(surah_counts)
        print(json.dumps({
            "surah_meaning_status": "valid" if count == 114 and not meaning_issues else "blocked",
            "surah_meaning_count": count,
            "expected_ayah_count": sum(surah_counts.values()),
            "issues": meaning_issues,
        }, ensure_ascii=False, indent=2))
        if count != 114 or meaning_issues:
            raise SystemExit(2)
        return
    if args.arabic_integrity:
        report = validate_arabic_integrity(db_path)
        print(json.dumps(report, ensure_ascii=False, indent=2))
        if report["arabic_integrity_status"] != "valid":
            raise SystemExit(2)
        return
    result = validate(db_path)
    print(json.dumps(result, ensure_ascii=False, indent=2))
    if result["status"] != "valid":
        raise SystemExit(2)


if __name__ == "__main__":
    main()
