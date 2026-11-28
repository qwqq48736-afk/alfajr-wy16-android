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
    CIRCLE("دائري (مثل ساعة WY-16)"),
    ROUNDED_SQUARE("مربع بحواف منحنية")
}

data class PrayerEntry(
    val type: PrayerType,
    val time: Instant,
    val offsetMinutes: Int
)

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
    val widgetShape: WidgetShapeOption = WidgetShapeOption.CIRCLE,
    val widgetPrayerIndex: Int = 0,
    // متابعة القرآن
    val quranSurahIndex: Int = 1, // 0 = الفاتحة، 1 = البقرة
    val quranAyahNumber: Int = 1,
    // المنبه اليومي المستقل
    val dailyAlarmEnabled: Boolean = false,
    val dailyAlarmHour: Int = 6,
    val dailyAlarmMinute: Int = 0,
    // التوقيت الثاني
    val secondCityName: String = "مكة المكرمة",
    val secondCityZoneId: String = "Asia/Riyadh",
    // ساعة الإيقاف (لويدجت ساعة الإيقاف)
    val stopwatchRunning: Boolean = false,
    val stopwatchBaseElapsed: Long = 0L,
    val stopwatchPausedMillis: Long = 0L,
    // منبهات الصلوات
    val alarmsEnabled: Boolean = true,
    val fajrAlarm: Boolean = true,
    val dhuhrAlarm: Boolean = true,
    val asrAlarm: Boolean = true,
    val maghribAlarm: Boolean = true,
    val ishaAlarm: Boolean = true,
    val playAlarmSound: Boolean = true,
    // التصميم والتعديل المخصص
    val textColorHex: String = "#FFFFFF",
    val accentColorHex: String = "#38BDF8",
    val customSignature: String = "",
    val customCardTitle: String = "أذكاري",
    val customCardBody: String = "سبحان الله وبحمده",
    val isEnglishUi: Boolean = false
) {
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
