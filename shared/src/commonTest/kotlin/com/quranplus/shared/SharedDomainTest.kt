package com.quranplus.shared

import com.quranplus.shared.features.quran.domain.Ayah
import com.quranplus.shared.features.quran.domain.Bookmark
import com.quranplus.shared.features.quran.domain.BookmarkSort
import com.quranplus.shared.features.quran.domain.DeleteBookmarkUseCase
import com.quranplus.shared.features.quran.domain.GetAyahsBySurahUseCase
import com.quranplus.shared.features.quran.domain.GetBookmarksUseCase
import com.quranplus.shared.features.quran.domain.GetFirstAyahByJuzUseCase
import com.quranplus.shared.features.quran.domain.GetFirstAyahByPageUseCase
import com.quranplus.shared.features.quran.domain.GetLastReadUseCase
import com.quranplus.shared.features.quran.domain.GetSurahDetailUseCase
import com.quranplus.shared.features.quran.domain.GetSurahListUseCase
import com.quranplus.shared.features.quran.domain.GetTafsirUseCase
import com.quranplus.shared.features.quran.domain.GetTafsirsForSurahUseCase
import com.quranplus.shared.features.quran.domain.HadithBookmark
import com.quranplus.shared.features.quran.domain.HadithMarker
import com.quranplus.shared.features.quran.domain.LastRead
import com.quranplus.shared.features.quran.domain.QuranMarker
import com.quranplus.shared.features.quran.domain.QuranRepository
import com.quranplus.shared.features.quran.domain.QuranSearchField
import com.quranplus.shared.features.quran.domain.QuranSearchFilter
import com.quranplus.shared.features.quran.domain.QuranSearchMode
import com.quranplus.shared.features.quran.domain.RestoreBookmarkUseCase
import com.quranplus.shared.features.quran.domain.SaveLastReadUseCase
import com.quranplus.shared.features.quran.domain.SearchQuranUseCase
import com.quranplus.shared.features.quran.domain.Surah
import com.quranplus.shared.features.quran.domain.Tafsir
import com.quranplus.shared.features.quran.domain.ToggleBookmarkUseCase
import com.quranplus.shared.features.quran.domain.UpdateBookmarkNoteUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SharedDomainTest {

    @Test
    fun givenUiStateVariants_whenPatternMatched_thenPayloadsMatchExpectedContracts() {
        val states: List<UiState<Int>> = listOf(
            UiState.Idle,
            UiState.Loading,
            UiState.Empty,
            UiState.Success(114),
            UiState.Error("Gagal memuat"),
            UiState.Blocked("Model belum diunduh")
        )

        assertTrue(states[0] is UiState.Idle)
        assertTrue(states[1] is UiState.Loading)
        assertTrue(states[2] is UiState.Empty)
        assertEquals(114, (states[3] as UiState.Success).data)
        assertEquals("Gagal memuat", (states[4] as UiState.Error).message)
        assertEquals("Model belum diunduh", (states[5] as UiState.Blocked).reason)
    }

    @Test
    fun givenSharedModelsAndSearchFilter_whenConstructed_thenDefaultsAndMetadataPreserveValues() {
        val filter = QuranSearchFilter()
        assertNull(filter.surahNumber)
        assertEquals(QuranSearchField.ALL, filter.field)
        assertEquals(QuranSearchMode.ALL_WORDS, filter.mode)

        val surah = Surah(
            number = 1,
            nameArabic = "الفاتحة",
            nameLatin = "Al-Faatiha",
            nameEnglish = "The Opening",
            revelationType = "Makkiyyah",
            ayahCount = 7,
            nameMeaningId = "Pembukaan"
        )
        assertEquals("Pembukaan", surah.nameMeaningId)

        val quranMarker = QuranMarker(surahNumber = 2, surahName = "Al-Baqara", ayahNumber = 285)
        assertEquals(0, quranMarker.colorIndex)

        val hadithMarker = HadithMarker(
            collectionId = "ahmad",
            collectionName = "Musnad Ahmad",
            hadithNumber = 4302,
            schemeId = "canonical_mit",
            stableId = "ahmad:4302"
        )
        assertEquals("canonical_mit", hadithMarker.schemeId)

        val hadithBookmark = HadithBookmark(
            collectionId = "darimi",
            collectionName = "Sunan al-Darimi",
            hadithNumber = 2841
        )
        assertEquals(0L, hadithBookmark.id)
    }

    @Test
    fun givenQuranUseCases_whenInvoked_thenDelegateToRepositoryAccurately() = runTest {
        val repo = FakeQuranRepository()

        assertEquals(listOf("Al-Faatiha"), GetSurahListUseCase(repo)().first().map { it.nameLatin })
        assertEquals("Pembukaan", GetSurahDetailUseCase(repo)(1)?.nameMeaningId)
        assertEquals(2, GetAyahsBySurahUseCase(repo)(1).first().size)
        assertEquals(1, GetFirstAyahByPageUseCase(repo)(1)?.ayahNumber)
        assertEquals(1, GetFirstAyahByJuzUseCase(repo)(1)?.ayahNumber)

        val searchHits = SearchQuranUseCase(repo)(
            query = "Pembukaan",
            filter = QuranSearchFilter(
                surahNumber = 1,
                field = QuranSearchField.INDONESIAN,
                mode = QuranSearchMode.EXACT_PHRASE
            )
        )
        assertEquals(1, searchHits.size)
        assertEquals("exact:1:INDONESIAN:Pembukaan", repo.lastSearchTrace)

        ToggleBookmarkUseCase(repo)(1, "Al-Faatiha", 1, "بِسْمِ", "Dengan nama Allah", "Awal")
        assertEquals(1, GetBookmarksUseCase(repo)(BookmarkSort.SURAH).first().size)

        val saved = GetBookmarksUseCase(repo)().first().first()
        UpdateBookmarkNoteUseCase(repo)(saved.id, "Catatan diperbarui")
        assertEquals("Catatan diperbarui", GetBookmarksUseCase(repo)().first().first().note)

        DeleteBookmarkUseCase(repo)(saved)
        assertTrue(GetBookmarksUseCase(repo)().first().isEmpty())

        RestoreBookmarkUseCase(repo)(saved)
        assertEquals(1, GetBookmarksUseCase(repo)().first().size)

        SaveLastReadUseCase(repo)(2, "Al-Baqara", 285, juz = 3, page = 49)
        val lastRead = GetLastReadUseCase(repo)().first()
        assertNotNull(lastRead)
        assertEquals(285, lastRead.ayahNumber)
        assertEquals(49, lastRead.page)

        assertEquals("Tafsir contoh", GetTafsirUseCase(repo)(1, 1)?.tafsirText)
        assertEquals(1, GetTafsirsForSurahUseCase(repo)(1).first().size)
    }

    private class FakeQuranRepository : QuranRepository {
        private val surah = Surah(1, "الفاتحة", "Al-Faatiha", "The Opening", "Makkiyyah", 7, "Pembukaan")
        private val ayahs = listOf(
            Ayah(1, 1, "Al-Faatiha", 1, "بِسْمِ اللَّهِ", "Bismillah", "Dengan nama Allah", "In the name of Allah", 1, 1),
            Ayah(2, 1, "Al-Faatiha", 2, "الْحَمْدُ لِلَّهِ", "Alhamdulillah", "Segala puji bagi Allah", "All praise is due to Allah", 1, 1)
        )
        private val bookmarks = MutableStateFlow<List<Bookmark>>(emptyList())
        private val lastRead = MutableStateFlow<LastRead?>(null)
        private var nextId = 1L
        var lastSearchTrace: String = ""

        override fun getAllSurahs(): Flow<List<Surah>> = flowOf(listOf(surah))
        override suspend fun getSurah(surahNumber: Int): Surah? = if (surahNumber == 1) surah else null
        override fun getAyahsBySurah(surahNumber: Int): Flow<List<Ayah>> =
            flowOf(ayahs.filter { it.surahNumber == surahNumber })
        override suspend fun getFirstAyahByPage(page: Int): Ayah? = ayahs.firstOrNull { it.page == page }
        override suspend fun getFirstAyahByJuz(juz: Int): Ayah? = ayahs.firstOrNull { it.juz == juz }

        override suspend fun searchAyahs(query: String, filter: QuranSearchFilter): List<Ayah> {
            val modeTag = if (filter.mode == QuranSearchMode.EXACT_PHRASE) "exact" else "all"
            lastSearchTrace = "$modeTag:${filter.surahNumber}:${filter.field}:$query"
            return listOf(ayahs.first())
        }

        override fun getAllBookmarks(sort: BookmarkSort): Flow<List<Bookmark>> =
            bookmarks.map { list ->
                when (sort) {
                    BookmarkSort.NEWEST -> list.sortedByDescending { it.timestamp }
                    BookmarkSort.SURAH -> list.sortedWith(compareBy({ it.surahNumber }, { it.ayahNumber }))
                }
            }

        override fun isAyahBookmarked(surahNumber: Int, ayahNumber: Int): Flow<Boolean> =
            bookmarks.map { list -> list.any { it.surahNumber == surahNumber && it.ayahNumber == ayahNumber } }

        override suspend fun toggleBookmark(
            surahNumber: Int,
            surahName: String,
            ayahNumber: Int,
            textArabic: String,
            translation: String,
            note: String?
        ) {
            val existing = bookmarks.value.firstOrNull { it.surahNumber == surahNumber && it.ayahNumber == ayahNumber }
            bookmarks.value = if (existing != null) {
                bookmarks.value - existing
            } else {
                bookmarks.value + Bookmark(nextId++, surahNumber, surahName, ayahNumber, textArabic, translation, note, 100L)
            }
        }

        override suspend fun deleteBookmark(id: Long) {
            bookmarks.value = bookmarks.value.filterNot { it.id == id }
        }

        override suspend fun restoreBookmark(bookmark: Bookmark) {
            bookmarks.value = bookmarks.value + bookmark
        }

        override suspend fun updateBookmarkNote(id: Long, note: String?) {
            bookmarks.value = bookmarks.value.map { if (it.id == id) it.copy(note = note) else it }
        }

        override fun getLastRead(): Flow<LastRead?> = lastRead
        override suspend fun saveLastRead(surahNumber: Int, surahName: String, ayahNumber: Int, juz: Int, page: Int) {
            lastRead.value = LastRead(surahNumber, surahName, ayahNumber, juz, page, 200L)
        }

        override suspend fun getTafsir(surahNumber: Int, ayahNumber: Int): Tafsir? =
            if (surahNumber == 1 && ayahNumber == 1) Tafsir(1, 1, 1, "Tafsir contoh") else null

        override fun getTafsirsForSurah(surahNumber: Int): Flow<List<Tafsir>> =
            flowOf(listOf(Tafsir(1, surahNumber, 1, "Tafsir contoh")))
    }
}
