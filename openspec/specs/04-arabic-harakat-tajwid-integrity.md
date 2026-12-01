# OpenSpec SDD: 04-arabic-harakat-tajwid-integrity

## Metadata
- **Specification ID**: BUG-S3-ARABIC-HARAKAT-001 / BUG-S3-ARABIC-TYPOGRAPHY-002
- **Title**: Quran, Hizib, Dzikir, Wirid & Doa — Harakat, Tajwid Cluster & Arabic Rendering Integrity
- **Target Platform**: Android 12+ (API 32+), Kotlin 2.0+, Jetpack Compose, Material 3, KMM Shared Domain
- **Methodology**: OpenSpec Spec-Driven Development + Superpowers + Systematic Debugging + Ponytail + Karpathy + Taste Skill + DRY + SOLID + KISS + YAGNI
- **Scope**: Shared Arabic typography (`Type.kt`), shared Tajwid span alignment & cluster integrity (`TajwidParser.kt`, `DzikirTajwidFormatter.kt`, `TajwidLegendSheet.kt`), Waqaf boundary verification (`WaqafParser.kt`), Hizib An-Nashr tag accuracy (`DzikirDataCatalog.kt`), and corpus-wide validation (`scripts/validate_quran_corpus.py`, `scripts/validate_dzikir_corpus.py`)

---

## 1. Empirical Root-Cause Diagnosis

Audited before code changes across all `6,236` ayahs (`quranplus.db`), `77,429` word-by-word entries, `146` Dzikir/Hizib/Wirid/Doa entries (`DzikirDataCatalog.kt`), `54` Tahsin lessons (`tahsin_seed.json`), Gharib entries (`GharibModels.kt`), bundled fonts (`kitab.ttf`, `uthman.otf`, `noto_naskh_arabic_ui.ttf`), and live Compose UI renders on real Android hardware (`SM_T975`, `SM_G988B`):

1. **Source Data Integrity (RULED OUT as corruption for Quran & Hizib)**:
   - **TC-AR-001 (QS 2:285)**: `رَّبِّهِۦ` (`U+0631 U+0651 U+064E U+0628 U+0651 U+0650 U+0647 U+0650 U+06E6`) and `نُفَرِّقُ` (`U+0646 U+064F U+0641 U+064E U+0631 U+0651 U+0650 U+0642 U+064F`).
   - **TC-AR-002 (QS 3:193)**: `بِرَبِّكُمْ` (`U+0651 U+0650`), `وَكَفِّرْ` (`U+0651 U+0650`), `سَيِّـَٔاتِنَا` (`U+0651 U+0650`).
   - **TC-AR-003 (QS 3:195)**: `سَيِّـَٔاتِهِمْ` (`U+0651 U+0650`) and `ثَوَابًۭا` (`U+062B U+064E U+0648 U+064E U+0627 U+0628 U+064B U+06ED U+0627` — valid tanwin fathatan + Uthmani small low meem `U+06ED` + alif).
   - **TC-AR-004 (QS 3:199)**: `رَبِّهِمْ` (`U+0651 U+0650`).
   - Byte-verified identical on base letters and harakat against `api.quran.com/api/v4/quran/verses/uthmani`, `api.alquran.cloud`, and `equran.id/api/v2/surat/{2,3}` (Kemenag RI). Across `6,236` ayahs: `U+FFFD = 0`, bidi control marks = `0`, `shaddah+vowel = 22,686`, `vowel+shaddah = 0`.
   - **TC-AR-005 (Hizib An-Nashr Part 1, `nashr_01`, Abu Hasan Asy-Syadzili)**: `بِرَبِّي` (`U+0650 U+0651`), `الْعَلِيِّ` (`U+0651 U+0650`), and `الْمُتَمَرِّدَةِ` (`U+0651 U+0650`) store valid Arabic harakat (`U+0650` kasrah, `U+0651` shaddah), and quote QS Ghafir (`40:27`) in legitimate Imla'i devotional orthography. Source Arabic text was preserved verbatim; only a spurious non-existent `[u[رِّ]]` Idgham Bilaghunnah tag on `الْمُتَمَرِّدَةِ` in `nashr_01.tajwidTags` was removed.
2. **Font Glyph & OpenType Audit (`kitab.ttf` vs `uthman.otf` vs `noto_naskh_arabic_ui.ttf`)**:
   - `kitab.ttf` (`Kitab`, `Version 1.000`, SHA-256 `d3f061fcae9373b5787acf5c9599a55c4c16476c837a4cfe9e6c4bb867959d2a`, `supports_ss05 = False`, `GSUB = [calt, ccmp, fina, init, medi, rlig]`, `GPOS = [curs, kern, mark, mkmk, rlig]`): uses `glyph00366` for `uni0651 + uni0650` (`+268y` shaddah over reused `uni064E` contour at `y=1296..1590`) above the base letter, causing visual confusion with `بَّ` across all golden cases. Note: Amiri's `'ss05'` toggle is inapplicable because `kitab.ttf` is not Amiri and lacks `ss05`.
   - `uthman.otf` (`KFGQPC Uthman Taha Naskh`, `Version 0.10`, SHA-256 `db229c0b427bd24bbc2aee0b6bd5629c019cbd1b1e1540672d2bc62bff3e53cd`, `supports_ss05 = False`): misses 24 Uthmani Quran codepoints (`ٱ`, `ۦ`, `ۖ..ۛ`, `۝`, etc.) and lacks `0650+0651` ligatures (`بِرَبِّي` inconsistent vs `الْعَلِيِّ`).
   - `noto_naskh_arabic_ui.ttf` (`Noto Naskh Arabic UI`, `Version 1.08 uh`, SHA-256 `61e022fdf23df726b4fdf2e5022c166c97ec4b3846c5dbb76fc0922798a2083a`, Google SIL OFL 1.1, `GDEF=True`, `GSUB=[ccmp, fina, init, liga, locl, medi, rlig, tnum]`, `GPOS=[mark, mkmk]`, `supports_ss05 = False`): omits shaddah+kasrah above-base ligature and consistently places **shaddah above** the base consonant and **kasrah below** the base consonant for both `0651+0650` and `0650+0651`, covering `75/76` corpus Arabic codepoints (`U+08D6` is already converted to `ع` by `WaqafParser`) with `0` tofu.
3. **Tajwid Cluster Splitting, Waqaf `'ع'` False Positive & Light-Theme Ink**:
   - `TajwidParser.kt` split `SpanStyle` ranges inside combining clusters (`13,962` start-on-mark splits and `19,194` end-before-mark splits across `6,236` ayahs, e.g., `مِن رَّبِّهِۦ`, `ثَوَابًۭا مِّنْ`), and returned unstyled `AnnotatedString(arabicText)` when `enableTajwid = false` (dark text in dark mode).
   - `DzikirTajwidFormatter.kt` inherited raw cluster splits (`276` in `DzikirDataCatalog`), split Tanwin spans starting directly on `Mn` marks (`296` simulated splits), and `DzikirDataCatalog` had a bogus `[u[رِّ]]` tag on `الْمُتَمَرِّدَةِ` (`nashr_01`).
   - `WaqafParser.annotateWaqafMarkers` colored regular Arabic consonant `'ع'` inside normal words (`سَمِعْنَا`, `عَنَّا`, `عِندَ`, `خَٰشِعِينَ`) as Ruku markers.
   - `DzikirCard` & `AyahActionBottomSheet` hardcoded `QuranColors.TextArabicDefault` (`0xFFFFFFFF`) instead of `MaterialTheme.colorScheme.onSurface`.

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

- **AC-01**: Golden Quran cases (`2:285` `رَّبِّهِۦ` & `نُفَرِّقُ`; `3:193` `بِرَبِّكُمْ`, `وَكَفِّرْ`, `سَيِّـَٔاتِنَا`; `3:195` `سَيِّـَٔاتِهِمْ`, `ثَوَابًۭا`; `3:199` `رَبِّهِمْ`) and `Hizib An-Nashr` Part 1 (`بِرَبِّي`, `الْعَلِيِّ`, `الْمُتَمَرِّدَةِ`) render with unbroken clusters and unmistakable kasrah below the base consonant.
- **AC-02**: `0` start-on-mark and `0` end-before-mark Tajwid `SpanStyle` splits across all `6,236` ayahs (`TajwidParser.buildColoredAyahText`) and all `146` `DzikirDataCatalog` items (`DzikirTajwidFormatter.formatArabic`).
- **AC-03**: Mark-only Tajwid spans (e.g., `مَلَٰٓئِكَتِهِۦ`, `ٱلرَّحْمَٰنِ`, `جَنَّٰتٍ`) snap cleanly onto their host consonant cluster when attached to a word, while isolated `ٰ` test inputs (`"ٱ ل ٰ"`) remain unbroken.
- **AC-04**: `DzikirTajwidFormatter.detectInterCharacterRules` attaches Tanwin, Qalqalah, Ghunnah, Mad, and target consonant spans to complete consonant+mark grapheme clusters for both `0651+vowel` and `vowel+0651`.
- **AC-05**: `WaqafParser` annotations remain interactive (`WAQAF_ANNOTATION`, `AYAH_END_ANNOTATION`) without corrupting preceding cluster text, miscoloring word-internal `'ع'`, or breaking dark-mode visibility when Tajwid is OFF.
- **AC-06**: `WordByWordAyah` slices align cleanly on `2:285` without splitting combining marks.
- **AC-07**: Dark Mode, Light Mode, Compact (`360dp`), Tablet/Expanded (`840dp+`), and `2.0x` font scaling pass visual & layout verification without clipping, overlapping harakat, or horizontal overflow.
- **AC-08**: All Python corpus validators (extended with golden verse/font checksum/cluster-atomicity checks), JVM unit tests (`TC-AR-001`..`TC-AR-006`), Android Lint (`0` errors), Debug & R8 Release builds, Before/After device UI screenshot audits, secret scan, and GitHub Actions CI pass.
