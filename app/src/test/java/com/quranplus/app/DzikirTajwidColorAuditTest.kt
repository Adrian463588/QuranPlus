package com.quranplus.app

import com.quranplus.app.core.ui.theme.QuranColors
import com.quranplus.app.features.dzikir.data.DzikirDataCatalog
import com.quranplus.app.features.dzikir.data.DzikirTajwidFormatter
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

class DzikirTajwidColorAuditTest {

    @Test
    fun GIVEN_incorrectGhunnahTags_WHEN_formatting_THEN_onlyDoubledNunOrMimIsColored() {
        val result = DzikirTajwidFormatter.formatArabic("اللَّهُمَّ", "[g[اللَّهُمَّ]]")
        assertTrue(result.spanStyles.filter { it.item.color == QuranColors.TajwidGhunnah }.all {
            result.text[it.start] in "نم" && it.start == result.text.indexOf('م')
        })
        val invalid = DzikirTajwidFormatter.formatArabic("اللَّهُ", "[g[اللَّ]]هُ")
        assertTrue(invalid.spanStyles.none { it.item.color == QuranColors.TajwidGhunnah })
    }

    @Test
    fun GIVEN_incorrectQalqalahTag_WHEN_readingWithVowel_THEN_doesNotTeachFalseBounce() {
        listOf("قَدِيرٌ" to "[q[قَ]]دِيرٌ", "خَوْفٍ" to "خَوْ[q[فٍ]]").forEach { (text, tag) ->
            val result = DzikirTajwidFormatter.formatArabic(text, tag)
            assertTrue(result.spanStyles.none { it.item.color == QuranColors.TajwidQalqalah })
            assertEquals(text, result.text)
        }
    }

    @Test
    fun GIVEN_qalqalahAtAyahStop_WHEN_formatting_THEN_marksFinalDalOnly() {
        val result = DzikirTajwidFormatter.formatArabic("أَحَدٌ ۝", "[q[أَحَدٌ]] ۝")
        val spans = result.spanStyles.filter { it.item.color == QuranColors.TajwidQalqalah }
        assertEquals(1, spans.size)
        assertEquals('د', result.text[spans.single().start])
    }

    @Test
    fun GIVEN_catalog_WHEN_togglingTajwid_THEN_preservesEveryArabicLetterHarakatAndStop() {
        DzikirDataCatalog.ALL_ITEMS.forEach { item ->
            listOf(true, false).forEach { enabled ->
                val formatted = DzikirTajwidFormatter.formatArabic(item.arabicText, item.tajwidTags, enabled)
                assertEquals(item.id, item.arabicText, formatted.text)
            }
        }
    }

    @Test
    fun GIVEN_vowelBeforeShaddah_WHEN_formatting_THEN_colorsTheWholeGhunnahCluster() {
        listOf("إِنَّ", "إِنَّ").forEach { text ->
            val formatted = DzikirTajwidFormatter.formatArabic(text)
            val start = text.indexOf('ن')
            assertTrue(formatted.spanStyles.any {
                it.item.color == QuranColors.TajwidGhunnah && it.start == start && it.end == text.length
            })
            assertEquals(text, formatted.text)
        }
    }

    @Test
    fun GIVEN_stopBoundary_WHEN_detectingConnectedRules_THEN_doesNotColorFollowingBa() {
        listOf("۝", "ۘ", "ۜ", "\n", ".", "،").forEach { stop ->
            listOf("مِنْ", "هُمْ").forEach { word ->
                val text = "$word $stop بَعْدِ"
                val formatted = DzikirTajwidFormatter.formatArabic(text)
                val ba = text.indexOf('ب')
                assertTrue("$text: stop must separate connected tajwid", formatted.spanStyles.none {
                    it.item.color != QuranColors.TextArabicDefault && it.start <= ba && it.end > ba
                })
                assertEquals(text, formatted.text)
            }
        }
    }

    @Test
    fun GIVEN_optionalWaqaf_WHEN_readingContinuously_THEN_keepsConnectedIqlab() {
        val text = "مِنْ ۚ بَعْدِ"
        val formatted = DzikirTajwidFormatter.formatArabic(text)
        val ba = text.indexOf('ب')
        assertTrue(formatted.spanStyles.any {
            it.item.color == QuranColors.TajwidIqlab && it.start <= ba && it.end > ba
        })
    }

    @Test
    fun GIVEN_reviewedHizib_WHEN_readingLetterNames_THEN_keepsLongVowelMarks() {
        val items = DzikirDataCatalog.ALL_ITEMS.associateBy { it.id }
        assertEquals(3, Regex("كٓهٰيٰعٓصٓ").findAll(items.getValue("bahr_03").arabicText).count())
        assertTrue(items.getValue("bahr_06").arabicText.contains("طٰسٓ"))
        assertTrue(items.getValue("bahr_06").arabicText.contains("حٰمٓ"))
        assertTrue(items.getValue("bahr_07").arabicText.contains("يٰسٓ سَقْفُنَا"))
        assertTrue(items.getValue("bahr_07").arabicText.contains("عٓسٓقٓ حِمَايَتُنَا"))
    }

    @Test
    fun GIVEN_letterNames_WHEN_coloringMad_THEN_distinguishesTabiiFromLazim() {
        val item = DzikirDataCatalog.ALL_ITEMS.first { it.id == "bahr_03" }
        val formatted = DzikirTajwidFormatter.formatArabic(item.arabicText, item.tajwidTags)
        val expected = mapOf('ك' to QuranColors.TajwidMadLazim, 'ه' to QuranColors.TajwidMad,
            'ي' to QuranColors.TajwidMad, 'ع' to QuranColors.TajwidMadLazim, 'ص' to QuranColors.TajwidMadLazim)
        expected.forEach { (letter, color) ->
            val offset = item.arabicText.indexOf(letter)
            assertTrue("$letter must use the reviewed mad type", formatted.spanStyles.any {
                it.start <= offset && it.end > offset && it.item.color == color
            })
            assertTrue("No wajib/jaiz label for isolated letter $letter", formatted.spanStyles.none {
                it.start <= offset && it.end > offset && it.item.color == QuranColors.TajwidMadWajib
            })
        }
    }

    @Test
    fun GIVEN_catalog_WHEN_formattingEveryEntry_THEN_rendersColoredTajwidSpans() {
        DzikirDataCatalog.ALL_ITEMS.forEach { item ->
            val formatted = DzikirTajwidFormatter.formatArabic(
                arabicText = item.arabicText,
                tajwidTags = item.tajwidTags,
                enableTajwid = true
            )
            val nonBaseSpans = formatted.spanStyles.filter { it.item.color != QuranColors.TextArabicDefault }
            assertTrue("${item.id} should render colored Tajwid spans", nonBaseSpans.isNotEmpty())
        }
    }

    @Test
    fun GIVEN_partialIqlabSourceTag_WHEN_formattingPair_THEN_colorsUncoveredFollowingLetter() {
        val text = "مِنْ بَعْدِ"
        val formatted = DzikirTajwidFormatter.formatArabic(
            arabicText = text,
            tajwidTags = "[i[مِنْ]] بَعْدِ"
        )
        val baStart = text.indexOf('ب')

        assertTrue(
            "The Iqlab color should cover the following Ba even when the source tag covers Nun only",
            formatted.spanStyles.any {
                it.item.color == QuranColors.TajwidIqlab && it.start <= baStart && it.end >= baStart + 2
            }
        )
    }

    @Test
    fun GIVEN_equalLengthMismatchedSource_WHEN_formattingArabic_THEN_doesNotApplyColorAtWrongOffsets() {
        val formatted = DzikirTajwidFormatter.formatArabic(
            arabicText = "كَتَبَ",
            tajwidTags = "[n[قَالَ]]"
        )

        assertTrue(
            "Unaligned source marks must not color display characters by coincidental string length",
            formatted.spanStyles.none { it.item.color != QuranColors.TextArabicDefault }
        )
    }

    @Test
    fun GIVEN_entireDzikirHizibWiridDoaCatalog_WHEN_formattingWithTajwid_THEN_noSpanSplitsArabicCluster() {
        fun isNonWaqafCombining(ch: Char): Boolean {
            val type = Character.getType(ch)
            val isCombining = type == Character.NON_SPACING_MARK.toInt() ||
                type == Character.COMBINING_SPACING_MARK.toInt() ||
                type == Character.ENCLOSING_MARK.toInt()
            return isCombining && ch !in setOf('ۖ', 'ۗ', 'ۘ', 'ۙ', 'ۚ', 'ۛ', 'ۜ', '۩', '۝', '۞')
        }

        DzikirDataCatalog.ALL_ITEMS.forEach { item ->
            val formatted = DzikirTajwidFormatter.formatArabic(item.arabicText, item.tajwidTags, enableTajwid = true)
            assertEquals(item.arabicText, formatted.text)
            formatted.spanStyles.forEach { span ->
                if (span.item.color != QuranColors.TextArabicDefault) {
                    assertFalse(
                        "${item.id}: span starts on combining mark at ${span.start} -> '${formatted.text.substring(span.start, span.end)}'",
                        isNonWaqafCombining(formatted.text[span.start])
                    )
                    if (span.end < formatted.text.length) {
                        assertFalse(
                            "${item.id}: span ends before trailing harakat at ${span.end} -> '${formatted.text.substring(span.start, span.end)}'",
                            isNonWaqafCombining(formatted.text[span.end])
                        )
                    }
                }
            }
        }
    }

    @Test
    fun GIVEN_tanwinAndBothShaddahOrders_WHEN_formattingArabic_THEN_colorsFullClusterWithoutSplitting() {
        val text = "عَذَابٌ شَدِيدٌ وَرَبِّي نُفَرِّقُ"
        val formatted = DzikirTajwidFormatter.formatArabic(text, enableTajwid = true)
        assertEquals(text, formatted.text)

        val baTanwinStart = text.indexOf('ب')
        assertTrue(
            "Tanwin Ikhfa span must start on host letter 'بٌ', not bare dammatan",
            formatted.spanStyles.any {
                it.item.color == QuranColors.TajwidIkhfa && it.start == baTanwinStart && it.end >= baTanwinStart + 2
            }
        )
    }

    @Test
    fun GIVEN_hizibAnNashrPart1_WHEN_formatting_THEN_preservesRabbiAlAliyyiAlMutamarridatiWithoutFalseIdgham() {
        val item = DzikirDataCatalog.ALL_ITEMS.first { it.id == "nashr_01" }
        val on = DzikirTajwidFormatter.formatArabic(item.arabicText, item.tajwidTags, enableTajwid = true)
        val off = DzikirTajwidFormatter.formatArabic(item.arabicText, item.tajwidTags, enableTajwid = false)

        assertEquals(item.arabicText, on.text)
        assertEquals(item.arabicText, off.text)
        assertTrue(on.text.contains("بِرَبِّي"))
        assertTrue(on.text.contains("الْعَلِيِّ"))
        assertTrue(on.text.contains("الْمُتَمَرِّدَةِ"))

        // Code point verification: both shaddah+kasrah orders present without substituting fathah U+064E
        assertTrue(on.text.contains("ب\u0650\u0651ي"))
        assertTrue(on.text.contains("ي\u0651\u0650"))
        assertTrue(on.text.contains("ر\u0651\u0650"))

        val mutamarridatiStart = on.text.indexOf("الْمُتَمَرِّدَةِ")
        val mutamarridatiEnd = mutamarridatiStart + "الْمُتَمَرِّدَةِ".length
        assertTrue(
            "الْمُتَمَرِّدَةِ contains no nun sakinah/tanwin and must not carry Idgham Bilaghunnah color",
            on.spanStyles.none {
                it.item.color == QuranColors.TajwidIdghamBila &&
                    maxOf(it.start, mutamarridatiStart) < minOf(it.end, mutamarridatiEnd)
            }
        )
    }

    @Test
    fun GIVEN_syntheticEdgeInputsAndBothCombiningOrders_WHEN_formatting_THEN_idempotentAndClusterSafe() {
        val empty = DzikirTajwidFormatter.formatArabic("", enableTajwid = true)
        assertEquals("", empty.text)

        val mixed = "بَّ بِّ بُّ | بَّ بِّ بُّ | إِنِّي إِنِّي | مَنْ خَوْفٍ | mixed Latin 2:285"
        val first = DzikirTajwidFormatter.formatArabic(mixed, enableTajwid = true)
        val second = DzikirTajwidFormatter.formatArabic(first.text, enableTajwid = true)
        assertEquals(mixed, first.text)
        assertEquals(first.text, second.text)
        assertEquals(first.spanStyles, second.spanStyles)
    }
}
