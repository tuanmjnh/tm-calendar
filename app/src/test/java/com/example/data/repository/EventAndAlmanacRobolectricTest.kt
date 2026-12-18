package com.example.data.repository

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.calendar.CalendarCache
import com.example.core.calendar.VietnameseHolidays
import com.example.core.scoring.AlmanacKnowledgeBase
import com.example.core.scoring.DayPurpose
import com.example.core.scoring.DayScoringEngine
import com.example.data.local.db.CalendarEventEntity
import com.example.data.local.db.EventCategory
import com.example.data.local.db.EventRepeatType
import com.example.data.local.db.LichVietDatabase
import com.example.data.local.prefs.QuoteDisplayMode
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class EventAndAlmanacRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: LichVietDatabase
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, LichVietDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun bundledQuotes_containsAtLeast365QuotesAndReturnsDailyQuote() = runTest {
        val repo = QuoteRepository(context, db.quoteRecordDao(), json)
        val q1 = repo.getQuoteForDateOnce(
            date = LocalDate.of(2026, 2, 17),
            mode = QuoteDisplayMode.FIXED_DAILY,
            favoriteTopics = emptySet()
        )
        val q2 = repo.getQuoteForDateOnce(
            date = LocalDate.of(2026, 2, 17),
            mode = QuoteDisplayMode.FIXED_DAILY,
            favoriteTopics = emptySet()
        )
        assertEquals(q1.id, q2.id)

        val rawQuotes = context.assets.open("quotes.json").bufferedReader().use { it.readText() }
        val decoded = json.decodeFromString<List<AssetQuote>>(rawQuotes)
        assertTrue("Expected >= 365 bundled quotes, got ${decoded.size}", decoded.size >= 365)
    }

    @Test
    fun almanacAndScoringEngine_produceDetailedFactorsAndHolidays() = runTest {
        val holidays = VietnameseHolidays(context, json)
        val cache = CalendarCache(holidays)
        val kb = AlmanacKnowledgeBase(context, json)
        val engine = DayScoringEngine(kb)

        // Mùng 1 Tết Bính Ngọ 2026: 17/02/2026
        val tetInfo = cache.getDayInfo(LocalDate.of(2026, 2, 17))
        assertTrue(tetInfo.isMungMot)
        assertTrue(tetInfo.holidays.any { it.name.contains("Tết Nguyên Đán") })

        val score = engine.scoreDay(tetInfo)
        assertTrue(score.overallScore in 5..98)
        assertEquals(DayPurpose.entries.size, score.purposeScores.size)
        assertTrue(score.factors.size >= 4)
        assertNotNull(score.napAm.nameVi)
    }

    @Test
    fun eventRepository_yearlyLunarHandlesShortMonth30To29() = runTest {
        val eventRepo = EventRepository(db.calendarEventDao())
        // Tháng Chạp năm Ất Tỵ 2025 (29 ngày âm lịch): ngày 29 tháng 12 âm là 16/02/2026.
        // Sự kiện giỗ ngày 30 tháng 12 âm lặp hàng năm phải tự rơi vào ngày 29 tháng 12 âm khi tháng thiếu!
        val gio30Tet = CalendarEventEntity(
            title = "Cúng Tất Niên",
            categoryName = EventCategory.GIO_CHAP.name,
            isLunar = true,
            day = 30,
            month = 12,
            year = 2025,
            repeatTypeName = EventRepeatType.YEARLY_LUNAR.name
        )
        eventRepo.saveEvent(gio30Tet)
        val saved = eventRepo.getAllOnce().first()

        val allSoulsEve2026 = LocalDate.of(2026, 2, 16) // 29 tháng Chạp năm Ất Tỵ
        assertTrue(eventRepo.occursOnDate(saved, allSoulsEve2026))
        assertFalse(eventRepo.occursOnDate(saved, LocalDate.of(2026, 2, 17))) // Mùng 1 Tết

        val nextOcc = eventRepo.resolveNextOccurrence(saved, LocalDate.of(2026, 2, 1))
        assertNotNull(nextOcc)
        assertEquals(allSoulsEve2026, nextOcc!!.nextSolarDate)
    }
}
