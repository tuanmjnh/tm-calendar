package com.example.feature.quotes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.prefs.QuoteDisplayMode
import com.example.ui.components.GlassSurface
import com.example.ui.components.SquarePillTag
import com.example.ui.theme.LocalAppThemeConfig
import com.example.ui.theme.SquareShape
import com.example.ui.theme.contrastTextColor

@Composable
fun QuotesScreen(
    onBack: () -> Unit,
    viewModel: QuotesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val config = LocalAppThemeConfig.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("KHO TRÂM NGÔN", style = MaterialTheme.typography.headlineSmall)
                Text("${state.quotes.size} câu thuộc chủ đề đang chọn", style = MaterialTheme.typography.bodySmall, color = config.accent)
            }
            IconButton(onClick = { viewModel.toggleOnlyFavorites() }) {
                Icon(
                    imageVector = if (state.onlyFavorites) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Lọc yêu thích",
                    tint = if (state.onlyFavorites) config.badDayColor else MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Thêm câu trâm ngôn", tint = config.accent)
            }
        }

        // Chế độ theo ngày cố định vs Ngẫu nhiên
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            QuoteDisplayMode.entries.forEach { mode ->
                val selected = state.displayMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .background(if (selected) config.accent else MaterialTheme.colorScheme.surfaceVariant, SquareShape)
                        .clickable { viewModel.setDisplayMode(mode) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(mode.labelVi, color = if (selected) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        // Bộ lọc 9 chủ đề
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            state.topics.forEach { topic ->
                val selected = topic == state.selectedTopic
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .background(if (selected) config.accent else MaterialTheme.colorScheme.surface.copy(alpha = 0.4f), SquareShape)
                        .border(1.dp, if (selected) config.accent else MaterialTheme.colorScheme.outline, SquareShape)
                        .clickable { viewModel.selectTopic(topic) }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(topic, color = if (selected) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(state.quotes, key = { it.id }) { q ->
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SquarePillTag(q.topic, config.accent)
                            Row {
                                IconButton(onClick = { viewModel.toggleFavorite(q) }) {
                                    Icon(
                                        imageVector = if (q.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Yêu thích",
                                        tint = if (q.isFavorite) config.badDayColor else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(onClick = {
                                    clipboard.setText(AnnotatedString("\"${q.text}\" — ${q.author}"))
                                }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Sao chép")
                                }
                                IconButton(onClick = {
                                    ShareCardHelper.shareQuoteCard(context, q, config.accent)
                                }) {
                                    Icon(Icons.Default.Share, contentDescription = "Chia sẻ thẻ ảnh kính")
                                }
                            }
                        }
                        Text("“${q.text}”", style = MaterialTheme.typography.titleMedium)
                        Text("— ${q.author}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var text by remember { mutableStateOf("") }
        var author by remember { mutableStateOf("") }
        var topic by remember { mutableStateOf("Nhân sinh") }
        Dialog(onDismissRequest = { showAddDialog = false }) {
            GlassSurface(modifier = Modifier.fillMaxWidth(), isElevatedModal = true) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("THÊM TRÂM NGÔN CÁ NHÂN", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text("Nội dung câu nói") },
                        minLines = 3,
                        shape = SquareShape,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = author,
                        onValueChange = { author = it },
                        label = { Text("Tác giả / Nguồn") },
                        shape = SquareShape,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        label = { Text("Chủ đề") },
                        shape = SquareShape,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showAddDialog = false }, shape = SquareShape, modifier = Modifier.weight(1f).height(48.dp)) {
                            Text("Huỷ")
                        }
                        Button(
                            onClick = {
                                viewModel.addCustomQuote(text, author, topic)
                                showAddDialog = false
                            },
                            shape = SquareShape,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Lưu câu")
                        }
                    }
                }
            }
        }
    }
}
