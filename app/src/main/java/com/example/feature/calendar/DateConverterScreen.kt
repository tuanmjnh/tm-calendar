package com.example.feature.calendar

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.calendar.HoNgocDucCalendar
import com.example.ui.components.GlassSurface
import com.example.ui.theme.LocalAppThemeConfig
import com.example.ui.theme.SquareShape
import com.example.ui.theme.contrastTextColor
import java.time.LocalDate

@Composable
fun DateConverterScreen(
    onBack: () -> Unit,
    onOpenDayDetail: (Long) -> Unit
) {
    val config = LocalAppThemeConfig.current
    val today = LocalDate.now()

    var solarToLunarMode by remember { mutableStateOf(true) }
    var dayInput by remember { mutableStateOf(today.dayOfMonth.toString()) }
    var monthInput by remember { mutableStateOf(today.monthValue.toString()) }
    var yearInput by remember { mutableStateOf(today.year.toString()) }
    var isLeapLunar by remember { mutableStateOf(false) }

    var resultTitle by remember { mutableStateOf("") }
    var resultDetail by remember { mutableStateOf("") }
    var resultEpochDay by remember { mutableStateOf<Long?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun convert() {
        errorMsg = null
        val d = dayInput.toIntOrNull()
        val m = monthInput.toIntOrNull()
        val y = yearInput.toIntOrNull()
        if (d == null || m == null || y == null || y !in 1900..2100) {
            errorMsg = "Vui lòng nhập ngày/tháng/năm hợp lệ (1900–2100)."
            return
        }
        if (solarToLunarMode) {
            val solar = runCatching { LocalDate.of(y, m, d) }.getOrNull()
            if (solar == null) {
                errorMsg = "Ngày dương lịch không tồn tại."
                return
            }
            val lunar = HoNgocDucCalendar.convertSolar2Lunar(d, m, y)
            val jd = HoNgocDucCalendar.jdFromDate(d, m, y)
            val dayCC = HoNgocDucCalendar.getDayCanChi(jd)
            val monthCC = HoNgocDucCalendar.getMonthCanChi(lunar.month, lunar.year)
            val yearCC = HoNgocDucCalendar.getYearCanChi(lunar.year)
            val tietKhi = HoNgocDucCalendar.getTietKhi(jd)
            resultTitle = "Âm lịch: ${lunar.day}/${lunar.month}/${lunar.year}" +
                if (lunar.isLeap) " (Tháng nhuận)" else ""
            resultDetail = "Ngày ${dayCC.fullVi} · Tháng ${monthCC.fullVi} · Năm ${yearCC.fullVi}\nTiết khí: ${tietKhi.nameVi}"
            resultEpochDay = solar.toEpochDay()
        } else {
            val solar = HoNgocDucCalendar.convertLunar2Solar(d, m, y, isLeapLunar)
            if (solar == null) {
                errorMsg = "Ngày âm lịch không tồn tại (kiểm tra lại ngày 30 hoặc tháng nhuận)."
                return
            }
            val jd = HoNgocDucCalendar.jdFromDate(solar.dayOfMonth, solar.monthValue, solar.year)
            val dayCC = HoNgocDucCalendar.getDayCanChi(jd)
            val yearCC = HoNgocDucCalendar.getYearCanChi(y)
            resultTitle = "Dương lịch: ${solar.dayOfMonth}/${solar.monthValue}/${solar.year}"
            resultDetail = "Ngày ${dayCC.fullVi} · Năm âm ${yearCC.fullVi}"
            resultEpochDay = solar.toEpochDay()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
            }
            Text("ĐỔI NGÀY DƯƠNG ⇄ ÂM", style = MaterialTheme.typography.headlineSmall)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(true to "Dương → Âm", false to "Âm → Dương").forEach { (isS2L, label) ->
                val selected = solarToLunarMode == isS2L
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .background(if (selected) config.accent else MaterialTheme.colorScheme.surfaceVariant, SquareShape)
                        .border(1.dp, if (selected) config.accent else MaterialTheme.colorScheme.outline, SquareShape)
                        .clickable {
                            solarToLunarMode = isS2L
                            errorMsg = null
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (selected) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dayInput,
                        onValueChange = { dayInput = it },
                        label = { Text("Ngày") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = SquareShape,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = monthInput,
                        onValueChange = { monthInput = it },
                        label = { Text("Tháng") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = SquareShape,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = yearInput,
                        onValueChange = { yearInput = it },
                        label = { Text("Năm") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = SquareShape,
                        modifier = Modifier.weight(1.3f)
                    )
                }

                if (!solarToLunarMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable { isLeapLunar = !isLeapLunar },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = isLeapLunar, onCheckedChange = { isLeapLunar = it })
                        Text("Tháng nhuận", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Button(
                    onClick = ::convert,
                    shape = SquareShape,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("CHUYỂN ĐỔI NGAY")
                }

                if (!errorMsg.isNullOrBlank()) {
                    Text(errorMsg!!, color = config.badDayColor, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        if (resultTitle.isNotBlank()) {
            GlassSurface(modifier = Modifier.fillMaxWidth(), borderColor = config.accent) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(resultTitle, style = MaterialTheme.typography.headlineSmall, color = config.accent)
                    Text(resultDetail, style = MaterialTheme.typography.bodyMedium)
                    resultEpochDay?.let { ep ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = { onOpenDayDetail(ep) },
                            shape = SquareShape,
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("XEM CHI TIẾT NGÀY NÀY")
                        }
                    }
                }
            }
        }
    }
}
