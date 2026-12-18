package com.example.core.calendar

import kotlinx.serialization.Serializable
import java.time.LocalDate

enum class ThienCan(
    val vi: String,
    val hanNom: String,
    val nguHanh: NguHanh
) {
    GIAP("Giáp", "甲", NguHanh.MOC),
    AT("Ất", "乙", NguHanh.MOC),
    BINH("Bính", "丙", NguHanh.HOA),
    DINH("Đinh", "丁", NguHanh.HOA),
    MAU("Mậu", "戊", NguHanh.THO),
    KY("Kỷ", "己", NguHanh.THO),
    CANH("Canh", "庚", NguHanh.KIM),
    TAN("Tân", "辛", NguHanh.KIM),
    NHAM("Nhâm", "壬", NguHanh.THUY),
    QUY("Quý", "癸", NguHanh.THUY)
}

enum class DiaChi(
    val vi: String,
    val hanNom: String,
    val conGiap: String,
    val timeRange: String,
    val nguHanh: NguHanh
) {
    TY("Tý", "子", "Chuột", "23:00–01:00", NguHanh.THUY),
    SUU("Sửu", "丑", "Trâu", "01:00–03:00", NguHanh.THO),
    DAN("Dần", "寅", "Hổ", "03:00–05:00", NguHanh.MOC),
    MAO("Mão", "卯", "Mèo", "05:00–07:00", NguHanh.MOC),
    THIN("Thìn", "辰", "Rồng", "07:00–09:00", NguHanh.THO),
    TY_SNAKE("Tỵ", "巳", "Rắn", "09:00–11:00", NguHanh.HOA),
    NGO("Ngọ", "午", "Ngựa", "11:00–13:00", NguHanh.HOA),
    MUI("Mùi", "未", "Dê", "13:00–15:00", NguHanh.THO),
    THAN("Thân", "申", "Khỉ", "15:00–17:00", NguHanh.KIM),
    DAU("Dậu", "酉", "Gà", "17:00–19:00", NguHanh.KIM),
    TUAT("Tuất", "戌", "Chó", "19:00–21:00", NguHanh.THO),
    HOI("Hợi", "亥", "Lợn", "21:00–23:00", NguHanh.THUY)
}

enum class NguHanh(val vi: String, val hanNom: String) {
    KIM("Kim", "金"),
    MOC("Mộc", "木"),
    THUY("Thủy", "水"),
    HOA("Hỏa", "火"),
    THO("Thổ", "土");

    fun sinhRa(): NguHanh = when (this) {
        KIM -> THUY
        THUY -> MOC
        MOC -> HOA
        HOA -> THO
        THO -> KIM
    }

    fun khac(): NguHanh = when (this) {
        KIM -> MOC
        MOC -> THO
        THO -> THUY
        THUY -> HOA
        HOA -> KIM
    }
}

data class CanChi(
    val can: ThienCan,
    val chi: DiaChi
) {
    val fullVi: String get() = "${can.vi} ${chi.vi}"
    val fullHanNom: String get() = "${can.hanNom}${chi.hanNom}"

    fun display(showHanNom: Boolean): String =
        if (showHanNom) "$fullVi ($fullHanNom)" else fullVi
}

@Serializable
data class LunarDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeap: Boolean,
    val monthDays: Int = 30
) {
    val shortLabel: String
        get() = when {
            day == 1 && isLeap -> "1/$month N"
            day == 1 -> "1/$month"
            else -> "$day"
        }

    val fullLabelVi: String
        get() {
            val monthName = if (month == 1 && !isLeap) "Giêng" else if (month == 12 && !isLeap) "Chạp" else month.toString()
            val leapSuffix = if (isLeap) " (nhuận)" else ""
            return "Ngày $day tháng $monthName$leapSuffix"
        }
}

data class ZodiacHour(
    val chi: DiaChi,
    val canChi: CanChi,
    val spiritName: String,
    val isHoangDao: Boolean
)

data class TietKhiInfo(
    val index: Int,
    val nameVi: String,
    val hanNom: String,
    val seasonVi: String,
    val descriptionVi: String
)

enum class DayAuspiciousType(val labelVi: String) {
    HOANG_DAO("Ngày Hoàng Đạo"),
    HAC_DAO("Ngày Hắc Đạo")
}

@Serializable
data class VietnameseHoliday(
    val id: String,
    val name: String,
    val isLunar: Boolean,
    val day: Int,
    val month: Int,
    val isMajorHoliday: Boolean = false,
    val note: String = ""
)

data class CountdownItem(
    val id: String,
    val title: String,
    val targetSolarDate: LocalDate,
    val daysRemaining: Long,
    val subtitle: String,
    val isMajor: Boolean = false
)

data class DayCalendarInfo(
    val solarDate: LocalDate,
    val julianDay: Int,
    val lunarDate: LunarDate,
    val dayCanChi: CanChi,
    val monthCanChi: CanChi,
    val yearCanChi: CanChi,
    val tietKhi: TietKhiInfo,
    val dayType: DayAuspiciousType,
    val daySpiritName: String,
    val zodiacHours: List<ZodiacHour>,
    val holidays: List<VietnameseHoliday>,
    val isRam: Boolean,
    val isMungMot: Boolean
)
