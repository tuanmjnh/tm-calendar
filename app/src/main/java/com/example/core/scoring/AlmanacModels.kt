package com.example.core.scoring

import com.example.core.calendar.NguHanh
import kotlinx.serialization.Serializable

enum class DayPurpose(val labelVi: String) {
    CUOI_HOI("Cưới hỏi"),
    KHAI_TRUONG("Khai trương"),
    DONG_THO("Động thổ"),
    NHAP_TRACH("Nhập trạch"),
    XUAT_HANH("Xuất hành"),
    KY_HOP_DONG("Ký hợp đồng"),
    MUA_XE("Mua xe"),
    CAU_TAI("Cầu tài"),
    CAU_AN("Cầu an"),
    KHAM_BENH("Khám bệnh")
}

enum class DayScoreGrade(val labelVi: String) {
    RAT_TOT("Rất tốt"),
    TOT("Tốt"),
    BINH_THUONG("Bình thường"),
    XAU("Xấu"),
    RAT_XAU("Rất xấu");

    companion object {
        fun fromScore(score: Int): DayScoreGrade = when {
            score >= 82 -> RAT_TOT
            score >= 66 -> TOT
            score >= 48 -> BINH_THUONG
            score >= 32 -> XAU
            else -> RAT_XAU
        }
    }
}

@Serializable
data class TrucRule(
    val index: Int,
    val name: String,
    val quality: String,
    val baseScore: Int,
    val goodFor: List<String>,
    val badFor: List<String>
)

@Serializable
data class TuRule(
    val index: Int,
    val name: String,
    val element: String,
    val isGood: Boolean,
    val summary: String
)

@Serializable
data class AlmanacRulesBundle(
    val sourceNote: String = "",
    val trucList: List<TrucRule> = emptyList(),
    val tuList: List<TuRule> = emptyList()
)

data class TabooDayInfo(
    val id: String,
    val name: String,
    val severityPenalty: Int,
    val description: String
)

data class StarInfo(
    val name: String,
    val isGood: Boolean,
    val description: String
)

data class NapAmInfo(
    val nameVi: String,
    val nguHanh: NguHanh
)

data class TravelDirections(
    val hyThan: String,
    val taiThan: String,
    val hacThanNote: String
)

data class ScoreFactor(
    val category: String,
    val title: String,
    val delta: Int,
    val explanation: String
)

data class PurposeScore(
    val purpose: DayPurpose,
    val score: Int,
    val grade: DayScoreGrade,
    val summary: String
)

data class DayScoreResult(
    val overallScore: Int,
    val grade: DayScoreGrade,
    val truc: TrucRule,
    val tu: TuRule,
    val napAm: NapAmInfo,
    val directions: TravelDirections,
    val goodStars: List<StarInfo>,
    val badStars: List<StarInfo>,
    val tabooDays: List<TabooDayInfo>,
    val factors: List<ScoreFactor>,
    val shouldDo: List<String>,
    val shouldAvoid: List<String>,
    val purposeScores: List<PurposeScore>
)
