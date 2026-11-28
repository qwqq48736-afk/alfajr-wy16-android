package com.alfajr.wy16.data

import android.content.Context
import android.os.SystemClock
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.alfajr.wy16.model.AppSettings
import com.alfajr.wy16.model.CalculationMethodOption
import com.alfajr.wy16.model.MadhabOption
import com.alfajr.wy16.model.PrayerType
import com.alfajr.wy16.model.WidgetPage
import com.alfajr.wy16.model.WidgetShapeOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "alfajr_wy16_prefs")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val CITY_NAME = stringPreferencesKey("city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val USE_GPS = booleanPreferencesKey("use_gps")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val MADHAB = stringPreferencesKey("madhab")
        val FAJR_OFFSET = intPreferencesKey("fajr_offset")
        val SUNRISE_OFFSET = intPreferencesKey("sunrise_offset")
        val DHUHR_OFFSET = intPreferencesKey("dhuhr_offset")
        val ASR_OFFSET = intPreferencesKey("asr_offset")
        val MAGHRIB_OFFSET = intPreferencesKey("maghrib_offset")
        val ISHA_OFFSET = intPreferencesKey("isha_offset")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val USE_24H = booleanPreferencesKey("use_24h")
        val SHOW_HIJRI_WIDGET = booleanPreferencesKey("show_hijri_widget")
        // Widget design
        val WIDGET_SHAPE = stringPreferencesKey("widget_shape")
        val BG_ALPHA_PCT = intPreferencesKey("bg_alpha_pct")
        val DIAL_COLOR = stringPreferencesKey("dial_color")
        val BEZEL_COLOR = stringPreferencesKey("bezel_color")
        val TEXT_COLOR = stringPreferencesKey("text_color")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val DATE_FONT_SP = intPreferencesKey("date_font_sp")
        val DATE_OFFSET_DP = intPreferencesKey("date_offset_dp")
        val CLOCK_FONT_SP = intPreferencesKey("clock_font_sp")
        val CLOCK_V_OFFSET = intPreferencesKey("clock_v_offset")
        val PRAYER_FONT_SP = intPreferencesKey("prayer_font_sp")
        val PRAYER_OFFSET_DP = intPreferencesKey("prayer_offset_dp")
        val SHOW_TICKS = booleanPreferencesKey("show_ticks")
        val SHOW_MARKERS = booleanPreferencesKey("show_markers")
        val SHOW_COMPASS_LBL = booleanPreferencesKey("show_compass_lbl")
        val SHOW_NAV_ARROWS = booleanPreferencesKey("show_nav_arrows")
        val SHOW_DATE_MAIN = booleanPreferencesKey("show_date_main")
        val SHOW_NEXT_MAIN = booleanPreferencesKey("show_next_main")
        // App watch design (independent!)
        val APP_DIAL_COLOR = stringPreferencesKey("app_dial_color")
        val APP_BEZEL_COLOR = stringPreferencesKey("app_bezel_color")
        val APP_TEXT_COLOR = stringPreferencesKey("app_text_color")
        val APP_ACCENT_COLOR = stringPreferencesKey("app_accent_color")
        val APP_CLOCK_FONT_SP = intPreferencesKey("app_clock_font_sp")
        val APP_SHOW_TICKS = booleanPreferencesKey("app_show_ticks")
        val APP_SHOW_MARKERS = booleanPreferencesKey("app_show_markers")
        // Pages
        val PAGE_ORDER = stringPreferencesKey("page_order")
        val HIDDEN_PAGES = stringPreferencesKey("hidden_pages")
        val ACTIVE_PAGE_IDX = intPreferencesKey("active_page_idx")
        val WIDGET_PRAYER_INDEX = intPreferencesKey("widget_prayer_index")
        // Tools
        val QURAN_SURAH_INDEX = intPreferencesKey("quran_surah_index")
        val QURAN_AYAH = intPreferencesKey("quran_ayah")
        val DAILY_ALARM_ENABLED = booleanPreferencesKey("daily_alarm_enabled")
        val DAILY_ALARM_HOUR = intPreferencesKey("daily_alarm_hour")
        val DAILY_ALARM_MINUTE = intPreferencesKey("daily_alarm_minute")
        val SECOND_CITY_NAME = stringPreferencesKey("second_city_name")
        val SECOND_CITY_ZONE = stringPreferencesKey("second_city_zone")
        val SW_RUNNING = booleanPreferencesKey("sw_running")
        val SW_BASE = longPreferencesKey("sw_base")
        val SW_PAUSED = longPreferencesKey("sw_paused")
        val CUSTOM_SIG = stringPreferencesKey("custom_sig")
        val CUSTOM_TITLE = stringPreferencesKey("custom_title")
        val CUSTOM_BODY = stringPreferencesKey("custom_body")
        val IS_ENGLISH = booleanPreferencesKey("is_english")
        // Alarms
        val ALARMS_ENABLED = booleanPreferencesKey("alarms_enabled")
        val FAJR_ALARM = booleanPreferencesKey("fajr_alarm")
        val DHUHR_ALARM = booleanPreferencesKey("dhuhr_alarm")
        val ASR_ALARM = booleanPreferencesKey("asr_alarm")
        val MAGHRIB_ALARM = booleanPreferencesKey("maghrib_alarm")
        val ISHA_ALARM = booleanPreferencesKey("isha_alarm")
        val PLAY_SOUND = booleanPreferencesKey("play_sound")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            cityName = prefs[Keys.CITY_NAME] ?: "عمران، اليمن",
            latitude = prefs[Keys.LATITUDE] ?: 15.6621,
            longitude = prefs[Keys.LONGITUDE] ?: 43.9341,
            useGpsLocation = prefs[Keys.USE_GPS] ?: false,
            calculationMethod = prefs[Keys.CALC_METHOD]?.let { runCatching { CalculationMethodOption.valueOf(it) }.getOrNull() } ?: CalculationMethodOption.UMM_AL_QURA,
            madhab = prefs[Keys.MADHAB]?.let { runCatching { MadhabOption.valueOf(it) }.getOrNull() } ?: MadhabOption.SHAFI,
            fajrOffset = prefs[Keys.FAJR_OFFSET] ?: 0,
            sunriseOffset = prefs[Keys.SUNRISE_OFFSET] ?: 0,
            dhuhrOffset = prefs[Keys.DHUHR_OFFSET] ?: 0,
            asrOffset = prefs[Keys.ASR_OFFSET] ?: 0,
            maghribOffset = prefs[Keys.MAGHRIB_OFFSET] ?: 0,
            ishaOffset = prefs[Keys.ISHA_OFFSET] ?: 0,
            hijriOffsetDays = prefs[Keys.HIJRI_OFFSET] ?: 0,
            use24HourFormat = prefs[Keys.USE_24H] ?: false,
            showHijriInMainWidget = prefs[Keys.SHOW_HIJRI_WIDGET] ?: true,
            widgetShape = prefs[Keys.WIDGET_SHAPE]?.let { runCatching { WidgetShapeOption.valueOf(it) }.getOrNull() } ?: WidgetShapeOption.CIRCLE,
            widgetBgAlphaPercent = prefs[Keys.BG_ALPHA_PCT] ?: 100,
            dialColorHex = prefs[Keys.DIAL_COLOR] ?: "#050608",
            bezelColorHex = prefs[Keys.BEZEL_COLOR] ?: "#343D4A",
            textColorHex = prefs[Keys.TEXT_COLOR] ?: "#FFFFFF",
            accentColorHex = prefs[Keys.ACCENT_COLOR] ?: "#EF4444",
            dateFontSizeSp = prefs[Keys.DATE_FONT_SP] ?: 11,
            dateOffsetDp = prefs[Keys.DATE_OFFSET_DP] ?: 0,
            clockFontSizeSp = prefs[Keys.CLOCK_FONT_SP] ?: 32,
            clockVerticalOffsetDp = prefs[Keys.CLOCK_V_OFFSET] ?: 0,
            prayerFontSizeSp = prefs[Keys.PRAYER_FONT_SP] ?: 12,
            prayerOffsetDp = prefs[Keys.PRAYER_OFFSET_DP] ?: 0,
            showBezelTicks = prefs[Keys.SHOW_TICKS] ?: true,
            showBezelMarkers = prefs[Keys.SHOW_MARKERS] ?: true,
            showCompassLabels = prefs[Keys.SHOW_COMPASS_LBL] ?: true,
            showWidgetNavArrows = prefs[Keys.SHOW_NAV_ARROWS] ?: true,
            showDateOnMain = prefs[Keys.SHOW_DATE_MAIN] ?: true,
            showNextOnMain = prefs[Keys.SHOW_NEXT_MAIN] ?: true,
            appDialColorHex = prefs[Keys.APP_DIAL_COLOR] ?: "#050608",
            appBezelColorHex = prefs[Keys.APP_BEZEL_COLOR] ?: "#343D4A",
            appTextColorHex = prefs[Keys.APP_TEXT_COLOR] ?: "#FFFFFF",
            appAccentColorHex = prefs[Keys.APP_ACCENT_COLOR] ?: "#EF4444",
            appClockFontSizeSp = prefs[Keys.APP_CLOCK_FONT_SP] ?: 46,
            appShowTicks = prefs[Keys.APP_SHOW_TICKS] ?: true,
            appShowMarkers = prefs[Keys.APP_SHOW_MARKERS] ?: true,
            pageOrderCsv = prefs[Keys.PAGE_ORDER] ?: WidgetPage.DEFAULT_ORDER_CSV,
            hiddenPagesCsv = prefs[Keys.HIDDEN_PAGES] ?: "",
            activeWidgetPageIndex = prefs[Keys.ACTIVE_PAGE_IDX] ?: 0,
            widgetPrayerIndex = prefs[Keys.WIDGET_PRAYER_INDEX] ?: 0,
            quranSurahIndex = prefs[Keys.QURAN_SURAH_INDEX] ?: 1,
            quranAyahNumber = prefs[Keys.QURAN_AYAH] ?: 1,
            dailyAlarmEnabled = prefs[Keys.DAILY_ALARM_ENABLED] ?: false,
            dailyAlarmHour = prefs[Keys.DAILY_ALARM_HOUR] ?: 6,
            dailyAlarmMinute = prefs[Keys.DAILY_ALARM_MINUTE] ?: 0,
            secondCityName = prefs[Keys.SECOND_CITY_NAME] ?: "مكة المكرمة",
            secondCityZoneId = prefs[Keys.SECOND_CITY_ZONE] ?: "Asia/Riyadh",
            stopwatchRunning = prefs[Keys.SW_RUNNING] ?: false,
            stopwatchBaseElapsed = prefs[Keys.SW_BASE] ?: 0L,
            stopwatchPausedMillis = prefs[Keys.SW_PAUSED] ?: 0L,
            customSignature = prefs[Keys.CUSTOM_SIG] ?: "",
            customCardTitle = prefs[Keys.CUSTOM_TITLE] ?: "أذكاري",
            customCardBody = prefs[Keys.CUSTOM_BODY] ?: "سبحان الله وبحمده",
            isEnglishUi = prefs[Keys.IS_ENGLISH] ?: false,
            alarmsEnabled = prefs[Keys.ALARMS_ENABLED] ?: true,
            fajrAlarm = prefs[Keys.FAJR_ALARM] ?: true,
            dhuhrAlarm = prefs[Keys.DHUHR_ALARM] ?: true,
            asrAlarm = prefs[Keys.ASR_ALARM] ?: true,
            maghribAlarm = prefs[Keys.MAGHRIB_ALARM] ?: true,
            ishaAlarm = prefs[Keys.ISHA_ALARM] ?: true,
            playAlarmSound = prefs[Keys.PLAY_SOUND] ?: true
        )
    }

    suspend fun updateLocation(cityName: String, lat: Double, lon: Double) { context.dataStore.edit { it[Keys.CITY_NAME] = cityName; it[Keys.LATITUDE] = lat; it[Keys.LONGITUDE] = lon } }
    suspend fun selectOfflineCity(city: OfflineCity) { context.dataStore.edit { it[Keys.CITY_NAME] = city.name; it[Keys.LATITUDE] = city.latitude; it[Keys.LONGITUDE] = city.longitude; it[Keys.USE_GPS] = false } }
    suspend fun selectSecondCity(city: OfflineCity) { context.dataStore.edit { it[Keys.SECOND_CITY_NAME] = city.name; it[Keys.SECOND_CITY_ZONE] = city.zoneId } }
    suspend fun setUseGps(enabled: Boolean) { context.dataStore.edit { it[Keys.USE_GPS] = enabled } }
    suspend fun setCalculationMethod(method: CalculationMethodOption) { context.dataStore.edit { it[Keys.CALC_METHOD] = method.name } }
    suspend fun setMadhab(madhab: MadhabOption) { context.dataStore.edit { it[Keys.MADHAB] = madhab.name } }

    suspend fun setPrayerOffset(type: PrayerType, minutes: Int) {
        val clamped = minutes.coerceIn(-30, 30)
        context.dataStore.edit { prefs ->
            when (type) {
                PrayerType.FAJR -> prefs[Keys.FAJR_OFFSET] = clamped
                PrayerType.SUNRISE -> prefs[Keys.SUNRISE_OFFSET] = clamped
                PrayerType.DHUHR -> prefs[Keys.DHUHR_OFFSET] = clamped
                PrayerType.ASR -> prefs[Keys.ASR_OFFSET] = clamped
                PrayerType.MAGHRIB -> prefs[Keys.MAGHRIB_OFFSET] = clamped
                PrayerType.ISHA -> prefs[Keys.ISHA_OFFSET] = clamped
            }
        }
    }

    suspend fun setHijriOffset(days: Int) { context.dataStore.edit { it[Keys.HIJRI_OFFSET] = days.coerceIn(-2, 2) } }
    suspend fun setUse24Hour(use24h: Boolean) { context.dataStore.edit { it[Keys.USE_24H] = use24h } }
    suspend fun toggleMainWidgetCalendar() { context.dataStore.edit { it[Keys.SHOW_HIJRI_WIDGET] = !(it[Keys.SHOW_HIJRI_WIDGET] ?: true) } }

    // Widget Design setters
    suspend fun setWidgetShape(shape: WidgetShapeOption) { context.dataStore.edit { it[Keys.WIDGET_SHAPE] = shape.name } }
    suspend fun setWidgetBgAlpha(percent: Int) { context.dataStore.edit { it[Keys.BG_ALPHA_PCT] = percent.coerceIn(0, 100) } }
    suspend fun setDialColor(hex: String) { context.dataStore.edit { it[Keys.DIAL_COLOR] = hex } }
    suspend fun setBezelColor(hex: String) { context.dataStore.edit { it[Keys.BEZEL_COLOR] = hex } }
    suspend fun setTextColor(hex: String) { context.dataStore.edit { it[Keys.TEXT_COLOR] = hex } }
    suspend fun setAccentColor(hex: String) { context.dataStore.edit { it[Keys.ACCENT_COLOR] = hex } }
    suspend fun setDateFontSize(sp: Int) { context.dataStore.edit { it[Keys.DATE_FONT_SP] = sp.coerceIn(8, 16) } }
    suspend fun setDateOffset(dp: Int) { context.dataStore.edit { it[Keys.DATE_OFFSET_DP] = dp.coerceIn(-12, 24) } }
    suspend fun setClockFontSize(sp: Int) { context.dataStore.edit { it[Keys.CLOCK_FONT_SP] = sp.coerceIn(22, 46) } }
    suspend fun setClockVerticalOffset(dp: Int) { context.dataStore.edit { it[Keys.CLOCK_V_OFFSET] = dp.coerceIn(-24, 24) } }
    suspend fun setPrayerFontSize(sp: Int) { context.dataStore.edit { it[Keys.PRAYER_FONT_SP] = sp.coerceIn(9, 18) } }
    suspend fun setPrayerOffset(dp: Int) { context.dataStore.edit { it[Keys.PRAYER_OFFSET_DP] = dp.coerceIn(-12, 24) } }
    suspend fun setShowTicks(v: Boolean) { context.dataStore.edit { it[Keys.SHOW_TICKS] = v } }
    suspend fun setShowMarkers(v: Boolean) { context.dataStore.edit { it[Keys.SHOW_MARKERS] = v } }
    suspend fun setShowCompassLabels(v: Boolean) { context.dataStore.edit { it[Keys.SHOW_COMPASS_LBL] = v } }
    suspend fun setShowNavArrows(v: Boolean) { context.dataStore.edit { it[Keys.SHOW_NAV_ARROWS] = v } }
    suspend fun setShowDateOnMain(v: Boolean) { context.dataStore.edit { it[Keys.SHOW_DATE_MAIN] = v } }
    suspend fun setShowNextOnMain(v: Boolean) { context.dataStore.edit { it[Keys.SHOW_NEXT_MAIN] = v } }

    suspend fun applyWidgetPreset(dial: String, bezel: String, text: String, accent: String, alpha: Int) {
        context.dataStore.edit {
            it[Keys.DIAL_COLOR] = dial; it[Keys.BEZEL_COLOR] = bezel; it[Keys.TEXT_COLOR] = text; it[Keys.ACCENT_COLOR] = accent; it[Keys.BG_ALPHA_PCT] = alpha
        }
    }

    // Independent App Watch Design setters
    suspend fun setAppDialColor(hex: String) { context.dataStore.edit { it[Keys.APP_DIAL_COLOR] = hex } }
    suspend fun setAppBezelColor(hex: String) { context.dataStore.edit { it[Keys.APP_BEZEL_COLOR] = hex } }
    suspend fun setAppTextColor(hex: String) { context.dataStore.edit { it[Keys.APP_TEXT_COLOR] = hex } }
    suspend fun setAppAccentColor(hex: String) { context.dataStore.edit { it[Keys.APP_ACCENT_COLOR] = hex } }
    suspend fun setAppClockFontSize(sp: Int) { context.dataStore.edit { it[Keys.APP_CLOCK_FONT_SP] = sp.coerceIn(32, 56) } }
    suspend fun setAppShowTicks(v: Boolean) { context.dataStore.edit { it[Keys.APP_SHOW_TICKS] = v } }
    suspend fun setAppShowMarkers(v: Boolean) { context.dataStore.edit { it[Keys.APP_SHOW_MARKERS] = v } }

    suspend fun applyAppPreset(dial: String, bezel: String, text: String, accent: String) {
        context.dataStore.edit {
            it[Keys.APP_DIAL_COLOR] = dial; it[Keys.APP_BEZEL_COLOR] = bezel; it[Keys.APP_TEXT_COLOR] = text; it[Keys.APP_ACCENT_COLOR] = accent
        }
    }

    // Page Order & Navigation
    suspend fun movePage(index: Int, delta: Int) {
        val current = settingsFlow.first()
        val list = current.orderedAllPages().toMutableList()
        val target = index + delta
        if (index !in list.indices || target !in list.indices) return
        val item = list.removeAt(index)
        list.add(target, item)
        context.dataStore.edit { it[Keys.PAGE_ORDER] = list.joinToString(",") { p -> p.id }; it[Keys.ACTIVE_PAGE_IDX] = 0 }
    }

    suspend fun togglePageVisibility(page: WidgetPage) {
        val current = settingsFlow.first()
        val hidden = current.hiddenPageSet().toMutableSet()
        if (page.id in hidden) hidden.remove(page.id)
        else { if (current.activeWidgetPages().size <= 1) return; hidden.add(page.id) }
        context.dataStore.edit { it[Keys.HIDDEN_PAGES] = hidden.joinToString(","); it[Keys.ACTIVE_PAGE_IDX] = 0 }
    }

    suspend fun stepActiveWidgetPage(delta: Int) {
        val current = settingsFlow.first()
        val active = current.activeWidgetPages()
        val next = ((current.activeWidgetPageIndex + delta) % active.size + active.size) % active.size
        context.dataStore.edit { it[Keys.ACTIVE_PAGE_IDX] = next }
    }

    suspend fun cycleWidgetPrayerIndex() { context.dataStore.edit { it[Keys.WIDGET_PRAYER_INDEX] = ((it[Keys.WIDGET_PRAYER_INDEX] ?: 0) + 1) % 6 } }
    suspend fun setQuranBookmark(surahIndex: Int, ayahNumber: Int) { context.dataStore.edit { it[Keys.QURAN_SURAH_INDEX] = surahIndex.coerceIn(0, 113); it[Keys.QURAN_AYAH] = ayahNumber.coerceIn(1, 286) } }
    suspend fun incrementQuranAyah() { context.dataStore.edit { it[Keys.QURAN_AYAH] = ((it[Keys.QURAN_AYAH] ?: 1) + 1).coerceAtMost(286) } }
    suspend fun setDailyAlarm(enabled: Boolean, hour: Int, minute: Int) { context.dataStore.edit { it[Keys.DAILY_ALARM_ENABLED] = enabled; it[Keys.DAILY_ALARM_HOUR] = ((hour % 24) + 24) % 24; it[Keys.DAILY_ALARM_MINUTE] = ((minute % 60) + 60) % 60 } }
    suspend fun toggleDailyAlarmEnabled() { context.dataStore.edit { it[Keys.DAILY_ALARM_ENABLED] = !(it[Keys.DAILY_ALARM_ENABLED] ?: false) } }

    suspend fun toggleStopwatch() {
        val nowElapsed = SystemClock.elapsedRealtime()
        context.dataStore.edit { prefs ->
            val running = prefs[Keys.SW_RUNNING] ?: false
            val paused = prefs[Keys.SW_PAUSED] ?: 0L
            val base = prefs[Keys.SW_BASE] ?: nowElapsed
            if (running) { prefs[Keys.SW_RUNNING] = false; prefs[Keys.SW_PAUSED] = (nowElapsed - base).coerceAtLeast(0L) }
            else { prefs[Keys.SW_RUNNING] = true; prefs[Keys.SW_BASE] = nowElapsed - paused }
        }
    }

    suspend fun resetStopwatch() {
        val nowElapsed = SystemClock.elapsedRealtime()
        context.dataStore.edit { it[Keys.SW_RUNNING] = false; it[Keys.SW_BASE] = nowElapsed; it[Keys.SW_PAUSED] = 0L }
    }

    suspend fun toggleLanguage() { context.dataStore.edit { it[Keys.IS_ENGLISH] = !(it[Keys.IS_ENGLISH] ?: false) } }
    suspend fun setCustomText(signature: String, cardTitle: String, cardBody: String) { context.dataStore.edit { it[Keys.CUSTOM_SIG] = signature; it[Keys.CUSTOM_TITLE] = cardTitle; it[Keys.CUSTOM_BODY] = cardBody } }
    suspend fun setAlarmsEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.ALARMS_ENABLED] = enabled } }
    suspend fun setPrayerAlarmEnabled(type: PrayerType, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            when (type) {
                PrayerType.FAJR -> prefs[Keys.FAJR_ALARM] = enabled
                PrayerType.DHUHR -> prefs[Keys.DHUHR_ALARM] = enabled
                PrayerType.ASR -> prefs[Keys.ASR_ALARM] = enabled
                PrayerType.MAGHRIB -> prefs[Keys.MAGHRIB_ALARM] = enabled
                PrayerType.ISHA -> prefs[Keys.ISHA_ALARM] = enabled
                PrayerType.SUNRISE -> Unit
            }
        }
    }
    suspend fun setPlayAlarmSound(play: Boolean) { context.dataStore.edit { it[Keys.PLAY_SOUND] = play } }
}
