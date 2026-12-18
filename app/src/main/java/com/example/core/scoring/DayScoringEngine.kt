package com.example.core.scoring

import com.example.core.calendar.DayAuspiciousType
import com.example.core.calendar.DayCalendarInfo
import com.example.data.local.prefs.ScoringWeightsConfig
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

/**
 * Công thức chấm điểm ngày tốt – xấu minh bạch, có trọng số cấu hình được.
 * Mọi yếu tố cộng/trừ đều được ghi lại trong `factors` để giải thích rõ cho người dùng.
 */
@Singleton
class DayScoringEngine @Inject constructor(
    private val kb: AlmanacKnowledgeBase
) {
    fun scoreDay(
        dayInfo: DayCalendarInfo,
        weights: ScoringWeightsConfig = ScoringWeightsConfig()
    ): DayScoreResult {
        val truc = kb.getTruc(dayInfo.monthCanChi.chi, dayInfo.dayCanChi.chi)
        val tu = kb.getTu(dayInfo.julianDay)
        val napAm = AlmanacKnowledgeBase.getNapAm(dayInfo.dayCanChi)
        val directions = AlmanacKnowledgeBase.getTravelDirections(dayInfo.dayCanChi.can, dayInfo.dayCanChi.chi)
        val (goodStars, badStars) = AlmanacKnowledgeBase.getStarsForDay(dayInfo.lunarDate.month, dayInfo.dayCanChi)
        val taboos = AlmanacKnowledgeBase.getTabooDays(dayInfo.lunarDate, dayInfo.monthCanChi.chi, dayInfo.dayCanChi.chi)

        val totalWeight = (weights.trucWeight + weights.tuWeight + weights.hoangDaoWeight + weights.starsWeight)
            .coerceAtLeast(1)

        // Điểm gốc chuẩn hoá (50 làm mốc trung tính)
        val factors = mutableListOf<ScoreFactor>()

        // 1. Đóng góp từ 12 Trực
        val trucNorm = ((truc.baseScore - 50) / 50f) * weights.trucWeight
        val trucDelta = trucNorm.roundToInt()
        factors.add(
            ScoreFactor(
                category = "12 Trực",
                title = "Trực ${truc.name}",
                delta = trucDelta,
                explanation = "Trực ${truc.name} hợp: ${truc.goodFor.joinToString(", ")}."
            )
        )

        // 2. Đóng góp từ Nhị thập bát tú
        val tuRaw = if (tu.isGood) 1.0f else -0.75f
        val tuDelta = (tuRaw * weights.tuWeight).roundToInt()
        factors.add(
            ScoreFactor(
                category = "Nhị thập bát tú",
                title = "Sao ${tu.name} (${if (tu.isGood) "Cát" else "Hung"})",
                delta = tuDelta,
                explanation = tu.summary
            )
        )

        // 3. Đóng góp từ Ngày Hoàng Đạo / Hắc Đạo
        val isHoangDao = dayInfo.dayType == DayAuspiciousType.HOANG_DAO
        val hdDelta = if (isHoangDao) weights.hoangDaoWeight else -(weights.hoangDaoWeight * 0.7f).roundToInt()
        factors.add(
            ScoreFactor(
                category = "Thần sát ngày",
                title = "${dayInfo.dayType.labelVi} (${dayInfo.daySpiritName})",
                delta = hdDelta,
                explanation = if (isHoangDao) "Khí trường thuận hòa, dễ hanh thông." else "Nên làm việc nhỏ, giữ nhịp ổn định."
            )
        )

        // 4. Sao tốt / Sao xấu
        val starRaw = (goodStars.size * 6 - badStars.size * 6).coerceIn(-20, 20)
        val starDelta = ((starRaw / 20f) * weights.starsWeight).roundToInt()
        factors.add(
            ScoreFactor(
                category = "Sao tốt / xấu",
                title = "${goodStars.size} cát tinh · ${badStars.size} hung tinh",
                delta = starDelta,
                explanation = buildString {
                    if (goodStars.isNotEmpty()) append("Cát tinh: ${goodStars.joinToString { it.name }}. ")
                    if (badStars.isNotEmpty()) append("Hung tinh: ${badStars.joinToString { it.name }}.")
                    if (goodStars.isEmpty() && badStars.isEmpty()) append("Bình hòa, không có sao đột biến.")
                }
            )
        )

        // 5. Khấu trừ ngày kiêng kỵ (dựa trên tabooPenaltyWeight)
        val penaltyScale = weights.tabooPenaltyWeight / 15f
        for (t in taboos) {
            val penalty = -(t.severityPenalty * penaltyScale).roundToInt().coerceAtLeast(3)
            factors.add(
                ScoreFactor(
                    category = "Ngày kiêng kỵ",
                    title = t.name,
                    delta = penalty,
                    explanation = t.description
                )
            )
        }

        // Quy đổi tổng điểm về thang 0..100 quanh mốc nền 55
        val rawScore = 55 + ((trucDelta + tuDelta + hdDelta + starDelta) * (70f / totalWeight)).roundToInt() +
            factors.filter { it.category == "Ngày kiêng kỵ" }.sumOf { it.delta }
        val overallScore = rawScore.coerceIn(5, 98)

        val purposeScores = DayPurpose.entries.map { purpose ->
            computePurposeScore(
                purpose = purpose,
                overallScore = overallScore,
                truc = truc,
                tu = tu,
                isHoangDao = isHoangDao,
                taboos = taboos,
                goodStars = goodStars
            )
        }

        val shouldDo = purposeScores
            .filter { it.score >= 66 }
            .sortedByDescending { it.score }
            .take(5)
            .map { it.purpose.labelVi }
            .ifEmpty { listOf("Cầu an", "Tĩnh dưỡng", "Sắp xếp công việc") }

        val shouldAvoid = purposeScores
            .filter { it.score < 50 }
            .sortedBy { it.score }
            .take(5)
            .map { it.purpose.labelVi }
            .ifEmpty { truc.badFor }

        return DayScoreResult(
            overallScore = overallScore,
            grade = DayScoreGrade.fromScore(overallScore),
            truc = truc,
            tu = tu,
            napAm = napAm,
            directions = directions,
            goodStars = goodStars,
            badStars = badStars,
            tabooDays = taboos,
            factors = factors,
            shouldDo = shouldDo,
            shouldAvoid = shouldAvoid,
            purposeScores = purposeScores
        )
    }

    private fun computePurposeScore(
        purpose: DayPurpose,
        overallScore: Int,
        truc: TrucRule,
        tu: TuRule,
        isHoangDao: Boolean,
        taboos: List<TabooDayInfo>,
        goodStars: List<StarInfo>
    ): PurposeScore {
        var delta = 0
        val label = purpose.labelVi
        if (truc.goodFor.any { it.contains(label, ignoreCase = true) }) delta += 12
        if (truc.badFor.any { it.contains(label, ignoreCase = true) }) delta -= 16

        when (purpose) {
            DayPurpose.CUOI_HOI -> {
                if (taboos.any { it.id == "khong_phong" || it.id == "tam_nuong" }) delta -= 18
                if (goodStars.any { it.name == "Thiên Hỷ" || it.name == "Thiên Đức" }) delta += 10
                if (tu.name in setOf("Phòng", "Vĩ", "Tất", "Trương", "Giác")) delta += 8
            }
            DayPurpose.KHAI_TRUONG -> {
                if (truc.name in setOf("Thành", "Khai", "Mãn", "Định")) delta += 10
                if (goodStars.any { it.name == "Sinh Khí" || it.name == "Nguyệt Đức" }) delta += 8
                if (taboos.any { it.id == "duong_cong" || it.id == "nguyet_ky" }) delta -= 12
            }
            DayPurpose.DONG_THO, DayPurpose.NHAP_TRACH -> {
                if (taboos.any { it.id == "sat_chu" || it.id == "tho_tu" }) delta -= 18
                if (isHoangDao) delta += 6
            }
            DayPurpose.XUAT_HANH -> {
                if (taboos.any { it.id == "vang_vong" }) delta -= 14
                if (truc.name in setOf("Kiến", "Khai")) delta += 8
            }
            DayPurpose.KY_HOP_DONG -> {
                if (goodStars.any { it.name == "Minh Tinh" || it.name == "Thiên Đức" }) delta += 8
                if (truc.name in setOf("Định", "Thành", "Khai")) delta += 8
            }
            DayPurpose.MUA_XE -> {
                if (truc.name in setOf("Thành", "Chấp", "Thu")) delta += 8
                if (tu.name in setOf("Chẩn", "Tất", "Vị")) delta += 6
            }
            DayPurpose.CAU_TAI -> {
                if (goodStars.any { it.name == "Nguyệt Đức" || it.name == "Sinh Khí" }) delta += 10
            }
            DayPurpose.CAU_AN -> {
                delta += 10 // Cầu an tâm thiện phù hợp đa số ngày
            }
            DayPurpose.KHAM_BENH -> {
                if (truc.name in setOf("Trừ", "Phá")) delta += 18
                else delta += 4
            }
        }

        val finalScore = (overallScore + delta).coerceIn(10, 99)
        val grade = DayScoreGrade.fromScore(finalScore)
        val summary = when (grade) {
            DayScoreGrade.RAT_TOT -> "Rất thuận lợi cho $label."
            DayScoreGrade.TOT -> "Khá tốt để tiến hành $label."
            DayScoreGrade.BINH_THUONG -> "Bình hòa, chọn giờ Hoàng đạo để $label."
            DayScoreGrade.XAU -> "Ít thuận lợi cho $label, nên cân nhắc dời ngày."
            DayScoreGrade.RAT_XAU -> "Không nên thực hiện $label trong ngày này."
        }
        return PurposeScore(purpose, finalScore, grade, summary)
    }
}
