package com.quranplus.app.features.dzikir.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.quranplus.app.core.ui.theme.QuranColors
import com.quranplus.app.core.utils.TajwidParser

/**
 * Formats Dzikir, Wirid, and Hizib Arabic texts with precise inter-character (antar-huruf)
 * Tajwid color coding consistent with QuranPlus DESIGN.md guidelines.
 */
object DzikirTajwidFormatter {

    data class ColorSpan(val start: Int, val end: Int, val color: Color)

    fun formatArabic(
        arabicText: String,
        tajwidTags: String? = null,
        enableTajwid: Boolean = true,
        baseTextColor: Color = QuranColors.TextArabicDefault
    ): AnnotatedString {
        val cleanArabic = stripTags(arabicText).trim().removeSurrounding("\"")
        if (!enableTajwid || cleanArabic.isBlank()) {
            return buildAnnotatedString {
                withStyle(SpanStyle(color = baseTextColor)) {
                    append(cleanArabic)
                }
            }
        }

        val collectedSpans = mutableListOf<ColorSpan>()

        // 1. Tag-based spans from explicit bracket tags
        val rawTagSource = if (!tajwidTags.isNullOrBlank()) tajwidTags else if (arabicText.contains("[")) arabicText else null
        val tagSource = rawTagSource?.trim()?.removeSurrounding("\"")
        if (tagSource != null) {
            val parsed = TajwidParser.parseBracketTags(tagSource)
            if (!parsed.malformed && parsed.unknownTags.isEmpty()) {
                TajwidParser.alignSpansToDisplay(parsed, cleanArabic)?.forEach { span ->
                    span.type.color?.let { color ->
                        val tagSpan = ColorSpan(span.start, span.end, color)
                        if (span.type in setOf(TajwidParser.TajwidType.GHUNNAH, TajwidParser.TajwidType.QALQALAH)) {
                            collectedSpans += validatedConsonantSpans(cleanArabic, tagSpan)
                        } else collectedSpans += tagSpan
                    }
                }
            }
        }

        // 2. Inter-character rule-based Tajwid detection (antar huruf)
        // Detects Ghunnah, Qalqalah, Mad Wajib/Jaiz, Ikhfa, Idgham, Iqlab directly on cleanArabic
        val detectedRuleSpans = detectInterCharacterRules(cleanArabic)
        detectedRuleSpans.forEach { ruleSpan ->
            val overlaps = collectedSpans.filter { existing ->
                maxOf(existing.start, ruleSpan.start) < minOf(existing.end, ruleSpan.end)
            }
            if (overlaps.none { it.color != ruleSpan.color }) {
                uncoveredRanges(ruleSpan.start, ruleSpan.end, overlaps).forEach { (start, end) ->
                    collectedSpans += ruleSpan.copy(start = start, end = end)
                }
            }
        }

        // 3. Build annotated string
        val builder = AnnotatedString.Builder(cleanArabic)
        builder.addStyle(SpanStyle(color = baseTextColor), 0, cleanArabic.length)

        collectedSpans.forEach { span ->
            val snappedSpan = TajwidParser.snapRangeToGraphemeCluster(cleanArabic, span.start, span.end)
                ?: return@forEach
            val safeStart = snappedSpan.first
            val safeEnd = snappedSpan.last + 1
            var segStart = -1
            for (i in safeStart until safeEnd) {
                val ch = cleanArabic[i]
                if (ch.isWhitespace() || ch in WAQAF_MARKS) {
                    if (segStart != -1) {
                        TajwidParser.snapRangeToGraphemeCluster(cleanArabic, segStart, i)?.let { seg ->
                            builder.addStyle(SpanStyle(color = span.color), seg.first, seg.last + 1)
                        }
                        segStart = -1
                    }
                } else {
                    if (segStart == -1) {
                        segStart = i
                    }
                }
            }
            if (segStart != -1) {
                TajwidParser.snapRangeToGraphemeCluster(cleanArabic, segStart, safeEnd)?.let { seg ->
                    builder.addStyle(SpanStyle(color = span.color), seg.first, seg.last + 1)
                }
            }
        }

        return builder.toAnnotatedString()
    }

    private fun uncoveredRanges(
        start: Int,
        end: Int,
        coveredSpans: List<ColorSpan>
    ): List<Pair<Int, Int>> {
        var cursor = start
        return buildList {
            coveredSpans.sortedBy { it.start }.forEach { covered ->
                val coveredStart = covered.start.coerceAtLeast(start)
                val coveredEnd = covered.end.coerceAtMost(end)
                if (coveredStart > cursor) add(cursor to coveredStart)
                cursor = maxOf(cursor, coveredEnd)
            }
            if (cursor < end) add(cursor to end)
        }
    }

    private fun validatedConsonantSpans(text: String, span: ColorSpan): List<ColorSpan> = buildList {
        for (start in span.start until span.end) {
            var end = start + 1
            while (end < text.length && isArabicHarakat(text[end])) end++
            val marks = text.substring(start + 1, end)
            val valid = if (span.color == QuranColors.TajwidGhunnah) {
                text[start] in "نم" && '\u0651' in marks
            } else {
                var next = end
                while (next < text.length && text[next] == ' ') next++
                val stopping = next == text.length || text[next] in "۝ۘۜ\n.،"
                text[start] in QALQALAH_LETTERS && (marks.any { it in "ْۡ" } || stopping)
            }
            if (valid) add(span.copy(start = start, end = end.coerceAtMost(span.end)))
        }
    }

    private fun detectInterCharacterRules(text: String): List<ColorSpan> {
        val spans = mutableListOf<ColorSpan>()
        val n = text.length
        var i = 0
        while (i < n) {
            val c = text[i]

            // 1. Ghunnah Musyaddadah (Nun / Mim bertasydid)
            var clusterEnd = i + 1
            while (clusterEnd < n && isArabicHarakat(text[clusterEnd])) clusterEnd++
            if ((c == 'ن' || c == 'م') && '\u0651' in text.substring(i + 1, clusterEnd)) {
                spans += ColorSpan(i, clusterEnd, QuranColors.TajwidGhunnah)
                i = clusterEnd
                continue
            }

            // 2. Mad Wajib / Jaiz / Lazim (Maddah Above ~)
            if (c == '\u0653' || (i + 1 < n && text[i + 1] == '\u0653')) {
                val snappedStart = if (c == '\u0653') {
                    TajwidParser.snapRangeToGraphemeCluster(text, i, (i + 1).coerceAtMost(n))?.first ?: i
                } else i
                var end = (i + 2).coerceAtMost(n)
                while (end < n && (isArabicHarakat(text[end]) || text[end] in MAD_LETTERS)) end++
                while (end < n && isArabicHarakat(text[end])) end++
                spans += ColorSpan(snappedStart, end, QuranColors.TajwidMadWajib)
                i = maxOf(i + 1, end)
                continue
            }

            // 3. Qalqalah (Qaf, Tha, Ba, Jim, Dal dengan sukun)
            if (c in QALQALAH_LETTERS && i + 1 < clusterEnd &&
                text.substring(i + 1, clusterEnd).any { it == '\u0652' || it == '\u06E1' }
            ) {
                spans += ColorSpan(i, clusterEnd, QuranColors.TajwidQalqalah)
                i = clusterEnd
                continue
            }

            // 4. Nun Sakinah & Tanwin rules (inter-character pair)
            val isNunSakinah = c == 'ن' && i + 1 < clusterEnd &&
                text.substring(i + 1, clusterEnd).any { it == '\u0652' || it == '\u06E1' }
            val isTanwin = c in TANWIN_MARKS
            if (isNunSakinah || isTanwin) {
                val triggerRange = if (isNunSakinah) {
                    i until clusterEnd
                } else {
                    TajwidParser.snapRangeToGraphemeCluster(text, i, i + 1) ?: (i until (i + 1))
                }
                val triggerStart = triggerRange.first
                val triggerEnd = triggerRange.last + 1
                var nextIdx = triggerEnd
                // Optional waqaf signs allow wasl; sentence/ayah boundaries do not.
                while (nextIdx < n && (text[nextIdx] == ' ' || text[nextIdx] in CONTINUE_MARKS)) nextIdx++
                if (nextIdx < n) {
                    val targetChar = text[nextIdx]
                    var targetEnd = nextIdx + 1
                    while (targetEnd < n && (text[targetEnd] == '\u0651' || isArabicHarakat(text[targetEnd]))) targetEnd++

                    when {
                        targetChar == 'ب' -> {
                            spans += ColorSpan(triggerStart, triggerEnd, QuranColors.TajwidIqlab)
                            spans += ColorSpan(nextIdx, targetEnd, QuranColors.TajwidIqlab)
                            i = maxOf(i + 1, triggerEnd)
                            continue
                        }
                        targetChar in IKHFA_LETTERS -> {
                            spans += ColorSpan(triggerStart, triggerEnd, QuranColors.TajwidIkhfa)
                            spans += ColorSpan(nextIdx, targetEnd, QuranColors.TajwidIkhfa)
                            i = maxOf(i + 1, triggerEnd)
                            continue
                        }
                        targetChar in IDGHAM_BIGHUNNAH_LETTERS -> {
                            spans += ColorSpan(triggerStart, triggerEnd, QuranColors.TajwidIdgham)
                            spans += ColorSpan(nextIdx, targetEnd, QuranColors.TajwidIdgham)
                            i = maxOf(i + 1, triggerEnd)
                            continue
                        }
                        targetChar in IDGHAM_BILAGHUNNAH_LETTERS -> {
                            spans += ColorSpan(triggerStart, triggerEnd, QuranColors.TajwidIdghamBila)
                            spans += ColorSpan(nextIdx, targetEnd, QuranColors.TajwidIdghamBila)
                            i = maxOf(i + 1, triggerEnd)
                            continue
                        }
                    }
                }
            }

            // 5. Mim Sakinah rules (inter-character pair)
            if (c == 'م' && i + 1 < clusterEnd &&
                text.substring(i + 1, clusterEnd).any { it == '\u0652' || it == '\u06E1' }
            ) {
                val triggerStart = i
                val triggerEnd = clusterEnd
                var nextIdx = triggerEnd
                while (nextIdx < n && (text[nextIdx] == ' ' || text[nextIdx] in CONTINUE_MARKS)) nextIdx++
                if (nextIdx < n) {
                    val targetChar = text[nextIdx]
                    var targetEnd = nextIdx + 1
                    while (targetEnd < n && (text[targetEnd] == '\u0651' || isArabicHarakat(text[targetEnd]))) targetEnd++

                    when (targetChar) {
                        'ب' -> {
                            spans += ColorSpan(triggerStart, triggerEnd, QuranColors.TajwidIkhfaSyafawi)
                            spans += ColorSpan(nextIdx, targetEnd, QuranColors.TajwidIkhfaSyafawi)
                            i = triggerEnd
                            continue
                        }
                        'م' -> {
                            spans += ColorSpan(triggerStart, triggerEnd, QuranColors.TajwidIdghamMimi)
                            spans += ColorSpan(nextIdx, targetEnd, QuranColors.TajwidIdghamMimi)
                            i = triggerEnd
                            continue
                        }
                    }
                }
            }

            i++
        }
        return spans
    }

    private fun isArabicHarakat(ch: Char): Boolean = TajwidParser.isNonWaqafCombiningMark(ch)

    private val QALQALAH_LETTERS = setOf('ق', 'ط', 'ب', 'ج', 'د')
    private val IKHFA_LETTERS = setOf('ت', 'ث', 'ج', 'د', 'ذ', 'ز', 'س', 'ش', 'ص', 'ض', 'ط', 'ظ', 'ف', 'ق', 'ك')
    private val IDGHAM_BIGHUNNAH_LETTERS = setOf('ي', 'ن', 'م', 'و')
    private val IDGHAM_BILAGHUNNAH_LETTERS = setOf('ل', 'ر')
    private val TANWIN_MARKS = setOf('\u064B', '\u064C', '\u064D')
    private val MAD_LETTERS = setOf('ا', 'و', 'ي', 'ى', 'آ')

    private fun stripTags(text: String): String =
        if (text.contains("[")) {
            TajwidParser.parseBracketTags(text).text
        } else {
            text.replace(Regex("""</?tajwid:[a-zA-Z_]+>"""), "")
        }

    private val WAQAF_MARKS = setOf('ۚ', 'ۗ', 'ۖ', 'ۘ', 'ۙ', 'ۛ', 'ۜ', '۞', '۩', '۝')
    private val CONTINUE_MARKS = setOf('ۚ', 'ۗ', 'ۖ', 'ۙ', 'ۛ')
}
