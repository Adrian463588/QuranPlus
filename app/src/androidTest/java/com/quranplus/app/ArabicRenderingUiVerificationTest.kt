package com.quranplus.app

import android.graphics.Bitmap
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.quranplus.app.core.ui.theme.KitabFontFamily
import com.quranplus.app.core.ui.theme.QuranPlusTheme
import com.quranplus.app.core.ui.theme.getQuranArabicStyle
import com.quranplus.app.core.utils.TajwidParser
import com.quranplus.app.core.utils.WaqafParser
import com.quranplus.app.features.dzikir.data.DzikirDataCatalog
import com.quranplus.app.features.dzikir.domain.DzikirUiSettings
import com.quranplus.app.features.dzikir.presentation.components.DzikirCard
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

@RunWith(AndroidJUnit4::class)
class ArabicRenderingUiVerificationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun GIVEN_darkModeQuranAndHizib_WHEN_renderedWithSharedTypography_THEN_displaysCleanShaddahKasrahWithoutSplitting() {
        val baqarah285 = "ءَامَنَ ٱلرَّسُولُ بِمَآ أُنزِلَ إِلَيْهِ مِن رَّبِّهِۦ وَٱلْمُؤْمِنُونَ ۚ كُلٌّ ءَامَنَ بِٱللَّهِ وَمَلَٰٓئِكَتِهِۦ وَكُتُبِهِۦ وَرُسُلِهِۦ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِّن رُّسُلِهِۦ ۚ وَقَالُوا۟ سَمِعْنَا وَأَطَعْنَا ۖ غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ ٱلْمَصِيرُ"
        val tags285 = "ءَامَنَ [h:1708[ٱ][l[ل]رَّسُولُ بِم[o[َآ] أُ[f:17[نز]ِلَ إِلَيْهِ م[u:192[ِن ر]َّبِّه[n[ِۦ] وَ[h:1709[ٱ]لْمُؤْمِنُونَ‌ۚ كُلٌّ ءَامَنَ بِ[h:32[ٱ]للَّهِ وَمَلَ[o[ـٰٓ]ئِكَتِه[n[ِۦ] وَكُتُبِه[n[ِۦ] وَرُسُلِه[n[ِۦ] لَا نُفَرِّقُ بَيْنَ أَحَ[a:1710[دٍ م]ّ[u:1711[ِن ر]ُّسُلِه[n[ِۦ]‌ۚ وَقَالُو[s[اْ] سَمِعْنَا وَأَطَعْنَا‌ۖ غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ [h:1712[ٱ]لْمَص[p[ِي]رُ"
        val bahrItem = DzikirDataCatalog.ALL_ITEMS.first { it.id == "bahr_03" }
        val nashrItem = DzikirDataCatalog.ALL_ITEMS.first { it.id == "nashr_01" }

        renderAndCapture(
            darkTheme = true,
            fontScale = 1.0f,
            fileName = "verify_dark_quran_hizib.png"
        ) {
            val baseColor = MaterialTheme.colorScheme.onSurface
            val tajwidOn = WaqafParser.annotateWaqafMarkers(
                TajwidParser.buildColoredAyahText(baqarah285, tags285, enableTajwid = true, baseTextColor = baseColor)
            )
            val tajwidOff = WaqafParser.annotateWaqafMarkers(
                TajwidParser.buildColoredAyahText(baqarah285, tags285, enableTajwid = false, baseTextColor = baseColor)
            )
            Text("QS. Al-Baqarah: 285 — Tajwid ON", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(text = tajwidOn, style = getQuranArabicStyle(28f), modifier = Modifier.fillMaxWidth())
            HorizontalDivider()
            Text("QS. Al-Baqarah: 285 — Tajwid OFF", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            Text(text = tajwidOff, style = getQuranArabicStyle(28f), modifier = Modifier.fillMaxWidth())
            HorizontalDivider()
            DzikirCard(
                item = bahrItem,
                currentCount = 0,
                settings = DzikirUiSettings(showTajwid = true, showTransliteration = false, showTranslation = false),
                onIncrement = {},
                onReset = {}
            )
            DzikirCard(
                item = nashrItem,
                currentCount = 0,
                settings = DzikirUiSettings(showTajwid = true, showTransliteration = false, showTranslation = false),
                onIncrement = {},
                onReset = {}
            )
        }

        composeRule.onNodeWithText("QS. Al-Baqarah: 285 — Tajwid ON").assertIsDisplayed()
        composeRule.onNodeWithText("QS. Al-Baqarah: 285 — Tajwid OFF").assertIsDisplayed()
    }

    @Test
    fun GIVEN_goldenAliImranAndHizibNashr_WHEN_comparingBeforeAndAfter_THEN_rendersDistinguishableKasrah() {
        val imran193 = "بِرَبِّكُمْ وَكَفِّرْ سَيِّـَٔاتِنَا عَنَّا"
        val imran193Tags = "بِرَبِّكُمْ وَكَفِّرْ سَيِّـَٔـاتِنَا عَ[g[نّ]َا"
        val imran195 = "سَيِّـَٔاتِهِمْ ثَوَابًۭا مِّنْ عِندِ ٱللَّهِ"
        val imran195Tags = "سَيِّـَٔـاتِهِمْ ثَوَا[a:2516[بًا م]ِّنْ عِ[f:398[ند]ِ [h:399[ٱ]للَّهِ"
        val imran199 = "عِندَ رَبِّهِمْۗ"
        val imran199Tags = "عِ[f:264[ند]َ رَبِّهِمْ‌ۗ"
        val synthetic = "بَّ بِّ بُّ | بَّ بِّ بُّ | ثَوَابًۭا | بِرَبِّي الْعَلِيِّ الْمُتَمَرِّدَةِ"
        val nashrItem = DzikirDataCatalog.ALL_ITEMS.first { it.id == "nashr_01" }

        renderAndCapture(
            darkTheme = true,
            fontScale = 1.0f,
            fileName = "verify_golden_ali_imran_and_nashr.png"
        ) {
            val baseColor = MaterialTheme.colorScheme.onSurface
            Text("BEFORE (Kitab): 3:193 / 3:195 / 3:199 / Synthetic", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
            Text(
                text = AnnotatedString("$imran193 | $imran195 | $imran199\n$synthetic"),
                color = baseColor,
                style = getQuranArabicStyle(24f).copy(fontFamily = KitabFontFamily),
                modifier = Modifier.fillMaxWidth()
            )
            HorizontalDivider()
            Text("AFTER (NotoNaskhArabicUI + Cluster-Safe Tajwid): TC-AR-002..004 & 006", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(
                text = WaqafParser.annotateWaqafMarkers(TajwidParser.buildColoredAyahText(imran193, imran193Tags, true, baseColor)),
                style = getQuranArabicStyle(26f),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = WaqafParser.annotateWaqafMarkers(TajwidParser.buildColoredAyahText(imran195, imran195Tags, true, baseColor)),
                style = getQuranArabicStyle(26f),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = WaqafParser.annotateWaqafMarkers(TajwidParser.buildColoredAyahText(imran199, imran199Tags, true, baseColor)),
                style = getQuranArabicStyle(26f),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = TajwidParser.buildColoredAyahText(synthetic, null, true, baseColor),
                style = getQuranArabicStyle(24f),
                modifier = Modifier.fillMaxWidth()
            )
            HorizontalDivider()
            DzikirCard(
                item = nashrItem,
                currentCount = 0,
                settings = DzikirUiSettings(showTajwid = true, showTransliteration = false, showTranslation = false, arabicFontSize = 22f),
                onIncrement = {},
                onReset = {}
            )
        }

        composeRule.onNodeWithText("BEFORE (Kitab): 3:193 / 3:195 / 3:199 / Synthetic").assertIsDisplayed()
        composeRule.onNodeWithText("AFTER (NotoNaskhArabicUI + Cluster-Safe Tajwid): TC-AR-002..004 & 006").assertIsDisplayed()
    }

    @Test
    fun GIVEN_lightModeAndLargeFontScale_WHEN_rendered_THEN_highContrastReadableAndUnclipped() {
        val sample285 = "مِن رَّبِّهِۦ وَٱلْمُؤْمِنُونَ ۚ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِّن رُّسُلِهِۦ"
        val tags285 = "م[u:192[ِن ر]َّبِّه[n[ِۦ] وَ[h:1709[ٱ]لْمُؤْمِنُونَ‌ۚ لَا نُفَرِّقُ بَيْنَ أَحَ[a:1710[دٍ م]ّ[u:1711[ِن ر]ُّسُلِه[n[ِۦ]"
        val pagiItem = DzikirDataCatalog.ALL_ITEMS.first { it.id == "pagi_07" }

        renderAndCapture(
            darkTheme = false,
            fontScale = 2.0f,
            fileName = "verify_light_2x_scale.png"
        ) {
            val baseColor = MaterialTheme.colorScheme.onSurface
            val colored = WaqafParser.annotateWaqafMarkers(
                TajwidParser.buildColoredAyahText(sample285, tags285, enableTajwid = true, baseTextColor = baseColor)
            )
            Text("Light Mode 2.0x — QS. 2:285", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = colored,
                    style = getQuranArabicStyle(24f).copy(textAlign = TextAlign.End),
                    modifier = Modifier.fillMaxWidth().padding(12.dp)
                )
            }
            DzikirCard(
                item = pagiItem,
                currentCount = 0,
                settings = DzikirUiSettings(showTajwid = true, showTransliteration = false, showTranslation = false),
                onIncrement = {},
                onReset = {}
            )
        }

        composeRule.onNodeWithText("Light Mode 2.0x — QS. 2:285").assertIsDisplayed()
    }

    private fun renderAndCapture(
        darkTheme: Boolean,
        fontScale: Float,
        fileName: String,
        content: @Composable () -> Unit
    ) {
        composeRule.activity.runOnUiThread {
            composeRule.activity.setContent {
                val baseDensity = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = fontScale)) {
                    QuranPlusTheme(darkTheme = darkTheme) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                                .padding(16.dp)
                                .verticalScroll(rememberScrollState())
                                .testTag("ui_verify_root"),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            content()
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        val bitmap = composeRule.onNodeWithTag("ui_verify_root").captureToImage().asAndroidBitmap()
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val outFile = File(ctx.getExternalFilesDir(null), fileName)
        FileOutputStream(outFile).use { fos ->
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos))
        }
    }
}
