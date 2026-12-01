# OpenSpec SDD: 04-arabic-harakat-tajwid-integrity

## Metadata
- **Specification ID**: BUG-S3-ARABIC-HARAKAT-001
- **Title**: Quran, Hizib, Dzikir, Wirid & Doa — Harakat, Tajwid Cluster & Arabic Rendering Integrity
- **Target Platform**: Android 12+ (API 32+), Kotlin 2.0+, Jetpack Compose, Material 3, KMM Shared Domain
- **Methodology**: OpenSpec Spec-Driven Development + Systematic Debugging + Ponytail + DRY + SOLID + KISS + YAGNI
- **Scope**: Shared Arabic typography (`Type.kt`), shared Tajwid span alignment & cluster integrity (`TajwidParser.kt`, `DzikirTajwidFormatter.kt`), Waqaf boundary verification (`WaqafParser.kt`), and corpus-wide validation (`scripts/validate_quran_corpus.py`, `scripts/validate_dzikir_corpus.py`)

---

## 1. Empirical Root-Cause Diagnosis

Audited before code changes across all `6,236` ayahs (`quranplus.db`), `77,429` word-by-word entries, `146` Dzikir/Hizib/Wirid/Doa entries (`DzikirDataCatalog.kt`), `54` Tahsin lessons (`tahsin_seed.json`), Gharib entries (`GharibModels.kt`), bundled fonts (`kitab.ttf`, `uthman.otf`), and live Compose UI renders on real Android hardware (`SM_T975`, `SM_G988B`):

1. **Source Data Integrity (RULED OUT as corruption)**:
   - QS `2:285` in `quranplus.db` (`ayahs` and `word_by_word`) stores valid Uthmani `U+0651` (SHADDA) + `U+0650` (KASRA) on both target words: `رَّبِّهِۦ` (`U+0631 U+0651 U+064E U+0628 U+0651 U+0650 U+0647 U+0650 U+06E6`) and `نُفَرِّقُ` (`U+0646 U+064F U+0641 U+064E U+0631 U+0651 U+0650 U+0642 U+064F`).
   - Byte-verified identical against `api.quran.com/api/v4/quran/verses/uthmani`, `api.alquran.cloud/v1/ayah/2:285/quran-uthmani`, and `equran.id/api/v2/surat/2` (Kemenag RI reading `rabbihi` / `nufarriqu`).
   - Across `6,236` ayahs: `U+FFFD = 0`, bidi control marks = `0`, `shaddah+vowel = 22,686`, `vowel+shaddah = 0`.
2. **Font Glyph & Calligraphic Convention (`kitab.ttf` `glyph00366` — CONFIRMED)**:
   - `kitab.ttf` (`Kitab`, Version `1.000`, currently active via `QuranFontFamily`) maps `uni0651 + uni0650` -> `glyph00366`, a composite glyph stacking `uni0651` (`+268y`) directly over a reused `uni064E` stroke (`y=1296..1590`) **above the base letter**, creating severe visual similarity between `بِّ` and `بَّ` for Indonesian readers at normal mobile/tablet font sizes.
   - Bundled `uthman.otf` (`KFGQPC Uthman Taha Naskh`) lacks 24 core Uthmani Quran codepoints (`ٱ`, `ۦ`, `ۖ..ۛ`, `۝`, etc.) and lacks `0650+0651` ligatures.
   - `NotoNaskhArabicUI-Regular.ttf` (`Noto Naskh Arabic UI`, Google SIL Open Font License 1.1) omits the shaddah+kasrah above-base ligature and consistently places **shaddah above** the base consonant and **kasrah below** the base consonant for both `0651+0650` and `0650+0651`, while covering `75/76` corpus Arabic codepoints (`U+08D6` is already converted to `ع` by `WaqafParser`) and rendering cleanly with `0` tofu.
3. **Tajwid `AnnotatedString` Grapheme-Cluster Splitting (CONFIRMED)**:
   - `TajwidParser.kt` placed `SpanStyle(color)` boundaries inside consonant+harakat grapheme clusters (`13,962` start-on-mark splits and `19,194` end-before-mark splits across `6,236` ayahs), visibly breaking `مِن رَّبِّهِۦ` (`م` white / `ِ` grey, `ر` grey / `َّ` white, `ه` white / `ِ` lavender) and `مَلَٰٓئِكَتِهِۦ`.
   - `DzikirTajwidFormatter.kt` inherited `TajwidParser.alignSpansToDisplay` (`276` cluster splits across `DzikirDataCatalog`) and had `detectInterCharacterRules` starting Tanwin spans directly on `Mn` marks (`296` simulated splits) with an incomplete combining-mark set in `isArabicHarakat`.

---

## 2. Shared Architectural Fix & Invariants

1. **INV-01 (Canonical Arabic Preservation)**: `renderedAnnotatedString.text == canonicalDisplayText` for every Quran ayah, WBW token, Dzikir/Hizib/Wirid/Doa entry, Tahsin lesson, and Gharib sample. Zero global `U+064E`/`U+0650` replacement or Unicode NFC reordering of canonical `0651+064X` sequences.
2. **INV-02 (Shared Unambiguous Arabic Typography)**: Bundle SIL OFL 1.1 `noto_naskh_arabic_ui.ttf` in `app/src/main/res/font/` and configure `QuranFontFamily` (`getQuranArabicStyle`) in `Type.kt` so all shared Arabic UI screens (Quran Reader, Word-by-Word, Hizib, Dzikir, Wirid, Doa, Tahsin, Gharib, Waqaf, Hadith, Bookmarks, Search, Settings, Tajwid Legend) render kasrah beneath the base consonant and shaddah above it deterministically across all OEM devices.
3. **INV-03 (Grapheme-Cluster Span Atomicity)**: Every Tajwid `SpanStyle` and `StringAnnotation` produced by `TajwidParser` and `DzikirTajwidFormatter` MUST start on a base character (never on a combining diacritic, pulling mark-only dagger-alif spans back to their host word consonant when attached) and extend through all trailing non-waqaf combining marks (`Mn`/`Mc`/`Me`) belonging to that consonant cluster.
4. **INV-04 (DRY Single Cluster Helper)**: `TajwidParser.snapRangeToGraphemeCluster` serves as the single shared boundary-normalization utility used across `TajwidParser` and `DzikirTajwidFormatter` with no duplicate per-screen logic.
5. **INV-05 (Both Combining Orders Supported)**: Both `U+0651+U+0650` and `U+0650+U+0651` render shaddah above and kasrah below cleanly, and color/rule detectors handle full combining clusters without truncation.
6. **INV-06 (CI & Corpus Continuity)**: All `validate_dzikir_corpus.py` (`146` entries, `18` Quran passages, `LATIN_SHA256`), `validate_quran_corpus.py` (`114` Surahs, `6,236` ayahs, `77,429` words), and `validate_hadith_*.py` gates pass without weakening checks.

---

## 3. Acceptance Criteria

- **AC-01**: QS `2:285` (`رَّبِّهِۦ`, `نُفَرِّقُ`, `مِن رَّبِّهِۦ`) renders with `رَّ` uniformly colored as one cluster (Tajwid ON) and with kasrah clearly positioned beneath `ب` and `ر` (Tajwid ON & OFF).
- **AC-02**: `0` start-on-mark and `0` end-before-mark Tajwid `SpanStyle` splits across all `6,236` ayahs (`TajwidParser.buildColoredAyahText`) and all `146` `DzikirDataCatalog` items (`DzikirTajwidFormatter.formatArabic`).
- **AC-03**: Mark-only Tajwid spans (e.g., `مَلَٰٓئِكَتِهِۦ`, `ٱلرَّحْمَٰنِ`, `جَنَّٰتٍ`) snap cleanly onto their host consonant cluster when attached to a word, while isolated `ٰ` test inputs (`"ٱ ل ٰ"`) remain unbroken.
- **AC-04**: `DzikirTajwidFormatter.detectInterCharacterRules` attaches Tanwin, Qalqalah, Ghunnah, Mad, and target consonant spans to complete consonant+mark grapheme clusters for both `0651+vowel` and `vowel+0651`.
- **AC-05**: `WaqafParser` annotations remain interactive (`WAQAF_ANNOTATION`, `AYAH_END_ANNOTATION`) without corrupting preceding cluster text or splitting Arabic letters from vowels.
- **AC-06**: `WordByWordAyah` slices align cleanly on `2:285` without splitting combining marks.
- **AC-07**: Dark Mode, Light Mode, Compact (`360dp`), Tablet/Expanded (`840dp+`), and `2.0x` font scaling pass visual & layout verification without clipping, overlapping harakat, or horizontal overflow.
- **AC-08**: All Python corpus validators (extended with cluster-atomicity checks), JVM unit tests, Android Lint (`0` errors), Debug & R8 Release builds, device UI screenshot audits, secret scan, and GitHub Actions CI pass.
