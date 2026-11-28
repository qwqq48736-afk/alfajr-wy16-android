package com.alfajr.wy16.domain

import com.alfajr.wy16.model.AppSettings
import com.alfajr.wy16.model.DayPrayerSchedule
import com.alfajr.wy16.model.PrayerEntry
import com.alfajr.wy16.model.PrayerType
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.Qibla
import com.batoulapps.adhan.data.DateComponents
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.util.Locale

object PrayerCalculator {
    private val hijriMonths = listOf("محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة")

    fun calculateForDate(settings: AppSettings, localDate: LocalDate = LocalDate.now(), now: Instant = Instant.now(), zoneId: ZoneId = ZoneId.systemDefault()): DayPrayerSchedule {
        val coordinates = Coordinates(settings.latitude, settings.longitude)
        val params = settings.calculationMethod.method.parameters.apply { madhab = settings.madhab.madhab }
        val todayTimes = PrayerTimes(coordinates, DateComponents(localDate.year, localDate.monthValue, localDate.dayOfMonth), params)
        val entries = listOf(
            PrayerEntry(PrayerType.FAJR, todayTimes.fajr.toInstant().plusMinutes(settings.fajrOffset), settings.fajrOffset),
            PrayerEntry(PrayerType.SUNRISE, todayTimes.sunrise.toInstant().plusMinutes(settings.sunriseOffset), settings.sunriseOffset),
            PrayerEntry(PrayerType.DHUHR, todayTimes.dhuhr.toInstant().plusMinutes(settings.dhuhrOffset), settings.dhuhrOffset),
            PrayerEntry(PrayerType.ASR, todayTimes.asr.toInstant().plusMinutes(settings.asrOffset), settings.asrOffset),
            PrayerEntry(PrayerType.MAGHRIB, todayTimes.maghrib.toInstant().plusMinutes(settings.maghribOffset), settings.maghribOffset),
            PrayerEntry(PrayerType.ISHA, todayTimes.isha.toInstant().plusMinutes(settings.ishaOffset), settings.ishaOffset)
        )
        val tomorrow = localDate.plusDays(1)
        val tomorrowTimes = PrayerTimes(coordinates, DateComponents(tomorrow.year, tomorrow.monthValue, tomorrow.dayOfMonth), params)
        val tomorrowEntries = listOf(
            PrayerEntry(PrayerType.FAJR, tomorrowTimes.fajr.toInstant().plusMinutes(settings.fajrOffset), settings.fajrOffset),
            PrayerEntry(PrayerType.SUNRISE, tomorrowTimes.sunrise.toInstant().plusMinutes(settings.sunriseOffset), settings.sunriseOffset),
            PrayerEntry(PrayerType.DHUHR, tomorrowTimes.dhuhr.toInstant().plusMinutes(settings.dhuhrOffset), settings.dhuhrOffset)
        )
        val combinedUpcoming = (entries + tomorrowEntries).filter { it.time.isAfter(now) }
        val recentPrayer = entries.lastOrNull { it.type.isObligatory && !it.time.isAfter(now) }
        val minsSince = recentPrayer?.let { Duration.between(it.time, now).toMinutes() }?.takeIf { it in 0L..30L }
        val hijri = HijrahDate.from(localDate.plusDays(settings.hijriOffsetDays.toLong()))
        val hijriText = "${hijri.get(ChronoField.DAY_OF_MONTH)} ${hijriMonths[(hijri.get(ChronoField.MONTH_OF_YEAR) - 1).coerceIn(0, 11)]} ${hijri.get(ChronoField.YEAR_OF_ERA)} هـ"
        val gregorianText = localDate.format(DateTimeFormatter.ofPattern("dd / MM / yyyy", Locale.ENGLISH)) + " م"
        val weekdayArabic = when (localDate.dayOfWeek) {
            DayOfWeek.SATURDAY -> "السبت"; DayOfWeek.SUNDAY -> "الأحد"; DayOfWeek.MONDAY -> "الاثنين"
            DayOfWeek.TUESDAY -> "الثلاثاء"; DayOfWeek.WEDNESDAY -> "الأربعاء"; DayOfWeek.THURSDAY -> "الخميس"; DayOfWeek.FRIDAY -> "الجمعة"
        }
        return DayPrayerSchedule(entries, combinedUpcoming.getOrNull(0), combinedUpcoming.getOrNull(1), if (minsSince != null) recentPrayer else null, minsSince, Qibla(coordinates).direction, weekdayArabic, hijriText, gregorianText)
    }

    fun formatInstant(instant: Instant, use24h: Boolean, zoneId: ZoneId = ZoneId.systemDefault()): String {
        val pattern = if (use24h) "HH:mm" else "hh:mm a"
        return DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH).withZone(zoneId).format(instant).replace("AM", "ص").replace("PM", "م")
    }

    fun formatHourMinute(hour24: Int, minute: Int, use24h: Boolean): String {
        return if (use24h) String.format(Locale.ENGLISH, "%02d:%02d", hour24, minute)
        else String.format(Locale.ENGLISH, "%02d:%02d %s", when { hour24 == 0 -> 12; hour24 > 12 -> hour24 - 12; else -> hour24 }, minute, if (hour24 >= 12) "م" else "ص")
    }

    fun formatRemaining(now: Instant, target: Instant): String {
        val diff = Duration.between(now, target)
        if (diff.isNegative) return "00:00:00"
        return String.format(Locale.ENGLISH, "%02d:%02d:%02d", diff.toHours(), diff.toMinutes() % 60, diff.seconds % 60)
    }

    fun compassDirectionArabic(degrees: Double): String {
        val norm = ((degrees % 360.0) + 360.0) % 360.0
        return when {
            norm < 22.5 || norm >= 337.5 -> "شمال"; norm < 67.5 -> "شمال شرق"; norm < 112.5 -> "شرق"; norm < 157.5 -> "جنوب شرق"
            norm < 202.5 -> "جنوب"; norm < 247.5 -> "جنوب غرب"; norm < 292.5 -> "غرب"; else -> "شمال غرب"
        }
    }

    private fun Instant.plusMinutes(minutes: Int): Instant = this.plusSeconds(minutes * 60L)
}
