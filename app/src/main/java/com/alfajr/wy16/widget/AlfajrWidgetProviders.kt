package com.alfajr.wy16.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import com.alfajr.wy16.alarm.PrayerAlarmScheduler
import com.alfajr.wy16.data.SettingsRepository
import com.alfajr.wy16.model.WidgetPage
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
        val act = intent.action ?: return
        if (act in listOf(
                AlfajrWidgetsUpdater.ACTION_TOGGLE_CALENDAR,
                AlfajrWidgetsUpdater.ACTION_WIDGET_NEXT_PAGE,
                AlfajrWidgetsUpdater.ACTION_WIDGET_PREV_PAGE,
                AlfajrWidgetsUpdater.ACTION_WIDGET_PAGE_ACTION,
                AlfajrWidgetsUpdater.ACTION_STOPWATCH_RESET
            )
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    val repo = SettingsRepository(context)
                    when (act) {
                        AlfajrWidgetsUpdater.ACTION_TOGGLE_CALENDAR -> repo.toggleMainWidgetCalendar()
                        AlfajrWidgetsUpdater.ACTION_WIDGET_NEXT_PAGE -> repo.stepActiveWidgetPage(1)
                        AlfajrWidgetsUpdater.ACTION_WIDGET_PREV_PAGE -> repo.stepActiveWidgetPage(-1)
                        AlfajrWidgetsUpdater.ACTION_STOPWATCH_RESET -> repo.resetStopwatch()
                        AlfajrWidgetsUpdater.ACTION_WIDGET_PAGE_ACTION -> {
                            val cur = repo.settingsFlow.first()
                            val pages = cur.activeWidgetPages()
                            val page = pages[cur.activeWidgetPageIndex.coerceIn(0, pages.lastIndex)]
                            when (page) {
                                WidgetPage.PRAYERS -> repo.cycleWidgetPrayerIndex()
                                WidgetPage.LANGUAGE -> repo.toggleLanguage()
                                WidgetPage.QURAN -> repo.incrementQuranAyah()
                                WidgetPage.DAILY_ALARM -> {
                                    repo.toggleDailyAlarmEnabled()
                                    PrayerAlarmScheduler.scheduleUpcomingPrayers(context, repo.settingsFlow.first())
                                }
                                WidgetPage.STOPWATCH -> repo.toggleStopwatch()
                                else -> Unit
                            }
                        }
                    }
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

class AlfajrQiblaWidgetProvider : BaseAlfajrWidgetProvider()
