package com.example.core.calendar

import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Bộ nhớ đệm lịch theo tháng giúp cuộn/vuốt mượt 60fps và tránh tính toán trên main thread.
 */
@Singleton
class CalendarCache @Inject constructor(
    private val vietnameseHolidays: VietnameseHolidays
) {
    private val monthCache = LruCache<YearMonth, List<DayCalendarInfo>>(24)
    private val dayCache = LruCache<LocalDate, DayCalendarInfo>(180)

    fun getDayInfoSync(date: LocalDate): DayCalendarInfo {
        dayCache.get(date)?.let { return it }
        val info = computeDayInfo(date)
        dayCache.put(date, info)
        return info
    }

    suspend fun getDayInfo(date: LocalDate): DayCalendarInfo = withContext(Dispatchers.Default) {
        getDayInfoSync(date)
    }

    suspend fun getMonthDays(yearMonth: YearMonth): List<DayCalendarInfo> = withContext(Dispatchers.Default) {
        monthCache.get(yearMonth)?.let { return@withContext it }
        val days = (1..yearMonth.lengthOfMonth()).map { day ->
            getDayInfoSync(yearMonth.atDay(day))
        }
        monthCache.put(yearMonth, days)
        days
    }

    private fun computeDayInfo(date: LocalDate): DayCalendarInfo {
        val jd = HoNgocDucCalendar.jdFromDate(date.dayOfMonth, date.monthValue, date.year)
        val lunar = HoNgocDucCalendar.convertSolar2Lunar(date.dayOfMonth, date.monthValue, date.year)
        val dayCanChi = HoNgocDucCalendar.getDayCanChi(jd)
        val monthCanChi = HoNgocDucCalendar.getMonthCanChi(lunar.month, lunar.year)
        val yearCanChi = HoNgocDucCalendar.getYearCanChi(lunar.year)
        val tietKhi = HoNgocDucCalendar.getTietKhi(jd)
        val (dayType, spiritName) = HoNgocDucCalendar.getDayAuspiciousType(lunar.month, dayCanChi.chi)
        val zodiacHours = HoNgocDucCalendar.getZodiacHours(dayCanChi)
        val holidays = vietnameseHolidays.getHolidaysForDate(date, lunar)

        return DayCalendarInfo(
            solarDate = date,
            julianDay = jd,
            lunarDate = lunar,
            dayCanChi = dayCanChi,
            monthCanChi = monthCanChi,
            yearCanChi = yearCanChi,
            tietKhi = tietKhi,
            dayType = dayType,
            daySpiritName = spiritName,
            zodiacHours = zodiacHours,
            holidays = holidays,
            isRam = lunar.day == 15,
            isMungMot = lunar.day == 1
        )
    }
}
