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
import com.alfajr.wy16.model.WidgetShapeOption
import kotlinx.coroutines.flow.Flow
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
        val WIDGET_SHAPE = stringPreferencesKey("widget_shape")
        val WIDGET_PRAYER_INDEX = intPreferencesKey("widget_prayer_index")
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
        val ALARMS_ENABLED = booleanPreferencesKey("alarms_enabled")
        val FAJR_ALARM = booleanPreferencesKey("fajr_alarm")
        val DHUHR_ALARM = booleanPreferencesKey("dhuhr_alarm")
        val ASR_ALARM = booleanPreferencesKey("asr_alarm")
        val MAGHRIB_ALARM = booleanPreferencesKey("maghrib_alarm")
        val ISHA_ALARM = booleanPreferencesKey("isha_alarm")
        val PLAY_SOUND = booleanPreferencesKey("play_sound")
        val TEXT_COLOR = stringPreferencesKey("text_color")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val CUSTOM_SIG = stringPreferencesKey("custom_sig")
        val CUSTOM_TITLE = stringPreferencesKey("custom_title")
        val CUSTOM_BODY = stringPreferencesKey("custom_body")
        val IS_ENGLISH = booleanPreferencesKey("is_english")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            cityName = prefs[Keys.CITY_NAME] ?: "عمران، اليمن",
            latitude = prefs[Keys.LATITUDE] ?: 15.6621,
            longitude = prefs[Keys.LONGITUDE] ?: 43.9341,
            useGpsLocation = prefs[Keys.USE_GPS] ?: false,
            calculationMethod = prefs[Keys.CALC_METHOD]?.let { name ->
                runCatching { CalculationMethodOption.valueOf(name) }.getOrNull()
            } ?: CalculationMethodOption.UMM_AL_QURA,
            madhab = prefs[Keys.MADHAB]?.let { name ->
                runCatching { MadhabOption.valueOf(name) }.getOrNull()
            } ?: MadhabOption.SHAFI,
            fajrOffset = prefs[Keys.FAJR_OFFSET] ?: 0,
            sunriseOffset = prefs[Keys.SUNRISE_OFFSET] ?: 0,
            dhuhrOffset = prefs[Keys.DHUHR_OFFSET] ?: 0,
            asrOffset = prefs[Keys.ASR_OFFSET] ?: 0,
            maghribOffset = prefs[Keys.MAGHRIB_OFFSET] ?: 0,
            ishaOffset = prefs[Keys.ISHA_OFFSET] ?: 0,
            hijriOffsetDays = prefs[Keys.HIJRI_OFFSET] ?: 0,
            use24HourFormat = prefs[Keys.USE_24H] ?: false,
            showHijriInMainWidget = prefs[Keys.SHOW_HIJRI_WIDGET] ?: true,
            widgetShape = prefs[Keys.WIDGET_SHAPE]?.let { name ->
                runCatching { WidgetShapeOption.valueOf(name) }.getOrNull()
            } ?: WidgetShapeOption.CIRCLE,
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
            alarmsEnabled = prefs[Keys.ALARMS_ENABLED] ?: true,
            fajrAlarm = prefs[Keys.FAJR_ALARM] ?: true,
            dhuhrAlarm = prefs[Keys.DHUHR_ALARM] ?: true,
            asrAlarm = prefs[Keys.ASR_ALARM] ?: true,
            maghribAlarm = prefs[Keys.MAGHRIB_ALARM] ?: true,
            ishaAlarm = prefs[Keys.ISHA_ALARM] ?: true,
            playAlarmSound = prefs[Keys.PLAY_SOUND] ?: true,
            textColorHex = prefs[Keys.TEXT_COLOR] ?: "#FFFFFF",
            accentColorHex = prefs[Keys.ACCENT_COLOR] ?: "#38BDF8",
            customSignature = prefs[Keys.CUSTOM_SIG] ?: "",
            customCardTitle = prefs[Keys.CUSTOM_TITLE] ?: "أذكاري",
            customCardBody = prefs[Keys.CUSTOM_BODY] ?: "سبحان الله وبحمده",
            isEnglishUi = prefs[Keys.IS_ENGLISH] ?: false
        )
    }

    suspend fun updateLocation(cityName: String, lat: Double, lon: Double) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CITY_NAME] = cityName
            prefs[Keys.LATITUDE] = lat
            prefs[Keys.LONGITUDE] = lon
        }
    }

    suspend fun selectOfflineCity(city: OfflineCity) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CITY_NAME] = city.name
            prefs[Keys.LATITUDE] = city.latitude
            prefs[Keys.LONGITUDE] = city.longitude
            prefs[Keys.USE_GPS] = false
        }
    }

    suspend fun selectSecondCity(city: OfflineCity) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SECOND_CITY_NAME] = city.name
            prefs[Keys.SECOND_CITY_ZONE] = city.zoneId
        }
    }

    suspend fun setUseGps(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_GPS] = enabled }
    }

    suspend fun setCalculationMethod(method: CalculationMethodOption) {
        context.dataStore.edit { it[Keys.CALC_METHOD] = method.name }
    }

    suspend fun setMadhab(madhab: MadhabOption) {
        context.dataStore.edit { it[Keys.MADHAB] = madhab.name }
    }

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

    suspend fun setHijriOffset(days: Int) {
        context.dataStore.edit { it[Keys.HIJRI_OFFSET] = days.coerceIn(-2, 2) }
    }

    suspend fun setUse24Hour(use24h: Boolean) {
        context.dataStore.edit { it[Keys.USE_24H] = use24h }
    }

    suspend fun toggleMainWidgetCalendar() {
        context.dataStore.edit { prefs ->
            prefs[Keys.SHOW_HIJRI_WIDGET] = !(prefs[Keys.SHOW_HIJRI_WIDGET] ?: true)
        }
    }

    suspend fun setWidgetShape(shape: WidgetShapeOption) {
        context.dataStore.edit { it[Keys.WIDGET_SHAPE] = shape.name }
    }

    suspend fun cycleWidgetPrayerIndex() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.WIDGET_PRAYER_INDEX] ?: 0
            prefs[Keys.WIDGET_PRAYER_INDEX] = (current + 1) % 6
        }
    }

    suspend fun setQuranBookmark(surahIndex: Int, ayahNumber: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.QURAN_SURAH_INDEX] = surahIndex.coerceIn(0, 113)
            prefs[Keys.QURAN_AYAH] = ayahNumber.coerceIn(1, 286)
        }
    }

    suspend fun incrementQuranAyah() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.QURAN_AYAH] ?: 1
            prefs[Keys.QURAN_AYAH] = (current + 1).coerceAtMost(286)
        }
    }

    suspend fun setDailyAlarm(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DAILY_ALARM_ENABLED] = enabled
            prefs[Keys.DAILY_ALARM_HOUR] = ((hour % 24) + 24) % 24
            prefs[Keys.DAILY_ALARM_MINUTE] = ((minute % 60) + 60) % 60
        }
    }

    suspend fun toggleDailyAlarmEnabled() {
        context.dataStore.edit { prefs ->
            prefs[Keys.DAILY_ALARM_ENABLED] = !(prefs[Keys.DAILY_ALARM_ENABLED] ?: false)
        }
    }

    suspend fun toggleStopwatch() {
        val nowElapsed = SystemClock.elapsedRealtime()
        context.dataStore.edit { prefs ->
            val running = prefs[Keys.SW_RUNNING] ?: false
            val paused = prefs[Keys.SW_PAUSED] ?: 0L
            val base = prefs[Keys.SW_BASE] ?: nowElapsed
            if (running) {
                prefs[Keys.SW_RUNNING] = false
                prefs[Keys.SW_PAUSED] = (nowElapsed - base).coerceAtLeast(0L)
            } else {
                prefs[Keys.SW_RUNNING] = true
                prefs[Keys.SW_BASE] = nowElapsed - paused
            }
        }
    }

    suspend fun resetStopwatch() {
        val nowElapsed = SystemClock.elapsedRealtime()
        context.dataStore.edit { prefs ->
            prefs[Keys.SW_RUNNING] = false
            prefs[Keys.SW_BASE] = nowElapsed
            prefs[Keys.SW_PAUSED] = 0L
        }
    }

    suspend fun setAlarmsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ALARMS_ENABLED] = enabled }
    }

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

    suspend fun setPlayAlarmSound(play: Boolean) {
        context.dataStore.edit { it[Keys.PLAY_SOUND] = play }
    }

    suspend fun setThemeColors(textHex: String, accentHex: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TEXT_COLOR] = textHex
            prefs[Keys.ACCENT_COLOR] = accentHex
        }
    }

    suspend fun toggleLanguage() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_ENGLISH] = !(prefs[Keys.IS_ENGLISH] ?: false)
        }
    }

    suspend fun setCustomText(signature: String, cardTitle: String, cardBody: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CUSTOM_SIG] = signature
            prefs[Keys.CUSTOM_TITLE] = cardTitle
            prefs[Keys.CUSTOM_BODY] = cardBody
        }
    }
}
