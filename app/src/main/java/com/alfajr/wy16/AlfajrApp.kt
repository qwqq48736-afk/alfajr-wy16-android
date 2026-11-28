package com.alfajr.wy16

import android.app.Application
import com.alfajr.wy16.alarm.PrayerAlarmScheduler
import com.alfajr.wy16.widget.WidgetUpdateWorker

class AlfajrApp : Application() {
    override fun onCreate() {
        super.onCreate()
        PrayerAlarmScheduler.ensureNotificationChannel(this)
        WidgetUpdateWorker.enqueuePeriodic(this)
    }
}
