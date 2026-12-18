package com.example.core.scoring

import android.content.Context
import com.example.core.calendar.CanChi
import com.example.core.calendar.DiaChi
import com.example.core.calendar.LunarDate
import com.example.core.calendar.NguHanh
import com.example.core.calendar.ThienCan
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Kho tri thức Lịch Vạn Niên tách biệt khỏi logic tính điểm.
 * Lưu ý: Dữ liệu mang tính văn hoá – tham khảo dân gian Việt Nam (Ngọc Hạp Thông Thư).
 */
@Singleton
class AlmanacKnowledgeBase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json
) {
    private val bundle: AlmanacRulesBundle by lazy {
        runCatching {
            context.assets.open("almanac_rules.json").bufferedReader().use {
                json.decodeFromString<AlmanacRulesBundle>(it.readText())
            }
        }.getOrElse { defaultBundle() }
    }

    fun getTruc(monthChi: DiaChi, dayChi: DiaChi): TrucRule {
        val idx = (dayChi.ordinal - monthChi.ordinal + 12) % 12
        return bundle.trucList.getOrElse(idx) { defaultBundle().trucList[idx] }
    }

    fun getTu(julianDay: Int): TuRule {
        val idx = ((julianDay + 11) % 28 + 28) % 28
        return bundle.tuList.getOrElse(idx) { defaultBundle().tuList[idx] }
    }

    companion object {
        // 30 cặp Nạp Âm (60 Hoa Giáp chia đôi theo từng cặp Can Chi liên tiếp)
        private val napAmPairs = listOf(
            NapAmInfo("Hải Trung Kim", NguHanh.KIM),      // Giáp Tý, Ất Sửu
            NapAmInfo("Lư Trung Hỏa", NguHanh.HOA),       // Bính Dần, Đinh Mão
            NapAmInfo("Đại Lâm Mộc", NguHanh.MOC),        // Mậu Thìn, Kỷ Tỵ
            NapAmInfo("Lộ Bàng Thổ", NguHanh.THO),        // Canh Ngọ, Tân Mùi
            NapAmInfo("Kiếm Phong Kim", NguHanh.KIM),     // Nhâm Thân, Quý Dậu
            NapAmInfo("Sơn Đầu Hỏa", NguHanh.HOA),        // Giáp Tuất, Ất Hợi
            NapAmInfo("Giản Hạ Thủy", NguHanh.THUY),      // Bính Tý, Đinh Sửu
            NapAmInfo("Thành Đầu Thổ", NguHanh.THO),      // Mậu Dần, Kỷ Mão
            NapAmInfo("Bạch Lạp Kim", NguHanh.KIM),       // Canh Thìn, Tân Tỵ
            NapAmInfo("Dương Liễu Mộc", NguHanh.MOC),     // Nhâm Ngọ, Quý Mùi
            NapAmInfo("Tuyền Trung Thủy", NguHanh.THUY),  // Giáp Thân, Ất Dậu
            NapAmInfo("Ốc Thượng Thổ", NguHanh.THO),      // Bính Tuất, Đinh Hợi
            NapAmInfo("Tích Lịch Hỏa", NguHanh.HOA),      // Mậu Tý, Kỷ Sửu
            NapAmInfo("Tùng Bách Mộc", NguHanh.MOC),      // Canh Dần, Tân Mão
            NapAmInfo("Trường Lưu Thủy", NguHanh.THUY),   // Nhâm Thìn, Quý Tỵ
            NapAmInfo("Sa Trung Kim", NguHanh.KIM),       // Giáp Ngọ, Ất Mùi
            NapAmInfo("Sơn Hạ Hỏa", NguHanh.HOA),         // Bính Thân, Đinh Dậu
            NapAmInfo("Bình Địa Mộc", NguHanh.MOC),       // Mậu Tuất, Kỷ Hợi
            NapAmInfo("Bích Thượng Thổ", NguHanh.THO),    // Canh Tý, Tân Sửu
            NapAmInfo("Kim Bạch Kim", NguHanh.KIM),       // Nhâm Dần, Quý Mão
            NapAmInfo("Phú Đăng Hỏa", NguHanh.HOA),       // Giáp Thìn, Ất Tỵ
            NapAmInfo("Thiên Hà Thủy", NguHanh.THUY),     // Bính Ngọ, Đinh Mùi
            NapAmInfo("Đại Trạch Thổ", NguHanh.THO),      // Mậu Thân, Kỷ Dậu
            NapAmInfo("Thoa Xuyến Kim", NguHanh.KIM),     // Canh Tuất, Tân Hợi
            NapAmInfo("Tang Đố Mộc", NguHanh.MOC),        // Nhâm Tý, Quý Sửu
            NapAmInfo("Đại Khê Thủy", NguHanh.THUY),      // Giáp Dần, Ất Mão
            NapAmInfo("Sa Trung Thổ", NguHanh.THO),       // Bính Thìn, Đinh Tỵ
            NapAmInfo("Thiên Thượng Hỏa", NguHanh.HOA),   // Mậu Ngọ, Kỷ Mùi
            NapAmInfo("Thạch Lựu Mộc", NguHanh.MOC),      // Canh Thân, Tân Dậu
            NapAmInfo("Đại Hải Thủy", NguHanh.THUY)       // Nhâm Tuất, Quý Hợi
        )

        fun getNapAm(canChi: CanChi): NapAmInfo {
            // Tìm chỉ số trong chu kỳ 60 Hoa Giáp (0..59)
            val can = canChi.can.ordinal
            val chi = canChi.chi.ordinal
            var sexagenaryIndex = 0
            for (i in 0 until 60) {
                if (i % 10 == can && i % 12 == chi) {
                    sexagenaryIndex = i
                    break
                }
            }
            return napAmPairs[sexagenaryIndex / 2]
        }

        fun getTravelDirections(dayCan: ThienCan, dayChi: DiaChi): TravelDirections {
            val hyThan = when (dayCan) {
                ThienCan.GIAP, ThienCan.KY -> "Đông Bắc"
                ThienCan.AT, ThienCan.CANH -> "Tây Bắc"
                ThienCan.BINH, ThienCan.TAN -> "Tây Nam"
                ThienCan.DINH, ThienCan.NHAM -> "Chính Nam"
                ThienCan.MAU, ThienCan.QUY -> "Đông Nam"
            }
            val taiThan = when (dayCan) {
                ThienCan.GIAP, ThienCan.AT -> "Đông Nam"
                ThienCan.BINH, ThienCan.DINH -> "Chính Đông"
                ThienCan.MAU -> "Chính Bắc"
                ThienCan.KY -> "Chính Nam"
                ThienCan.CANH, ThienCan.TAN -> "Tây Nam"
                ThienCan.NHAM -> "Chính Tây"
                ThienCan.QUY -> "Tây Bắc"
            }
            val hacThanNote = when (dayChi) {
                DiaChi.TY, DiaChi.SUU, DiaChi.DAN -> "Tránh xuất hành hướng Tây Bắc (Hạc thần tại Thiên)"
                DiaChi.MAO, DiaChi.THIN, DiaChi.TY_SNAKE -> "Hạc thần du thiên (ít trở ngại)"
                else -> "Hạc thần hướng Đông Nam (ưu tiên hướng Hỷ/Tài thần)"
            }
            return TravelDirections(hyThan = hyThan, taiThan = taiThan, hacThanNote = hacThanNote)
        }

        private val duongCongKyDays = setOf(
            1 to 13, 2 to 11, 3 to 9, 4 to 7, 5 to 5, 6 to 3,
            7 to 8, 7 to 29, 8 to 27, 9 to 25, 10 to 23, 11 to 21, 12 to 19
        )

        private val satChuChiByMonth = mapOf(
            1 to DiaChi.TY_SNAKE, 2 to DiaChi.TY, 3 to DiaChi.MUI, 4 to DiaChi.MAO,
            5 to DiaChi.THAN, 6 to DiaChi.TUAT, 7 to DiaChi.SUU, 8 to DiaChi.HOI,
            9 to DiaChi.NGO, 10 to DiaChi.DAU, 11 to DiaChi.DAN, 12 to DiaChi.THIN
        )

        private val thoTuChiByMonth = mapOf(
            1 to DiaChi.TUAT, 2 to DiaChi.THIN, 3 to DiaChi.HOI, 4 to DiaChi.TY_SNAKE,
            5 to DiaChi.TY, 6 to DiaChi.NGO, 7 to DiaChi.SUU, 8 to DiaChi.MUI,
            9 to DiaChi.DAN, 10 to DiaChi.THAN, 11 to DiaChi.MAO, 12 to DiaChi.DAU
        )

        private val vangVongChiByMonth = mapOf(
            1 to DiaChi.DAN, 2 to DiaChi.TY_SNAKE, 3 to DiaChi.THAN, 4 to DiaChi.HOI,
            5 to DiaChi.MAO, 6 to DiaChi.NGO, 7 to DiaChi.DAU, 8 to DiaChi.TY,
            9 to DiaChi.THIN, 10 to DiaChi.MUI, 11 to DiaChi.TUAT, 12 to DiaChi.SUU
        )

        fun getTabooDays(lunarDate: LunarDate, monthChi: DiaChi, dayChi: DiaChi): List<TabooDayInfo> {
            val list = mutableListOf<TabooDayInfo>()
            if (lunarDate.day in setOf(3, 7, 13, 18, 22, 27)) {
                list.add(TabooDayInfo("tam_nuong", "Tam Nương", 14, "Ngày dân gian kiêng khởi sự đại sự."))
            }
            if (lunarDate.day in setOf(5, 14, 23)) {
                list.add(TabooDayInfo("nguyet_ky", "Nguyệt Kỵ", 12, "Mùng 5, 14, 23 âm lịch — nên đi chậm, làm việc vừa sức."))
            }
            if (!lunarDate.isLeap && (lunarDate.month to lunarDate.day) in duongCongKyDays) {
                list.add(TabooDayInfo("duong_cong", "Dương Công Kỵ Nhật", 16, "Ngày đại kỵ truyền thống đối với xây dựng, khai trương lớn."))
            }
            if (satChuChiByMonth[lunarDate.month] == dayChi) {
                list.add(TabooDayInfo("sat_chu", "Ngày Sát Chủ", 15, "Tránh động thổ, nhập trạch, cưới hỏi."))
            }
            if (thoTuChiByMonth[lunarDate.month] == dayChi) {
                list.add(TabooDayInfo("tho_tu", "Ngày Thọ Tử", 14, "Không thuận cho việc trọng đại, ký kết lớn."))
            }
            if (vangVongChiByMonth[lunarDate.month] == dayChi) {
                list.add(TabooDayInfo("vang_vong", "Ngày Vãng Vong", 10, "Hạn chế xuất hành xa, mở hàng."))
            }
            if ((monthChi.ordinal + 6) % 12 == dayChi.ordinal) {
                list.add(TabooDayInfo("nguyet_pha", "Nguyệt Phá", 12, "Chi ngày xung Chi tháng, dễ phát sinh trở ngại."))
            }
            val khongPhongBad = when (lunarDate.month) {
                1, 2, 3 -> dayChi in setOf(DiaChi.THIN, DiaChi.TY_SNAKE)
                4, 5, 6 -> dayChi in setOf(DiaChi.TY, DiaChi.HOI)
                7, 8, 9 -> dayChi in setOf(DiaChi.TUAT, DiaChi.MUI)
                else -> dayChi in setOf(DiaChi.DAN, DiaChi.MAO)
            }
            if (khongPhongBad) {
                list.add(TabooDayInfo("khong_phong", "Không Phòng", 8, "Ngày dân gian tránh tổ chức cưới hỏi."))
            }
            return list
        }

        fun getStarsForDay(lunarMonth: Int, dayCanChi: CanChi): Pair<List<StarInfo>, List<StarInfo>> {
            val good = mutableListOf<StarInfo>()
            val bad = mutableListOf<StarInfo>()

            val thienDucCan = when (lunarMonth) {
                1 -> ThienCan.DINH; 2 -> ThienCan.CANH; 3 -> ThienCan.NHAM
                4 -> ThienCan.TAN; 5 -> ThienCan.NHAM
                6 -> ThienCan.GIAP; 7 -> ThienCan.QUY; 8 -> ThienCan.BINH
                9 -> ThienCan.BINH; 10 -> ThienCan.AT; 11 -> ThienCan.KY
                else -> ThienCan.CANH
            }
            if (dayCanChi.can == thienDucCan) {
                good.add(StarInfo("Thiên Đức", true, "Cát tinh hàng đầu giúp hóa giải trắc trở, lợi hỷ sự."))
            }

            val nguyetDucCan = when (lunarMonth % 4) {
                1 -> ThienCan.BINH // tháng 1,5,9
                2 -> ThienCan.GIAP // tháng 2,6,10
                3 -> ThienCan.NHAM // tháng 3,7,11
                else -> ThienCan.CANH // tháng 4,8,12
            }
            if (dayCanChi.can == nguyetDucCan) {
                good.add(StarInfo("Nguyệt Đức", true, "Cát tinh chủ bình an, cầu tài, giao dịch thuận lợi."))
            }

            val thienHyChi = DiaChi.entries[(lunarMonth + 9) % 12]
            if (dayCanChi.chi == thienHyChi) {
                good.add(StarInfo("Thiên Hỷ", true, "Tốt cho cưới hỏi, ký kết, đón tin vui."))
            }

            val sinhKhiChi = DiaChi.entries[(lunarMonth + 10) % 12]
            if (dayCanChi.chi == sinhKhiChi) {
                good.add(StarInfo("Sinh Khí", true, "Vượng khí sinh sôi, rất hợp khai trương, động thổ."))
            }

            if (dayCanChi.can in setOf(ThienCan.GIAP, ThienCan.AT) && dayCanChi.chi in setOf(DiaChi.THIN, DiaChi.TUAT)) {
                good.add(StarInfo("Thiên Ân", true, "Phúc tinh trợ giúp việc thiện, cầu an, khai mở."))
            }
            if ((dayCanChi.can.ordinal + dayCanChi.chi.ordinal) % 4 == 0) {
                good.add(StarInfo("Phúc Sinh", true, "Gia tăng thuận hòa, thích hợp gặp gỡ đối tác."))
            }
            if ((dayCanChi.chi.ordinal + lunarMonth) % 5 == 0) {
                good.add(StarInfo("Minh Tinh", true, "Sáng suốt trong học hành, đàm phán, ký hợp đồng."))
            }

            // Sao xấu
            val thienCuongChi = DiaChi.entries[(lunarMonth + 3) % 12]
            if (dayCanChi.chi == thienCuongChi) {
                bad.add(StarInfo("Thiên Cương", false, "Sao xấu, không lợi cho khởi tạo việc lớn."))
            }
            val kiepSatChi = when (lunarMonth % 4) {
                1 -> DiaChi.HOI
                2 -> DiaChi.THAN
                3 -> DiaChi.TY_SNAKE
                else -> DiaChi.DAN
            }
            if (dayCanChi.chi == kiepSatChi) {
                bad.add(StarInfo("Kiếp Sát", false, "Cần thận trọng tài chính, xuất hành và ký kết."))
            }
            val diaPhaChi = DiaChi.entries[(lunarMonth + 7) % 12]
            if (dayCanChi.chi == diaPhaChi) {
                bad.add(StarInfo("Địa Phá", false, "Tránh động thổ, sửa sang nền móng lớn."))
            }
            if ((dayCanChi.chi.ordinal + lunarMonth) % 7 == 0) {
                bad.add(StarInfo("Tiểu Hồng Sa", false, "Dễ hao tổn nhỏ khi mua sắm, giao dịch vội."))
            }

            return good to bad
        }

        fun defaultBundle(): AlmanacRulesBundle = AlmanacRulesBundle(
            sourceNote = "Ngọc Hạp Thông Thư & Lịch Vạn Niên Việt Nam (mang tính tham khảo văn hoá).",
            trucList = listOf(
                TrucRule(0, "Kiến", "GOOD", 72, listOf("Xuất hành", "Cầu tài"), listOf("Động thổ")),
                TrucRule(1, "Trừ", "GOOD", 76, listOf("Khám bệnh", "Cầu an"), listOf("Khai trương")),
                TrucRule(2, "Mãn", "GOOD", 78, listOf("Cưới hỏi", "Khai trương"), listOf("Khám bệnh")),
                TrucRule(3, "Bình", "NEUTRAL", 62, listOf("Cầu an", "Giao tiếp"), listOf("Động thổ")),
                TrucRule(4, "Định", "VERY_GOOD", 86, listOf("Cưới hỏi", "Ký hợp đồng"), listOf("Xuất hành")),
                TrucRule(5, "Chấp", "NEUTRAL", 64, listOf("Mua xe", "Cầu tài"), listOf("Xuất hành")),
                TrucRule(6, "Phá", "BAD", 32, listOf("Khám bệnh"), listOf("Cưới hỏi", "Khai trương")),
                TrucRule(7, "Nguy", "BAD", 38, listOf("Cầu an"), listOf("Xuất hành", "Động thổ")),
                TrucRule(8, "Thành", "VERY_GOOD", 90, listOf("Khai trương", "Cưới hỏi", "Nhập trạch"), listOf("Kiện tụng")),
                TrucRule(9, "Thu", "NEUTRAL", 66, listOf("Cầu tài", "Mua xe"), listOf("Động thổ")),
                TrucRule(10, "Khai", "VERY_GOOD", 88, listOf("Khai trương", "Xuất hành", "Nhập trạch"), listOf("An táng")),
                TrucRule(11, "Bế", "BAD", 36, listOf("Cầu an"), listOf("Khai trương", "Cưới hỏi"))
            ),
            tuList = List(28) { idx ->
                TuRule(idx, "Sao #${idx + 1}", "Kim", idx % 2 == 0, "Tham khảo văn hoá dân gian.")
            }
        )
    }
}
