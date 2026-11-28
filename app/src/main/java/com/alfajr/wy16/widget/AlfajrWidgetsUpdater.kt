package com.alfajr.wy16.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.SystemClock
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.alfajr.wy16.MainActivity
import com.alfajr.wy16.R
import com.alfajr.wy16.data.OfflineQuranSurahs
import com.alfajr.wy16.domain.PrayerCalculator
import com.alfajr.wy16.model.AppSettings
import com.alfajr.wy16.model.WidgetPage
import java.time.Instant

object AlfajrWidgetsUpdater {

    const val ACTION_TOGGLE_CALENDAR = "com.alfajr.wy16.ACTION_TOGGLE_WIDGET_CALENDAR"
    const val ACTION_WIDGET_NEXT_PAGE = "com.alfajr.wy16.ACTION_WIDGET_NEXT_PAGE"
    const val ACTION_WIDGET_PREV_PAGE = "com.alfajr.wy16.ACTION_WIDGET_PREV_PAGE"
    const val ACTION_WIDGET_PAGE_ACTION = "com.alfajr.wy16.ACTION_WIDGET_PAGE_ACTION"
    const val ACTION_NEXT_PRAYER_PAGE = "com.alfajr.wy16.ACTION_NEXT_PRAYER_PAGE"
    const val ACTION_QURAN_PLUS_AYAH = "com.alfajr.wy16.ACTION_QURAN_PLUS_AYAH"
    const val ACTION_STOPWATCH_RESET = "com.alfajr.wy16.ACTION_STOPWATCH_RESET"

    fun updateAll(context: Context, settings: AppSettings) {
        val manager = AppWidgetManager.getInstance(context)
        val schedule = PrayerCalculator.calculateForDate(settings = settings, now = Instant.now())
        val bezelBmp = WidgetBezelRenderer.render(settings, 340)
        val textColorInt = WidgetBezelRenderer.parseColorSafe(settings.textColorHex, AndroidColor.WHITE)
        val accentColorInt = WidgetBezelRenderer.parseColorSafe(settings.accentColorHex, 0xFFEF4444.toInt())
        val density = context.resources.displayMetrics.density

        val mainIds = manager.getAppWidgetIds(ComponentName(context, AlfajrMainWidgetProvider::class.java))
        if (mainIds.isNotEmpty()) {
            val views = RemoteViews(context.packageName, R.layout.widget_alfajr_main)
            views.setImageViewBitmap(R.id.iv_widget_bg, bezelBmp)

            views.setViewVisibility(R.id.clock_12h, View.GONE)
            views.setViewVisibility(R.id.clock_24h, View.GONE)
            views.setViewVisibility(R.id.clock_world_12h, View.GONE)
            views.setViewVisibility(R.id.clock_world_24h, View.GONE)
            views.setViewVisibility(R.id.widget_chronometer, View.GONE)
            views.setViewVisibility(R.id.tv_center_big, View.GONE)
            views.setViewVisibility(R.id.tv_main_signature, View.GONE)
            views.setViewVisibility(R.id.tv_main_prayer_label, View.GONE)
            views.setViewVisibility(R.id.tv_main_prayer_time, View.GONE)
            views.setViewVisibility(R.id.page_action_row, View.GONE)
            views.setViewVisibility(R.id.btn_sw_reset_inline, View.GONE)

            // Independent vertical positioning for Date, Clock, and Next Prayer!
            val datePadTop = ((settings.dateOffsetDp + 12).coerceAtLeast(0) * density).toInt()
            views.setViewPadding(R.id.top_zone, 0, datePadTop, 0, 0)

            val clkOff = (settings.clockVerticalOffsetDp * density).toInt()
            views.setViewPadding(R.id.center_zone, 0, if (clkOff > 0) clkOff else 0, 0, if (clkOff < 0) -clkOff else 0)

            val prayerPadBot = ((settings.prayerOffsetDp + 12).coerceAtLeast(0) * density).toInt()
            views.setViewPadding(R.id.bottom_zone, 0, 0, 0, prayerPadBot)

            // Nav arrows
            val navVis = if (settings.showWidgetNavArrows && settings.activeWidgetPages().size > 1) View.VISIBLE else View.GONE
            views.setViewVisibility(R.id.btn_widget_prev, navVis)
            views.setViewVisibility(R.id.btn_widget_next, navVis)
            views.setOnClickPendingIntent(R.id.btn_widget_prev, broadcastPi(context, AlfajrMainWidgetProvider::class.java, ACTION_WIDGET_PREV_PAGE, 210))
            views.setOnClickPendingIntent(R.id.btn_widget_next, broadcastPi(context, AlfajrMainWidgetProvider::class.java, ACTION_WIDGET_NEXT_PAGE, 211))

            val pages = settings.activeWidgetPages()
            val curPage = pages[settings.activeWidgetPageIndex.coerceIn(0, pages.lastIndex)]
            val isEn = settings.isEnglishUi

            views.setOnClickPendingIntent(R.id.center_zone, openTabPendingIntent(context, 0, 300))

            when (curPage) {
                WidgetPage.MAIN -> {
                    if (settings.customSignature.isNotBlank()) {
                        views.setViewVisibility(R.id.tv_main_signature, View.VISIBLE)
                        views.setTextViewText(R.id.tv_main_signature, settings.customSignature)
                        views.setTextColor(R.id.tv_main_signature, accentColorInt)
                    }
                    if (settings.showDateOnMain) {
                        views.setViewVisibility(R.id.tv_main_date, View.VISIBLE)
                        views.setTextViewText(R.id.tv_main_date, if (settings.showHijriInMainWidget) schedule.hijriDateText else schedule.gregorianDateText)
                        views.setTextViewTextSize(R.id.tv_main_date, TypedValue.COMPLEX_UNIT_SP, settings.dateFontSizeSp.toFloat())
                        views.setOnClickPendingIntent(R.id.tv_main_date, broadcastPi(context, AlfajrMainWidgetProvider::class.java, ACTION_TOGGLE_CALENDAR, 201))
                    } else {
                        views.setViewVisibility(R.id.tv_main_date, View.GONE)
                    }

                    val clkId = if (settings.use24HourFormat) R.id.clock_24h else R.id.clock_12h
                    views.setViewVisibility(clkId, View.VISIBLE)
                    views.setTextColor(clkId, textColorInt)
                    views.setTextViewTextSize(clkId, TypedValue.COMPLEX_UNIT_SP, settings.clockFontSizeSp.toFloat())

                    if (settings.showNextOnMain) {
                        views.setViewVisibility(R.id.tv_main_prayer_label, View.VISIBLE)
                        views.setViewVisibility(R.id.tv_main_prayer_time, View.VISIBLE)
                        views.setTextViewTextSize(R.id.tv_main_prayer_label, TypedValue.COMPLEX_UNIT_SP, (settings.prayerFontSizeSp - 1).coerceAtLeast(8).toFloat())
                        views.setTextViewTextSize(R.id.tv_main_prayer_time, TypedValue.COMPLEX_UNIT_SP, settings.prayerFontSizeSp.toFloat())
                        if (schedule.recentPrayer != null && schedule.minutesSinceRecentPrayer != null) {
                            views.setTextViewText(R.id.tv_main_prayer_label, "بعد ${schedule.recentPrayer.type.arabicName}")
                            views.setTextViewText(R.id.tv_main_prayer_time, "+${schedule.minutesSinceRecentPrayer} د")
                        } else {
                            val next = schedule.nextPrayer
                            views.setTextViewText(R.id.tv_main_prayer_label, "${if (isEn) "Next" else "القادمة"}: ${next?.type?.arabicName ?: "--"}")
                            views.setTextViewText(R.id.tv_main_prayer_time, next?.let { PrayerCalculator.formatInstant(it.time, settings.use24HourFormat) } ?: "--:--")
                        }
                        views.setTextColor(R.id.tv_main_prayer_time, textColorInt)
                    }
                }
                WidgetPage.PRAYERS -> {
                    val list = schedule.entries
                    val idx = settings.widgetPrayerIndex.coerceIn(0, (list.size - 1).coerceAtLeast(0))
                    val first = if (idx == 0 && schedule.afterNextPrayer != null) schedule.afterNextPrayer else list.getOrNull(idx)
                    val second = if (idx == 0 && schedule.nextPrayer != null) schedule.nextPrayer else list.getOrNull((idx + 1) % list.size)
                    views.setViewVisibility(R.id.tv_main_date, View.VISIBLE)
                    views.setTextViewText(R.id.tv_main_date, if (idx == 0) "بعد القادمة: ${first?.type?.arabicName ?: "--"}" else "صلاة ${first?.type?.arabicName ?: "--"}")
                    views.setViewVisibility(R.id.tv_center_big, View.VISIBLE)
                    views.setTextViewText(R.id.tv_center_big, first?.let { PrayerCalculator.formatInstant(it.time, settings.use24HourFormat) } ?: "--:--")
                    views.setTextViewTextSize(R.id.tv_center_big, TypedValue.COMPLEX_UNIT_SP, 24f)
                    views.setTextColor(R.id.tv_center_big, textColorInt)
                    views.setViewVisibility(R.id.page_action_row, View.VISIBLE)
                    val secTime = second?.let { PrayerCalculator.formatInstant(it.time, settings.use24HourFormat) } ?: "--:--"
                    views.setTextViewText(R.id.btn_page_action, "التالي: ${second?.type?.arabicName ?: "--"} $secTime ↻")
                    views.setOnClickPendingIntent(R.id.btn_page_action, broadcastPi(context, AlfajrMainWidgetProvider::class.java, ACTION_WIDGET_PAGE_ACTION, 212))
                }
                WidgetPage.DATE -> {
                    views.setViewVisibility(R.id.tv_main_date, View.VISIBLE)
                    views.setTextViewText(R.id.tv_main_date, schedule.weekdayArabic)
                    views.setViewVisibility(R.id.tv_center_big, View.VISIBLE)
                    views.setTextViewText(R.id.tv_center_big, schedule.hijriDateText)
                    views.setTextViewTextSize(R.id.tv_center_big, TypedValue.COMPLEX_UNIT_SP, 16f)
                    views.setTextColor(R.id.tv_center_big, textColorInt)
                    views.setViewVisibility(R.id.tv_main_prayer_time, View.VISIBLE)
                    views.setTextViewText(R.id.tv_main_prayer_time, schedule.gregorianDateText)
                }
                WidgetPage.QIBLA -> {
                    views.setViewVisibility(R.id.tv_main_date, View.VISIBLE)
                    views.setTextViewText(R.id.tv_main_date, if (isEn) "Qibla" else "اتجاه القبلة")
                    views.setViewVisibility(R.id.tv_center_big, View.VISIBLE)
                    views.setTextViewText(R.id.tv_center_big, "${schedule.qiblaDegrees.toInt()}°")
                    views.setTextViewTextSize(R.id.tv_center_big, TypedValue.COMPLEX_UNIT_SP, 28f)
                    views.setTextColor(R.id.tv_center_big, textColorInt)
                    views.setViewVisibility(R.id.page_action_row, View.VISIBLE)
                    views.setTextViewText(R.id.btn_page_action, "${PrayerCalculator.compassDirectionArabic(schedule.qiblaDegrees)} • البوصلة")
                    views.setOnClickPendingIntent(R.id.btn_page_action, openTabPendingIntent(context, 1, 301))
                    views.setOnClickPendingIntent(R.id.center_zone, openTabPendingIntent(context, 1, 301))
                }
                WidgetPage.LANGUAGE -> {
                    views.setViewVisibility(R.id.tv_main_date, View.VISIBLE)
                    views.setTextViewText(R.id.tv_main_date, "اللغة / Language")
                    views.setViewVisibility(R.id.tv_center_big, View.VISIBLE)
                    views.setTextViewText(R.id.tv_center_big, if (isEn) "English" else "العربية")
                    views.setTextViewTextSize(R.id.tv_center_big, TypedValue.COMPLEX_UNIT_SP, 20f)
                    views.setTextColor(R.id.tv_center_big, textColorInt)
                    views.setViewVisibility(R.id.page_action_row, View.VISIBLE)
                    views.setTextViewText(R.id.btn_page_action, if (isEn) "تبديل للعربية" else "Switch to EN")
                    views.setOnClickPendingIntent(R.id.btn_page_action, broadcastPi(context, AlfajrMainWidgetProvider::class.java, ACTION_WIDGET_PAGE_ACTION, 212))
                }
                WidgetPage.REGION -> {
                    views.setViewVisibility(R.id.tv_main_date, View.VISIBLE)
                    views.setTextViewText(R.id.tv_main_date, if (isEn) "City" else "المدينة والمنطقة")
                    views.setViewVisibility(R.id.tv_center_big, View.VISIBLE)
                    views.setTextViewText(R.id.tv_center_big, settings.cityName)
                    views.setTextViewTextSize(R.id.tv_center_big, TypedValue.COMPLEX_UNIT_SP, 16f)
                    views.setTextColor(R.id.tv_center_big, textColorInt)
                    views.setViewVisibility(R.id.page_action_row, View.VISIBLE)
                    views.setTextViewText(R.id.btn_page_action, settings.calculationMethod.arabicName)
                    views.setOnClickPendingIntent(R.id.btn_page_action, openTabPendingIntent(context, 4, 304))
                    views.setOnClickPendingIntent(R.id.center_zone, openTabPendingIntent(context, 4, 304))
                }
                WidgetPage.QURAN -> {
                    views.setViewVisibility(R.id.tv_main_date, View.VISIBLE)
                    views.setTextViewText(R.id.tv_main_date, "متابعة القرآن")
                    views.setViewVisibility(R.id.tv_center_big, View.VISIBLE)
                    views.setTextViewText(R.id.tv_center_big, "سورة ${OfflineQuranSurahs.nameAt(settings.quranSurahIndex)} - آية ${settings.quranAyahNumber}")
                    views.setTextViewTextSize(R.id.tv_center_big, TypedValue.COMPLEX_UNIT_SP, 15f)
                    views.setTextColor(R.id.tv_center_big, textColorInt)
                    views.setViewVisibility(R.id.page_action_row, View.VISIBLE)
                    views.setTextViewText(R.id.btn_page_action, "+1 آية")
                    views.setOnClickPendingIntent(R.id.btn_page_action, broadcastPi(context, AlfajrMainWidgetProvider::class.java, ACTION_WIDGET_PAGE_ACTION, 212))
                }
                WidgetPage.DAILY_ALARM -> {
                    views.setViewVisibility(R.id.tv_main_date, View.VISIBLE)
                    views.setTextViewText(R.id.tv_main_date, "المنبه اليومي")
                    views.setViewVisibility(R.id.tv_center_big, View.VISIBLE)
                    views.setTextViewText(R.id.tv_center_big, PrayerCalculator.formatHourMinute(settings.dailyAlarmHour, settings.dailyAlarmMinute, settings.use24HourFormat))
                    views.setTextViewTextSize(R.id.tv_center_big, TypedValue.COMPLEX_UNIT_SP, 22f)
                    views.setTextColor(R.id.tv_center_big, textColorInt)
                    views.setViewVisibility(R.id.page_action_row, View.VISIBLE)
                    views.setTextViewText(R.id.btn_page_action, if (settings.dailyAlarmEnabled) "مفعّل ✓" else "متوقف")
                    views.setOnClickPendingIntent(R.id.btn_page_action, broadcastPi(context, AlfajrMainWidgetProvider::class.java, ACTION_WIDGET_PAGE_ACTION, 212))
                }
                WidgetPage.STOPWATCH -> {
                    views.setViewVisibility(R.id.tv_main_date, View.VISIBLE)
                    views.setTextViewText(R.id.tv_main_date, "ساعة الإيقاف")
                    val nowElapsed = SystemClock.elapsedRealtime()
                    val base = if (settings.stopwatchRunning) {
                        if (settings.stopwatchBaseElapsed > 0L) settings.stopwatchBaseElapsed else nowElapsed
                    } else { nowElapsed - settings.stopwatchPausedMillis }
                    views.setViewVisibility(R.id.widget_chronometer, View.VISIBLE)
                    views.setTextColor(R.id.widget_chronometer, textColorInt)
                    views.setChronometer(R.id.widget_chronometer, base, "%s", settings.stopwatchRunning)
                    views.setViewVisibility(R.id.page_action_row, View.VISIBLE)
                    views.setViewVisibility(R.id.btn_sw_reset_inline, View.VISIBLE)
                    views.setTextViewText(R.id.btn_page_action, if (settings.stopwatchRunning) "إيقاف" else "بدء")
                    views.setOnClickPendingIntent(R.id.btn_page_action, broadcastPi(context, AlfajrMainWidgetProvider::class.java, ACTION_WIDGET_PAGE_ACTION, 212))
                    views.setOnClickPendingIntent(R.id.btn_sw_reset_inline, broadcastPi(context, AlfajrMainWidgetProvider::class.java, ACTION_STOPWATCH_RESET, 213))
                }
                WidgetPage.WORLD_TIME -> {
                    views.setViewVisibility(R.id.tv_main_date, View.VISIBLE)
                    views.setTextViewText(R.id.tv_main_date, settings.secondCityName)
                    val wClkId = if (settings.use24HourFormat) R.id.clock_world_24h else R.id.clock_world_12h
                    views.setViewVisibility(wClkId, View.VISIBLE)
                    views.setTextColor(wClkId, textColorInt)
                    views.setString(wClkId, "setTimeZone", settings.secondCityZoneId)
                    views.setViewVisibility(R.id.tv_main_prayer_label, View.VISIBLE)
                    views.setTextViewText(R.id.tv_main_prayer_label, "التوقيت الثاني")
                }
                WidgetPage.CUSTOM -> {
                    views.setViewVisibility(R.id.tv_main_date, View.VISIBLE)
                    views.setTextViewText(R.id.tv_main_date, settings.customCardTitle.ifBlank { "بطاقتي" })
                    views.setViewVisibility(R.id.tv_center_big, View.VISIBLE)
                    views.setTextViewText(R.id.tv_center_big, settings.customCardBody.ifBlank { "سبحان الله وبحمده" })
                    views.setTextViewTextSize(R.id.tv_center_big, TypedValue.COMPLEX_UNIT_SP, 15f)
                    views.setTextColor(R.id.tv_center_big, textColorInt)
                    views.setViewVisibility(R.id.page_action_row, View.VISIBLE)
                    views.setTextViewText(R.id.btn_page_action, "تعديل")
                    views.setOnClickPendingIntent(R.id.btn_page_action, openTabPendingIntent(context, 3, 303))
                }
            }

            mainIds.forEach { manager.updateAppWidget(it, views) }
        }

        // Secondary widgets
        val prayersIds = manager.getAppWidgetIds(ComponentName(context, AlfajrPrayersWidgetProvider::class.java))
        if (prayersIds.isNotEmpty()) {
            val views = RemoteViews(context.packageName, R.layout.widget_alfajr_prayers)
            views.setImageViewBitmap(R.id.iv_widget_bg, bezelBmp)
            val list = schedule.entries
            val baseIdx = settings.widgetPrayerIndex.coerceIn(0, (list.size - 1).coerceAtLeast(0))
            val firstEntry = if (baseIdx == 0 && schedule.afterNextPrayer != null) schedule.afterNextPrayer else list.getOrNull(baseIdx)
            val secondEntry = if (baseIdx == 0 && schedule.nextPrayer != null) schedule.nextPrayer else list.getOrNull((baseIdx + 1) % list.size)
            views.setTextViewText(R.id.tv_prayer_slot1_name, firstEntry?.type?.arabicName ?: "--")
            views.setTextViewText(R.id.tv_prayer_slot1_time, firstEntry?.let { PrayerCalculator.formatInstant(it.time, settings.use24HourFormat) } ?: "--:--")
            views.setTextColor(R.id.tv_prayer_slot1_time, textColorInt)
            views.setTextViewText(R.id.tv_prayer_slot2_line, "${secondEntry?.type?.arabicName ?: "--"} • ${secondEntry?.let { PrayerCalculator.formatInstant(it.time, settings.use24HourFormat) } ?: "--:--"}")
            views.setOnClickPendingIntent(R.id.widget_root, broadcastPi(context, AlfajrPrayersWidgetProvider::class.java, ACTION_NEXT_PRAYER_PAGE, 202))
            prayersIds.forEach { manager.updateAppWidget(it, views) }
        }

        val qiblaIds = manager.getAppWidgetIds(ComponentName(context, AlfajrQiblaWidgetProvider::class.java))
        if (qiblaIds.isNotEmpty()) {
            val views = RemoteViews(context.packageName, R.layout.widget_alfajr_qibla)
            views.setImageViewBitmap(R.id.iv_widget_bg, bezelBmp)
            views.setTextViewText(R.id.tv_qibla_degrees, "${schedule.qiblaDegrees.toInt()}°")
            views.setTextColor(R.id.tv_qibla_degrees, textColorInt)
            views.setTextViewText(R.id.tv_qibla_direction, PrayerCalculator.compassDirectionArabic(schedule.qiblaDegrees))
            views.setOnClickPendingIntent(R.id.widget_root, openTabPendingIntent(context, 1, 311))
            qiblaIds.forEach { manager.updateAppWidget(it, views) }
        }

        val quranIds = manager.getAppWidgetIds(ComponentName(context, AlfajrQuranWidgetProvider::class.java))
        if (quranIds.isNotEmpty()) {
            val views = RemoteViews(context.packageName, R.layout.widget_alfajr_quran)
            views.setImageViewBitmap(R.id.iv_widget_bg, bezelBmp)
            views.setTextViewText(R.id.tv_quran_surah, "سورة ${OfflineQuranSurahs.nameAt(settings.quranSurahIndex)}")
            views.setTextViewText(R.id.tv_quran_ayah, "آية ${settings.quranAyahNumber}")
            views.setOnClickPendingIntent(R.id.btn_quran_plus, broadcastPi(context, AlfajrQuranWidgetProvider::class.java, ACTION_QURAN_PLUS_AYAH, 205))
            views.setOnClickPendingIntent(R.id.widget_root, openTabPendingIntent(context, 2, 312))
            quranIds.forEach { manager.updateAppWidget(it, views) }
        }
    }

    private fun broadcastPi(context: Context, cls: Class<*>, actionName: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, cls).apply { action = actionName }
        return PendingIntent.getBroadcast(context, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun openTabPendingIntent(context: Context, tabIndex: Int, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_TAB, tabIndex)
        }
        return PendingIntent.getActivity(context, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }
}
