package com.alfajr.wy16.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.alfajr.wy16.data.SettingsRepository
import com.alfajr.wy16.widget.AlfajrWidgetsUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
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
