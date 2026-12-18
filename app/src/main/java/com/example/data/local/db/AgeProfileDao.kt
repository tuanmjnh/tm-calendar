package com.example.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AgeProfileDao {
    @Query("SELECT * FROM age_profiles ORDER BY isDefault DESC, createdAt ASC")
    fun observeAll(): Flow<List<AgeProfileEntity>>

    @Query("SELECT * FROM age_profiles ORDER BY isDefault DESC, createdAt ASC")
    suspend fun getAllOnce(): List<AgeProfileEntity>

    @Query("SELECT * FROM age_profiles WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): AgeProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: AgeProfileEntity): Long

    @Update
    suspend fun update(profile: AgeProfileEntity)

    @Query("UPDATE age_profiles SET isDefault = 0")
    suspend fun clearDefaultFlags()

    @Query("UPDATE age_profiles SET isDefault = 1 WHERE id = :id")
    suspend fun setDefault(id: Long)

    @Query("DELETE FROM age_profiles WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM age_profiles")
    suspend fun deleteAll()
}
