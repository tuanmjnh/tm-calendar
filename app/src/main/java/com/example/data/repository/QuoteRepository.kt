package com.example.data.repository

import android.content.Context
import com.example.data.local.db.QuoteRecordDao
import com.example.data.local.db.QuoteRecordEntity
import com.example.data.local.prefs.QuoteDisplayMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

@Serializable
data class AssetQuote(
    val id: String,
    val text: String,
    val author: String,
    val topic: String
)

data class QuoteItem(
    val id: String,
    val text: String,
    val author: String,
    val topic: String,
    val isFavorite: Boolean,
    val isUserAdded: Boolean
)

@Singleton
class QuoteRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: QuoteRecordDao,
    private val json: Json
) {
    private val bundledQuotes: List<AssetQuote> by lazy {
        runCatching {
            context.assets.open("quotes.json").bufferedReader().use {
                json.decodeFromString<List<AssetQuote>>(it.readText())
            }
        }.getOrElse {
            listOf(
                AssetQuote("fallback_1", "Có công mài sắt, có ngày nên kim.", "Tục ngữ Việt Nam", "Kiên trì"),
                AssetQuote("fallback_2", "Tâm an vạn sự an.", "Suy ngẫm TM Lịch Việt", "Thiền / Phật học")
            )
        }
    }

    val allQuotesFlow: Flow<List<QuoteItem>> = combine(
        flow { emit(bundledQuotes) },
        dao.observeAll()
    ) { bundled, records ->
        val recordMap = records.associateBy { it.id }
        val baseItems = bundled.map { q ->
            val rec = recordMap[q.id]
            QuoteItem(
                id = q.id,
                text = q.text,
                author = q.author,
                topic = q.topic,
                isFavorite = rec?.isFavorite == true,
                isUserAdded = false
            )
        }
        val userItems = records.filter { it.isUserAdded }.map { rec ->
            QuoteItem(
                id = rec.id,
                text = rec.text,
                author = rec.author,
                topic = rec.topic,
                isFavorite = rec.isFavorite,
                isUserAdded = true
            )
        }
        userItems + baseItems
    }

    fun getAllTopics(): List<String> = listOf(
        "Nhân sinh",
        "Kiên trì",
        "Gia đình",
        "Tình bạn",
        "Công việc",
        "Sức khoẻ tinh thần",
        "Thiền / Phật học",
        "Ca dao – Tục ngữ",
        "Danh ngôn thế giới"
    )

    suspend fun getQuoteForDateOnce(
        date: LocalDate,
        mode: QuoteDisplayMode,
        favoriteTopics: Set<String>
    ): QuoteItem {
        val records = dao.getAllOnce().associateBy { it.id }
        val all = (records.values.filter { it.isUserAdded }.map {
            QuoteItem(it.id, it.text, it.author, it.topic, it.isFavorite, true)
        }) + bundledQuotes.map { q ->
            QuoteItem(q.id, q.text, q.author, q.topic, records[q.id]?.isFavorite == true, false)
        }
        val pool = if (favoriteTopics.isEmpty()) all else {
            all.filter { it.topic in favoriteTopics }.ifEmpty { all }
        }
        return if (mode == QuoteDisplayMode.FIXED_DAILY) {
            val seed = abs(date.toEpochDay().toInt() * 31 + date.year * 7)
            pool[seed % pool.size]
        } else {
            pool.random()
        }
    }

    suspend fun toggleFavorite(quote: QuoteItem) {
        val newFav = !quote.isFavorite
        if (quote.isUserAdded || newFav) {
            dao.upsert(
                QuoteRecordEntity(
                    id = quote.id,
                    text = quote.text,
                    author = quote.author,
                    topic = quote.topic,
                    isFavorite = newFav,
                    isUserAdded = quote.isUserAdded
                )
            )
        } else {
            dao.deleteById(quote.id)
        }
    }

    suspend fun addCustomQuote(text: String, author: String, topic: String) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return
        dao.upsert(
            QuoteRecordEntity(
                id = "custom_${UUID.randomUUID()}",
                text = cleanText,
                author = author.ifBlank { "Tự ghi chú" },
                topic = topic.ifBlank { "Nhân sinh" },
                isFavorite = true,
                isUserAdded = true
            )
        )
    }

    suspend fun deleteCustomQuote(id: String) {
        dao.deleteById(id)
    }
}
