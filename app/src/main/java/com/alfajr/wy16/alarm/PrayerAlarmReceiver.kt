package com.alfajr.wy16.alarm

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.alfajr.wy16.MainActivity
import com.alfajr.wy16.data.SettingsRepository
import com.alfajr.wy16.widget.AlfajrWidgetsUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        PrayerAlarmScheduler.ensureNotificationChannel(context)

        val alarmTitle = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME) ?: "تنبيه الفجر"
        val alarmTime = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TIME) ?: ""
        val playSound = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_PLAY_SOUND, true)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val hasNotifPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

        if (hasNotifPermission) {
            val builder = NotificationCompat.Builder(context, PrayerAlarmScheduler.CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("حان الآن موعد $alarmTitle")
                .setContentText("الوقت: $alarmTime • ALFAJR WY-16")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .setContentIntent(contentPi)

            if (playSound) {
                builder.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
            } else {
                builder.setSilent(true)
            }

            NotificationManagerCompat.from(context)
                .notify(alarmTitle.hashCode(), builder.build())
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val settings = SettingsRepository(context).settingsFlow.first()
                PrayerAlarmScheduler.scheduleUpcomingPrayers(context, settings)
                AlfajrWidgetsUpdater.updateAll(context, settings)
            }
            pendingResult.finish()
        }
    }
}
