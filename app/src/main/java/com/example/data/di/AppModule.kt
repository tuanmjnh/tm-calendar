package com.example.data.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.db.AgeProfileDao
import com.example.data.local.db.CalendarEventDao
import com.example.data.local.db.LichVietDatabase
import com.example.data.local.db.QuoteRecordDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LichVietDatabase =
        Room.databaseBuilder(
            context,
            LichVietDatabase::class.java,
            "lich_viet_offline.db"
        ).fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideAgeProfileDao(db: LichVietDatabase): AgeProfileDao = db.ageProfileDao()

    @Provides
    fun provideCalendarEventDao(db: LichVietDatabase): CalendarEventDao = db.calendarEventDao()

    @Provides
    fun provideQuoteRecordDao(db: LichVietDatabase): QuoteRecordDao = db.quoteRecordDao()
}
