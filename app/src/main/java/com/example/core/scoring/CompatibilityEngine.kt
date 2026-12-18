package com.example.core.scoring

import com.example.core.calendar.CanChi
import com.example.core.calendar.DayCalendarInfo
import com.example.core.calendar.DiaChi
import com.example.core.calendar.HoNgocDucCalendar
import com.example.core.calendar.NguHanh
import com.example.core.calendar.ThienCan
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

enum class Gender(val labelVi: String) {
    NAM("Nam"),
    NU("Nữ")
}

data class AgeProfileDomain(
    val id: Long = 0L,
    val name: String,
    val birthDateSolar: LocalDate,
    val birthLunarYear: Int,
    val birthLunarMonth: Int,
    val birthLunarDay: Int,
    val birthHourChi: DiaChi?,
    val gender: Gender,
    val isDefault: Boolean = false
) {
    val yearCanChi: CanChi get() = HoNgocDucCalendar.getYearCanChi(birthLunarYear)
    val napAm: NapAmInfo get() = AlmanacKnowledgeBase.getNapAm(yearCanChi)

    fun tuoiMu(currentLunarYear: Int): Int =
        (currentLunarYear - birthLunarYear + 1).coerceAtLeast(1)

    fun cungMenh(): String {
        // Bảng Cung Mệnh Bát Trạch theo tổng các chữ số năm sinh âm lịch
        var sum = birthLunarYear.toString().sumOf { it.digitToInt() }
        while (sum > 9) {
            sum = sum.toString().sumOf { it.digitToInt() }
        }
        val men = listOf("Khảm", "Ly", "Cấn", "Đoài", "Càn", "Khôn", "Tốn", "Chấn", "Khôn")
        val women = listOf("Cấn", "Càn", "Đoài", "Cấn", "Ly", "Khảm", "Khôn", "Chấn", "Tốn")
        val idx = (sum - 1).coerceIn(0, 8)
        return if (gender == Gender.NAM) men[idx] else women[idx]
    }
}

data class CompatibilityFactor(
    val title: String,
    val delta: Int,
    val isPositive: Boolean,
    val detail: String
)

data class PersonalizedDayResult(
    val profile: AgeProfileDomain,
    val personalScore: Int,
    val grade: DayScoreGrade,
    val compatibilityFactors: List<CompatibilityFactor>,
    val bestHoursForAge: List<String>,
    val recommendationText: String
)

data class YearOverviewResult(
    val lunarYear: Int,
    val tuoiMu: Int,
    val hasTamTai: Boolean,
    val tamTaiNote: String,
    val hasKimLau: Boolean,
    val kimLauNote: String,
    val hasHoangOc: Boolean,
    val hoangOcNote: String,
    val saoChieuMenh: String,
    val hanNam: String
)

@Singleton
class CompatibilityEngine @Inject constructor() {

    private val tamHopGroups = listOf(
        setOf(DiaChi.THAN, DiaChi.TY, DiaChi.THIN),
        setOf(DiaChi.DAN, DiaChi.NGO, DiaChi.TUAT),
        setOf(DiaChi.TY_SNAKE, DiaChi.DAU, DiaChi.SUU),
        setOf(DiaChi.HOI, DiaChi.MAO, DiaChi.MUI)
    )

    private val lucHopPairs = setOf(
        setOf(DiaChi.TY, DiaChi.SUU),
        setOf(DiaChi.DAN, DiaChi.HOI),
        setOf(DiaChi.MAO, DiaChi.TUAT),
        setOf(DiaChi.THIN, DiaChi.DAU),
        setOf(DiaChi.TY_SNAKE, DiaChi.THAN),
        setOf(DiaChi.NGO, DiaChi.MUI)
    )

    private val tuongHaiPairs = setOf(
        setOf(DiaChi.TY, DiaChi.MUI),
        setOf(DiaChi.SUU, DiaChi.NGO),
        setOf(DiaChi.DAN, DiaChi.TY_SNAKE),
        setOf(DiaChi.MAO, DiaChi.THIN),
        setOf(DiaChi.THAN, DiaChi.HOI),
        setOf(DiaChi.DAU, DiaChi.TUAT)
    )

    private val tuongPhaPairs = setOf(
        setOf(DiaChi.TY, DiaChi.DAU),
        setOf(DiaChi.NGO, DiaChi.MAO),
        setOf(DiaChi.THAN, DiaChi.TY_SNAKE),
        setOf(DiaChi.DAN, DiaChi.HOI),
        setOf(DiaChi.THIN, DiaChi.SUU),
        setOf(DiaChi.TUAT, DiaChi.MUI)
    )

    private val tuongHinhGroups = listOf(
        setOf(DiaChi.DAN, DiaChi.TY_SNAKE, DiaChi.THAN),
        setOf(DiaChi.SUU, DiaChi.TUAT, DiaChi.MUI),
        setOf(DiaChi.TY, DiaChi.MAO)
    )

    fun evaluateDayForProfile(
        dayInfo: DayCalendarInfo,
        dayScore: DayScoreResult,
        profile: AgeProfileDomain
    ): PersonalizedDayResult {
        val ageCan = profile.yearCanChi.can
        val ageChi = profile.yearCanChi.chi
        val dayCan = dayInfo.dayCanChi.can
        val dayChi = dayInfo.dayCanChi.chi
        val pair = setOf(ageChi, dayChi)

        val factors = mutableListOf<CompatibilityFactor>()
        var delta = 0

        // 1. Lục hợp / Tam hợp
        if (ageChi != dayChi && lucHopPairs.contains(pair)) {
            delta += 14
            factors.add(
                CompatibilityFactor(
                    "Lục hợp ${ageChi.vi} – ${dayChi.vi}",
                    14,
                    true,
                    "Địa chi ngày và tuổi tương hợp, dễ gặp quý nhân và thuận hòa."
                )
            )
        } else if (ageChi != dayChi && tamHopGroups.any { it.contains(ageChi) && it.contains(dayChi) }) {
            delta += 10
            factors.add(
                CompatibilityFactor(
                    "Tam hợp ${ageChi.vi} – ${dayChi.vi}",
                    10,
                    true,
                    "Nhóm Tam hợp nâng đỡ vận khí, hợp tác suôn sẻ."
                )
            )
        }

        // 2. Lục xung
        if ((ageChi.ordinal + 6) % 12 == dayChi.ordinal) {
            delta -= 18
            factors.add(
                CompatibilityFactor(
                    "Lục xung ${ageChi.vi} – ${dayChi.vi}",
                    -18,
                    false,
                    "Ngày xung trực tiếp với tuổi, nên hoãn việc lớn và giữ bình tĩnh."
                )
            )
        }

        // 3. Tương hại / Tương phá / Tương hình
        if (ageChi != dayChi && tuongHaiPairs.contains(pair)) {
            delta -= 10
            factors.add(
                CompatibilityFactor(
                    "Tương hại ${ageChi.vi} – ${dayChi.vi}",
                    -10,
                    false,
                    "Dễ phát sinh hiểu lầm nhỏ trong giao tiếp."
                )
            )
        }
        if (ageChi != dayChi && tuongPhaPairs.contains(pair)) {
            delta -= 8
            factors.add(
                CompatibilityFactor(
                    "Tương phá ${ageChi.vi} – ${dayChi.vi}",
                    -8,
                    false,
                    "Nên kiểm tra kỹ giấy tờ, tránh làm việc vội vàng."
                )
            )
        }
        if (ageChi != dayChi && tuongHinhGroups.any { it.contains(ageChi) && it.contains(dayChi) }) {
            delta -= 8
            factors.add(
                CompatibilityFactor(
                    "Tương hình ${ageChi.vi} – ${dayChi.vi}",
                    -8,
                    false,
                    "Cẩn trọng lời nói và thủ tục pháp lý."
                )
            )
        }

        // 4. Thiên Can tương xung (cách 6 hoặc khắc trực tiếp Giáp-Canh, Ất-Tân, Bính-Nhâm, Đinh-Quý)
        val canXung = setOf(
            setOf(ThienCan.GIAP, ThienCan.CANH),
            setOf(ThienCan.AT, ThienCan.TAN),
            setOf(ThienCan.BINH, ThienCan.NHAM),
            setOf(ThienCan.DINH, ThienCan.QUY)
        )
        if (setOf(ageCan, dayCan) in canXung) {
            delta -= 7
            factors.add(
                CompatibilityFactor(
                    "Thiên can tương xung ${ageCan.vi} – ${dayCan.vi}",
                    -7,
                    false,
                    "Thiên can ngày khắc thiên can tuổi."
                )
            )
        }

        // 5. Ngũ hành Nạp âm sinh / khắc
        val dayHanh = dayScore.napAm.nguHanh
        val ageHanh = profile.napAm.nguHanh
        when {
            dayHanh.sinhRa() == ageHanh -> {
                delta += 8
                factors.add(
                    CompatibilityFactor(
                        "Ngũ hành tương sinh (${dayHanh.vi} sinh ${ageHanh.vi})",
                        8,
                        true,
                        "Nạp âm ngày nuôi dưỡng bản mệnh ${profile.napAm.nameVi}."
                    )
                )
            }
            ageHanh.sinhRa() == dayHanh -> {
                delta += 4
                factors.add(
                    CompatibilityFactor(
                        "Ngũ hành thuận (${ageHanh.vi} sinh ${dayHanh.vi})",
                        4,
                        true,
                        "Bản mệnh thuận hòa với khí ngày."
                    )
                )
            }
            dayHanh.khac() == ageHanh -> {
                delta -= 9
                factors.add(
                    CompatibilityFactor(
                        "Ngũ hành tương khắc (${dayHanh.vi} khắc ${ageHanh.vi})",
                        -9,
                        false,
                        "Nạp âm ngày khắc bản mệnh, nên chọn giờ Hoàng đạo để hóa giải."
                    )
                )
            }
        }

        // Chọn giờ Hoàng đạo không xung với tuổi
        val goodHoursForAge = dayInfo.zodiacHours
            .filter { it.isHoangDao && (it.chi.ordinal + 6) % 12 != ageChi.ordinal }
            .map { "${it.chi.vi} (${it.chi.timeRange})" }
            .ifEmpty { dayInfo.zodiacHours.filter { it.isHoangDao }.map { "${it.chi.vi} (${it.chi.timeRange})" } }

        val personalScore = (dayScore.overallScore * 0.72f + (55 + delta) * 0.28f + delta * 0.45f)
            .roundToInt()
            .coerceIn(5, 99)

        val leadRelation = factors.firstOrNull()?.title ?: "Bình hòa với tuổi ${profile.yearCanChi.fullVi}"
        val shouldSummary = dayScore.shouldDo.take(2).joinToString(", ").lowercase()
        val avoidSummary = dayScore.shouldAvoid.take(1).joinToString(", ").lowercase()
        val hoursShort = goodHoursForAge.take(3).joinToString(", ") { it.substringBefore(" ") }

        val recommendationText = buildString {
            append(
                if (delta >= 5) "Hôm nay hợp tuổi ${profile.name.ifBlank { profile.yearCanChi.fullVi }} ($leadRelation). "
                else if (delta <= -8) "Hôm nay có điểm cần lưu ý ($leadRelation). "
                else "Hôm nay $leadRelation. "
            )
            append("Nên: $shouldSummary. ")
            if (avoidSummary.isNotBlank()) append("Tránh: $avoidSummary. ")
            append("Giờ tốt: $hoursShort.")
        }

        return PersonalizedDayResult(
            profile = profile,
            personalScore = personalScore,
            grade = DayScoreGrade.fromScore(personalScore),
            compatibilityFactors = factors,
            bestHoursForAge = goodHoursForAge,
            recommendationText = recommendationText
        )
    }

    /**
     * Tính tổng quan hạn năm mang tính tham khảo văn hoá dân gian.
     */
    fun evaluateYearOverview(profile: AgeProfileDomain, targetLunarYear: Int): YearOverviewResult {
        val tuoiMu = profile.tuoiMu(targetLunarYear)
        val ageChi = profile.yearCanChi.chi
        val yearChi = HoNgocDucCalendar.getYearCanChi(targetLunarYear).chi

        // Tam tai theo nhóm Tam hợp tuổi
        val tamTaiBadYears = when (ageChi) {
            DiaChi.THAN, DiaChi.TY, DiaChi.THIN -> setOf(DiaChi.DAN, DiaChi.MAO, DiaChi.THIN)
            DiaChi.DAN, DiaChi.NGO, DiaChi.TUAT -> setOf(DiaChi.THAN, DiaChi.DAU, DiaChi.TUAT)
            DiaChi.TY_SNAKE, DiaChi.DAU, DiaChi.SUU -> setOf(DiaChi.HOI, DiaChi.TY, DiaChi.SUU)
            DiaChi.HOI, DiaChi.MAO, DiaChi.MUI -> setOf(DiaChi.TY_SNAKE, DiaChi.NGO, DiaChi.MUI)
        }
        val hasTamTai = yearChi in tamTaiBadYears
        val tamTaiNote = if (hasTamTai) {
            "Năm ${yearChi.vi} nằm trong chu kỳ Tam tai (tham khảo: nên giữ ổn định, thận trọng khởi sự lớn)."
        } else {
            "Không phạm Tam tai trong năm ${yearChi.vi}."
        }

        // Kim lâu: tuổi mụ chia 9 dư 1, 3, 6, 8
        val kimLauRem = tuoiMu % 9
        val hasKimLau = kimLauRem in setOf(1, 3, 6, 8)
        val kimLauNote = when (kimLauRem) {
            1 -> "Kim lâu Thân (tham khảo cho cưới hỏi / làm nhà)."
            3 -> "Kim lâu Thê (tham khảo khi xem tuổi gia đạo)."
            6 -> "Kim lâu Tử (tham khảo)."
            8 -> "Kim lâu Lục súc (tham khảo)."
            else -> "Không phạm Kim lâu."
        }

        // Hoang ốc: 6 cung khởi từ 10 (Nhất Cát, Nhì Nghi, Tam Địa Sát, Tứ Tấn Tài, Ngũ Thọ Tử, Lục Hoang Ốc)
        val chuc = (tuoiMu / 10)
        val donVi = (tuoiMu % 10)
        val hoangOcIdx = ((chuc + donVi - 1) % 6 + 6) % 6
        val hoangOcNames = listOf("Nhất Cát", "Nhì Nghi", "Tam Địa Sát", "Tứ Tấn Tài", "Ngũ Thọ Tử", "Lục Hoang Ốc")
        val hasHoangOc = hoangOcIdx in setOf(2, 4, 5)
        val hoangOcNote = "Cung ${hoangOcNames[hoangOcIdx]} (${if (hasHoangOc) "nên cân nhắc khi xây nhà" else "thuận lợi"})."

        // Cửu diệu sao chiếu mệnh (tuổi mụ % 9)
        val namStars = listOf("La Hầu", "Thổ Tú", "Thủy Diệu", "Thái Bạch", "Thái Dương", "Vân Hán", "Kế Đô", "Thái Âm", "Mộc Đức")
        val nuStars = listOf("Kế Đô", "Vân Hán", "Mộc Đức", "Thái Âm", "Thổ Tú", "La Hầu", "Thái Dương", "Thái Bạch", "Thủy Diệu")
        val starIdx = ((tuoiMu - 1) % 9 + 9) % 9
        val saoChieuMenh = if (profile.gender == Gender.NAM) namStars[starIdx] else nuStars[starIdx]

        val hanList = listOf("Huỳnh Tuyền", "Tam Kheo", "Ngũ Mộ", "Thiên Tinh", "Tán Tận", "Thiên La", "Địa Võng", "Diêm Vương")
        val hanNam = hanList[((tuoiMu - 1) % 8 + 8) % 8]

        return YearOverviewResult(
            lunarYear = targetLunarYear,
            tuoiMu = tuoiMu,
            hasTamTai = hasTamTai,
            tamTaiNote = tamTaiNote,
            hasKimLau = hasKimLau,
            kimLauNote = kimLauNote,
            hasHoangOc = hasHoangOc,
            hoangOcNote = hoangOcNote,
            saoChieuMenh = saoChieuMenh,
            hanNam = hanNam
        )
    }
}
