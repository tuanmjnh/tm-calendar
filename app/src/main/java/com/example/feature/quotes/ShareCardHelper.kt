package com.example.feature.quotes

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import com.example.core.calendar.DayCalendarInfo
import com.example.core.scoring.DayScoreResult
import com.example.data.repository.QuoteItem
import java.io.File
import java.io.FileOutputStream

/**
 * Tạo ảnh thẻ kính góc vuông 0dp sắc nét để chia sẻ Trâm ngôn hoặc Ngày tốt qua Zalo/Messenger/ShareSheet.
 */
object ShareCardHelper {

    fun shareQuoteCard(context: Context, quote: QuoteItem, accentColor: Color) {
        val bitmap = Bitmap.createBitmap(1080, 1350, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawGlassBackdrop(canvas, accentColor.toArgb())

        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor.toArgb()
            textSize = 34f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("TM LỊCH VIỆT · ${quote.topic.uppercase()}", 110f, 180f, labelPaint)

        val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 54f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val layout = StaticLayout.Builder.obtain(
            "“${quote.text}”",
            0,
            quote.text.length + 2,
            quotePaint,
            860
        ).setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(16f, 1.15f)
            .build()

        canvas.save()
        canvas.translate(110f, 360f)
        layout.draw(canvas)
        canvas.restore()

        val authorPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFCBD5E1.toInt()
            textSize = 38f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
        }
        canvas.drawText("— ${quote.author}", 110f, 1140f, authorPaint)

        shareBitmap(context, bitmap, "quote_${quote.id}.png", "Chia sẻ trâm ngôn TM Lịch Việt")
    }

    fun shareDayCard(
        context: Context,
        dayInfo: DayCalendarInfo,
        score: DayScoreResult,
        accentColor: Color
    ) {
        val bitmap = Bitmap.createBitmap(1080, 1350, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawGlassBackdrop(canvas, accentColor.toArgb())

        val accentPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor.toArgb()
            textSize = 36f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("TM LỊCH VIỆT · ÂM DƯƠNG SONG SONG", 110f, 170f, accentPaint)

        val bigDayPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 180f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("${dayInfo.solarDate.dayOfMonth}", 110f, 370f, bigDayPaint)

        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFE2E8F0.toInt()
            textSize = 42f
        }
        canvas.drawText(
            "Tháng ${dayInfo.solarDate.monthValue}/${dayInfo.solarDate.year} · Âm ${dayInfo.lunarDate.day}/${dayInfo.lunarDate.month}/${dayInfo.lunarDate.year}",
            110f, 450f, subPaint
        )
        canvas.drawText(
            "Ngày ${dayInfo.dayCanChi.fullVi} · Điểm ngày: ${score.overallScore}/100 (${score.grade.labelVi})",
            110f, 520f, accentPaint
        )

        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 36f
        }
        val goodHours = dayInfo.zodiacHours.filter { it.isHoangDao }.take(4).joinToString(", ") { it.chi.vi }
        val details = "Trực ${score.truc.name} · Sao ${score.tu.name}\n" +
            "Nên làm: ${score.shouldDo.joinToString(", ")}\n" +
            "Giờ Hoàng đạo: $goodHours"
        val layout = StaticLayout.Builder.obtain(details, 0, details.length, bodyPaint, 860)
            .setLineSpacing(14f, 1.15f)
            .build()
        canvas.save()
        canvas.translate(110f, 640f)
        layout.draw(canvas)
        canvas.restore()

        shareBitmap(
            context,
            bitmap,
            "tm_calendar_${dayInfo.solarDate}.png",
            "Chia sẻ ngày ${dayInfo.solarDate.dayOfMonth}/${dayInfo.solarDate.monthValue}"
        )
    }

    private fun drawGlassBackdrop(canvas: Canvas, accentArgb: Int) {
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 1080f, 1350f,
                intArrayOf(0xFF060B16.toInt(), 0xFF0D1E38.toInt(), accentArgb),
                floatArrayOf(0f, 0.7f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, 1080f, 1350f, bgPaint)

        // Khung kính góc vuông 0dp + viền mảnh
        val glassRect = RectF(70f, 90f, 1010f, 1260f)
        val glassFill = Paint().apply { color = 0x380E1B30 }
        canvas.drawRect(glassRect, glassFill)

        val borderPaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = 0x55FFFFFF
        }
        canvas.drawRect(glassRect, borderPaint)
    }

    private fun shareBitmap(context: Context, bitmap: Bitmap, filename: String, chooserTitle: String) {
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, filename)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }
}
