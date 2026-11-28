package com.alfajr.wy16.model

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Madhab
import java.time.Instant

enum class PrayerType(val arabicName: String, val shortArabic: String, val isObligatory: Boolean) {
    FAJR("الفجر", "فجر", true),
    SUNRISE("الشروق", "شروق", false),
    DHUHR("الظهر", "ظهر", true),
    ASR("العصر", "عصر", true),
    MAGHRIB("المغرب", "مغرب", true),
    ISHA("العشاء", "عشاء", true)
}

enum class CalculationMethodOption(val arabicName: String, val method: CalculationMethod) {
    UMM_AL_QURA("تقويم أم القرى", CalculationMethod.UMM_AL_QURA),
    MUSLIM_WORLD_LEAGUE("رابطة العالم الإسلامي", CalculationMethod.MUSLIM_WORLD_LEAGUE),
    EGYPTIAN("الهيئة المصرية العامة", CalculationMethod.EGYPTIAN),
    KARACHI("جامعة العلوم الإسلامية بكراتشي", CalculationMethod.KARACHI),
    DUBAI("دبي", CalculationMethod.DUBAI),
    KUWAIT("الكويت", CalculationMethod.KUWAIT),
    QATAR("قطر", CalculationMethod.QATAR),
    NORTH_AMERICA("أمريكا الشمالية (ISNA)", CalculationMethod.NORTH_AMERICA),
    SINGAPORE("سنغافورة", CalculationMethod.SINGAPORE),
    MOON_SIGHTING("لجنة تحري الهلال", CalculationMethod.MOON_SIGHTING_COMMITTEE)
}

enum class MadhabOption(val arabicName: String, val madhab: Madhab) {
    SHAFI("الجمهور (الشافعي / الزيدي / المالكي / الحنبلي)", Madhab.SHAFI),
    HANAFI("الحنفي", Madhab.HANAFI)
}

enum class WidgetShapeOption(val arabicName: String) {
    CIRCLE("دائري مثالي (WY-16)"),
    ROUNDED_SQUARE("مربع بحواف منحنية"),
    TRANSPARENT_NONE("شفاف بالكامل بدون إطار")
}

enum class WidgetPage(val id: String, val arabicTitle: String) {
    MAIN("main", "الساعة الرئيسية"),
    PRAYERS("prayers", "مواقيت الصلاة"),
    DATE("date", "التاريخ الكامل"),
    QIBLA("qibla", "القبلة"),
    LANGUAGE("lang", "اللغة (عربي/EN)"),
    REGION("region", "المدينة والمنطقة"),
    QURAN("quran", "متابعة القرآن"),
    DAILY_ALARM("alarm", "المنبه اليومي"),
    STOPWATCH("stopwatch", "ساعة الإيقاف"),
    WORLD_TIME("world", "التوقيت الثاني"),
    CUSTOM("custom", "بطاقتي المخصصة");

    companion object {
        val DEFAULT_ORDER_CSV: String = entries.joinToString(",") { it.id }
        fun fromId(id: String): WidgetPage? = entries.firstOrNull { it.id == id }
    }
}

data class PrayerEntry(val type: PrayerType, val time: Instant, val offsetMinutes: Int)

data class DayPrayerSchedule(
    val entries: List<PrayerEntry>,
    val nextPrayer: PrayerEntry?,
    val afterNextPrayer: PrayerEntry?,
    val recentPrayer: PrayerEntry?,
    val minutesSinceRecentPrayer: Long?,
    val qiblaDegrees: Double,
    val weekdayArabic: String,
    val hijriDateText: String,
    val gregorianDateText: String
)

data class AppSettings(
    val cityName: String = "عمران، اليمن",
    val latitude: Double = 15.6621,
    val longitude: Double = 43.9341,
    val useGpsLocation: Boolean = false,
    val calculationMethod: CalculationMethodOption = CalculationMethodOption.UMM_AL_QURA,
    val madhab: MadhabOption = MadhabOption.SHAFI,
    val fajrOffset: Int = 0,
    val sunriseOffset: Int = 0,
    val dhuhrOffset: Int = 0,
    val asrOffset: Int = 0,
    val maghribOffset: Int = 0,
    val ishaOffset: Int = 0,
    val hijriOffsetDays: Int = 0,
    val use24HourFormat: Boolean = false,
    val showHijriInMainWidget: Boolean = true,
    // === 1. إعدادات تصميم الويدجت (مستقلة تماماً) ===
    val widgetShape: WidgetShapeOption = WidgetShapeOption.CIRCLE,
    val widgetBgAlphaPercent: Int = 100,
    val dialColorHex: String = "#050608",
    val bezelColorHex: String = "#343D4A",
    val textColorHex: String = "#FFFFFF",
    val accentColorHex: String = "#EF4444",
    val dateFontSizeSp: Int = 11,
    val dateOffsetDp: Int = 0,
    val clockFontSizeSp: Int = 32,
    val clockVerticalOffsetDp: Int = 0,
    val prayerFontSizeSp: Int = 12,
    val prayerOffsetDp: Int = 0,
    val showBezelTicks: Boolean = true,
    val showBezelMarkers: Boolean = true,
    val showCompassLabels: Boolean = true,
    val showWidgetNavArrows: Boolean = true,
    val showDateOnMain: Boolean = true,
    val showNextOnMain: Boolean = true,
    // === 2. إعدادات تصميم الساعة داخل التطبيق (مستقلة تماماً) ===
    val appDialColorHex: String = "#050608",
    val appBezelColorHex: String = "#343D4A",
    val appTextColorHex: String = "#FFFFFF",
    val appAccentColorHex: String = "#EF4444",
    val appClockFontSizeSp: Int = 46,
    val appShowTicks: Boolean = true,
    val appShowMarkers: Boolean = true,
    // ترتيب وصفحات الويدجت
    val pageOrderCsv: String = WidgetPage.DEFAULT_ORDER_CSV,
    val hiddenPagesCsv: String = "",
    val activeWidgetPageIndex: Int = 0,
    val widgetPrayerIndex: Int = 0,
    // الأدوات
    val quranSurahIndex: Int = 1,
    val quranAyahNumber: Int = 1,
    val dailyAlarmEnabled: Boolean = false,
    val dailyAlarmHour: Int = 6,
    val dailyAlarmMinute: Int = 0,
    val secondCityName: String = "مكة المكرمة",
    val secondCityZoneId: String = "Asia/Riyadh",
    val stopwatchRunning: Boolean = false,
    val stopwatchBaseElapsed: Long = 0L,
    val stopwatchPausedMillis: Long = 0L,
    val customSignature: String = "",
    val customCardTitle: String = "أذكاري",
    val customCardBody: String = "سبحان الله وبحمده",
    val isEnglishUi: Boolean = false,
    // المنبهات
    val alarmsEnabled: Boolean = true,
    val fajrAlarm: Boolean = true,
    val dhuhrAlarm: Boolean = true,
    val asrAlarm: Boolean = true,
    val maghribAlarm: Boolean = true,
    val ishaAlarm: Boolean = true,
    val playAlarmSound: Boolean = true
) {
    fun orderedAllPages(): List<WidgetPage> {
        val parsed = pageOrderCsv.split(",").mapNotNull { WidgetPage.fromId(it.trim()) }.distinct()
        val missing = WidgetPage.entries.filter { it !in parsed }
        return parsed + missing
    }

    fun hiddenPageSet(): Set<String> =
        hiddenPagesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun activeWidgetPages(): List<WidgetPage> {
        val hidden = hiddenPageSet()
        val visible = orderedAllPages().filter { it.id !in hidden }
        return visible.ifEmpty { listOf(WidgetPage.MAIN) }
    }

    fun offsetFor(type: PrayerType): Int = when (type) {
        PrayerType.FAJR -> fajrOffset
        PrayerType.SUNRISE -> sunriseOffset
        PrayerType.DHUHR -> dhuhrOffset
        PrayerType.ASR -> asrOffset
        PrayerType.MAGHRIB -> maghribOffset
        PrayerType.ISHA -> ishaOffset
    }

    fun isAlarmEnabledFor(type: PrayerType): Boolean {
        if (!alarmsEnabled) return false
        return when (type) {
            PrayerType.FAJR -> fajrAlarm
            PrayerType.SUNRISE -> false
            PrayerType.DHUHR -> dhuhrAlarm
            PrayerType.ASR -> asrAlarm
            PrayerType.MAGHRIB -> maghribAlarm
            PrayerType.ISHA -> ishaAlarm
        }
    }
}
