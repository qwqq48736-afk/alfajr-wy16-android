package com.alfajr.wy16.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import com.alfajr.wy16.alarm.PrayerAlarmScheduler
import com.alfajr.wy16.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

abstract class BaseAlfajrWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val settings = SettingsRepository(context).settingsFlow.first()
                AlfajrWidgetsUpdater.updateAll(context, settings)
            }
            pendingResult.finish()
        }
    }
}

class AlfajrMainWidgetProvider : BaseAlfajrWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == AlfajrWidgetsUpdater.ACTION_TOGGLE_CALENDAR) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    val repo = SettingsRepository(context)
                    repo.toggleMainWidgetCalendar()
                    AlfajrWidgetsUpdater.updateAll(context, repo.settingsFlow.first())
                }
                pendingResult.finish()
            }
        }
    }
}

class AlfajrPrayersWidgetProvider : BaseAlfajrWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == AlfajrWidgetsUpdater.ACTION_NEXT_PRAYER_PAGE) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    val repo = SettingsRepository(context)
                    repo.cycleWidgetPrayerIndex()
                    AlfajrWidgetsUpdater.updateAll(context, repo.settingsFlow.first())
                }
                pendingResult.finish()
            }
        }
    }
}

class AlfajrQuranWidgetProvider : BaseAlfajrWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == AlfajrWidgetsUpdater.ACTION_QURAN_PLUS_AYAH) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    val repo = SettingsRepository(context)
                    repo.incrementQuranAyah()
                    AlfajrWidgetsUpdater.updateAll(context, repo.settingsFlow.first())
                }
                pendingResult.finish()
            }
        }
    }
}

class AlfajrDailyAlarmWidgetProvider : BaseAlfajrWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == AlfajrWidgetsUpdater.ACTION_TOGGLE_DAILY_ALARM) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    val repo = SettingsRepository(context)
                    repo.toggleDailyAlarmEnabled()
                    val updated = repo.settingsFlow.first()
                    PrayerAlarmScheduler.scheduleUpcomingPrayers(context, updated)
                    AlfajrWidgetsUpdater.updateAll(context, updated)
                }
                pendingResult.finish()
            }
        }
    }
}

class AlfajrStopwatchWidgetProvider : BaseAlfajrWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            AlfajrWidgetsUpdater.ACTION_STOPWATCH_TOGGLE -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    runCatching {
                        val repo = SettingsRepository(context)
                        repo.toggleStopwatch()
                        AlfajrWidgetsUpdater.updateAll(context, repo.settingsFlow.first())
                    }
                    pendingResult.finish()
                }
            }
            AlfajrWidgetsUpdater.ACTION_STOPWATCH_RESET -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    runCatching {
                        val repo = SettingsRepository(context)
                        repo.resetStopwatch()
                        AlfajrWidgetsUpdater.updateAll(context, repo.settingsFlow.first())
                    }
                    pendingResult.finish()
                }
            }
        }
    }
}

class AlfajrDateWidgetProvider : BaseAlfajrWidgetProvider()
class AlfajrQiblaWidgetProvider : BaseAlfajrWidgetProvider()
class AlfajrWorldTimeWidgetProvider : BaseAlfajrWidgetProvider()
class AlfajrRegionWidgetProvider : BaseAlfajrWidgetProvider()
class AlfajrCustomWidgetProvider : BaseAlfajrWidgetProvider()

class AlfajrLanguageWidgetProvider : BaseAlfajrWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == AlfajrWidgetsUpdater.ACTION_TOGGLE_LANGUAGE) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    val repo = SettingsRepository(context)
                    repo.toggleLanguage()
                    AlfajrWidgetsUpdater.updateAll(context, repo.settingsFlow.first())
                }
                pendingResult.finish()
            }
        }
    }
}
