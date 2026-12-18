package com.example.feature.quotes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.prefs.QuoteDisplayMode
import com.example.data.local.prefs.SettingsDataStore
import com.example.data.repository.QuoteItem
import com.example.data.repository.QuoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuotesUiState(
    val topics: List<String> = emptyList(),
    val selectedTopic: String = "Tất cả",
    val onlyFavorites: Boolean = false,
    val displayMode: QuoteDisplayMode = QuoteDisplayMode.FIXED_DAILY,
    val quotes: List<QuoteItem> = emptyList()
)

@HiltViewModel
class QuotesViewModel @Inject constructor(
    private val quoteRepository: QuoteRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val topicFlow = MutableStateFlow("Tất cả")
    private val favOnlyFlow = MutableStateFlow(false)

    val uiState: StateFlow<QuotesUiState> = combine(
        quoteRepository.allQuotesFlow,
        topicFlow,
        favOnlyFlow,
        settingsDataStore.settingsFlow
    ) { allQuotes, topic, favOnly, settings ->
        val filtered = allQuotes.filter { q ->
            (topic == "Tất cả" || q.topic == topic) &&
                (!favOnly || q.isFavorite)
        }
        QuotesUiState(
            topics = listOf("Tất cả") + quoteRepository.getAllTopics(),
            selectedTopic = topic,
            onlyFavorites = favOnly,
            displayMode = settings.quoteDisplayMode,
            quotes = filtered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = QuotesUiState()
    )

    fun selectTopic(topic: String) {
        topicFlow.value = topic
    }

    fun toggleOnlyFavorites() {
        favOnlyFlow.value = !favOnlyFlow.value
    }

    fun setDisplayMode(mode: QuoteDisplayMode) {
        viewModelScope.launch {
            settingsDataStore.update { it.copy(quoteDisplayMode = mode) }
        }
    }

    fun toggleFavorite(quote: QuoteItem) {
        viewModelScope.launch {
            quoteRepository.toggleFavorite(quote)
        }
    }

    fun addCustomQuote(text: String, author: String, topic: String) {
        viewModelScope.launch {
            quoteRepository.addCustomQuote(text, author, topic)
        }
    }
}
