package com.example.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        AgeProfileEntity::class,
        CalendarEventEntity::class,
        QuoteRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LichVietDatabase : RoomDatabase() {
    abstract fun ageProfileDao(): AgeProfileDao
    abstract fun calendarEventDao(): CalendarEventDao
    abstract fun quoteRecordDao(): QuoteRecordDao
}
