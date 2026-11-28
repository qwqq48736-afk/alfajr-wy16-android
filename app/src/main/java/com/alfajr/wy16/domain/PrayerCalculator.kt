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

    private val hijriMonths = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    fun calculateForDate(
        settings: AppSettings,
        localDate: LocalDate = LocalDate.now(),
        now: Instant = Instant.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): DayPrayerSchedule {
        val coordinates = Coordinates(settings.latitude, settings.longitude)
        val params = settings.calculationMethod.method.parameters.apply {
            madhab = settings.madhab.madhab
        }

        val todayComponents = DateComponents(localDate.year, localDate.monthValue, localDate.dayOfMonth)
        val todayTimes = PrayerTimes(coordinates, todayComponents, params)

        val entries = listOf(
            PrayerEntry(PrayerType.FAJR, todayTimes.fajr.toInstant().plusMinutes(settings.fajrOffset), settings.fajrOffset),
            PrayerEntry(PrayerType.SUNRISE, todayTimes.sunrise.toInstant().plusMinutes(settings.sunriseOffset), settings.sunriseOffset),
            PrayerEntry(PrayerType.DHUHR, todayTimes.dhuhr.toInstant().plusMinutes(settings.dhuhrOffset), settings.dhuhrOffset),
            PrayerEntry(PrayerType.ASR, todayTimes.asr.toInstant().plusMinutes(settings.asrOffset), settings.asrOffset),
            PrayerEntry(PrayerType.MAGHRIB, todayTimes.maghrib.toInstant().plusMinutes(settings.maghribOffset), settings.maghribOffset),
            PrayerEntry(PrayerType.ISHA, todayTimes.isha.toInstant().plusMinutes(settings.ishaOffset), settings.ishaOffset)
        )

        val tomorrow = localDate.plusDays(1)
        val tomorrowComponents = DateComponents(tomorrow.year, tomorrow.monthValue, tomorrow.dayOfMonth)
        val tomorrowTimes = PrayerTimes(coordinates, tomorrowComponents, params)
        val tomorrowEntries = listOf(
            PrayerEntry(PrayerType.FAJR, tomorrowTimes.fajr.toInstant().plusMinutes(settings.fajrOffset), settings.fajrOffset),
            PrayerEntry(PrayerType.SUNRISE, tomorrowTimes.sunrise.toInstant().plusMinutes(settings.sunriseOffset), settings.sunriseOffset),
            PrayerEntry(PrayerType.DHUHR, tomorrowTimes.dhuhr.toInstant().plusMinutes(settings.dhuhrOffset), settings.dhuhrOffset)
        )

        val combinedUpcoming = (entries + tomorrowEntries).filter { it.time.isAfter(now) }
        val nextPrayer = combinedUpcoming.getOrNull(0)
        val afterNextPrayer = combinedUpcoming.getOrNull(1)

        val recentPrayer = entries.lastOrNull { it.type.isObligatory && !it.time.isAfter(now) }
        val minsSince = recentPrayer?.let { Duration.between(it.time, now).toMinutes() }
            ?.takeIf { it in 0L..30L }

        val qibla = Qibla(coordinates).direction
        val hijri = HijrahDate.from(localDate.plusDays(settings.hijriOffsetDays.toLong()))
        val hijriDay = hijri.get(ChronoField.DAY_OF_MONTH)
        val hijriMonthIdx = (hijri.get(ChronoField.MONTH_OF_YEAR) - 1).coerceIn(0, 11)
        val hijriYear = hijri.get(ChronoField.YEAR_OF_ERA)
        val hijriText = "$hijriDay ${hijriMonths[hijriMonthIdx]} $hijriYear هـ"

        val gregFormatter = DateTimeFormatter.ofPattern("dd / MM / yyyy", Locale.ENGLISH)
        val gregorianText = localDate.format(gregFormatter) + " م"

        val weekdayArabic = when (localDate.dayOfWeek) {
            DayOfWeek.SATURDAY -> "السبت"
            DayOfWeek.SUNDAY -> "الأحد"
            DayOfWeek.MONDAY -> "الاثنين"
            DayOfWeek.TUESDAY -> "الثلاثاء"
            DayOfWeek.WEDNESDAY -> "الأربعاء"
            DayOfWeek.THURSDAY -> "الخميس"
            DayOfWeek.FRIDAY -> "الجمعة"
        }

        return DayPrayerSchedule(
            entries = entries,
            nextPrayer = nextPrayer,
            afterNextPrayer = afterNextPrayer,
            recentPrayer = if (minsSince != null) recentPrayer else null,
            minutesSinceRecentPrayer = minsSince,
            qiblaDegrees = qibla,
            weekdayArabic = weekdayArabic,
            hijriDateText = hijriText,
            gregorianDateText = gregorianText
        )
    }

    fun formatInstant(instant: Instant, use24h: Boolean, zoneId: ZoneId = ZoneId.systemDefault()): String {
        val pattern = if (use24h) "HH:mm" else "hh:mm a"
        val formatter = DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH).withZone(zoneId)
        return formatter.format(instant)
            .replace("AM", "ص")
            .replace("PM", "م")
    }

    fun formatHourMinute(hour24: Int, minute: Int, use24h: Boolean): String {
        return if (use24h) {
            String.format(Locale.ENGLISH, "%02d:%02d", hour24, minute)
        } else {
            val isPm = hour24 >= 12
            val h12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            String.format(Locale.ENGLISH, "%02d:%02d %s", h12, minute, if (isPm) "م" else "ص")
        }
    }

    fun formatRemaining(now: Instant, target: Instant): String {
        val diff = Duration.between(now, target)
        if (diff.isNegative) return "00:00:00"
        val hours = diff.toHours()
        val minutes = (diff.toMinutes() % 60)
        val seconds = (diff.seconds % 60)
        return String.format(Locale.ENGLISH, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun compassDirectionArabic(degrees: Double): String {
        val norm = ((degrees % 360.0) + 360.0) % 360.0
        return when {
            norm < 22.5 || norm >= 337.5 -> "شمال"
            norm < 67.5 -> "شمال شرق"
            norm < 112.5 -> "شرق"
            norm < 157.5 -> "جنوب شرق"
            norm < 202.5 -> "جنوب"
            norm < 247.5 -> "جنوب غرب"
            norm < 292.5 -> "غرب"
            else -> "شمال غرب"
        }
    }

    private fun Instant.plusMinutes(minutes: Int): Instant =
        this.plusSeconds(minutes * 60L)
}
