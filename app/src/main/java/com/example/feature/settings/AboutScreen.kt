package com.example.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.components.CulturalReferenceBanner
import com.example.ui.components.GlassSurface
import com.example.ui.components.MetroSectionHeader
import com.example.ui.theme.LocalAppThemeConfig

@Composable
fun AboutScreen(
    onBack: () -> Unit
) {
    val config = LocalAppThemeConfig.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("about_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
            }
            Column {
                Text("GIỚI THIỆU & NGUỒN LỊCH", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Phiên bản ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) · Offline 100%",
                    style = MaterialTheme.typography.bodySmall,
                    color = config.accent
                )
            }
        }

        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetroSectionHeader(title = "Triết lý thiết kế & Quyền riêng tư")
                Text(
                    "TM Lịch Việt (TM Calendar) được thiết kế theo phong cách Metro phẳng kết hợp kính mờ (Glassmorphism), 100% góc vuông sắc nét.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "• Hoạt động hoàn toàn ngoại tuyến (không xin quyền Internet).",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "• Không quảng cáo, không theo dõi hành vi, không tải dữ liệu cá nhân lên máy chủ.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "• Mọi hồ sơ tuổi, sự kiện và trâm ngôn riêng đều lưu tại thiết bị và có thể sao lưu ra JSON bất kỳ lúc nào.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetroSectionHeader(title = "Thuật toán Âm – Dương & Lịch pháp")
                Text(
                    "• Thuật toán tính Sóc, Tiết khí và tháng nhuận chuẩn múi giờ Việt Nam (UTC+7) của tác giả Hồ Ngọc Đức (1900–2100).",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "• Hệ thống Can Chi ngày/tháng/năm/giờ, 12 Giờ Hoàng Đạo – Hắc Đạo, Ngũ hành Nạp Âm (60 Hoa Giáp).",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "• Bảng điểm ngày tốt/xấu dựa trên 12 Trực, Nhị thập bát tú (28 sao), Ngọc Hạp Thông Thư và xung hợp Địa Chi – Thiên Can – Ngũ Hành – Thái Tuế.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        CulturalReferenceBanner()
    }
}
