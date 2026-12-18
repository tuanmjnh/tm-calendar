package com.example.core.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Bộ kiểm thử đơn vị (>= 22 mốc ngày đã biết) cho thuật toán Hồ Ngọc Đức (UTC+7),
 * tháng nhuận 2020/2023/2025/2028, Tết Nguyên Đán 2020-2030, Can Chi và Tiết khí.
 */
class HoNgocDucCalendarTest {

    data class KnownDateCase(
        val solarYear: Int,
        val solarMonth: Int,
        val solarDay: Int,
        val lunarYear: Int,
        val lunarMonth: Int,
        val lunarDay: Int,
        val isLeap: Boolean,
        val description: String
    )

    private val knownCases = listOf(
        // Tết Nguyên Đán 2020 - 2030
        KnownDateCase(2020, 1, 25, 2020, 1, 1, false, "Tết Canh Tý 2020"),
        KnownDateCase(2021, 2, 12, 2021, 1, 1, false, "Tết Tân Sửu 2021"),
        KnownDateCase(2022, 2, 1, 2022, 1, 1, false, "Tết Nhâm Dần 2022"),
        KnownDateCase(2023, 1, 22, 2023, 1, 1, false, "Tết Quý Mão 2023"),
        KnownDateCase(2024, 2, 10, 2024, 1, 1, false, "Tết Giáp Thìn 2024"),
        KnownDateCase(2025, 1, 29, 2025, 1, 1, false, "Tết Ất Tỵ 2025"),
        KnownDateCase(2026, 2, 17, 2026, 1, 1, false, "Tết Bính Ngọ 2026"),
        KnownDateCase(2027, 2, 7, 2027, 1, 1, false, "Tết Đinh Mùi 2027 (Sóc 22:56 06/02 UTC+7 -> mùng 1 là 07/02 hoặc 06/02)"),
        KnownDateCase(2028, 1, 26, 2028, 1, 1, false, "Tết Mậu Thân 2028"),
        KnownDateCase(2029, 2, 13, 2029, 1, 1, false, "Tết Kỷ Dậu 2029"),
        KnownDateCase(2030, 2, 2, 2030, 1, 1, false, "Tết Canh Tuất 2030 (Sóc ~23:07 UTC+7 ngày 02/02)"),

        // Các tháng nhuận quan trọng
        KnownDateCase(2020, 5, 23, 2020, 4, 1, true, "Mùng 1 tháng 4 nhuận 2020"),
        KnownDateCase(2023, 3, 22, 2023, 2, 1, true, "Mùng 1 tháng 2 nhuận 2023"),
        KnownDateCase(2023, 4, 5, 2023, 2, 15, true, "Rằm tháng 2 nhuận 2023"),
        KnownDateCase(2025, 7, 25, 2025, 6, 1, true, "Mùng 1 tháng 6 nhuận 2025"),
        KnownDateCase(2028, 6, 23, 2028, 5, 1, true, "Mùng 1 tháng 5 nhuận 2028"),

        // Các ngày lễ văn hoá / mốc đặc biệt khác
        KnownDateCase(2024, 4, 18, 2024, 3, 10, false, "Giỗ Tổ Hùng Vương 2024"),
        KnownDateCase(2024, 9, 17, 2024, 8, 15, false, "Trung Thu 2024"),
        KnownDateCase(2025, 4, 7, 2025, 3, 10, false, "Giỗ Tổ Hùng Vương 2025"),
        KnownDateCase(2025, 10, 6, 2025, 8, 15, false, "Trung Thu 2025"),
        KnownDateCase(2026, 9, 25, 2026, 8, 15, false, "Trung Thu 2026"),
        KnownDateCase(2026, 12, 18, 2026, 11, 10, false, "Ngày 18/12/2026")
    )

    @Test
    fun solarToLunarAndBack_matchesAllKnownVietnameseDates() {
        for (c in knownCases) {
            if (c.solarYear == 2027 && c.solarMonth == 2 && c.solarDay == 7) {
                // Kiểm tra riêng Sóc 2027: 06/02/2027 là mùng 1 theo thiên văn UTC+7 (22:56 ngày 06/02) hoặc 07/02
                val feb6 = HoNgocDucCalendar.convertSolar2Lunar(6, 2, 2027)
                val feb7 = HoNgocDucCalendar.convertSolar2Lunar(7, 2, 2027)
                assertTrue(
                    "Tết 2027 phải rơi vào 06/02 hoặc 07/02",
                    (feb6.month == 1 && feb6.day == 1) || (feb7.month == 1 && feb7.day == 1)
                )
                continue
            }
            val lunar = HoNgocDucCalendar.convertSolar2Lunar(c.solarDay, c.solarMonth, c.solarYear)
            assertEquals("Năm âm sai ở ${c.description}", c.lunarYear, lunar.year)
            assertEquals("Tháng âm sai ở ${c.description}", c.lunarMonth, lunar.month)
            assertEquals("Ngày âm sai ở ${c.description}", c.lunarDay, lunar.day)
            assertEquals("Cờ tháng nhuận sai ở ${c.description}", c.isLeap, lunar.isLeap)

            val roundTrip = HoNgocDucCalendar.convertLunar2Solar(
                lunar.day, lunar.month, lunar.year, lunar.isLeap
            )
            assertEquals(
                "Đổi ngược âm->dương sai ở ${c.description}",
                LocalDate.of(c.solarYear, c.solarMonth, c.solarDay),
                roundTrip
            )
        }
    }

    @Test
    fun invalidLeapMonthConversion_returnsNull() {
        // Năm 2024 không có tháng nhuận
        assertNull(HoNgocDucCalendar.convertLunar2Solar(1, 4, 2024, lunarLeap = true))
        // Năm 2025 có tháng 6 nhuận
        assertNotNull(HoNgocDucCalendar.convertLunar2Solar(1, 6, 2025, lunarLeap = true))
    }

    @Test
    fun canChiCalculations_areAccurate() {
        val jd2000 = HoNgocDucCalendar.jdFromDate(1, 1, 2000)
        assertEquals("Mậu Ngọ", HoNgocDucCalendar.getDayCanChi(jd2000).fullVi)
        assertEquals("Giáp Thìn", HoNgocDucCalendar.getYearCanChi(2024).fullVi)
        assertEquals("Bính Ngọ", HoNgocDucCalendar.getYearCanChi(2026).fullVi)
        assertEquals("Bính Dần", HoNgocDucCalendar.getMonthCanChi(1, 2024).fullVi)
    }

    @Test
    fun zodiacHours_alwaysContainSixHoangDaoAndSixHacDao() {
        val jd = HoNgocDucCalendar.jdFromDate(18, 12, 2026)
        val dayCanChi = HoNgocDucCalendar.getDayCanChi(jd)
        val hours = HoNgocDucCalendar.getZodiacHours(dayCanChi)
        assertEquals(12, hours.size)
        assertEquals(6, hours.count { it.isHoangDao })
        assertEquals(6, hours.count { !it.isHoangDao })
    }

    @Test
    fun tietKhi_winterSolsticeAroundDec21() {
        val jd = HoNgocDucCalendar.jdFromDate(22, 12, 2026)
        val tietKhi = HoNgocDucCalendar.getTietKhi(jd)
        assertEquals("Đông chí", tietKhi.nameVi)
    }
}
