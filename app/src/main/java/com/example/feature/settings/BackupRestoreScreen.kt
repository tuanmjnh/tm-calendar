package com.example.feature.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.GlassSurface
import com.example.ui.components.MetroSectionHeader
import com.example.ui.theme.LocalAppThemeConfig
import com.example.ui.theme.SquareShape
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun BackupRestoreScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val backupStatus by viewModel.backupStatus.collectAsStateWithLifecycle()
    val config = LocalAppThemeConfig.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var replaceExisting by remember { mutableStateOf(false) }
    var pasteJsonInput by remember { mutableStateOf("") }
    var presetJsonInput by remember { mutableStateOf("") }
    var localMessage by remember { mutableStateOf<String?>(null) }

    val createBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val jsonText = viewModel.exportFullBackup()
                val ok = runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(jsonText.toByteArray(Charsets.UTF_8))
                    }
                    true
                }.getOrDefault(false)
                localMessage = if (ok) {
                    "Đã lưu tệp sao lưu JSON thành công."
                } else {
                    "Không thể ghi vào tệp đã chọn."
                }
            }
        }
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (content.isNullOrBlank()) {
                localMessage = "Tệp JSON trống hoặc không đọc được."
            } else {
                viewModel.importFullBackup(content, replaceExisting)
            }
        }
    }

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
                modifier = Modifier.testTag("backup_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
            }
            Column {
                Text("SAO LƯU & KHÔI PHỤC JSON", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Toàn bộ dữ liệu lưu cục bộ trên máy, xuất/nhập không cần mạng",
                    style = MaterialTheme.typography.bodySmall,
                    color = config.accent
                )
            }
        }

        val activeBanner = backupStatus ?: localMessage
        if (!activeBanner.isNullOrBlank()) {
            GlassSurface(
                modifier = Modifier.fillMaxWidth(),
                borderColor = config.accent
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = activeBanner,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            localMessage = null
                            viewModel.clearBackupStatus()
                        },
                        shape = SquareShape
                    ) {
                        Text("Đóng")
                    }
                }
            }
        }

        // 1. Sao lưu toàn bộ dữ liệu (Hồ sơ, Sự kiện, Trâm ngôn, Giao diện)
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MetroSectionHeader(title = "1. Sao lưu dữ liệu đầy đủ")
                Text(
                    "Bao gồm: hồ sơ tuổi gia đình, sự kiện Âm/Dương, trâm ngôn yêu thích/tự thêm và toàn bộ cài đặt giao diện.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val today = LocalDate.now()
                            createBackupLauncher.launch("tm_calendar_backup_${today}.json")
                        },
                        shape = SquareShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_backup_file_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Text(" Xuất tệp JSON")
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val raw = viewModel.exportFullBackup()
                                clipboard.setText(AnnotatedString(raw))
                                localMessage = "Đã chép toàn bộ JSON sao lưu vào bộ nhớ tạm."
                            }
                        },
                        shape = SquareShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("copy_backup_json_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Text(" Chép JSON")
                    }
                }
            }
        }

        // 2. Khôi phục từ tệp hoặc văn bản JSON
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MetroSectionHeader(title = "2. Khôi phục dữ liệu")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = replaceExisting,
                        onCheckedChange = { replaceExisting = it }
                    )
                    Text(
                        text = "Xóa dữ liệu cũ trước khi khôi phục (nếu tắt sẽ gộp thêm)",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = { openBackupLauncher.launch(arrayOf("application/json", "text/*")) },
                    shape = SquareShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("import_backup_file_button")
                ) {
                    Icon(Icons.Default.Upload, contentDescription = null)
                    Text(" Chọn tệp JSON để khôi phục")
                }

                OutlinedTextField(
                    value = pasteJsonInput,
                    onValueChange = { pasteJsonInput = it },
                    label = { Text("Hoặc dán nội dung JSON sao lưu vào đây") },
                    minLines = 3,
                    maxLines = 6,
                    shape = SquareShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("paste_backup_json_input")
                )

                OutlinedButton(
                    onClick = {
                        if (pasteJsonInput.isBlank()) {
                            localMessage = "Vui lòng dán chuỗi JSON hợp lệ."
                        } else {
                            viewModel.importFullBackup(pasteJsonInput, replaceExisting)
                        }
                    },
                    shape = SquareShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("restore_pasted_json_button")
                ) {
                    Text("Khôi phục từ JSON đã dán")
                }
            }
        }

        // 3. Chia sẻ nhanh Preset giao diện Metro & Kính mờ
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MetroSectionHeader(title = "3. Xuất / Nhập Preset giao diện")
                Text(
                    "Chỉ chia sẻ cấu hình màu sắc, độ mờ kính, trọng số điểm và phông chữ mà không kèm dữ liệu cá nhân.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val presetJson = viewModel.exportPresetJson()
                            clipboard.setText(AnnotatedString(presetJson))
                            presetJsonInput = presetJson
                            localMessage = "Đã xuất & chép cấu hình giao diện."
                        },
                        shape = SquareShape,
                        colors = ButtonDefaults.buttonColors(containerColor = config.secondaryAccent),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_theme_preset_button")
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = null)
                        Text(" Xuất Theme")
                    }
                    OutlinedButton(
                        onClick = {
                            if (presetJsonInput.isBlank()) {
                                localMessage = "Hãy dán JSON cấu hình giao diện vào ô bên dưới."
                            } else {
                                viewModel.importPresetJson(presetJsonInput)
                            }
                        },
                        shape = SquareShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("import_theme_preset_button")
                    ) {
                        Text("Áp dụng Theme")
                    }
                }

                OutlinedTextField(
                    value = presetJsonInput,
                    onValueChange = { presetJsonInput = it },
                    label = { Text("JSON cấu hình giao diện") },
                    minLines = 2,
                    maxLines = 4,
                    shape = SquareShape,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
