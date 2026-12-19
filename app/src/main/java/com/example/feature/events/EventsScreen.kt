package com.example.feature.events

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.calendar.HoNgocDucCalendar
import com.example.data.local.db.EventCategory
import com.example.data.local.db.EventRepeatType
import com.example.ui.components.GlassSurface
import com.example.ui.components.MetroHeaderBar
import com.example.ui.components.MetroSectionHeader
import com.example.ui.components.SquarePillTag
import com.example.ui.theme.LocalAppThemeConfig
import com.example.ui.theme.SquareShape
import com.example.ui.theme.contrastTextColor
import com.example.worker.NotificationHelper
import java.time.LocalDate

@Composable
fun EventsScreen(
    onOpenDayDetail: (Long) -> Unit,
    viewModel: EventsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val config = LocalAppThemeConfig.current
    val context = LocalContext.current

    var hasNotifPerm by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }
    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
    }

    var showCreateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MetroHeaderBar(
            title = "SỰ KIỆN & NHẮC VIỆC",
            subtitle = "Hỗ trợ ngày Âm – Dương & lặp giỗ hàng năm",
            trailing = {
                IconButton(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.testTag("events_add_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Thêm sự kiện", tint = config.accent)
                }
            }
        )

        if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            GlassSurface(modifier = Modifier.fillMaxWidth(), borderColor = config.holidayColor) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Chưa cấp quyền Thông báo", style = MaterialTheme.typography.titleSmall, color = config.holidayColor)
                        Text("Cho phép thông báo để nhận nhắc ngày giỗ, Mùng 1 và Rằm.", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        shape = SquareShape
                    ) {
                        Text("Cấp quyền")
                    }
                }
            }
        }

        if (!state.canExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            GlassSurface(modifier = Modifier.fillMaxWidth(), borderColor = config.accent) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Báo thức chính xác chưa bật", style = MaterialTheme.typography.titleSmall)
                        Text("Hệ thống vẫn nhắc qua WorkManager, hoặc mở Cài đặt để nhắc đúng phút.", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                            runCatching { context.startActivity(intent) }
                        },
                        shape = SquareShape
                    ) {
                        Text("Mở")
                    }
                }
            }
        }

        // Tuỳ chọn nhắc tự động
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetroSectionHeader(title = "Nhắc nhở tự động")
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Thông báo buổi sáng (06:30)", style = MaterialTheme.typography.titleSmall)
                        Text("Tóm tắt điểm ngày, giờ tốt & câu trâm ngôn.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = state.morningNotificationEnabled,
                        onCheckedChange = viewModel::toggleMorningNotification
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Nhắc ngày Mùng 1 & Rằm", style = MaterialTheme.typography.titleSmall)
                        Text("Nhấn mạnh thông báo vào mùng 1 và 15 âm lịch.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = state.lunarReminderEnabled,
                        onCheckedChange = viewModel::toggleLunarReminder
                    )
                }
            }
        }

        MetroSectionHeader(
            title = "Sự kiện sắp tới (${state.upcomingEvents.size})",
            actionLabel = "Thêm mới",
            onActionClick = { showCreateDialog = true }
        )

        if (state.upcomingEvents.isEmpty()) {
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = config.accent)
                    Text("Chưa có sự kiện nào", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Hãy thêm ngày giỗ tổ tiên (lặp hàng năm âm lịch), sinh nhật hoặc lịch hẹn công việc để nhận nhắc trước.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { showCreateDialog = true },
                        shape = SquareShape,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("TẠO SỰ KIỆN ĐẦU TIÊN")
                    }
                }
            }
        } else {
            state.upcomingEvents.forEach { item ->
                val e = item.event
                var menuExpanded by remember(e.id) { mutableStateOf(false) }
                val lunar = HoNgocDucCalendar.convertSolar2Lunar(
                    item.nextSolarDate.dayOfMonth,
                    item.nextSolarDate.monthValue,
                    item.nextSolarDate.year
                )
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenDayDetail(item.nextSolarDate.toEpochDay()) }
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                SquarePillTag(e.category.labelVi, config.accent)
                                if (e.isLunar) SquarePillTag("Âm lịch", config.holidayColor)
                            }
                            Text(e.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Kế tiếp: ${item.nextSolarDate.dayOfMonth}/${item.nextSolarDate.monthValue}/${item.nextSolarDate.year} · Âm ${lunar.day}/${lunar.month} · ${"%02d:%02d".format(e.hour, e.minute)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "${e.repeatType.labelVi} · " + if (item.daysRemaining == 0L) "Diễn ra hôm nay" else "Còn ${item.daysRemaining} ngày",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (item.daysRemaining <= 3) config.holidayColor else config.accent
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier.testTag("event_actions_${e.id}")
                            ) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Tuỳ chọn sự kiện")
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Xem chi tiết ngày") },
                                    leadingIcon = { Icon(Icons.Default.Visibility, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenDayDetail(item.nextSolarDate.toEpochDay())
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Xoá sự kiện", color = config.badDayColor) },
                                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = config.badDayColor) },
                                    onClick = {
                                        menuExpanded = false
                                        viewModel.deleteEvent(e.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateEventDialog(
            onDismiss = { showCreateDialog = false },
            onSave = { title, note, cat, isLunar, d, m, y, leap, hr, min, rep, rem ->
                viewModel.saveEvent(title, note, cat, isLunar, d, m, y, leap, hr, min, rep, rem)
                showCreateDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateEventDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, EventCategory, Boolean, Int, Int, Int, Boolean, Int, Int, EventRepeatType, Int) -> Unit
) {
    val config = LocalAppThemeConfig.current
    val today = LocalDate.now()
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(EventCategory.GIO_CHAP) }
    var isLunar by remember { mutableStateOf(true) }
    var day by remember { mutableStateOf(today.dayOfMonth.toString()) }
    var month by remember { mutableStateOf(today.monthValue.toString()) }
    var year by remember { mutableStateOf(today.year.toString()) }
    var isLeap by remember { mutableStateOf(false) }
    var hour by remember { mutableStateOf("8") }
    var minute by remember { mutableStateOf("0") }
    var repeatType by remember { mutableStateOf(EventRepeatType.YEARLY_LUNAR) }
    var remindMinutes by remember { mutableIntStateOf(1440) }

    Dialog(onDismissRequest = onDismiss) {
        GlassSurface(modifier = Modifier.fillMaxWidth(), isElevatedModal = true) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("THÊM SỰ KIỆN ÂM / DƯƠNG", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tiêu đề (ví dụ: Giỗ ông nội)") },
                    shape = SquareShape,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Ghi chú (tuỳ chọn)") },
                    shape = SquareShape,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Phân loại", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    EventCategory.entries.forEach { cat ->
                        val active = cat == category
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .background(if (active) config.accent else MaterialTheme.colorScheme.surfaceVariant, SquareShape)
                                .clickable { category = cat }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(cat.labelVi, style = MaterialTheme.typography.labelMedium, color = if (active) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(true to "Ngày Âm", false to "Ngày Dương").forEach { (l, label) ->
                        val active = isLunar == l
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .background(if (active) config.accent else MaterialTheme.colorScheme.surfaceVariant, SquareShape)
                                .clickable {
                                    isLunar = l
                                    repeatType = if (l) EventRepeatType.YEARLY_LUNAR else EventRepeatType.YEARLY_SOLAR
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = if (active) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = day, onValueChange = { day = it }, label = { Text("Ngày") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = SquareShape, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = month, onValueChange = { month = it }, label = { Text("Tháng") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = SquareShape, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("Năm") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = SquareShape, modifier = Modifier.weight(1.2f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = hour, onValueChange = { hour = it }, label = { Text("Giờ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = SquareShape, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = minute, onValueChange = { minute = it }, label = { Text("Phút") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = SquareShape, modifier = Modifier.weight(1f))
                }

                if (isLunar) {
                    Row(modifier = Modifier.fillMaxWidth().height(48.dp).clickable { isLeap = !isLeap }, verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isLeap, onCheckedChange = { isLeap = it })
                        Text("Tháng nhuận")
                    }
                }

                Text("Lặp lại", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    EventRepeatType.entries.forEach { rep ->
                        val active = rep == repeatType
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .background(if (active) config.accent else MaterialTheme.colorScheme.surfaceVariant, SquareShape)
                                .clickable { repeatType = rep }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(rep.labelVi, style = MaterialTheme.typography.labelMedium, color = if (active) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                Text("Nhắc trước", style = MaterialTheme.typography.labelLarge)
                val remindOptions = listOf(0 to "Đúng giờ", 60 to "1 giờ", 1440 to "1 ngày", 10080 to "1 tuần", -1 to "Tắt")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    remindOptions.forEach { (mins, label) ->
                        val active = remindMinutes == mins
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .background(if (active) config.accent else MaterialTheme.colorScheme.surfaceVariant, SquareShape)
                                .clickable { remindMinutes = mins }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, style = MaterialTheme.typography.labelMedium, color = if (active) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, shape = SquareShape, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("Huỷ")
                    }
                    Button(
                        onClick = {
                            onSave(
                                title,
                                note,
                                category,
                                isLunar,
                                day.toIntOrNull() ?: today.dayOfMonth,
                                month.toIntOrNull() ?: today.monthValue,
                                year.toIntOrNull() ?: today.year,
                                isLeap,
                                hour.toIntOrNull() ?: 8,
                                minute.toIntOrNull() ?: 0,
                                repeatType,
                                remindMinutes
                            )
                        },
                        shape = SquareShape,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Lưu sự kiện")
                    }
                }
            }
        }
    }
}
