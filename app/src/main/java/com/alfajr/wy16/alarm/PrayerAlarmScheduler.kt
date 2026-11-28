package com.alfajr.wy16.alarm

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import com.alfajr.wy16.domain.PrayerCalculator
import com.alfajr.wy16.model.AppSettings
import com.alfajr.wy16.model.PrayerType
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

object PrayerAlarmScheduler {

    const val CHANNEL_ID = "alfajr_prayer_channel"
    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_PRAYER_TIME = "extra_prayer_time"
    const val EXTRA_PLAY_SOUND = "extra_play_sound"
    private const val DAILY_ALARM_REQUEST_CODE = 2000

    fun ensureNotificationChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val channel = NotificationChannel(
            CHANNEL_ID,
            "تنبيهات الأذان والمنبه اليومي",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "تنبيهات مواقيت الصلاة والمنبه اليومي من ALFAJR WY-16"
            enableVibration(true)
            setSound(alarmSound, audioAttributes)
        }
        manager.createNotificationChannel(channel)
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarmManager.canScheduleExactAlarms()
    }

    fun scheduleUpcomingPrayers(context: Context, settings: AppSettings) {
        ensureNotificationChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val canExact = canScheduleExactAlarms(context)

        // إلغاء منبهات الصلوات السابقة
        PrayerType.entries.forEachIndexed { idx, _ ->
            cancelAlarm(context, alarmManager, 1000 + idx)
        }

        if (settings.alarmsEnabled) {
            val now = Instant.now()
            val today = LocalDate.now()
            val todaySchedule = PrayerCalculator.calculateForDate(settings, today, now)
            val tomorrowSchedule = PrayerCalculator.calculateForDate(settings, today.plusDays(1), now)

            val candidates = (todaySchedule.entries + tomorrowSchedule.entries)
                .filter { it.type.isObligatory && settings.isAlarmEnabledFor(it.type) && it.time.isAfter(now) }
                .distinctBy { it.type }

            candidates.forEach { entry ->
                val requestCode = 1000 + entry.type.ordinal
                val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                    putExtra(EXTRA_PRAYER_NAME, "صلاة ${entry.type.arabicName}")
                    putExtra(EXTRA_PRAYER_TIME, PrayerCalculator.formatInstant(entry.time, settings.use24HourFormat))
                    putExtra(EXTRA_PLAY_SOUND, settings.playAlarmSound)
                }
                scheduleSingle(context, alarmManager, requestCode, intent, entry.time.toEpochMilli(), canExact)
            }
        }

        // جدولة المنبه اليومي المستقل
        cancelAlarm(context, alarmManager, DAILY_ALARM_REQUEST_CODE)
        if (settings.dailyAlarmEnabled) {
            val zone = ZoneId.systemDefault()
            val nowZoned = ZonedDateTime.now(zone)
            var target = ZonedDateTime.of(
                nowZoned.toLocalDate(),
                LocalTime.of(settings.dailyAlarmHour, settings.dailyAlarmMinute),
                zone
            )
            if (!target.isAfter(nowZoned)) {
                target = target.plusDays(1)
            }
            val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra(EXTRA_PRAYER_NAME, "المنبه اليومي")
                putExtra(
                    EXTRA_PRAYER_TIME,
                    PrayerCalculator.formatHourMinute(settings.dailyAlarmHour, settings.dailyAlarmMinute, settings.use24HourFormat)
                )
                putExtra(EXTRA_PLAY_SOUND, settings.playAlarmSound)
            }
            scheduleSingle(context, alarmManager, DAILY_ALARM_REQUEST_CODE, intent, target.toInstant().toEpochMilli(), canExact)
        }
    }

    private fun cancelAlarm(context: Context, alarmManager: AlarmManager, requestCode: Int) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
        }
    }

    private fun scheduleSingle(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        intent: Intent,
        triggerAtMillis: Long,
        canExact: Boolean
    ) {
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }
}
