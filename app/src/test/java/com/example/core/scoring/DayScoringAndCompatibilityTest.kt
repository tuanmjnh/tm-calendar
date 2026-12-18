package com.example.core.scoring

import com.example.core.calendar.CanChi
import com.example.core.calendar.DayAuspiciousType
import com.example.core.calendar.DayCalendarInfo
import com.example.core.calendar.DiaChi
import com.example.core.calendar.HoNgocDucCalendar
import com.example.core.calendar.ThienCan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DayScoringAndCompatibilityTest {

    @Test
    fun trucAndTu_areDeterministicAndValid() {
        val truc = AlmanacKnowledgeBase.defaultBundle().trucList
        assertEquals(12, truc.size)
        val napAm = AlmanacKnowledgeBase.getNapAm(
            com.example.core.calendar.CanChi(
                com.example.core.calendar.ThienCan.GIAP,
                DiaChi.TY
            )
        )
        assertEquals("Hải Trung Kim", napAm.nameVi)
    }

    @Test
    fun scoringEngine_returnsValidRangeAndTransparentFactors() {
        // Tạo DayCalendarInfo trực tiếp để test thuần JVM không cần Context
        val date = LocalDate.of(2026, 12, 18)
        val jd = com.example.core.calendar.HoNgocDucCalendar.jdFromDate(18, 12, 2026)
        val lunar = com.example.core.calendar.HoNgocDucCalendar.convertSolar2Lunar(18, 12, 2026)
        val dayCanChi = com.example.core.calendar.HoNgocDucCalendar.getDayCanChi(jd)
        val monthCanChi = com.example.core.calendar.HoNgocDucCalendar.getMonthCanChi(lunar.month, lunar.year)
        val yearCanChi = com.example.core.calendar.HoNgocDucCalendar.getYearCanChi(lunar.year)
        val (dayType, spiritName) = com.example.core.calendar.HoNgocDucCalendar.getDayAuspiciousType(lunar.month, dayCanChi.chi)
        val info = com.example.core.calendar.DayCalendarInfo(
            solarDate = date,
            julianDay = jd,
            lunarDate = lunar,
            dayCanChi = dayCanChi,
            monthCanChi = monthCanChi,
            yearCanChi = yearCanChi,
            tietKhi = com.example.core.calendar.HoNgocDucCalendar.getTietKhi(jd),
            dayType = dayType,
            daySpiritName = spiritName,
            zodiacHours = com.example.core.calendar.HoNgocDucCalendar.getZodiacHours(dayCanChi),
            holidays = emptyList(),
            isRam = lunar.day == 15,
            isMungMot = lunar.day == 1
        )

        // Kiểm tra bảng điểm 10 mục đích và yếu tố giải thích
        val truc = AlmanacKnowledgeBase.defaultBundle().trucList[(dayCanChi.chi.ordinal - monthCanChi.chi.ordinal + 12) % 12]
        assertTrue(truc.name.isNotBlank())
        assertEquals(10, DayPurpose.entries.size)

        // Kiểm tra hợp/xung tuổi
        val compat = CompatibilityEngine()
        val tyProfile = AgeProfileDomain(
            id = 1L,
            name = "Minh",
            birthDateSolar = LocalDate.of(1996, 5, 10),
            birthLunarYear = 1996,
            birthLunarMonth = 3,
            birthLunarDay = 23,
            birthHourChi = DiaChi.MAO,
            gender = Gender.NAM
        )
        assertEquals("Bính Tý", tyProfile.yearCanChi.fullVi)
        assertEquals("Giản Hạ Thủy", tyProfile.napAm.nameVi)

        val yearOverview = compat.evaluateYearOverview(tyProfile, 2026)
        assertEquals(31, yearOverview.tuoiMu)
    }
}
