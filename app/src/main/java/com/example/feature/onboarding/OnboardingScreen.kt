package com.example.feature.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.scoring.Gender
import com.example.ui.components.GlassSurface
import com.example.ui.components.MetroHeaderBar
import com.example.ui.theme.LocalAppThemeConfig
import com.example.ui.theme.SquareShape
import com.example.ui.theme.contrastTextColor
import com.example.worker.NotificationHelper

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val config = LocalAppThemeConfig.current
    val context = LocalContext.current
    val errorMsg by viewModel.errorMessage.collectAsStateWithLifecycle()

    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("Bản thân") }
    var dayText by remember { mutableStateOf("15") }
    var monthText by remember { mutableStateOf("8") }
    var yearText by remember { mutableStateOf("1995") }
    var isLunar by remember { mutableStateOf(false) }
    var gender by remember { mutableStateOf(Gender.NAM) }
    var skipProfile by remember { mutableStateOf(false) }

    var enableMorning by remember { mutableStateOf(true) }
    var enableMung1Ram by remember { mutableStateOf(true) }
    var hasPermission by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        MetroHeaderBar(
            title = "CHÀO MỪNG ĐẾN TM LỊCH VIỆT",
            subtitle = "Bước ${step + 1} / 3 · Chuẩn Âm Dương UTC+7 · Offline 100%"
        )

        // Thanh tiến độ bước 0.dp vuông sắc nét
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(3) { idx ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .background(
                            if (idx <= step) config.accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            SquareShape
                        )
                )
            }
        }

        when (step) {
            0 -> {
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = config.accent
                        )
                        Text(
                            "Lịch Âm Dương tinh gọn & chuẩn xác",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "• Thuật toán Hồ Ngọc Đức múi giờ Việt Nam (UTC+7), đầy đủ 24 Tiết khí, ngày lễ Việt Nam và đếm ngược Tết.\n" +
                                "• Chấm điểm ngày tốt – xấu minh bạch theo 12 Trực, Nhị thập bát tú và lý giải chi tiết.\n" +
                                "• Kho 369+ câu trâm ngôn & ca dao tục ngữ, chia sẻ ảnh thẻ vuông tinh tế.\n" +
                                "• Hoàn toàn Offline, không quảng cáo, bảo mật tuyệt đối dữ liệu trên máy.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Button(
                    onClick = { step = 1 },
                    shape = SquareShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("onboarding_next_step_0")
                ) {
                    Text("Tiếp tục thiết lập")
                }
            }

            1 -> {
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = config.accent)
                            Text("Hồ sơ tuổi gia đình (Tùy chọn)", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            "Nhập năm sinh để xem điểm hợp tuổi và tìm ngày tốt riêng cho bạn. Bạn có thể bỏ qua và thêm nhiều người sau.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Tên hiển thị") },
                            singleLine = true,
                            shape = SquareShape,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = dayText,
                                onValueChange = { dayText = it.filter(Char::isDigit).take(2) },
                                label = { Text("Ngày") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = SquareShape,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = monthText,
                                onValueChange = { monthText = it.filter(Char::isDigit).take(2) },
                                label = { Text("Tháng") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = SquareShape,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = yearText,
                                onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                                label = { Text("Năm") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = SquareShape,
                                modifier = Modifier.weight(1.3f)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = isLunar, onCheckedChange = { isLunar = it })
                            Text("Đây là ngày sinh Âm lịch", style = MaterialTheme.typography.bodyMedium)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Gender.entries.forEach { g ->
                                val selected = g == gender
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .background(
                                            if (selected) config.accent else Color.Transparent,
                                            SquareShape
                                        )
                                        .border(1.dp, if (selected) config.accent else MaterialTheme.colorScheme.outline, SquareShape)
                                        .clickable { gender = g },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        g.labelVi,
                                        color = if (selected) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        if (!errorMsg.isNullOrBlank()) {
                            Text(errorMsg!!, color = config.badDayColor, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            skipProfile = true
                            step = 2
                        },
                        shape = SquareShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("onboarding_skip_profile")
                    ) {
                        Text("Bỏ qua")
                    }
                    Button(
                        onClick = {
                            skipProfile = false
                            step = 2
                        },
                        shape = SquareShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("onboarding_next_step_1")
                    ) {
                        Text("Tiếp tục")
                    }
                }
            }

            2 -> {
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = config.accent)
                            Text("Thông báo điểm tin & Mùng 1 / Rằm", style = MaterialTheme.typography.titleMedium)
                        }

                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Điểm tin 06:30 sáng hằng ngày", style = MaterialTheme.typography.titleSmall)
                                Text("Hiển thị ngày Âm – Dương, giờ tốt và trâm ngôn ngày mới.", style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(checked = enableMorning, onCheckedChange = { enableMorning = it })
                        }

                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Nhắc ngày Mùng 1 & Rằm (15 Âm)", style = MaterialTheme.typography.titleSmall)
                                Text("Thông báo nổi bật vào sáng sớm ngày sóc – vọng.", style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(checked = enableMung1Ram, onCheckedChange = { enableMung1Ram = it })
                        }

                        if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            OutlinedButton(
                                onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                shape = SquareShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("onboarding_request_notif_permission")
                            ) {
                                Text("Cấp quyền Thông báo (Android 13+)")
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = config.goodDayColor)
                                Text("Quyền thông báo đã sẵn sàng.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { step = 1 },
                        shape = SquareShape,
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) {
                        Text("Quay lại")
                    }
                    Button(
                        onClick = {
                            if (skipProfile) {
                                viewModel.skipProfileAndFinish(enableMorning, enableMung1Ram, onFinished)
                            } else {
                                val d = dayText.toIntOrNull() ?: 15
                                val m = monthText.toIntOrNull() ?: 8
                                val y = yearText.toIntOrNull() ?: 1995
                                viewModel.saveInitialProfileAndFinish(
                                    name = name,
                                    day = d,
                                    month = m,
                                    year = y,
                                    isLunar = isLunar,
                                    gender = gender,
                                    enableMorningBrief = enableMorning,
                                    enableMung1Ram = enableMung1Ram,
                                    onCompleted = onFinished
                                )
                            }
                        },
                        shape = SquareShape,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(52.dp)
                            .testTag("onboarding_finish_button")
                    ) {
                        Text("Bắt đầu dùng TM Lịch Việt")
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
