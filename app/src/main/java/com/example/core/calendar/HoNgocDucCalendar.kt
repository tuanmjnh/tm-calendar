package com.example.core.calendar

import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

/**
 * Thuật toán chuyển đổi lịch Âm – Dương chuẩn của Hồ Ngọc Đức (múi giờ UTC+7 - Việt Nam).
 * Tham khảo: https://www.informatik.uni-leipzig.de/~duc/amlich/
 */
object HoNgocDucCalendar {

    private const val TIME_ZONE = 7.0

    private val tietKhiList = listOf(
        TietKhiInfo(0, "Xuân phân", "春分", "Xuân", "Ngày và đêm dài bằng nhau, giữa mùa Xuân."),
        TietKhiInfo(1, "Thanh minh", "清明", "Xuân", "Trời trong sáng, tiết tảo mộ truyền thống."),
        TietKhiInfo(2, "Cốc vũ", "穀雨", "Xuân", "Mưa rào nuôi dưỡng mầm lúa, giao mùa Hạ."),
        TietKhiInfo(3, "Lập hạ", "立夏", "Hạ", "Khởi đầu mùa Hạ, vạn vật sinh trưởng mạnh."),
        TietKhiInfo(4, "Tiểu mãn", "小滿", "Hạ", "Hạt lúa bắt đầu chắc mẩy, nắng ấm tăng dần."),
        TietKhiInfo(5, "Mang chủng", "芒種", "Hạ", "Lúa trổ bông, vào vụ gieo cấy mùa Hạ."),
        TietKhiInfo(6, "Hạ chí", "夏至", "Hạ", "Ngày dài nhất trong năm ở Bắc bán cầu."),
        TietKhiInfo(7, "Tiểu thử", "小暑", "Hạ", "Bắt đầu giai đoạn nắng nóng nhẹ."),
        TietKhiInfo(8, "Đại thử", "大暑", "Hạ", "Đỉnh điểm nắng nóng trong năm."),
        TietKhiInfo(9, "Lập thu", "立秋", "Thu", "Khởi đầu mùa Thu, khí trời dịu mát dần."),
        TietKhiInfo(10, "Xử thử", "處暑", "Thu", "Cái nóng mùa Hạ dần lui, nắng hanh."),
        TietKhiInfo(11, "Bạch lộ", "白露", "Thu", "Sương trắng đọng buổi sớm, đêm se lạnh."),
        TietKhiInfo(12, "Thu phân", "秋分", "Thu", "Ngày đêm cân bằng, giữa mùa Thu, cận Trung Thu."),
        TietKhiInfo(13, "Hàn lộ", "寒露", "Thu", "Khí lạnh rõ rệt, sương móc se sắt."),
        TietKhiInfo(14, "Sương giáng", "霜降", "Thu", "Sương bắt đầu kết lạnh, cuối mùa Thu."),
        TietKhiInfo(15, "Lập đông", "立冬", "Đông", "Khởi đầu mùa Đông, gió bấc tràn về."),
        TietKhiInfo(16, "Tiểu tuyết", "小雪", "Đông", "Trời rét đậm hơn, chuẩn bị vào chính Đông."),
        TietKhiInfo(17, "Đại tuyết", "大雪", "Đông", "Gió lạnh sâu, ngày ngắn dần."),
        TietKhiInfo(18, "Đông chí", "冬至", "Đông", "Đêm dài nhất năm, mốc tính tháng 11 âm lịch."),
        TietKhiInfo(19, "Tiểu hàn", "小寒", "Đông", "Rét nhẹ đầu tháng Chạp âm lịch."),
        TietKhiInfo(20, "Đại hàn", "大寒", "Đông", "Rét đậm cuối Đông, chuẩn bị đón Tết."),
        TietKhiInfo(21, "Lập xuân", "立春", "Xuân", "Khởi đầu mùa Xuân mới, vạn vật đâm chồi."),
        TietKhiInfo(22, "Vũ thủy", "雨水", "Xuân", "Mưa xuân ẩm áp, cây cối nảy lộc."),
        TietKhiInfo(23, "Kinh trập", "驚蟄", "Xuân", "Sấm xuân đánh thức côn trùng, đất trời sinh động.")
    )

    private val twelveSpirits = listOf(
        "Thanh Long" to true,
        "Minh Đường" to true,
        "Thiên Hình" to false,
        "Chu Tước" to false,
        "Kim Quỹ" to true,
        "Bảo Quang" to true,
        "Bạch Hổ" to false,
        "Ngọc Đường" to true,
        "Thiên Lao" to false,
        "Nguyên Vũ" to false,
        "Tư Mệnh" to true,
        "Câu Trận" to false
    )

    // Khởi Thanh Long theo cặp Chi ngày cho 12 canh giờ
    private val hourHoangDaoPattern = mapOf(
        DiaChi.DAN to setOf(0, 1, 4, 5, 7, 10),
        DiaChi.THAN to setOf(0, 1, 4, 5, 7, 10),
        DiaChi.MAO to setOf(0, 2, 3, 6, 7, 9),
        DiaChi.DAU to setOf(0, 2, 3, 6, 7, 9),
        DiaChi.THIN to setOf(2, 4, 5, 8, 9, 11),
        DiaChi.TUAT to setOf(2, 4, 5, 8, 9, 11),
        DiaChi.TY_SNAKE to setOf(1, 4, 6, 7, 10, 11),
        DiaChi.HOI to setOf(1, 4, 6, 7, 10, 11),
        DiaChi.TY to setOf(0, 1, 3, 6, 8, 9),
        DiaChi.NGO to setOf(0, 1, 3, 6, 8, 9),
        DiaChi.SUU to setOf(2, 3, 5, 8, 10, 11),
        DiaChi.MUI to setOf(2, 3, 5, 8, 10, 11)
    )

    private val hourSpiritStartIndex = mapOf(
        DiaChi.TY to 8, DiaChi.NGO to 8,       // Thanh Long tại Thân -> thực chất offset từ Tý: Tý=KimQuỹ? Dùng trực tiếp bảng chuẩn dưới
        DiaChi.SUU to 10, DiaChi.MUI to 10,
        DiaChi.DAN to 0, DiaChi.THAN to 0,
        DiaChi.MAO to 2, DiaChi.DAU to 2,
        DiaChi.THIN to 4, DiaChi.TUAT to 4,
        DiaChi.TY_SNAKE to 6, DiaChi.HOI to 6
    )

    /**
     * Tính chỉ số ngày Julius (Julian Day Number) từ ngày Dương lịch.
     */
    fun jdFromDate(dd: Int, mm: Int, yy: Int): Int {
        val a = (14 - mm) / 12
        val y = yy + 4800 - a
        val m = mm + 12 * a - 3
        var jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        if (jd < 2299161) {
            jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083
        }
        return jd
    }

    /**
     * Chuyển ngược Julian Day Number về ngày Dương lịch (dd, mm, yy).
     */
    fun jdToDate(jd: Int): Triple<Int, Int, Int> {
        val a: Int
        val b: Int
        val c: Int
        if (jd > 2299160) {
            a = jd + 32044
            b = (4 * a + 3) / 146097
            c = a - (b * 146097) / 4
        } else {
            b = 0
            c = jd + 32082
        }
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = b * 100 + d - 4800 + (m / 10)
        return Triple(day, month, year)
    }

    /**
     * Tính ngày Sóc (New Moon) thứ k kể từ ngày 01/01/1900 theo múi giờ UTC+7.
     */
    fun getNewMoonDay(k: Int, timeZone: Double = TIME_ZONE): Int {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180.0
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)
        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
        var c1 = (0.1734 - 0.000393 * t) * sin(m * dr) + 0.0021 * sin(2 * dr * m)
        c1 = c1 - 0.4068 * sin(mpr * dr) + 0.0161 * sin(dr * 2 * mpr)
        c1 = c1 - 0.0004 * sin(dr * 3 * mpr)
        c1 = c1 + 0.0104 * sin(dr * 2 * f) - 0.0051 * sin(dr * (m + mpr))
        c1 = c1 - 0.0074 * sin(dr * (m - mpr)) + 0.0004 * sin(dr * (2 * f + m))
        c1 = c1 - 0.0004 * sin(dr * (2 * f - m)) - 0.0006 * sin(dr * (2 * f + mpr))
        c1 = c1 + 0.0010 * sin(dr * (2 * f - mpr)) + 0.0005 * sin(dr * (2 * mpr + m))
        val deltaT = if (t < -11.0) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        val jdNew = jd1 + c1 - deltaT
        return floor(jdNew + 0.5 + timeZone / 24.0).toInt()
    }

    /**
     * Kinh độ Mặt Trời (radian trong khoảng [0, 2*PI)) tại thời điểm Julian jdn (UTC).
     */
    private fun sunLongitudeRadians(jdn: Double): Double {
        val t = (jdn - 2451545.0) / 36525.0
        val t2 = t * t
        val dr = PI / 180.0
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * m)
        dl += (0.019993 - 0.000101 * t) * sin(dr * 2 * m) + 0.000290 * sin(dr * 3 * m)
        var l = (l0 + dl) * dr
        l -= PI * 2.0 * floor(l / (PI * 2.0))
        return l
    }

    /**
     * Cung Trung Khí (0..11) tại 00:00 giờ địa phương của ngày Julius dayNumber.
     */
    fun getSunLongitude(dayNumber: Int, timeZone: Double = TIME_ZONE): Int {
        val rad = sunLongitudeRadians(dayNumber - 0.5 - timeZone / 24.0)
        return floor(rad / PI * 6.0).toInt()
    }

    /**
     * Tiết Khí (24 tiết, 0..23) tại 12:00 trưa giờ Việt Nam của ngày Julius dayNumber.
     */
    fun getTietKhi(dayNumber: Int, timeZone: Double = TIME_ZONE): TietKhiInfo {
        val rad = sunLongitudeRadians(dayNumber - timeZone / 24.0)
        val idx = floor(rad / PI * 12.0).toInt().coerceIn(0, 23)
        return tietKhiList[idx]
    }

    /**
     * Tìm ngày Sóc bắt đầu tháng 11 Âm lịch (chứa Đông chí) của năm Dương yy.
     */
    fun getLunarMonth11(yy: Int, timeZone: Double = TIME_ZONE): Int {
        val off = jdFromDate(31, 12, yy) - 2415021
        val k = floor(off / 29.530588853).toInt()
        var nm = getNewMoonDay(k, timeZone)
        val sunLong = getSunLongitude(nm, timeZone)
        if (sunLong >= 9) {
            nm = getNewMoonDay(k - 1, timeZone)
        }
        return nm
    }

    /**
     * Xác định vị trí tháng nhuận kể từ tháng 11 Âm lịch (a11).
     */
    fun getLeapMonthOffset(a11: Int, timeZone: Double = TIME_ZONE): Int {
        val k = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var last: Int
        var i = 1
        var arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone)
        do {
            last = arc
            i++
            arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone)
        } while (arc != last && i < 14)
        return i - 1
    }

    /**
     * Đổi ngày Dương lịch -> Âm lịch Việt Nam (UTC+7).
     */
    fun convertSolar2Lunar(dd: Int, mm: Int, yy: Int, timeZone: Double = TIME_ZONE): LunarDate {
        val dayNumber = jdFromDate(dd, mm, yy)
        val k = floor((dayNumber - 2415021.076998695) / 29.530588853).toInt()
        var monthStart = getNewMoonDay(k + 1, timeZone)
        var nextMonthStart: Int
        if (monthStart > dayNumber) {
            nextMonthStart = monthStart
            monthStart = getNewMoonDay(k, timeZone)
        } else {
            nextMonthStart = getNewMoonDay(k + 2, timeZone)
        }
        var a11 = getLunarMonth11(yy, timeZone)
        var b11 = a11
        var lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = yy
            a11 = getLunarMonth11(yy - 1, timeZone)
        } else {
            lunarYear = yy + 1
            b11 = getLunarMonth11(yy + 1, timeZone)
        }
        val lunarDay = dayNumber - monthStart + 1
        val monthDays = nextMonthStart - monthStart
        val diff = floor((monthStart - a11) / 29.0).toInt()
        var lunarLeap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365) {
            val leapMonthDiff = getLeapMonthOffset(a11, timeZone)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) {
                    lunarLeap = true
                }
            }
        }
        if (lunarMonth > 12) {
            lunarMonth -= 12
        }
        if (lunarMonth >= 11 && diff < 4) {
            lunarYear -= 1
        }
        return LunarDate(
            day = lunarDay,
            month = lunarMonth,
            year = lunarYear,
            isLeap = lunarLeap,
            monthDays = monthDays
        )
    }

    /**
     * Đổi ngày Âm lịch -> Dương lịch Việt Nam (UTC+7). Trả về null nếu ngày âm không tồn tại (ví dụ ngày 30 tháng thiếu hoặc tháng nhuận không có).
     */
    fun convertLunar2Solar(
        lunarDay: Int,
        lunarMonth: Int,
        lunarYear: Int,
        lunarLeap: Boolean = false,
        timeZone: Double = TIME_ZONE
    ): LocalDate? {
        if (lunarDay !in 1..30 || lunarMonth !in 1..12) return null
        val a11: Int
        val b11: Int
        if (lunarMonth < 11) {
            a11 = getLunarMonth11(lunarYear - 1, timeZone)
            b11 = getLunarMonth11(lunarYear, timeZone)
        } else {
            a11 = getLunarMonth11(lunarYear, timeZone)
            b11 = getLunarMonth11(lunarYear + 1, timeZone)
        }
        var off = lunarMonth - 11
        if (off < 0) off += 12
        if (b11 - a11 > 365) {
            val leapOff = getLeapMonthOffset(a11, timeZone)
            var leapMonth = leapOff - 2
            if (leapMonth < 0) leapMonth += 12
            if (lunarLeap && lunarMonth != leapMonth) return null
            if (lunarLeap || off >= leapOff) {
                off += 1
            }
        } else if (lunarLeap) {
            return null
        }
        val k = floor(0.5 + (a11 - 2415021.076998695) / 29.530588853).toInt()
        val monthStart = getNewMoonDay(k + off, timeZone)
        val nextMonthStart = getNewMoonDay(k + off + 1, timeZone)
        val monthDays = nextMonthStart - monthStart
        if (lunarDay > monthDays) return null
        val (d, m, y) = jdToDate(monthStart + lunarDay - 1)
        return LocalDate.of(y, m, d)
    }

    fun getDayCanChi(jd: Int): CanChi {
        val can = ThienCan.entries[(jd + 9) % 10]
        val chi = DiaChi.entries[(jd + 1) % 12]
        return CanChi(can, chi)
    }

    fun getMonthCanChi(lunarMonth: Int, lunarYear: Int): CanChi {
        val can = ThienCan.entries[(lunarYear * 12 + lunarMonth + 3) % 10]
        val chi = DiaChi.entries[(lunarMonth + 1) % 12]
        return CanChi(can, chi)
    }

    fun getYearCanChi(lunarYear: Int): CanChi {
        val can = ThienCan.entries[((lunarYear + 6) % 10 + 10) % 10]
        val chi = DiaChi.entries[((lunarYear + 8) % 12 + 12) % 12]
        return CanChi(can, chi)
    }

    /**
     * Tính 12 canh giờ trong ngày kèm trạng thái Hoàng đạo / Hắc đạo.
     */
    fun getZodiacHours(dayCanChi: CanChi): List<ZodiacHour> {
        val goodSet = hourHoangDaoPattern[dayCanChi.chi].orEmpty()
        val startOffset = when (dayCanChi.chi) {
            DiaChi.DAN, DiaChi.THAN -> 0
            DiaChi.MAO, DiaChi.DAU -> 10
            DiaChi.THIN, DiaChi.TUAT -> 8
            DiaChi.TY_SNAKE, DiaChi.HOI -> 6
            DiaChi.TY, DiaChi.NGO -> 4
            DiaChi.SUU, DiaChi.MUI -> 2
        }
        return DiaChi.entries.mapIndexed { hourIndex, chi ->
            val hourCan = ThienCan.entries[(dayCanChi.can.ordinal * 2 + hourIndex) % 10]
            val spiritIdx = (hourIndex + startOffset) % 12
            val (spiritName, _) = twelveSpirits[spiritIdx]
            ZodiacHour(
                chi = chi,
                canChi = CanChi(hourCan, chi),
                spiritName = spiritName,
                isHoangDao = hourIndex in goodSet
            )
        }
    }

    /**
     * Tính Ngày Hoàng đạo / Hắc đạo dựa theo tháng Âm lịch và Địa Chi của ngày.
     */
    fun getDayAuspiciousType(lunarMonth: Int, dayChi: DiaChi): Pair<DayAuspiciousType, String> {
        // Tháng 1,7 khởi Thanh Long tại Tý(0); 2,8 tại Dần(2); 3,9 tại Thìn(4);
        // 4,10 tại Ngọ(6); 5,11 tại Thân(8); 6,12 tại Tuất(10)
        val thanhLongChiIndex = ((lunarMonth - 1) % 6) * 2
        val offset = (dayChi.ordinal - thanhLongChiIndex + 12) % 12
        val (spiritName, isGood) = twelveSpirits[offset]
        val type = if (isGood) DayAuspiciousType.HOANG_DAO else DayAuspiciousType.HAC_DAO
        return type to spiritName
    }
}
