package com.alfajr.wy16

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alfajr.wy16.alarm.PrayerAlarmScheduler
import com.alfajr.wy16.data.SettingsRepository
import com.alfajr.wy16.domain.PrayerCalculator
import com.alfajr.wy16.location.LocationHelper
import com.alfajr.wy16.model.AppSettings
import com.alfajr.wy16.ui.QiblaScreen
import com.alfajr.wy16.ui.SettingsScreen
import com.alfajr.wy16.ui.ToolsScreen
import com.alfajr.wy16.ui.WatchFaceScreen
import com.alfajr.wy16.widget.AlfajrWidgetsUpdater
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate

class MainActivity : ComponentActivity() {

    companion object {
        const val EXTRA_OPEN_TAB = "extra_open_tab"
    }

    private val requestedTabState = mutableIntStateOf(0)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val tab = intent.getIntExtra(EXTRA_OPEN_TAB, -1)
        if (tab in 0..3) {
            requestedTabState.intValue = tab
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val initialTab = intent?.getIntExtra(EXTRA_OPEN_TAB, 0)?.coerceIn(0, 3) ?: 0
        requestedTabState.intValue = initialTab

        val repository = SettingsRepository(applicationContext)

        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val snackbarHostState = remember { SnackbarHostState() }
            val settings by repository.settingsFlow.collectAsStateWithLifecycle(initialValue = AppSettings())
            var selectedTab by requestedTabState
            var currentDate by remember { mutableStateOf(LocalDate.now()) }
            var minuteTick by remember { mutableIntStateOf(0) }

            LaunchedEffect(Unit) {
                while (true) {
                    delay(30_000L)
                    currentDate = LocalDate.now()
                    minuteTick++
                }
            }

            val schedule = remember(settings, currentDate, minuteTick) {
                PrayerCalculator.calculateForDate(settings = settings, localDate = currentDate, now = Instant.now())
            }

            fun refreshGpsOffline() {
                scope.launch {
                    val hasLoc = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED

                    if (!hasLoc) {
                        snackbarHostState.showSnackbar("يرجى منح صلاحية الموقع أو اختيار المدينة من القائمة المحلية")
                        return@launch
                    }
                    val resolved = LocationHelper.fetchCurrentLocationOffline(context)
                    if (resolved != null) {
                        repository.updateLocation(resolved.cityName, resolved.latitude, resolved.longitude)
                        snackbarHostState.showSnackbar("تم تحديث الموقع بدون إنترنت: ${resolved.cityName}")
                    } else {
                        snackbarHostState.showSnackbar("لم يتم التقاط إشارة GPS (جرّب في مكان مكشوف أو اختر المدينة يدوياً)")
                    }
                }
            }

            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { results ->
                val locationGranted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                if (locationGranted && settings.useGpsLocation) {
                    refreshGpsOffline()
                }
            }

            LaunchedEffect(Unit) {
                val needed = buildList {
                    add(Manifest.permission.ACCESS_FINE_LOCATION)
                    add(Manifest.permission.ACCESS_COARSE_LOCATION)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        add(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }.filter {
                    ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
                }
                if (needed.isNotEmpty()) {
                    permissionLauncher.launch(needed.toTypedArray())
                } else if (settings.useGpsLocation) {
                    refreshGpsOffline()
                }
            }

            LaunchedEffect(settings, currentDate) {
                PrayerAlarmScheduler.scheduleUpcomingPrayers(context, settings)
                runCatching { AlfajrWidgetsUpdater.updateAll(context, settings) }
            }

            val darkScheme = darkColorScheme(
                primary = Color(0xFF38BDF8),
                background = Color.Black,
                surface = Color(0xFF0A0D12),
                onBackground = Color.White,
                onSurface = Color.White
            )

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme(colorScheme = darkScheme) {
                    Scaffold(
                        modifier = Modifier.systemBarsPadding(),
                        containerColor = Color.Black,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            NavigationBar(containerColor = Color(0xFF090C10)) {
                                NavigationBarItem(
                                    selected = selectedTab == 0,
                                    onClick = { selectedTab = 0 },
                                    icon = { Icon(Icons.Rounded.Schedule, contentDescription = "الساعة") },
                                    label = { Text("الساعة") }
                                )
                                NavigationBarItem(
                                    selected = selectedTab == 1,
                                    onClick = { selectedTab = 1 },
                                    icon = { Icon(Icons.Rounded.Explore, contentDescription = "القبلة") },
                                    label = { Text("القبلة") }
                                )
                                NavigationBarItem(
                                    selected = selectedTab == 2,
                                    onClick = { selectedTab = 2 },
                                    icon = { Icon(Icons.Rounded.GridView, contentDescription = "الأدوات") },
                                    label = { Text("الأدوات") }
                                )
                                NavigationBarItem(
                                    selected = selectedTab == 3,
                                    onClick = { selectedTab = 3 },
                                    icon = { Icon(Icons.Rounded.Settings, contentDescription = "الإعدادات") },
                                    label = { Text("الإعدادات") }
                                )
                            }
                        }
                    ) { innerPadding ->
                        val tabModifier = Modifier.padding(innerPadding)
                        when (selectedTab) {
                            0 -> WatchFaceScreen(
                                settings = settings,
                                schedule = schedule,
                                onOpenQibla = { selectedTab = 1 },
                                onOpenTools = { selectedTab = 2 },
                                onOpenSettings = { selectedTab = 3 },
                                onToggleCalendar = { scope.launch { repository.toggleMainWidgetCalendar() } },
                                modifier = tabModifier
                            )
                            1 -> QiblaScreen(
                                settings = settings,
                                qiblaDegrees = schedule.qiblaDegrees,
                                modifier = tabModifier
                            )
                            2 -> ToolsScreen(
                                settings = settings,
                                onUpdateQuran = { s, a -> scope.launch { repository.setQuranBookmark(s, a) } },
                                onUpdateDailyAlarm = { en, h, m -> scope.launch { repository.setDailyAlarm(en, h, m) } },
                                onToggleStopwatch = { scope.launch { repository.toggleStopwatch() } },
                                onResetStopwatch = { scope.launch { repository.resetStopwatch() } },
                                onSelectSecondCity = { city -> scope.launch { repository.selectSecondCity(city) } },
                                modifier = tabModifier
                            )
                            else -> SettingsScreen(
                                settings = settings,
                                onRefreshGps = { refreshGpsOffline() },
                                onSelectCity = { city -> scope.launch { repository.selectOfflineCity(city) } },
                                onToggleGps = { enabled ->
                                    scope.launch {
                                        repository.setUseGps(enabled)
                                        if (enabled) refreshGpsOffline()
                                    }
                                },
                                onSelectMethod = { scope.launch { repository.setCalculationMethod(it) } },
                                onSelectMadhab = { scope.launch { repository.setMadhab(it) } },
                                onSelectWidgetShape = { scope.launch { repository.setWidgetShape(it) } },
                                onChangeOffset = { type, min -> scope.launch { repository.setPrayerOffset(type, min) } },
                                onChangeHijriOffset = { scope.launch { repository.setHijriOffset(it) } },
                                onToggle24h = { scope.launch { repository.setUse24Hour(it) } },
                                onToggleAlarms = { scope.launch { repository.setAlarmsEnabled(it) } },
                                onTogglePrayerAlarm = { t, en -> scope.launch { repository.setPrayerAlarmEnabled(t, en) } },
                                onToggleAlarmSound = { scope.launch { repository.setPlayAlarmSound(it) } },
                                onSelectThemeColors = { tHex, aHex -> scope.launch { repository.setThemeColors(tHex, aHex) } },
                                onUpdateCustomText = { sig, ttl, body -> scope.launch { repository.setCustomText(sig, ttl, body) } },
                                modifier = tabModifier
                            )
                        }
                    }
                }
            }
        }
    }
}
