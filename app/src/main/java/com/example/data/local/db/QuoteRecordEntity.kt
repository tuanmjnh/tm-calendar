package com.example.data.local.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "quote_records")
data class QuoteRecordEntity(
    @PrimaryKey val id: String,
    val text: String,
    val author: String,
    val topic: String,
    val isFavorite: Boolean = false,
    val isUserAdded: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface QuoteRecordDao {
    @Query("SELECT * FROM quote_records ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<QuoteRecordEntity>>

    @Query("SELECT * FROM quote_records")
    suspend fun getAllOnce(): List<QuoteRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: QuoteRecordEntity)

    @Query("DELETE FROM quote_records WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM quote_records")
    suspend fun deleteAll()
}
