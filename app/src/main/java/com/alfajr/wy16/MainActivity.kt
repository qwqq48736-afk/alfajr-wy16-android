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
import androidx.compose.material.icons.rounded.Brush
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
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alfajr.wy16.alarm.PrayerAlarmScheduler
import com.alfajr.wy16.data.SettingsRepository
import com.alfajr.wy16.domain.PrayerCalculator
import com.alfajr.wy16.location.LocationHelper
import com.alfajr.wy16.model.AppSettings
import com.alfajr.wy16.ui.DesignStudioScreen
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
    companion object { const val EXTRA_OPEN_TAB = "extra_open_tab" }
    private val requestedTabState = mutableIntStateOf(0)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val tab = intent.getIntExtra(EXTRA_OPEN_TAB, -1)
        if (tab in 0..4) requestedTabState.intValue = tab
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestedTabState.intValue = intent?.getIntExtra(EXTRA_OPEN_TAB, 0)?.coerceIn(0, 4) ?: 0
        val repository = SettingsRepository(applicationContext)

        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val snackbarHostState = remember { SnackbarHostState() }
            val settings by repository.settingsFlow.collectAsStateWithLifecycle(initialValue = AppSettings())
            var selectedTab by requestedTabState
            var currentDate by remember { mutableStateOf(LocalDate.now()) }
            var minuteTick by remember { mutableIntStateOf(0) }

            LaunchedEffect(Unit) { while (true) { delay(30_000L); currentDate = LocalDate.now(); minuteTick++ } }

            val schedule = remember(settings, currentDate, minuteTick) {
                PrayerCalculator.calculateForDate(settings = settings, localDate = currentDate, now = Instant.now())
            }

            fun refreshGpsOffline() {
                scope.launch {
                    val hasLoc = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (!hasLoc) { snackbarHostState.showSnackbar("يرجى منح صلاحية الموقع أو اختيار المدينة من القائمة"); return@launch }
                    val resolved = LocationHelper.fetchCurrentLocationOffline(context)
                    if (resolved != null) { repository.updateLocation(resolved.cityName, resolved.latitude, resolved.longitude); snackbarHostState.showSnackbar("تم تحديث الموقع: ${resolved.cityName}") }
                    else snackbarHostState.showSnackbar("لم يتم التقاط إشارة GPS")
                }
            }

            val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
                if ((results[Manifest.permission.ACCESS_FINE_LOCATION] == true || results[Manifest.permission.ACCESS_COARSE_LOCATION] == true) && settings.useGpsLocation) refreshGpsOffline()
            }

            LaunchedEffect(Unit) {
                val needed = buildList {
                    add(Manifest.permission.ACCESS_FINE_LOCATION); add(Manifest.permission.ACCESS_COARSE_LOCATION)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
                }.filter { ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED }
                if (needed.isNotEmpty()) permissionLauncher.launch(needed.toTypedArray())
                else if (settings.useGpsLocation) refreshGpsOffline()
            }

            LaunchedEffect(settings, currentDate) {
                PrayerAlarmScheduler.scheduleUpcomingPrayers(context, settings)
                runCatching { AlfajrWidgetsUpdater.updateAll(context, settings) }
            }

            val darkScheme = darkColorScheme(primary = Color(0xFF38BDF8), background = Color.Black, surface = Color(0xFF0A0D12), onBackground = Color.White, onSurface = Color.White)

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme(colorScheme = darkScheme) {
                    Scaffold(
                        modifier = Modifier.systemBarsPadding(), containerColor = Color.Black, snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            NavigationBar(containerColor = Color(0xFF090C10)) {
                                NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 }, icon = { Icon(Icons.Rounded.Schedule, "الساعة") }, label = { Text("الساعة", fontSize = 10.sp) })
                                NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1 }, icon = { Icon(Icons.Rounded.Explore, "القبلة") }, label = { Text("القبلة", fontSize = 10.sp) })
                                NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2 }, icon = { Icon(Icons.Rounded.GridView, "الأدوات") }, label = { Text("الأدوات", fontSize = 10.sp) })
                                NavigationBarItem(selected = selectedTab == 3, onClick = { selectedTab = 3 }, icon = { Icon(Icons.Rounded.Brush, "التصميم") }, label = { Text("التصميم", fontSize = 10.sp) })
                                NavigationBarItem(selected = selectedTab == 4, onClick = { selectedTab = 4 }, icon = { Icon(Icons.Rounded.Settings, "الإعدادات") }, label = { Text("الإعدادات", fontSize = 10.sp) })
                            }
                        }
                    ) { innerPadding ->
                        val tabModifier = Modifier.padding(innerPadding)
                        when (selectedTab) {
                            0 -> WatchFaceScreen(settings, schedule, { selectedTab = 1 }, { selectedTab = 3 }, { selectedTab = 4 }, { scope.launch { repository.toggleMainWidgetCalendar() } }, tabModifier)
                            1 -> QiblaScreen(settings, schedule.qiblaDegrees, tabModifier)
                            2 -> ToolsScreen(
                                settings,
                                { s, a -> scope.launch { repository.setQuranBookmark(s, a) } },
                                { en, h, m -> scope.launch { repository.setDailyAlarm(en, h, m) } },
                                { scope.launch { repository.toggleStopwatch() } },
                                { scope.launch { repository.resetStopwatch() } },
                                { city -> scope.launch { repository.selectSecondCity(city) } },
                                tabModifier
                            )
                            3 -> DesignStudioScreen(
                                settings = settings, schedule = schedule,
                                onSelectShape = { scope.launch { repository.setWidgetShape(it) } },
                                onChangeBgAlpha = { scope.launch { repository.setWidgetBgAlpha(it) } },
                                onSelectDialColor = { scope.launch { repository.setDialColor(it) } },
                                onSelectBezelColor = { scope.launch { repository.setBezelColor(it) } },
                                onSelectTextColor = { scope.launch { repository.setTextColor(it) } },
                                onSelectAccentColor = { scope.launch { repository.setAccentColor(it) } },
                                onApplyWidgetPreset = { d, b, t, a, al -> scope.launch { repository.applyWidgetPreset(d, b, t, a, al) } },
                                onChangeDateSize = { scope.launch { repository.setDateFontSize(it) } },
                                onChangeDateOffset = { scope.launch { repository.setDateOffset(it) } },
                                onChangeClockSize = { scope.launch { repository.setClockFontSize(it) } },
                                onChangeClockOffset = { scope.launch { repository.setClockVerticalOffset(it) } },
                                onChangePrayerSize = { scope.launch { repository.setPrayerFontSize(it) } },
                                onChangePrayerOffset = { scope.launch { repository.setPrayerOffset(it) } },
                                onToggleTicks = { scope.launch { repository.setShowTicks(it) } },
                                onToggleMarkers = { scope.launch { repository.setShowMarkers(it) } },
                                onToggleCompassLabels = { scope.launch { repository.setShowCompassLabels(it) } },
                                onToggleNavArrows = { scope.launch { repository.setShowNavArrows(it) } },
                                onToggleDateMain = { scope.launch { repository.setShowDateOnMain(it) } },
                                onToggleNextMain = { scope.launch { repository.setShowNextOnMain(it) } },
                                onMovePage = { idx, d -> scope.launch { repository.movePage(idx, d) } },
                                onTogglePageVisibility = { p -> scope.launch { repository.togglePageVisibility(p) } },
                                onUpdateCustomText = { s, t, b -> scope.launch { repository.setCustomText(s, t, b) } },
                                onSelectAppDialColor = { scope.launch { repository.setAppDialColor(it) } },
                                onSelectAppBezelColor = { scope.launch { repository.setAppBezelColor(it) } },
                                onSelectAppTextColor = { scope.launch { repository.setAppTextColor(it) } },
                                onSelectAppAccentColor = { scope.launch { repository.setAppAccentColor(it) } },
                                onApplyAppPreset = { d, b, t, a -> scope.launch { repository.applyAppPreset(d, b, t, a) } },
                                onChangeAppClockSize = { scope.launch { repository.setAppClockFontSize(it) } },
                                onToggleAppTicks = { scope.launch { repository.setAppShowTicks(it) } },
                                onToggleAppMarkers = { scope.launch { repository.setAppShowMarkers(it) } },
                                modifier = tabModifier
                            )
                            else -> SettingsScreen(
                                settings, { refreshGpsOffline() }, { city -> scope.launch { repository.selectOfflineCity(city) } },
                                { en -> scope.launch { repository.setUseGps(en); if (en) refreshGpsOffline() } },
                                { scope.launch { repository.setCalculationMethod(it) } }, { scope.launch { repository.setMadhab(it) } },
                                { t, m -> scope.launch { repository.setPrayerOffset(t, m) } }, { scope.launch { repository.setHijriOffset(it) } },
                                { scope.launch { repository.setUse24Hour(it) } }, { scope.launch { repository.setAlarmsEnabled(it) } },
                                { t, en -> scope.launch { repository.setPrayerAlarmEnabled(t, en) } }, { scope.launch { repository.setPlayAlarmSound(it) } },
                                tabModifier
                            )
                        }
                    }
                }
            }
        }
    }
}
