package com.example.feature.profiles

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.calendar.DiaChi
import com.example.core.scoring.AgeProfileDomain
import com.example.core.scoring.Gender
import com.example.ui.components.CulturalReferenceBanner
import com.example.ui.components.GlassSurface
import com.example.ui.components.MetroSectionHeader
import com.example.ui.components.SquarePillTag
import com.example.ui.theme.LocalAppThemeConfig
import com.example.ui.theme.SquareShape
import com.example.ui.theme.contrastTextColor

@Composable
fun ProfilesScreen(
    onBack: () -> Unit,
    viewModel: ProfilesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val config = LocalAppThemeConfig.current
    var editingProfile by remember { mutableStateOf<AgeProfileDomain?>(null) }
    var showForm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
            }
            Text("HỒ SƠ TUỔI GIA ĐÌNH", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            IconButton(
                onClick = {
                    editingProfile = null
                    viewModel.clearError()
                    showForm = true
                },
                modifier = Modifier.testTag("profiles_add_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Thêm hồ sơ tuổi", tint = config.accent)
            }
        }

        if (state.profiles.isEmpty()) {
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Chưa có hồ sơ tuổi nào", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Tạo hồ sơ cho bản thân, vợ/chồng, con cái hoặc cha mẹ để chấm điểm ngày cá nhân hoá và tìm ngày đẹp.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            editingProfile = null
                            showForm = true
                        },
                        shape = SquareShape,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("THÊM HỒ SƠ ĐẦU TIÊN")
                    }
                }
            }
        } else {
            state.profiles.forEach { profile ->
                val isActive = profile.id == state.activeProfile?.id
                var menuExpanded by remember(profile.id) { mutableStateOf(false) }
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (isActive) config.accent else null,
                    borderWidth = if (isActive) 1.5.dp else 1.dp,
                    onClick = { viewModel.selectActive(profile.id) }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (isActive) {
                                    SquarePillTag("Đang dùng", config.accent)
                                }
                                Text(
                                    text = profile.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${profile.yearCanChi.fullVi} (${profile.birthLunarYear}) · ${profile.gender.labelVi}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = config.accent
                                )
                            }
                            Box {
                                IconButton(
                                    onClick = { menuExpanded = true },
                                    modifier = Modifier.testTag("profile_actions_${profile.id}")
                                ) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "Tuỳ chọn hồ sơ")
                                }
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false }
                                ) {
                                    if (!isActive) {
                                        DropdownMenuItem(
                                            text = { Text("Chọn sử dụng") },
                                            leadingIcon = { Icon(Icons.Default.Check, contentDescription = null, tint = config.accent) },
                                            onClick = {
                                                menuExpanded = false
                                                viewModel.selectActive(profile.id)
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text("Sửa hồ sơ") },
                                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                        onClick = {
                                            menuExpanded = false
                                            editingProfile = profile
                                            viewModel.clearError()
                                            showForm = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Xoá hồ sơ", color = config.badDayColor) },
                                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = config.badDayColor) },
                                        onClick = {
                                            menuExpanded = false
                                            viewModel.deleteProfile(profile.id)
                                        }
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Mệnh: ${profile.napAm.nameVi} (${profile.napAm.nguHanh.vi}) · Cung: ${profile.cungMenh()}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Sinh dương: ${profile.birthDateSolar.dayOfMonth}/${profile.birthDateSolar.monthValue}/${profile.birthDateSolar.year} · Âm: ${profile.birthLunarDay}/${profile.birthLunarMonth}/${profile.birthLunarYear}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Tổng quan năm cho hồ sơ đang kích hoạt
        state.yearOverview?.let { ov ->
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetroSectionHeader(title = "Tổng quan năm ${ov.lunarYear} (${ov.tuoiMu} tuổi mụ)")
                    Text("• Sao chiếu mệnh: ${ov.saoChieuMenh} · Hạn năm: ${ov.hanNam}", style = MaterialTheme.typography.bodyMedium, color = config.accent)
                    Text("• Tam tai: ${ov.tamTaiNote}", style = MaterialTheme.typography.bodySmall)
                    Text("• Kim lâu: ${ov.kimLauNote}", style = MaterialTheme.typography.bodySmall)
                    Text("• Hoang ốc: ${ov.hoangOcNote}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        CulturalReferenceBanner()
    }

    if (showForm) {
        ProfileEditorDialog(
            initial = editingProfile,
            errorMessage = state.errorMessage,
            onDismiss = { showForm = false },
            onSave = { id, name, isLunar, d, m, y, isLeap, hourChi, gender, isDefault ->
                viewModel.saveProfile(id, name, isLunar, d, m, y, isLeap, hourChi, gender, isDefault) {
                    showForm = false
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileEditorDialog(
    initial: AgeProfileDomain?,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSave: (Long, String, Boolean, Int, Int, Int, Boolean, DiaChi?, Gender, Boolean) -> Unit
) {
    val config = LocalAppThemeConfig.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var isLunar by remember { mutableStateOf(false) }
    var day by remember { mutableStateOf((initial?.birthDateSolar?.dayOfMonth ?: 1).toString()) }
    var month by remember { mutableStateOf((initial?.birthDateSolar?.monthValue ?: 1).toString()) }
    var year by remember { mutableStateOf((initial?.birthDateSolar?.year ?: 1995).toString()) }
    var isLeap by remember { mutableStateOf(false) }
    var gender by remember { mutableStateOf(initial?.gender ?: Gender.NAM) }
    var hourChi by remember { mutableStateOf(initial?.birthHourChi) }
    var setAsDefault by remember { mutableStateOf(initial?.isDefault ?: true) }

    Dialog(onDismissRequest = onDismiss) {
        GlassSurface(modifier = Modifier.fillMaxWidth(), isElevatedModal = true) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (initial == null) "THÊM HỒ SƠ TUỔI" else "CẬP NHẬT HỒ SƠ",
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Họ tên / Biệt danh (tuỳ chọn)") },
                    shape = SquareShape,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(false to "Ngày Dương", true to "Ngày Âm").forEach { (l, label) ->
                        val active = isLunar == l
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .background(if (active) config.accent else MaterialTheme.colorScheme.surfaceVariant, SquareShape)
                                .clickable { isLunar = l },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = if (active) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = day,
                        onValueChange = { day = it },
                        label = { Text("Ngày") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = SquareShape,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = month,
                        onValueChange = { month = it },
                        label = { Text("Tháng") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = SquareShape,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it },
                        label = { Text("Năm") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = SquareShape,
                        modifier = Modifier.weight(1.3f)
                    )
                }
                if (isLunar) {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(48.dp).clickable { isLeap = !isLeap },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = isLeap, onCheckedChange = { isLeap = it })
                        Text("Tháng nhuận")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Gender.entries.forEach { g ->
                        val active = gender == g
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .background(if (active) config.accent else MaterialTheme.colorScheme.surfaceVariant, SquareShape)
                                .clickable { gender = g },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(g.labelVi, color = if (active) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                Text("Giờ sinh (tuỳ chọn)", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .background(if (hourChi == null) config.accent else MaterialTheme.colorScheme.surfaceVariant, SquareShape)
                            .clickable { hourChi = null }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Không rõ", color = if (hourChi == null) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface)
                    }
                    DiaChi.entries.forEach { chi ->
                        val selected = hourChi == chi
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .background(if (selected) config.accent else MaterialTheme.colorScheme.surfaceVariant, SquareShape)
                                .clickable { hourChi = chi }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(chi.vi, color = if (selected) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().height(48.dp).clickable { setAsDefault = !setAsDefault },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = setAsDefault, onCheckedChange = { setAsDefault = it })
                    Text("Đặt làm hồ sơ chính")
                }

                if (!errorMessage.isNullOrBlank()) {
                    Text(errorMessage, color = config.badDayColor, style = MaterialTheme.typography.bodySmall)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, shape = SquareShape, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("Đóng")
                    }
                    Button(
                        onClick = {
                            onSave(
                                initial?.id ?: 0L,
                                name,
                                isLunar,
                                day.toIntOrNull() ?: 1,
                                month.toIntOrNull() ?: 1,
                                year.toIntOrNull() ?: 1995,
                                isLeap,
                                hourChi,
                                gender,
                                setAsDefault
                            )
                        },
                        shape = SquareShape,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.padding(2.dp))
                        Text("Lưu")
                    }
                }
            }
        }
    }
}
