package com.example.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
enum class EventRepeatType(val labelVi: String) {
    NONE("Không lặp"),
    WEEKLY("Hàng tuần"),
    MONTHLY_SOLAR("Hàng tháng (Dương)"),
    YEARLY_SOLAR("Hàng năm (Dương)"),
    YEARLY_LUNAR("Hàng năm (Âm lịch)")
}

@Serializable
enum class EventCategory(val labelVi: String) {
    GIO_CHAP("Giỗ / Tưởng niệm"),
    SINH_NHAT("Sinh nhật"),
    CONG_VIEC("Công việc / Ký kết"),
    GIA_DINH("Gia đình"),
    TAM_LINH("Lễ chùa / Cầu an"),
    KHAC("Khác")
}

@Serializable
@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val note: String = "",
    val categoryName: String = EventCategory.KHAC.name,
    val isLunar: Boolean = false,
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeapMonth: Boolean = false,
    val hour: Int = 8,
    val minute: Int = 0,
    val repeatTypeName: String = EventRepeatType.NONE.name,
    val remindMinutesBefore: Int = 60, // 0, 60, 1440 (1 ngày), 10080 (1 tuần), hoặc -1 (tắt)
    val createdAt: Long = System.currentTimeMillis()
) {
    val category: EventCategory
        get() = runCatching { EventCategory.valueOf(categoryName) }.getOrDefault(EventCategory.KHAC)

    val repeatType: EventRepeatType
        get() = runCatching { EventRepeatType.valueOf(repeatTypeName) }.getOrDefault(EventRepeatType.NONE)
}
