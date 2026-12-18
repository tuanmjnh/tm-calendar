package com.example.core.calendar

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VietnameseHolidays @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json
) {
    private val holidays: List<VietnameseHoliday> by lazy {
        runCatching {
            context.assets.open("holidays_vn.json").bufferedReader().use { reader ->
                json.decodeFromString<List<VietnameseHoliday>>(reader.readText())
            }
        }.getOrElse { defaultFallbackHolidays() }
    }

    fun getHolidaysForDate(solarDate: LocalDate, lunarDate: LunarDate): List<VietnameseHoliday> {
        val result = mutableListOf<VietnameseHoliday>()
        for (h in holidays) {
            if (!h.isLunar) {
                if (h.day == solarDate.dayOfMonth && h.month == solarDate.monthValue) {
                    result.add(h)
                }
            } else if (!lunarDate.isLeap) {
                // Nếu tháng Chạp thiếu (29 ngày), Giao thừa rơi vào 29 tháng Chạp
                if (h.id == "tat_nien" && lunarDate.month == 12 && lunarDate.day == lunarDate.monthDays) {
                    result.add(h)
                } else if (h.id != "tat_nien" && h.day == lunarDate.day && h.month == lunarDate.month) {
                    result.add(h)
                }
            }
        }
        return result
    }

    fun getUpcomingCountdowns(fromSolarDate: LocalDate): List<CountdownItem> {
        val items = mutableListOf<CountdownItem>()

        // 1. Đếm ngược Tết Nguyên Đán kế tiếp
        val currentLunar = HoNgocDucCalendar.convertSolar2Lunar(
            fromSolarDate.dayOfMonth, fromSolarDate.monthValue, fromSolarDate.year
        )
        val nextTetLunarYear = if (currentLunar.month == 1 && currentLunar.day == 1) {
            currentLunar.year
        } else {
            currentLunar.year + 1
        }
        val nextTetSolar = HoNgocDucCalendar.convertLunar2Solar(1, 1, nextTetLunarYear)
        if (nextTetSolar != null) {
            val days = ChronoUnit.DAYS.between(fromSolarDate, nextTetSolar)
            val yearCanChi = HoNgocDucCalendar.getYearCanChi(nextTetLunarYear)
            items.add(
                CountdownItem(
                    id = "tet_$nextTetLunarYear",
                    title = "Tết ${yearCanChi.fullVi}",
                    targetSolarDate = nextTetSolar,
                    daysRemaining = days,
                    subtitle = "Mùng 1 tháng Giêng (${nextTetSolar.dayOfMonth}/${nextTetSolar.monthValue}/${nextTetSolar.year})",
                    isMajor = true
                )
            )
        }

        // 2. Đếm ngược Rằm & Mùng 1 kế tiếp
        val nextMungMot = findNextLunarDay(fromSolarDate, 1)
        if (nextMungMot != null) {
            val days = ChronoUnit.DAYS.between(fromSolarDate, nextMungMot.first)
            items.add(
                CountdownItem(
                    id = "mung_1",
                    title = "Mùng 1 tháng ${nextMungMot.second.month}",
                    targetSolarDate = nextMungMot.first,
                    daysRemaining = days,
                    subtitle = "${nextMungMot.first.dayOfMonth}/${nextMungMot.first.monthValue}"
                )
            )
        }

        val nextRam = findNextLunarDay(fromSolarDate, 15)
        if (nextRam != null) {
            val days = ChronoUnit.DAYS.between(fromSolarDate, nextRam.first)
            items.add(
                CountdownItem(
                    id = "ram",
                    title = "Rằm tháng ${nextRam.second.month}",
                    targetSolarDate = nextRam.first,
                    daysRemaining = days,
                    subtitle = "${nextRam.first.dayOfMonth}/${nextRam.first.monthValue}"
                )
            )
        }

        // 3. Đếm ngược ngày lễ lớn tiếp theo (Giỗ Tổ, 30/4, Quốc Khánh, Trung Thu)
        val majorCandidates = listOf(
            Triple("Giỗ Tổ Hùng Vương", true, 10 to 3),
            Triple("30/4 - Giải phóng miền Nam", false, 30 to 4),
            Triple("Quốc khánh 2/9", false, 2 to 9),
            Triple("Tết Trung Thu", true, 15 to 8)
        )
        for ((title, isLunar, dm) in majorCandidates) {
            val target = if (isLunar) {
                val thisYear = HoNgocDucCalendar.convertLunar2Solar(dm.first, dm.second, currentLunar.year)
                if (thisYear != null && !thisYear.isBefore(fromSolarDate)) thisYear
                else HoNgocDucCalendar.convertLunar2Solar(dm.first, dm.second, currentLunar.year + 1)
            } else {
                val thisYear = LocalDate.of(fromSolarDate.year, dm.second, dm.first)
                if (!thisYear.isBefore(fromSolarDate)) thisYear else thisYear.plusYears(1)
            }
            if (target != null) {
                val days = ChronoUnit.DAYS.between(fromSolarDate, target)
                if (days in 0..180) {
                    items.add(
                        CountdownItem(
                            id = "major_${title.hashCode()}",
                            title = title,
                            targetSolarDate = target,
                            daysRemaining = days,
                            subtitle = "${target.dayOfMonth}/${target.monthValue}/${target.year}"
                        )
                    )
                }
            }
        }

        return items.sortedBy { it.daysRemaining }
    }

    private fun findNextLunarDay(from: LocalDate, targetLunarDay: Int): Pair<LocalDate, LunarDate>? {
        for (offset in 0..35) {
            val d = from.plusDays(offset.toLong())
            val lunar = HoNgocDucCalendar.convertSolar2Lunar(d.dayOfMonth, d.monthValue, d.year)
            if (lunar.day == targetLunarDay) {
                return d to lunar
            }
        }
        return null
    }

    private fun defaultFallbackHolidays(): List<VietnameseHoliday> = listOf(
        VietnameseHoliday("solar_new_year", "Tết Dương lịch", false, 1, 1, true),
        VietnameseHoliday("tet_1", "Mùng 1 Tết Nguyên Đán", true, 1, 1, true),
        VietnameseHoliday("hung_kings", "Giỗ Tổ Hùng Vương", true, 10, 3, true),
        VietnameseHoliday("national_day", "Quốc khánh 2/9", false, 2, 9, true)
    )
}
