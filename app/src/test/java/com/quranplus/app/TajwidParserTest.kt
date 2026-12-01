package com.quranplus.app

import androidx.compose.ui.graphics.Color
import com.quranplus.app.core.utils.TajwidParser
import com.quranplus.app.core.utils.TajwidTagCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TajwidParserTest {

    @Test
    fun GIVEN_plainArabic_WHEN_buildColoredAyahText_THEN_returnsAnnotatedString() {
        val plainText = "إِنَّ اللَّهَ مَعَ الصَّابِرِينَ وَقُلْ رَبِّ أَعُوذُ بِكَ مِنْ هَمَزَاتِ الشَّيَاطِينِ"
        val annotated = TajwidParser.buildColoredAyahText(
            arabicText = plainText,
            tajwidTags = null,
            enableTajwid = true
        )

        assertNotNull(annotated)
        assertTrue(annotated.text.isNotEmpty())
        assertTrue(
            annotated.getStringAnnotations(TajwidParser.TAJWID_ANNOTATION, 0, annotated.length).isEmpty()
        )
    }

    @Test
    fun GIVEN_plainArabicWithoutSourceTags_WHEN_extractOccurrences_THEN_returnsEmpty() {
        val occurrences = TajwidParser.extractTajwidOccurrences("إِنَّ اللَّهَ مَعَ الصَّابِرِينَ")

        assertTrue(occurrences.isEmpty())
    }

    @Test
    fun GIVEN_disabledTajwid_WHEN_buildColoredAyahText_THEN_returnsPlainText() {
        val plainText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
        val annotated = TajwidParser.buildColoredAyahText(
            arabicText = plainText,
            tajwidTags = null,
            enableTajwid = false
        )

        assertNotNull(annotated)
        assertTrue(annotated.text == plainText)
    }

    @Test
    fun GIVEN_databaseBracketTags_WHEN_parseBracketTags_THEN_preservesTextAndSourceSpans() {
        val taggedText = "[h:1[ٱ] [l[ل] [n[ـٰ]"

        val parsed = TajwidParser.parseBracketTags(taggedText)

        assertEquals("ٱ ل ٰ", parsed.text)
        assertEquals(3, parsed.spans.size)
        assertEquals(TajwidParser.TajwidType.HAMZAT_WASL, parsed.spans[0].type)
        assertEquals("h:1", parsed.spans[0].sourceTag)
        assertEquals(TajwidParser.TajwidType.LAM_SHAMSIYYAH, parsed.spans[1].type)
        assertEquals(TajwidParser.TajwidType.MAD_TABII, parsed.spans[2].type)
        assertTrue(parsed.unknownTags.isEmpty())
        assertFalse(parsed.malformed)
    }

    @Test
    fun GIVEN_bundledBismillahMarkup_WHEN_parseBracketTags_THEN_matchesStoredArabicCodepoints() {
        val taggedText =
            "بِسْمِ [h:1[ٱ]للَّهِ [h:2[ٱ][l[ل]رَّحْمَ[n[ـٰ]نِ " +
                "[h:3[ٱ][l[ل]رَّح[p[ِي]مِ"

        val parsed = TajwidParser.parseBracketTags(taggedText)

        assertEquals("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", parsed.text)
        assertEquals(7, parsed.spans.size)
        assertTrue(parsed.unknownTags.isEmpty())
    }

    @Test
    fun GIVEN_databaseBracketTagsWithVerseSuffix_WHEN_buildColoredAyahText_THEN_annotationsRemainClickable() {
        val taggedText = "[h:1[ٱ] [q[قْ]"
        val parsed = TajwidParser.parseBracketTags(taggedText)
        val annotated = TajwidParser.buildColoredAyahText(
            arabicText = "${parsed.text} (١) ",
            tajwidTags = taggedText,
            enableTajwid = true
        )

        assertEquals("ٱ قْ (١) ", annotated.text)
        assertEquals(
            "HAMZAT_WASL",
            annotated.getStringAnnotations(
                TajwidParser.TAJWID_ANNOTATION,
                0,
                1
            ).single().item
        )
        assertEquals(
            "q",
            annotated.getStringAnnotations(
                TajwidParser.TAJWID_SOURCE_ANNOTATION,
                2,
                4
            ).single().item
        )
    }

    @Test
    fun GIVEN_unknownBracketTag_WHEN_parseBracketTags_THEN_failsClosedWithoutGuessing() {
        val parsed = TajwidParser.parseBracketTags("[z[ب]")

        assertEquals("ب", parsed.text)
        assertTrue(parsed.spans.isEmpty())
        assertEquals(setOf("z"), parsed.unknownTags)
        assertFalse(parsed.malformed)
    }

    @Test
    fun GIVEN_unknownBracketTag_WHEN_buildColoredAyahText_THEN_noKnownSpanIsRendered() {
        val annotated = TajwidParser.buildColoredAyahText(
            arabicText = "بِسْمِ",
            tajwidTags = "[z[بِسْمِ]"
        )

        assertTrue(
            annotated.getStringAnnotations(TajwidParser.TAJWID_ANNOTATION, 0, annotated.length)
                .isEmpty()
        )
    }

    @Test
    fun GIVEN_sourceAndDisplayCharactersDoNotMatch_WHEN_buildColoredAyahText_THEN_colorIsNotFabricated() {
        val annotated = TajwidParser.buildColoredAyahText(
            arabicText = "ت",
            tajwidTags = "[h[ب]",
            enableTajwid = true
        )

        assertEquals("ت", annotated.text)
        assertTrue(annotated.getStringAnnotations(TajwidParser.TAJWID_ANNOTATION, 0, 1).isEmpty())
    }

    @Test
    fun GIVEN_nestedSourceTags_WHEN_parseBracketTags_THEN_preservesInnerAndOuterSpans() {
        val parsed = TajwidParser.parseBracketTags("[o[ُوٓ[s[اْ]ۚ]")

        assertEquals("ُوٓاْۚ", parsed.text)
        assertFalse(parsed.malformed)
        assertEquals(2, parsed.spans.size)
        assertTrue(parsed.spans.any { it.type == TajwidParser.TajwidType.MAD_WAJIB_JAIZ })
        assertTrue(parsed.spans.any { it.type == TajwidParser.TajwidType.SILENT })
    }

    @Test
    fun GIVEN_reviewedSourceTagCatalog_WHEN_resolvingTags_THEN_everyTagHasTypedRule() {
        TajwidTagCatalog.mappings.forEach { mapping ->
            assertNotNull(TajwidParser.TajwidType.fromSourceTag(mapping.sourceTag))
        }
    }

    @Test
    fun GIVEN_surah3Ayah4WithTatweelAndTanwin_WHEN_buildColoredAyahText_THEN_appliesTajwidColorsAccurately() {
        val displayArabic = "مِن قَبْلُ هُدًۭى لِّلنَّاسِ وَأَنزَلَ ٱلْفُرْقَانَ ۗ إِنَّ ٱلَّذِينَ كَفَرُوا۟ بِـَٔايَٰتِ ٱللَّهِ لَهُمْ عَذَابٌۭ شَدِيدٌۭ ۗ وَٱللَّهُ عَزِيزٌۭ ذُو ٱنتِقَامٍۗ (٤) "
        val tajwidTags = "مِ[f:128[ن ق]َ[q:129[بْ]لُ هُ[u:968[دًى ل]ِّل[g[نّ]َاسِ وَأَ[f:91[نز]َلَ [h:1726[ٱ]لْفُرْقَانَ\u200cۗ إِ[g[نّ]َ [h:24[ٱ]لَّذِينَ كَفَرُو[s[اْ] بِـَٔـايَ[n[ـٰ]تِ [h:322[ٱ]للَّهِ لَهُمْ عَذَا[f:1727[بٌ ش]َدِي[a:1728[دٌ\u200cۗ و]َ[h:72[ٱ]للَّهُ عَزِي[f:1729[زٌ ذ]ُو [h:1730[ٱ][f:1731[نت]ِق[p[َا]مٍ"

        val annotated = TajwidParser.buildColoredAyahText(
            arabicText = displayArabic,
            tajwidTags = tajwidTags,
            enableTajwid = true
        )

        assertNotNull(annotated)
        val tajwidAnnotations = annotated.getStringAnnotations(TajwidParser.TAJWID_ANNOTATION, 0, annotated.length)
        assertTrue("Tajweed annotations should not be empty for Surah 3:4", tajwidAnnotations.isNotEmpty())
        assertTrue(tajwidAnnotations.any { it.item == "IKHFA_HAQIQI" })
        assertTrue(tajwidAnnotations.any { it.item == "QALQALAH" })
        assertTrue(tajwidAnnotations.any { it.item == "IDGHAM_BILAGHUNNAH" })
        assertTrue(tajwidAnnotations.any { it.item == "GHUNNAH" })
    }

    @Test
    fun GIVEN_surah2Ayah4WithAlifHamzaVariants_WHEN_buildColoredAyahText_THEN_alignsAndColors() {
        val displayArabic = "وَٱلَّذِينَ يُؤْمِنُونَ بِمَآ أُنزِلَ إِلَيْكَ وَمَآ أُنزِلَ مِن قَبْلِكَ وَبِٱلْءَاخِرَةِ هُمْ يُوقِنُونَ (٤) "
        val tajwidTags = "وَ[h:9999[ٱ]لَّذِينَ يُؤْمِنُونَ بِم[o[َآ] أُ[f:17[نز]ِلَ إِلَيْكَ وَم[o[َآ] أُ[f:17[نز]ِلَ مِ[f:18[ن ق]َ[q:19[بْ]لِكَ وَبِ[h:20[ٱ]لْأَخِرَةِ هُمْ يُوقِن[p[ُو]نَ"

        val annotated = TajwidParser.buildColoredAyahText(
            arabicText = displayArabic,
            tajwidTags = tajwidTags,
            enableTajwid = true
        )

        assertNotNull(annotated)
        val tajwidAnnotations = annotated.getStringAnnotations(TajwidParser.TAJWID_ANNOTATION, 0, annotated.length)
        assertTrue("Tajweed annotations should not be empty for Surah 2:4", tajwidAnnotations.isNotEmpty())
    }

    @Test
    fun GIVEN_alBaqarah285_WHEN_buildColoredAyahText_THEN_preservesRabbihiNufarriquCodepointsAndAtomicClusters() {
        val display285 = "ءَامَنَ ٱلرَّسُولُ بِمَآ أُنزِلَ إِلَيْهِ مِن رَّبِّهِۦ وَٱلْمُؤْمِنُونَ ۚ كُلٌّ ءَامَنَ بِٱللَّهِ وَمَلَٰٓئِكَتِهِۦ وَكُتُبِهِۦ وَرُسُلِهِۦ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِّن رُّسُلِهِۦ ۚ وَقَالُوا۟ سَمِعْنَا وَأَطَعْنَا ۖ غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ ٱلْمَصِيرُ"
        val tags285 = "ءَامَنَ [h:1708[ٱ][l[ل]رَّسُولُ بِم[o[َآ] أُ[f:17[نز]ِلَ إِلَيْهِ م[u:192[ِن ر]َّبِّه[n[ِۦ] وَ[h:1709[ٱ]لْمُؤْمِنُونَ‌ۚ كُلٌّ ءَامَنَ بِ[h:32[ٱ]للَّهِ وَمَلَ[o[ـٰٓ]ئِكَتِه[n[ِۦ] وَكُتُبِه[n[ِۦ] وَرُسُلِه[n[ِۦ] لَا نُفَرِّقُ بَيْنَ أَحَ[a:1710[دٍ م]ّ[u:1711[ِن ر]ُّسُلِه[n[ِۦ]‌ۚ وَقَالُو[s[اْ] سَمِعْنَا وَأَطَعْنَا‌ۖ غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ [h:1712[ٱ]لْمَص[p[ِي]رُ"

        val colored = TajwidParser.buildColoredAyahText(display285, tags285, enableTajwid = true)
        val plain = TajwidParser.buildColoredAyahText(display285, tags285, enableTajwid = false)

        // Core text preservation invariant
        assertEquals(display285, colored.text)
        assertEquals(display285, plain.text)
        assertTrue(colored.text.contains("رَّبِّهِۦ"))
        assertTrue(colored.text.contains("نُفَرِّقُ"))

        // No span or annotation may start on or cut off combining harakat from their host consonant
        colored.spanStyles.forEach { span ->
            if (!(span.start == 0 && span.end == colored.text.length)) {
                assertFalse(
                    "Span starts inside combining cluster at ${span.start}: '${colored.text.substring(span.start, span.end)}'",
                    isNonWaqafCombining(colored.text[span.start])
                )
                if (span.end < colored.text.length) {
                    assertFalse(
                        "Span ends before trailing harakat at ${span.end}: '${colored.text.substring(span.start, span.end)}'",
                        isNonWaqafCombining(colored.text[span.end])
                    )
                }
            }
        }
        colored.getStringAnnotations(TajwidParser.TAJWID_ANNOTATION, 0, colored.length).forEach { ann ->
            assertFalse(
                "Annotation '${ann.item}' starts on combining mark at ${ann.start}",
                isNonWaqafCombining(colored.text[ann.start])
            )
            if (ann.end < colored.text.length) {
                assertFalse(
                    "Annotation '${ann.item}' splits before trailing harakat at ${ann.end}",
                    isNonWaqafCombining(colored.text[ann.end])
                )
            }
        }

        // Specifically verify 'مِن رَّ' keeps 'رَّ' intact and 'مَلَٰٓ' keeps 'لَٰٓ' intact
        val idghamSpans = colored.getStringAnnotations(TajwidParser.TAJWID_ANNOTATION, 0, colored.length)
            .filter { it.item == TajwidParser.TajwidType.IDGHAM_BILAGHUNNAH.name }
        assertTrue(
            "مِن رَّ span must include trailing shaddah+fatha on رَّ",
            idghamSpans.any { colored.text.substring(it.start, it.end) == "ن رَّ" }
        )
        val malaikahSpan = colored.getStringAnnotations(TajwidParser.TAJWID_ANNOTATION, 0, colored.length)
            .first { colored.text.substring(it.start, it.end).contains("ٰٓ") }
        assertEquals("لَٰٓ", colored.text.substring(malaikahSpan.start, malaikahSpan.end))
    }

    @Test
    fun GIVEN_disabledTajwidAndExplicitBaseTextColor_WHEN_buildColoredAyahText_THEN_appliesBaseTextColorSpan() {
        val sample = "رَّبِّهِۦ نُفَرِّقُ"
        val annotated = TajwidParser.buildColoredAyahText(
            arabicText = sample,
            tajwidTags = null,
            enableTajwid = false,
            baseTextColor = Color.White
        )

        assertEquals(sample, annotated.text)
        assertTrue(
            "Disabled Tajwid output must still carry baseTextColor so ClickableText remains visible in dark mode",
            annotated.spanStyles.any {
                it.start == 0 && it.end == sample.length && it.item.color == Color.White
            }
        )
    }

    @Test
    fun GIVEN_aliImran193_195_199_WHEN_buildColoredAyahText_THEN_preservesGoldenShaddahKasrahAndTanwinClusters() {
        val cases = listOf(
            // TC-AR-002: Ali 'Imran 3:193
            Triple(
                "رَّبَّنَآ إِنَّنَا سَمِعْنَا مُنَادِيًۭا يُنَادِى لِلْإِيمَٰنِ أَنْ ءَامِنُوا۟ بِرَبِّكُمْ فَـَٔامَنَّا ۚ رَبَّنَا فَٱغْفِرْ لَنَا ذُنُوبَنَا وَكَفِّرْ عَنَّا سَيِّـَٔاتِنَا وَتَوَفَّنَا مَعَ ٱلْأَبْرَارِۚ",
                "رَّبَّن[o[َآ] إِ[g[نّ]َنَا سَمِعْنَا مُنَادِ[a:2505[يًا ي]ُنَادِى لِلْإِيمَ[n[ـٰ]نِ أَنْ ءَامِنُو[s[اْ] بِرَبِّكُمْ فَـَٔـامَ[g[نّ]َا‌ۚ رَبَّنَا فَ[h:1791[ٱ]غْفِرْ لَنَا ذُنُوبَنَا وَكَفِّرْ عَ[g[نّ]َا سَيِّـَٔـاتِنَا وَتَوَفَّنَا مَعَ [h:2506[ٱ]لْأَ[q:2507[بْ]ر[p[َا]رِ",
                listOf("بِرَبِّكُمْ", "وَكَفِّرْ", "سَيِّـَٔاتِنَا")
            ),
            // TC-AR-003: Ali 'Imran 3:195 (includes Sayyi'atihim and Thawaban tanwin + small low meem ۭ)
            Triple(
                "فَٱسْتَجَابَ لَهُمْ رَبُّهُمْ أَنِّى لَآ أُضِيعُ عَمَلَ عَٰمِلٍۢ مِّنكُم مِّن ذَكَرٍ أَوْ أُنثَىٰ ۖ بَعْضُكُم مِّنۢ بَعْضٍۢ ۖ فَٱلَّذِينَ هَاجَرُوا۟ وَأُخْرِجُوا۟ مِن دِيَٰرِهِمْ وَأُوذُوا۟ فِى سَبِيلِى وَقَٰتَلُوا۟ وَقُتِلُوا۟ لَأُكَفِّرَنَّ عَنْهُمْ سَيِّـَٔاتِهِمْ وَلَأُدْخِلَنَّهُمْ جَنَّٰتٍۢ تَجْرِى مِن تَحْتِهَا ٱلْأَنْهَٰرُ ثَوَابًۭا مِّنْ عِندِ ٱللَّهِ ۗ وَٱللَّهُ عِندَهُۥ حُسْنُ ٱلثَّوَابِ",
                "فَ[h:9999[ٱ]سْتَجَابَ لَهُمْ رَبُّهُمْ أَ[g[نّ]ِى ل[o[َآ] أُضِيعُ عَمَلَ عَ[n[ـٰ]مِ[a:2510[لٍ م]ِّ[f:344[نك][w:431[ُم م]ِّ[f:2511[ن ذ]َكَرٍ أَوْ أُ[f:1867[نث]َىٰ‌ۖ بَعْضُك[w:2512[ُم م]ّ[i:1862[ِنۢ ب]َعْ[f:2513[ضٍ‌ۖ ف]َ[h:2514[ٱ]لَّذِينَ هَاجَرُو[s[اْ] وَأُخْرِجُو[s[اْ] مِ[f:432[ن د]ِيَ[n[ـٰ]رِهِمْ وَأُوذُو[s[اْ] فِى سَبِيلِى وَقَ[n[ـٰ]تَلُو[s[اْ] وَقُتِلُو[s[اْ] لَأُكَفِّرَ[g[نّ]َ عَنْهُمْ سَيِّـَٔـاتِهِمْ وَلَأُ[q:2515[دْ]خِلَ[g[نّ]َهُمْ جَ[g[نّ]َ[n[ـٰ][f:119[تٍ ت]َ[q:120[جْ]رِى مِ[f:121[ن ت]َحْتِهَا [h:122[ٱ]لْأَنْهَ[n[ـٰ]رُ ثَوَا[a:2516[بًا م]ِّنْ عِ[f:398[ند]ِ [h:399[ٱ]للَّهِ‌ۗ وَ[h:72[ٱ]للَّهُ عِ[f:719[ند]َهُ[n[ۥ] حُسْنُ [h:2517[ٱ][l[ل]ثَّو[p[َا][q[ب]ِ",
                listOf("سَيِّـَٔاتِهِمْ", "ثَوَابًۭا", "أَنِّى")
            ),
            // TC-AR-004: Ali 'Imran 3:199
            Triple(
                "وَإِنَّ مِنْ أَهْلِ ٱلْكِتَٰبِ لَمَن يُؤْمِنُ بِٱللَّهِ وَمَآ أُنزِلَ إِلَيْكُمْ وَمَآ أُنزِلَ إِلَيْهِمْ خَٰشِعِينَ لِلَّهِ لَا يَشْتَرُونَ بِـَٔايَٰتِ ٱللَّهِ ثَمَنًۭا قَلِيلًا ۗ أُو۟لَٰٓئِكَ لَهُمْ أَجْرُهُمْ عِندَ رَبِّهِمْ ۗ إِنَّ ٱللَّهَ سَرِيعُ ٱلْحِسَابِ",
                "وَإِ[g[نّ]َ مِنْ أَهْلِ [h:545[ٱ]لْكِتَ[n[ـٰ]بِ لَم[a:2527[َن ي]ُؤْمِنُ بِ[h:32[ٱ]للَّهِ وَم[o[َآ] أُ[f:17[نز]ِلَ إِلَيْكُمْ وَم[o[َآ] أُ[f:17[نز]ِلَ إِلَيْهِمْ خَ[n[ـٰ]شِعِينَ لِلَّهِ لَا يَشْتَرُونَ بِـَٔـايَ[n[ـٰ]تِ [h:322[ٱ]للَّهِ ثَمَ[f:208[نًا ق]َلِيلاً‌ۗ أُ[s[وْ]لَ[o[ـٰٓ]ئِكَ لَهُمْ أَ[q:331[جْ]رُهُمْ عِ[f:264[ند]َ رَبِّهِمْ‌ۗ إِ[g[نّ]َ [h:80[ٱ]للَّهَ سَرِيعُ [h:1112[ٱ]لْحِس[p[َا][q[ب]ِ",
                listOf("رَبِّهِمْ")
            )
        )

        cases.forEach { (display, tags, targets) ->
            val withTajwid = TajwidParser.buildColoredAyahText(display, tags, enableTajwid = true, baseTextColor = Color.White)
            val withoutTajwid = TajwidParser.buildColoredAyahText(display, tags, enableTajwid = false, baseTextColor = Color.White)
            assertEquals(display, withTajwid.text)
            assertEquals(display, withoutTajwid.text)
            targets.forEach { target ->
                assertTrue("Target '$target' missing in output", withTajwid.text.contains(target))
            }
            assertNoSplitCombiningClusters(withTajwid)
        }
    }

    @Test
    fun GIVEN_syntheticCombiningMarksEmptyAndMixedText_WHEN_formatting_THEN_idempotentAndClusterSafe() {
        val empty = TajwidParser.buildColoredAyahText("", null, enableTajwid = true, baseTextColor = Color.White)
        assertEquals("", empty.text)

        val synthetic = "بَّ بِّ بُّ | بَّ بِّ بُّ | بً بٍ بٌ | بْ بۡ | مَٰنِ | QS 2:285 رَّبِّهِۦ (rabbihi)"
        val tagged = "[g[مّ]]َٰنِ [q[قْ]] QS 2:285 [u[ر]]َّبِّهِۦ"
        val firstPass = TajwidParser.buildColoredAyahText(synthetic, null, enableTajwid = true, baseTextColor = Color.White)
        val secondPass = TajwidParser.buildColoredAyahText(firstPass.text, null, enableTajwid = true, baseTextColor = Color.White)
        assertEquals(synthetic, firstPass.text)
        assertEquals(firstPass.text, secondPass.text)
        assertNoSplitCombiningClusters(firstPass)

        // Verify explicit kasrah U+0650 and shaddah U+0651 preservation in both orders
        assertTrue(synthetic.contains("ب\u0651\u0650"))
        assertTrue(synthetic.contains("ب\u0650\u0651"))
        assertTrue(synthetic.contains("ب\u0651\u064E"))

        val withMixedTags = TajwidParser.buildColoredAyahText("مَٰنِ قْ QS 2:285 رَّبِّهِۦ", tagged, enableTajwid = true, baseTextColor = Color.White)
        assertEquals("مَٰنِ قْ QS 2:285 رَّبِّهِۦ", withMixedTags.text)
        assertNoSplitCombiningClusters(withMixedTags)
    }

    private fun assertNoSplitCombiningClusters(annotated: androidx.compose.ui.text.AnnotatedString) {
        annotated.spanStyles.forEach { span ->
            if (!(span.start == 0 && span.end == annotated.text.length)) {
                assertFalse(
                    "Span starts on combining mark at ${span.start}: '${annotated.text.substring(span.start, span.end)}'",
                    isNonWaqafCombining(annotated.text[span.start])
                )
                if (span.end < annotated.text.length) {
                    assertFalse(
                        "Span ends before trailing harakat at ${span.end}: '${annotated.text.substring(span.start, span.end)}'",
                        isNonWaqafCombining(annotated.text[span.end])
                    )
                }
            }
        }
        annotated.getStringAnnotations(TajwidParser.TAJWID_ANNOTATION, 0, annotated.length).forEach { ann ->
            assertFalse("Annotation starts on combining mark at ${ann.start}", isNonWaqafCombining(annotated.text[ann.start]))
            if (ann.end < annotated.text.length) {
                assertFalse("Annotation splits before trailing harakat at ${ann.end}", isNonWaqafCombining(annotated.text[ann.end]))
            }
        }
    }

    private fun isNonWaqafCombining(ch: Char): Boolean {
        val type = Character.getType(ch)
        val isCombining = type == Character.NON_SPACING_MARK.toInt() ||
            type == Character.COMBINING_SPACING_MARK.toInt() ||
            type == Character.ENCLOSING_MARK.toInt()
        return isCombining && ch !in setOf('ۖ', 'ۗ', 'ۘ', 'ۙ', 'ۚ', 'ۛ', 'ۜ', '۩', '۝', '۞')
    }
}
