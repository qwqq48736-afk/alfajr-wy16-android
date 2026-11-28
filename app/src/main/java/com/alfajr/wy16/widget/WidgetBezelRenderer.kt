package com.alfajr.wy16.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Typeface
import com.alfajr.wy16.model.AppSettings
import com.alfajr.wy16.model.WidgetShapeOption
import kotlin.math.cos
import kotlin.math.sin

object WidgetBezelRenderer {

    fun render(settings: AppSettings, sizePx: Int = 340): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        if (settings.widgetShape == WidgetShapeOption.TRANSPARENT_NONE) return bmp

        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val alphaInt = ((settings.widgetBgAlphaPercent.coerceIn(0, 100) / 100f) * 255f).toInt()
        val dialBase = parseColorSafe(settings.dialColorHex, Color.parseColor("#050608"))
        val bezelBase = parseColorSafe(settings.bezelColorHex, Color.parseColor("#343D4A"))
        val accentBase = parseColorSafe(settings.accentColorHex, Color.parseColor("#EF4444"))

        val dialWithAlpha = Color.argb(alphaInt, Color.red(dialBase), Color.green(dialBase), Color.blue(dialBase))
        val outerRingFill = Color.argb((alphaInt * 0.92f).toInt(), 22, 26, 32)
        val outerStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = sizePx * 0.015f; color = bezelBase }
        val innerStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = sizePx * 0.008f; color = bezelBase }
        val outerFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = outerRingFill }
        val dialFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = dialWithAlpha }

        val outerR = sizePx * 0.485f
        val innerR = sizePx * 0.435f

        if (settings.widgetShape == WidgetShapeOption.CIRCLE) {
            if (alphaInt > 0) {
                canvas.drawCircle(cx, cy, outerR, outerFillPaint)
                canvas.drawCircle(cx, cy, innerR, dialFillPaint)
            }
            canvas.drawCircle(cx, cy, outerR, outerStrokePaint)
            canvas.drawCircle(cx, cy, innerR, innerStrokePaint)
        } else {
            val outerRect = RectF(cx - outerR, cy - outerR, cx + outerR, cy + outerR)
            val innerRect = RectF(cx - innerR, cy - innerR, cx + innerR, cy + innerR)
            val rOut = sizePx * 0.16f
            val rIn = sizePx * 0.13f
            if (alphaInt > 0) {
                canvas.drawRoundRect(outerRect, rOut, rOut, outerFillPaint)
                canvas.drawRoundRect(innerRect, rIn, rIn, dialFillPaint)
            }
            canvas.drawRoundRect(outerRect, rOut, rOut, outerStrokePaint)
            canvas.drawRoundRect(innerRect, rIn, rIn, innerStrokePaint)
        }

        if (settings.showBezelTicks && settings.widgetShape == WidgetShapeOption.CIRCLE) {
            val majorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CBD5E1"); strokeWidth = sizePx * 0.009f; strokeCap = Paint.Cap.ROUND }
            val minorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#475569"); strokeWidth = sizePx * 0.005f }
            val tickOuter = innerR - sizePx * 0.012f
            for (i in 0 until 60) {
                if (i % 15 == 0) continue
                val rad = Math.toRadians((i * 6 - 90).toDouble())
                val isHour = i % 5 == 0
                val tickInner = tickOuter - if (isHour) sizePx * 0.036f else sizePx * 0.018f
                canvas.drawLine(cx + (tickInner * cos(rad)).toFloat(), cy + (tickInner * sin(rad)).toFloat(), cx + (tickOuter * cos(rad)).toFloat(), cy + (tickOuter * sin(rad)).toFloat(), if (isHour) majorPaint else minorPaint)
            }
        }

        if (settings.showCompassLabels && settings.widgetShape == WidgetShapeOption.CIRCLE) {
            val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#94A3B8"); textSize = sizePx * 0.036f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
            val rLbl = innerR - sizePx * 0.078f
            listOf(Pair("NE", -45.0), Pair("SE", 45.0), Pair("SW", 135.0), Pair("NW", -135.0)).forEach { (txt, deg) ->
                val rad = Math.toRadians(deg)
                canvas.drawText(txt, cx + (rLbl * cos(rad)).toFloat(), cy + (rLbl * sin(rad)).toFloat() + sizePx * 0.012f, lblPaint)
            }
        }

        if (settings.showBezelMarkers) {
            val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = accentBase }
            val crSize = (sizePx * 0.085f).toInt().coerceAtLeast(24)
            val crBmp = Bitmap.createBitmap(crSize, crSize, Bitmap.Config.ARGB_8888)
            val crCanvas = Canvas(crBmp)
            val rCr = crSize * 0.36f
            crCanvas.drawCircle(crSize * 0.5f, crSize * 0.5f, rCr, accentPaint)
            val clearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR) }
            crCanvas.drawCircle(crSize * 0.64f, crSize * 0.44f, rCr * 0.84f, clearPaint)
            canvas.drawBitmap(crBmp, cx - crSize / 2f, cy - innerR + sizePx * 0.008f, null)

            val tSize = sizePx * 0.028f
            val edge = innerR - sizePx * 0.01f
            canvas.drawPath(Path().apply { moveTo(cx + edge - tSize, cy); lineTo(cx + edge, cy - tSize * 0.7f); lineTo(cx + edge, cy + tSize * 0.7f); close() }, accentPaint)
            canvas.drawPath(Path().apply { moveTo(cx - edge + tSize, cy); lineTo(cx - edge, cy - tSize * 0.7f); lineTo(cx - edge, cy + tSize * 0.7f); close() }, accentPaint)
            canvas.drawPath(Path().apply { moveTo(cx, cy + edge - tSize); lineTo(cx - tSize * 0.7f, cy + edge); lineTo(cx + tSize * 0.7f, cy + edge); close() }, accentPaint)
        }
        return bmp
    }

    fun parseColorSafe(hex: String, fallback: Int): Int = runCatching { Color.parseColor(hex) }.getOrDefault(fallback)
}
