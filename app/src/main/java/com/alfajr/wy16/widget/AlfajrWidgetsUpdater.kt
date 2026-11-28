package com.alfajr.wy16.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.graphics.Color as AndroidColor
import android.view.View
import android.widget.RemoteViews
import com.alfajr.wy16.MainActivity
import com.alfajr.wy16.R
import com.alfajr.wy16.data.OfflineQuranSurahs
import com.alfajr.wy16.domain.PrayerCalculator
import com.alfajr.wy16.model.AppSettings
import com.alfajr.wy16.model.WidgetShapeOption
import java.time.Instant
import java.util.Locale

object AlfajrWidgetsUpdater {

    const val ACTION_TOGGLE_CALENDAR = "com.alfajr.wy16.ACTION_TOGGLE_WIDGET_CALENDAR"
    const val ACTION_NEXT_PRAYER_PAGE = "com.alfajr.wy16.ACTION_NEXT_PRAYER_PAGE"
    const val ACTION_QURAN_PLUS_AYAH = "com.alfajr.wy16.ACTION_QURAN_PLUS_AYAH"
    const val ACTION_TOGGLE_DAILY_ALARM = "com.alfajr.wy16.ACTION_TOGGLE_DAILY_ALARM"
    const val ACTION_STOPWATCH_TOGGLE = "com.alfajr.wy16.ACTION_STOPWATCH_TOGGLE"
    const val ACTION_STOPWATCH_RESET = "com.alfajr.wy16.ACTION_STOPWATCH_RESET"
    const val ACTION_TOGGLE_LANGUAGE = "com.alfajr.wy16.ACTION_TOGGLE_LANGUAGE"

    fun updateAll(context: Context, settings: AppSettings) {
        val manager = AppWidgetManager.getInstance(context)
        val schedule = PrayerCalculator.calculateForDate(settings = settings, now = Instant.now())
        val textColorInt = runCatching { AndroidColor.parseColor(settings.textColorHex) }.getOrDefault(AndroidColor.WHITE)
        val accentColorInt = runCatching { AndroidColor.parseColor(settings.accentColorHex) }.getOrDefault(0xFF38BDF8.toInt())
        val bgRes = when (settings.widgetShape) {
            WidgetShapeOption.CIRCLE -> R.drawable.widget_bg_circle
            WidgetShapeOption.ROUNDED_SQUARE -> R.drawable.widget_bg_rounded
        }

        // 1. Main Watch Widget
        val mainIds = manager.getAppWidgetIds(ComponentName(context, AlfajrMainWidgetProvider::class.java))
        if (mainIds.isNotEmpty()) {
            val views = RemoteViews(context.packageName, R.layout.widget_alfajr_main)
            views.setInt(R.id.widget_root, "setBackgroundResource", bgRes)

            if (settings.customSignature.isNotBlank()) {
                views.setViewVisibility(R.id.tv_main_signature, View.VISIBLE)
                views.setTextViewText(R.id.tv_main_signature, settings.customSignature)
                views.setTextColor(R.id.tv_main_signature, accentColorInt)
            } else {
                views.setViewVisibility(R.id.tv_main_signature, View.GONE)
            }
            views.setTextColor(R.id.clock_12h, textColorInt)
            views.setTextColor(R.id.clock_24h, textColorInt)
            views.setTextColor(R.id.tv_main_prayer_label, accentColorInt)
            val dateText = if (settings.showHijriInMainWidget) schedule.hijriDateText else schedule.gregorianDateText
            views.setTextViewText(R.id.tv_main_date, dateText)

            if (settings.use24HourFormat) {
                views.setViewVisibility(R.id.clock_12h, View.GONE)
                views.setViewVisibility(R.id.clock_24h, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.clock_12h, View.VISIBLE)
                views.setViewVisibility(R.id.clock_24h, View.GONE)
            }

            if (schedule.recentPrayer != null && schedule.minutesSinceRecentPrayer != null) {
                views.setTextViewText(R.id.tv_main_prayer_label, "بعد ${schedule.recentPrayer.type.arabicName}")
                views.setTextViewText(R.id.tv_main_prayer_time, "+${schedule.minutesSinceRecentPrayer} د")
            } else {
                val next = schedule.nextPrayer
                views.setTextViewText(R.id.tv_main_prayer_label, "القادمة: ${next?.type?.arabicName ?: "--"}")
                views.setTextViewText(
                    R.id.tv_main_prayer_time,
                    next?.let { PrayerCalculator.formatInstant(it.time, settings.use24HourFormat) } ?: "--:--"
                )
            }

            val toggleDatePi = broadcastPi(context, AlfajrMainWidgetProvider::class.java, ACTION_TOGGLE_CALENDAR, 201)
            views.setOnClickPendingIntent(R.id.tv_main_date, toggleDatePi)
            views.setOnClickPendingIntent(R.id.widget_root, openTabPendingIntent(context, 0, 300))

            mainIds.forEach { manager.updateAppWidget(it, views) }
        }

        // 2. Prayers Widget (Combined, tap to cycle)
        val prayersIds = manager.getAppWidgetIds(ComponentName(context, AlfajrPrayersWidgetProvider::class.java))
        if (prayersIds.isNotEmpty()) {
            val views = RemoteViews(context.packageName, R.layout.widget_alfajr_prayers)
            views.setInt(R.id.widget_root, "setBackgroundResource", bgRes)

            val list = schedule.entries
            val baseIdx = settings.widgetPrayerIndex.coerceIn(0, (list.size - 1).coerceAtLeast(0))
            val firstEntry = if (baseIdx == 0 && schedule.afterNextPrayer != null) schedule.afterNextPrayer else list.getOrNull(baseIdx)
            val secondEntry = if (baseIdx == 0 && schedule.nextPrayer != null) schedule.nextPrayer else list.getOrNull((baseIdx + 1) % list.size)

            views.setTextViewText(
                R.id.tv_prayer_slot1_name,
                if (baseIdx == 0) "بعد القادمة: ${firstEntry?.type?.arabicName ?: "--"}" else "صلاة ${firstEntry?.type?.arabicName ?: "--"}"
            )
            views.setTextViewText(
                R.id.tv_prayer_slot1_time,
                firstEntry?.let { PrayerCalculator.formatInstant(it.time, settings.use24HourFormat) } ?: "--:--"
            )
            val secondLabel = if (baseIdx == 0) "القادمة" else "تليها"
            val secondTime = secondEntry?.let { PrayerCalculator.formatInstant(it.time, settings.use24HourFormat) } ?: "--:--"
            views.setTextViewText(R.id.tv_prayer_slot2_line, "$secondLabel: ${secondEntry?.type?.arabicName ?: "--"} • $secondTime")

            val cyclePi = broadcastPi(context, AlfajrPrayersWidgetProvider::class.java, ACTION_NEXT_PRAYER_PAGE, 202)
            views.setOnClickPendingIntent(R.id.widget_root, cyclePi)

            prayersIds.forEach { manager.updateAppWidget(it, views) }
        }

        // 3. Date Widget
        val dateIds = manager.getAppWidgetIds(ComponentName(context, AlfajrDateWidgetProvider::class.java))
        if (dateIds.isNotEmpty()) {
            val views = RemoteViews(context.packageName, R.layout.widget_alfajr_date)
            views.setInt(R.id.widget_root, "setBackgroundResource", bgRes)
            views.setTextViewText(R.id.tv_date_weekday, schedule.weekdayArabic)
            views.setTextViewText(R.id.tv_date_hijri, schedule.hijriDateText)
            views.setTextViewText(R.id.tv_date_gregorian, schedule.gregorianDateText)
            views.setOnClickPendingIntent(R.id.widget_root, openTabPendingIntent(context, 0, 302))
            dateIds.forEach { manager.updateAppWidget(it, views) }
        }

        // 4. Qibla Widget
        val qiblaIds = manager.getAppWidgetIds(ComponentName(context, AlfajrQiblaWidgetProvider::class.java))
        if (qiblaIds.isNotEmpty()) {
            val views = RemoteViews(context.packageName, R.layout.widget_alfajr_qibla)
            views.setInt(R.id.widget_root, "setBackgroundResource", bgRes)
            views.setTextViewText(R.id.tv_qibla_degrees, "${schedule.qiblaDegrees.toInt()}°")
            views.setTextViewText(R.id.tv_qibla_direction, PrayerCalculator.compassDirectionArabic(schedule.qiblaDegrees))
            views.setOnClickPendingIntent(R.id.widget_root, openTabPendingIntent(context, 1, 303))
            qiblaIds.forEach { manager.updateAppWidget(it, views) }
        }

        // 5. Quran Bookmark Widget
        val quranIds = manager.getAppWidgetIds(ComponentName(context, AlfajrQuranWidgetProvider::class.java))
        if (quranIds.isNotEmpty()) {
            val views = RemoteViews(context.packageName, R.layout.widget_alfajr_quran)
            views.setInt(R.id.widget_root, "setBackgroundResource", bgRes)
            views.setTextViewText(R.id.tv_quran_surah, "سورة ${OfflineQuranSurahs.nameAt(settings.quranSurahIndex)}")
            views.setTextViewText(R.id.tv_quran_ayah, "آية ${settings.quranAyahNumber}")
            views.setOnClickPendingIntent(
                R.id.btn_quran_plus,
                broadcastPi(context, AlfajrQuranWidgetProvider::class.java, ACTION_QURAN_PLUS_AYAH, 205)
            )
            views.setOnClickPendingIntent(R.id.widget_root, openTabPendingIntent(context, 2, 305))
            quranIds.forEach { manager.updateAppWidget(it, views) }
        }

        // 6. Daily Alarm Widget
        val dailyAlarmIds = manager.getAppWidgetIds(ComponentName(context, AlfajrDailyAlarmWidgetProvider::class.java))
        if (dailyAlarmIds.isNotEmpty()) {
            val views = RemoteViews(context.packageName, R.layout.widget_alfajr_daily_alarm)
            views.setInt(R.id.widget_root, "setBackgroundResource", bgRes)
            views.setTextViewText(
                R.id.tv_daily_alarm_time,
                PrayerCalculator.formatHourMinute(settings.dailyAlarmHour, settings.dailyAlarmMinute, settings.use24HourFormat)
            )
            views.setTextViewText(
                R.id.btn_daily_alarm_toggle,
                if (settings.dailyAlarmEnabled) "مفعّل ✓ (اضغط للإيقاف)" else "متوقف (اضغط للتفعيل)"
            )
            views.setOnClickPendingIntent(
                R.id.btn_daily_alarm_toggle,
                broadcastPi(context, AlfajrDailyAlarmWidgetProvider::class.java, ACTION_TOGGLE_DAILY_ALARM, 206)
            )
            views.setOnClickPendingIntent(R.id.widget_root, openTabPendingIntent(context, 2, 306))
            dailyAlarmIds.forEach { manager.updateAppWidget(it, views) }
        }

        // 7. Stopwatch Widget
        val swIds = manager.getAppWidgetIds(ComponentName(context, AlfajrStopwatchWidgetProvider::class.java))
        if (swIds.isNotEmpty()) {
            val views = RemoteViews(context.packageName, R.layout.widget_alfajr_stopwatch)
            views.setInt(R.id.widget_root, "setBackgroundResource", bgRes)
            val nowElapsed = SystemClock.elapsedRealtime()
            val base = if (settings.stopwatchRunning) {
                if (settings.stopwatchBaseElapsed > 0L) settings.stopwatchBaseElapsed else nowElapsed
            } else {
                nowElapsed - settings.stopwatchPausedMillis
            }
            views.setChronometer(R.id.widget_chronometer, base, "%s", settings.stopwatchRunning)
            views.setTextViewText(R.id.btn_sw_toggle, if (settings.stopwatchRunning) "إيقاف" else "بدء")
            views.setOnClickPendingIntent(
                R.id.btn_sw_toggle,
                broadcastPi(context, AlfajrStopwatchWidgetProvider::class.java, ACTION_STOPWATCH_TOGGLE, 207)
            )
            views.setOnClickPendingIntent(
                R.id.btn_sw_reset,
                broadcastPi(context, AlfajrStopwatchWidgetProvider::class.java, ACTION_STOPWATCH_RESET, 208)
            )
            views.setOnClickPendingIntent(R.id.widget_root, openTabPendingIntent(context, 2, 307))
            swIds.forEach { manager.updateAppWidget(it, views) }
        }

        // 8. World Time (Second City) Widget
        val worldIds = manager.getAppWidgetIds(ComponentName(context, AlfajrWorldTimeWidgetProvider::class.java))
        if (worldIds.isNotEmpty()) {
            val views = RemoteViews(context.packageName, R.layout.widget_alfajr_world_time)
            views.setInt(R.id.widget_root, "setBackgroundResource", bgRes)
            views.setTextViewText(R.id.tv_world_city, settings.secondCityName)
            views.setString(R.id.clock_world_12h, "setTimeZone", settings.secondCityZoneId)
            views.setString(R.id.clock_world_24h, "setTimeZone", settings.secondCityZoneId)
            if (settings.use24HourFormat) {
                views.setViewVisibility(R.id.clock_world_12h, View.GONE)
                views.setViewVisibility(R.id.clock_world_24h, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.clock_world_12h, View.VISIBLE)
                views.setViewVisibility(R.id.clock_world_24h, View.GONE)
            }
            views.setOnClickPendingIntent(R.id.widget_root, openTabPendingIntent(context, 2, 308))
            worldIds.forEach { manager.updateAppWidget(it, views) }
        }

        // 9. Region Widget
        val regionIds = manager.getAppWidgetIds(ComponentName(context, AlfajrRegionWidgetProvider::class.java))
        if (regionIds.isNotEmpty()) {
            val views = RemoteViews(context.packageName, R.layout.widget_alfajr_region)
            views.setInt(R.id.widget_root, "setBackgroundResource", bgRes)
            views.setTextViewText(R.id.tv_region_city, settings.cityName)
            views.setTextViewText(R.id.tv_region_method, settings.calculationMethod.arabicName)
            views.setTextViewText(
                R.id.tv_region_coords,
                String.format(Locale.ENGLISH, "%.2f°N, %.2f°E", settings.latitude, settings.longitude)
            )
            views.setOnClickPendingIntent(R.id.widget_root, openTabPendingIntent(context, 3, 309))
            regionIds.forEach { manager.updateAppWidget(it, views) }
        }

        // 10. Custom User Widget
        val customIds = manager.getAppWidgetIds(ComponentName(context, AlfajrCustomWidgetProvider::class.java))
        if (customIds.isNotEmpty()) {
            val views = RemoteViews(context.packageName, R.layout.widget_alfajr_custom)
            views.setInt(R.id.widget_root, "setBackgroundResource", bgRes)
            views.setTextViewText(R.id.tv_custom_title, settings.customCardTitle.ifBlank { "بطاقتي" })
            views.setTextColor(R.id.tv_custom_title, accentColorInt)
            views.setTextViewText(R.id.tv_custom_body, settings.customCardBody.ifBlank { "سبحان الله وبحمده" })
            views.setTextColor(R.id.tv_custom_body, textColorInt)
            views.setOnClickPendingIntent(R.id.widget_root, openTabPendingIntent(context, 3, 310))
            customIds.forEach { manager.updateAppWidget(it, views) }
        }

        // 11. Language Toggle Widget
        val langIds = manager.getAppWidgetIds(ComponentName(context, AlfajrLanguageWidgetProvider::class.java))
        if (langIds.isNotEmpty()) {
            val views = RemoteViews(context.packageName, R.layout.widget_alfajr_lang)
            views.setInt(R.id.widget_root, "setBackgroundResource", bgRes)
            views.setTextViewText(R.id.tv_lang_current, if (settings.isEnglishUi) "English" else "العربية")
            views.setTextColor(R.id.tv_lang_current, textColorInt)
            views.setTextViewText(
                R.id.btn_lang_toggle,
                if (settings.isEnglishUi) "تبديل إلى العربية" else "Switch to English"
            )
            views.setOnClickPendingIntent(
                R.id.widget_root,
                broadcastPi(context, AlfajrLanguageWidgetProvider::class.java, ACTION_TOGGLE_LANGUAGE, 211)
            )
            langIds.forEach { manager.updateAppWidget(it, views) }
        }
    }

    private fun broadcastPi(context: Context, cls: Class<*>, actionName: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, cls).apply { action = actionName }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun openTabPendingIntent(context: Context, tabIndex: Int, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_TAB, tabIndex)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
