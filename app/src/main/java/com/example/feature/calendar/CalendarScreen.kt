package com.example.feature.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.GlassSurface
import com.example.ui.components.ScoreProgressBar
import com.example.ui.components.SquarePillTag
import com.example.ui.components.scoreColor
import com.example.ui.theme.LocalAppThemeConfig
import com.example.ui.theme.SquareShape
import com.example.ui.theme.contrastTextColor
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

private val BASE_YEAR_MONTH = YearMonth.of(1900, 1)
private const val TOTAL_MONTH_PAGES = 2400 // 1900..2100

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onOpenDayDetail: (Long) -> Unit,
    onOpenConverter: () -> Unit,
    onAddEventForDate: () -> Unit,
    viewModel: CalendarViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val config = LocalAppThemeConfig.current
    val scope = rememberCoroutineScope()

    var showQuickSheet by remember { mutableStateOf(false) }
    var showMonthYearPicker by remember { mutableStateOf(false) }

    val targetPage = ChronoUnit.MONTHS.between(BASE_YEAR_MONTH, state.currentMonth).toInt()
        .coerceIn(0, TOTAL_MONTH_PAGES - 1)
    val pagerState = rememberPagerState(initialPage = targetPage, pageCount = { TOTAL_MONTH_PAGES })

    LaunchedEffect(pagerState.currentPage) {
        val pageYm = BASE_YEAR_MONTH.plusMonths(pagerState.currentPage.toLong())
        if (pageYm != state.currentMonth) {
            viewModel.setMonth(pageYm)
        }
    }

    LaunchedEffect(state.currentMonth) {
        val expected = ChronoUnit.MONTHS.between(BASE_YEAR_MONTH, state.currentMonth).toInt()
            .coerceIn(0, TOTAL_MONTH_PAGES - 1)
        if (pagerState.currentPage != expected) {
            pagerState.animateScrollToPage(expected)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Thanh tiêu đề Lịch + nút Hôm nay + Đổi ngày
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { showMonthYearPicker = true }
                    .testTag("calendar_month_picker_trigger")
            ) {
                Text(
                    text = "THÁNG ${state.currentMonth.monthValue} / ${state.currentMonth.year}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Chạm để chọn nhanh tháng · năm",
                    style = MaterialTheme.typography.bodySmall,
                    color = config.accent
                )
            }
            IconButton(
                onClick = { viewModel.jumpToToday() },
                modifier = Modifier.testTag("calendar_today_button")
            ) {
                Icon(Icons.Default.Today, contentDescription = "Hôm nay", tint = config.accent)
            }
            IconButton(
                onClick = onOpenConverter,
                modifier = Modifier.testTag("calendar_converter_button")
            ) {
                Icon(Icons.Default.SwapHoriz, contentDescription = "Đổi ngày Âm Dương")
            }
        }

        // Chuyển chế độ Tháng / Tuần / Ngày / Năm
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CalendarViewMode.entries.forEach { mode ->
                val active = state.viewMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .background(
                            if (active) config.accent else MaterialTheme.colorScheme.surface.copy(alpha = 0.35f),
                            SquareShape
                        )
                        .border(1.dp, if (active) config.accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), SquareShape)
                        .clickable { viewModel.setViewMode(mode) }
                        .testTag("calendar_mode_${mode.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.labelVi,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        when (state.viewMode) {
            CalendarViewMode.MONTH -> {
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Nút chuyển tháng nhanh + Pager vuốt ngang
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = {
                                scope.launch {
                                    if (pagerState.currentPage > 0) pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Tháng trước")
                            }
                            Text(
                                text = "Vuốt ngang để chuyển tháng",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(onClick = {
                                scope.launch {
                                    if (pagerState.currentPage < TOTAL_MONTH_PAGES - 1) {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                }
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Tháng sau")
                            }
                        }

                        // Header T2..CN
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN").forEachIndexed { idx, label ->
                                Text(
                                    text = label,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (idx >= 5) config.weekendColor else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxWidth()
                        ) { page ->
                            val pageMonth = BASE_YEAR_MONTH.plusMonths(page.toLong())
                            if (pageMonth == state.currentMonth && state.monthCells.isNotEmpty()) {
                                MonthCellsGrid(
                                    cells = state.monthCells,
                                    selectedDate = state.selectedDate,
                                    onCellClick = { date ->
                                        viewModel.selectDate(date)
                                        showQuickSheet = true
                                    }
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(260.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Tháng ${pageMonth.monthValue}/${pageMonth.year}")
                                }
                            }
                        }
                    }
                }
            }

            CalendarViewMode.WEEK -> {
                val weekStart = state.selectedDate.with(DayOfWeek.MONDAY)
                val weekDays = (0L..6L).map { weekStart.plusDays(it) }
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "TUẦN TỪ ${weekStart.dayOfMonth}/${weekStart.monthValue} ĐẾN ${weekStart.plusDays(6).dayOfMonth}/${weekStart.plusDays(6).monthValue}",
                            style = MaterialTheme.typography.titleSmall,
                            color = config.accent
                        )
                        weekDays.forEach { d ->
                            val cell = state.monthCells.firstOrNull { it.info.solarDate == d }
                            val isSelected = d == state.selectedDate
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isSelected) config.accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.25f),
                                        SquareShape
                                    )
                                    .border(1.dp, if (isSelected) config.accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), SquareShape)
                                    .clickable {
                                        viewModel.selectDate(d)
                                        showQuickSheet = true
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${d.dayOfMonth}/${d.monthValue}",
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.width(68.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    if (cell != null) {
                                        Text(
                                            text = "${cell.info.lunarDate.fullLabelVi} · ${cell.info.dayCanChi.fullVi}",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = "Trực ${cell.score.truc.name} · Sao ${cell.score.tu.name}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        Text("Chạm để xem chi tiết ngày", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                if (cell != null) {
                                    Text(
                                        text = "${cell.score.overallScore}đ",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = scoreColor(cell.score.overallScore, config.goodDayColor, config.accent, config.badDayColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            CalendarViewMode.DAY -> {
                val cell = state.selectedCell
                if (cell != null) {
                    GlassSurface(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { viewModel.selectDate(state.selectedDate.minusDays(1)) }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Ngày trước")
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${cell.info.solarDate.dayOfMonth}/${cell.info.solarDate.monthValue}/${cell.info.solarDate.year}",
                                        style = MaterialTheme.typography.displaySmall
                                    )
                                    Text(
                                        text = "${cell.info.lunarDate.fullLabelVi} · ${cell.info.dayCanChi.display(state.settings.showHanNom)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = config.accent
                                    )
                                }
                                IconButton(onClick = { viewModel.selectDate(state.selectedDate.plusDays(1)) }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Ngày sau")
                                }
                            }
                            ScoreProgressBar(score = cell.score.overallScore, grade = cell.score.grade)
                            Text(
                                text = "Trực ${cell.score.truc.name} · Sao ${cell.score.tu.name} · Mệnh ${cell.score.napAm.nameVi}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(
                                onClick = { onOpenDayDetail(cell.info.solarDate.toEpochDay()) },
                                shape = SquareShape,
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("MỞ CHI TIẾT ĐẦY ĐỦ")
                            }
                        }
                    }
                }
            }

            CalendarViewMode.YEAR -> {
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { viewModel.setMonth(state.currentMonth.minusYears(1)) }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Năm trước")
                            }
                            Text("NĂM ${state.currentMonth.year}", style = MaterialTheme.typography.titleLarge)
                            IconButton(onClick = { viewModel.setMonth(state.currentMonth.plusYears(1)) }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Năm sau")
                            }
                        }
                        for (rowMonths in state.yearSummaryMonths.chunked(3)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowMonths.forEach { (ym, firstDayInfo) ->
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.35f), SquareShape)
                                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), SquareShape)
                                            .clickable {
                                                viewModel.setMonth(ym)
                                                viewModel.setViewMode(CalendarViewMode.MONTH)
                                            }
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = "Tháng ${ym.monthValue}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = config.accent
                                        )
                                        Text(
                                            text = "1/${ym.monthValue} → ${firstDayInfo.lunarDate.day}/${firstDayInfo.lunarDate.month} âm",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Chú thích màu lịch
        GlassSurface(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                LegendDot("Ngày tốt", config.goodDayColor)
                LegendDot("Ngày xấu", config.badDayColor)
                LegendDot("Ngày lễ", config.holidayColor)
                LegendDot("Hôm nay", config.todayColor)
            }
        }
    }

    // Bottom Sheet góc vuông xem nhanh ngày
    if (showQuickSheet && state.selectedCell != null) {
        val cell = state.selectedCell!!
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showQuickSheet = false },
            sheetState = sheetState,
            shape = SquareShape,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${cell.info.solarDate.dayOfMonth}/${cell.info.solarDate.monthValue}/${cell.info.solarDate.year}",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "${cell.info.lunarDate.fullLabelVi} · Ngày ${cell.info.dayCanChi.display(state.settings.showHanNom)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = config.accent
                        )
                    }
                    SquarePillTag(
                        text = "${cell.score.overallScore}đ · ${cell.score.grade.labelVi}",
                        color = scoreColor(cell.score.overallScore, config.goodDayColor, config.accent, config.badDayColor)
                    )
                }

                if (cell.info.holidays.isNotEmpty()) {
                    Text(
                        text = "Ngày lễ: ${cell.info.holidays.joinToString { it.name }}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = config.holidayColor
                    )
                }

                Text(
                    text = "Trực ${cell.score.truc.name} · Sao ${cell.score.tu.name} · ${cell.info.dayType.labelVi}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Nên: ${cell.score.shouldDo.take(3).joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = config.goodDayColor
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            showQuickSheet = false
                            onAddEventForDate()
                        },
                        shape = SquareShape,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Thêm sự kiện")
                    }
                    Button(
                        onClick = {
                            showQuickSheet = false
                            onOpenDayDetail(cell.info.solarDate.toEpochDay())
                        },
                        shape = SquareShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = config.accent,
                            contentColor = config.accent.contrastTextColor()
                        ),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Xem chi tiết")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showMonthYearPicker) {
        QuickMonthYearDialog(
            initial = state.currentMonth,
            onDismiss = { showMonthYearPicker = false },
            onSelect = { ym ->
                viewModel.setMonth(ym)
                showMonthYearPicker = false
            }
        )
    }
}

@Composable
private fun MonthCellsGrid(
    cells: List<CalendarDayCell>,
    selectedDate: LocalDate,
    onCellClick: (LocalDate) -> Unit
) {
    val config = LocalAppThemeConfig.current
    val today = LocalDate.now()
    val firstDay = cells.first().info.solarDate
    val offset = (firstDay.dayOfWeek.value - DayOfWeek.MONDAY.value + 7) % 7
    val totalSlots = ((offset + cells.size + 6) / 7) * 7
    val rows = totalSlots / 7

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (r in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (c in 0 until 7) {
                    val idx = r * 7 + c - offset
                    if (idx !in cells.indices) {
                        Box(modifier = Modifier.weight(1f).height(56.dp))
                    } else {
                        val cell = cells[idx]
                        val date = cell.info.solarDate
                        val isToday = date == today
                        val isSelected = date == selectedDate
                        val isWeekend = date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY
                        val hasHoliday = cell.info.holidays.isNotEmpty()
                        val score = cell.score.overallScore

                        val cellBg = when {
                            isToday -> config.todayColor.copy(alpha = 0.28f)
                            isSelected -> config.accent.copy(alpha = 0.20f)
                            score >= 76 -> config.goodDayColor.copy(alpha = 0.10f)
                            score < 42 -> config.badDayColor.copy(alpha = 0.10f)
                            else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.22f)
                        }
                        val borderColor = when {
                            isToday -> config.todayColor
                            isSelected -> config.accent
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        }
                        val solarTextColor = when {
                            hasHoliday -> config.holidayColor
                            isWeekend -> config.weekendColor
                            else -> MaterialTheme.colorScheme.onSurface
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .background(cellBg, SquareShape)
                                .border(if (isToday || isSelected) 1.5.dp else 0.5.dp, borderColor, SquareShape)
                                .clickable { onCellClick(date) }
                                .padding(vertical = 4.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = date.dayOfMonth.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = solarTextColor,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.SemiBold
                            )
                            Text(
                                text = cell.info.lunarDate.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (cell.info.isMungMot || cell.info.isRam) config.holidayColor else config.lunarTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Clip
                            )
                            // Chấm vuông chỉ báo tốt/xấu hoặc có sự kiện
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .background(scoreColor(score, config.goodDayColor, config.accent, config.badDayColor), SquareShape)
                                )
                                if (cell.events.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .background(config.holidayColor, SquareShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(10.dp).background(color, SquareShape))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun QuickMonthYearDialog(
    initial: YearMonth,
    onDismiss: () -> Unit,
    onSelect: (YearMonth) -> Unit
) {
    var year by remember { mutableIntStateOf(initial.year) }
    var month by remember { mutableIntStateOf(initial.monthValue) }
    val config = LocalAppThemeConfig.current

    Dialog(onDismissRequest = onDismiss) {
        GlassSurface(modifier = Modifier.fillMaxWidth(), isElevatedModal = true) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("CHỌN NHANH THÁNG · NĂM", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { if (year > 1900) year-- }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Giảm năm")
                    }
                    Text("Năm $year", style = MaterialTheme.typography.headlineSmall)
                    IconButton(onClick = { if (year < 2100) year++ }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Tăng năm")
                    }
                }
                for (row in (1..12).chunked(4)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { m ->
                            val selected = m == month
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .background(if (selected) config.accent else MaterialTheme.colorScheme.surfaceVariant, SquareShape)
                                    .clickable { month = m },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Th.$m", color = if (selected) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, shape = SquareShape, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("Huỷ")
                    }
                    Button(
                        onClick = { onSelect(YearMonth.of(year, month)) },
                        shape = SquareShape,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Đi tới")
                    }
                }
            }
        }
    }
}
