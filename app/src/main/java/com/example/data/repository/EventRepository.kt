package com.example.data.repository

import com.example.core.calendar.HoNgocDucCalendar
import com.example.data.local.db.CalendarEventDao
import com.example.data.local.db.CalendarEventEntity
import com.example.data.local.db.EventRepeatType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton

data class ResolvedEventOccurrence(
    val event: CalendarEventEntity,
    val nextSolarDate: LocalDate,
    val daysRemaining: Long
)

@Singleton
class EventRepository @Inject constructor(
    private val dao: CalendarEventDao
) {
    val eventsFlow: Flow<List<CalendarEventEntity>> = dao.observeAll()

    suspend fun getAllOnce(): List<CalendarEventEntity> = dao.getAllOnce()

    suspend fun saveEvent(event: CalendarEventEntity): Long = dao.insert(event)

    suspend fun deleteEvent(id: Long) = dao.deleteById(id)

    /**
     * Kiểm tra sự kiện có xảy ra vào ngày dương lịch `targetDate` hay không.
     */
    fun occursOnDate(event: CalendarEventEntity, targetDate: LocalDate): Boolean {
        val lunarOnTarget = HoNgocDucCalendar.convertSolar2Lunar(
            targetDate.dayOfMonth, targetDate.monthValue, targetDate.year
        )
        return when (event.repeatType) {
            EventRepeatType.NONE -> {
                if (event.isLunar) {
                    !lunarOnTarget.isLeap &&
                        lunarOnTarget.year == event.year &&
                        lunarOnTarget.month == event.month &&
                        (lunarOnTarget.day == event.day ||
                            (event.day == 30 && lunarOnTarget.monthDays == 29 && lunarOnTarget.day == 29))
                } else {
                    targetDate.year == event.year &&
                        targetDate.monthValue == event.month &&
                        targetDate.dayOfMonth == event.day
                }
            }
            EventRepeatType.WEEKLY -> {
                val baseDate = resolveInitialSolarDate(event) ?: return false
                !targetDate.isBefore(baseDate) && targetDate.dayOfWeek == baseDate.dayOfWeek
            }
            EventRepeatType.MONTHLY_SOLAR -> {
                val baseDate = resolveInitialSolarDate(event) ?: return false
                !targetDate.isBefore(baseDate) &&
                    targetDate.dayOfMonth == minOf(event.day, targetDate.lengthOfMonth())
            }
            EventRepeatType.YEARLY_SOLAR -> {
                targetDate.monthValue == event.month &&
                    targetDate.dayOfMonth == minOf(event.day, targetDate.lengthOfMonth())
            }
            EventRepeatType.YEARLY_LUNAR -> {
                if (lunarOnTarget.isLeap) false
                else lunarOnTarget.month == event.month &&
                    (lunarOnTarget.day == event.day ||
                        (event.day == 30 && lunarOnTarget.monthDays == 29 && lunarOnTarget.day == 29))
            }
        }
    }

    /**
     * Tìm lần xuất hiện kế tiếp kể từ ngày `fromDate` (dùng cho danh sách sự kiện sắp tới, Widget 4x2 và AlarmScheduler).
     */
    fun resolveNextOccurrence(
        event: CalendarEventEntity,
        fromDate: LocalDate = LocalDate.now()
    ): ResolvedEventOccurrence? {
        val nextDate: LocalDate = when (event.repeatType) {
            EventRepeatType.NONE -> resolveInitialSolarDate(event)?.takeIf { !it.isBefore(fromDate) }
            EventRepeatType.WEEKLY -> {
                val base = resolveInitialSolarDate(event) ?: return null
                var cursor = if (fromDate.isBefore(base)) base else fromDate
                while (cursor.dayOfWeek != base.dayOfWeek) {
                    cursor = cursor.plusDays(1)
                }
                cursor
            }
            EventRepeatType.MONTHLY_SOLAR -> {
                val base = resolveInitialSolarDate(event) ?: return null
                var ym = if (fromDate.isBefore(base)) java.time.YearMonth.from(base) else java.time.YearMonth.from(fromDate)
                var candidate = ym.atDay(minOf(event.day, ym.lengthOfMonth()))
                if (candidate.isBefore(fromDate)) {
                    ym = ym.plusMonths(1)
                    candidate = ym.atDay(minOf(event.day, ym.lengthOfMonth()))
                }
                candidate
            }
            EventRepeatType.YEARLY_SOLAR -> {
                var year = fromDate.year
                var candidate = runCatching { LocalDate.of(year, event.month, event.day) }
                    .getOrElse { LocalDate.of(year, event.month, 28) }
                if (candidate.isBefore(fromDate)) {
                    year++
                    candidate = runCatching { LocalDate.of(year, event.month, event.day) }
                        .getOrElse { LocalDate.of(year, event.month, 28) }
                }
                candidate
            }
            EventRepeatType.YEARLY_LUNAR -> {
                val currentLunar = HoNgocDucCalendar.convertSolar2Lunar(
                    fromDate.dayOfMonth, fromDate.monthValue, fromDate.year
                )
                var targetSolar = convertLunarForYearHandling29(event.day, event.month, currentLunar.year)
                if (targetSolar == null || targetSolar.isBefore(fromDate)) {
                    targetSolar = convertLunarForYearHandling29(event.day, event.month, currentLunar.year + 1)
                }
                targetSolar
            }
        } ?: return null

        return ResolvedEventOccurrence(
            event = event,
            nextSolarDate = nextDate,
            daysRemaining = ChronoUnit.DAYS.between(fromDate, nextDate)
        )
    }

    fun nextReminderDateTime(
        event: CalendarEventEntity,
        now: LocalDateTime = LocalDateTime.now()
    ): LocalDateTime? {
        if (event.remindMinutesBefore < 0) return null
        var candidateDate = now.toLocalDate()
        for (attempt in 0..3) {
            val occ = resolveNextOccurrence(event, candidateDate) ?: return null
            val eventTime = LocalDateTime.of(occ.nextSolarDate, LocalTime.of(event.hour, event.minute))
            val triggerTime = eventTime.minusMinutes(event.remindMinutesBefore.toLong())
            if (triggerTime.isAfter(now)) return triggerTime
            candidateDate = occ.nextSolarDate.plusDays(1)
        }
        return null
    }

    private fun resolveInitialSolarDate(event: CalendarEventEntity): LocalDate? {
        return if (event.isLunar) {
            HoNgocDucCalendar.convertLunar2Solar(event.day, event.month, event.year, event.isLeapMonth)
                ?: if (event.day == 30) HoNgocDucCalendar.convertLunar2Solar(29, event.month, event.year, event.isLeapMonth) else null
        } else {
            runCatching { LocalDate.of(event.year, event.month, event.day) }.getOrNull()
        }
    }

    private fun convertLunarForYearHandling29(day: Int, month: Int, lunarYear: Int): LocalDate? {
        return HoNgocDucCalendar.convertLunar2Solar(day, month, lunarYear, false)
            ?: if (day == 30) HoNgocDucCalendar.convertLunar2Solar(29, month, lunarYear, false) else null
    }
}
