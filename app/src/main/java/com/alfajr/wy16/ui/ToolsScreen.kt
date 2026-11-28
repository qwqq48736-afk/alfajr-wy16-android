package com.alfajr.wy16.ui

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alfajr.wy16.data.OfflineCities
import com.alfajr.wy16.data.OfflineCity
import com.alfajr.wy16.data.OfflineQuranSurahs
import com.alfajr.wy16.domain.PrayerCalculator
import com.alfajr.wy16.model.AppSettings
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

@Composable
fun ToolsScreen(
    settings: AppSettings,
    onUpdateQuran: (Int, Int) -> Unit,
    onUpdateDailyAlarm: (Boolean, Int, Int) -> Unit,
    onToggleStopwatch: () -> Unit,
    onResetStopwatch: () -> Unit,
    onSelectSecondCity: (OfflineCity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSurahMenu by remember { mutableStateOf(false) }
    var showWorldCityMenu by remember { mutableStateOf(false) }
    var nowTick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var swDisplayMillis by remember { mutableLongStateOf(settings.stopwatchPausedMillis) }

    LaunchedEffect(settings.stopwatchRunning, settings.stopwatchBaseElapsed, settings.stopwatchPausedMillis) {
        if (settings.stopwatchRunning) {
            while (true) {
                swDisplayMillis = (SystemClock.elapsedRealtime() - settings.stopwatchBaseElapsed).coerceAtLeast(0L)
                delay(100L)
            }
        } else { swDisplayMillis = settings.stopwatchPausedMillis }
    }
    LaunchedEffect(Unit) { while (true) { nowTick = System.currentTimeMillis(); delay(1000L) } }

    val secondZone = remember(settings.secondCityZoneId) { runCatching { ZoneId.of(settings.secondCityZoneId) }.getOrElse { ZoneId.systemDefault() } }
    val secondCityTimeText = remember(nowTick, secondZone, settings.use24HourFormat) {
        PrayerCalculator.formatInstant(Instant.ofEpochMilli(nowTick), settings.use24HourFormat, secondZone)
    }
    val swTotalSec = swDisplayMillis / 1000L
    val swFormatted = String.format(Locale.ENGLISH, "%02d:%02d:%02d.%d", swTotalSec / 3600L, (swTotalSec / 60L) % 60L, swTotalSec % 60L, (swDisplayMillis % 1000L) / 100L)

    Column(
        modifier = modifier.fillMaxSize().background(Color.Black).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("أدوات ساعة الفجر WY-16", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        ToolCard("متابعة القرآن (Quran Bookmark)") {
            Text(
                text = "${settings.quranSurahIndex + 1}. سورة ${OfflineQuranSurahs.nameAt(settings.quranSurahIndex)}",
                color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFF161B22)).clickable { showSurahMenu = true }.padding(12.dp)
            )
            DropdownMenu(expanded = showSurahMenu, onDismissRequest = { showSurahMenu = false }) {
                OfflineQuranSurahs.names.forEachIndexed { idx, name ->
                    DropdownMenuItem(text = { Text("${idx + 1}. سورة $name") }, onClick = { showSurahMenu = false; onUpdateQuran(idx, 1) })
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("رقم الآية:", color = Color.White, fontSize = 14.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StepPill("-10") { onUpdateQuran(settings.quranSurahIndex, settings.quranAyahNumber - 10) }
                    StepPill("-") { onUpdateQuran(settings.quranSurahIndex, settings.quranAyahNumber - 1) }
                    Text("${settings.quranAyahNumber}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
                    StepPill("+") { onUpdateQuran(settings.quranSurahIndex, settings.quranAyahNumber + 1) }
                    StepPill("+10") { onUpdateQuran(settings.quranSurahIndex, settings.quranAyahNumber + 10) }
                }
            }
        }
        ToolCard("المنبه اليومي (Daily Alarm)") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("تفعيل المنبه اليومي", color = Color.White, fontSize = 14.sp)
                Switch(checked = settings.dailyAlarmEnabled, onCheckedChange = { onUpdateDailyAlarm(it, settings.dailyAlarmHour, settings.dailyAlarmMinute) })
            }
            Text(PrayerCalculator.formatHourMinute(settings.dailyAlarmHour, settings.dailyAlarmMinute, settings.use24HourFormat), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StepPill("- ساعة") { onUpdateDailyAlarm(settings.dailyAlarmEnabled, settings.dailyAlarmHour - 1, settings.dailyAlarmMinute) }
                    StepPill("+ ساعة") { onUpdateDailyAlarm(settings.dailyAlarmEnabled, settings.dailyAlarmHour + 1, settings.dailyAlarmMinute) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StepPill("- 5د") { onUpdateDailyAlarm(settings.dailyAlarmEnabled, settings.dailyAlarmHour, settings.dailyAlarmMinute - 5) }
                    StepPill("+ 5د") { onUpdateDailyAlarm(settings.dailyAlarmEnabled, settings.dailyAlarmHour, settings.dailyAlarmMinute + 5) }
                }
            }
        }
        ToolCard("ساعة الإيقاف (Stopwatch)") {
            Text(swFormatted, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onToggleStopwatch, colors = ButtonDefaults.buttonColors(containerColor = if (settings.stopwatchRunning) Color(0xFFB45309) else Color(0xFF16A34A)), modifier = Modifier.weight(1f)) {
                    Text(if (settings.stopwatchRunning) "إيقاف مؤقت" else "بدء", color = Color.White)
                }
                OutlinedButton(onClick = onResetStopwatch, modifier = Modifier.weight(1f)) { Text("تصفير", color = Color.White) }
            }
        }
        ToolCard("التوقيت الثاني (World Time)") {
            Text("${settings.secondCityName}: $secondCityTimeText", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            Text("تغيير المدينة الثانية (${settings.secondCityZoneId})", color = Color(0xFF38BDF8), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFF161B22)).clickable { showWorldCityMenu = true }.padding(12.dp))
            DropdownMenu(expanded = showWorldCityMenu, onDismissRequest = { showWorldCityMenu = false }) {
                OfflineCities.all.forEach { city ->
                    DropdownMenuItem(text = { Text("${city.name} (${city.zoneId})") }, onClick = { showWorldCityMenu = false; onSelectSecondCity(city) })
                }
            }
        }
    }
}

@Composable
private fun ToolCard(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF0A0D12)).border(1.dp, Color(0xFF1E2630), RoundedCornerShape(16.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, color = Color(0xFF38BDF8), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        content()
    }
}

@Composable
private fun StepPill(label: String, onClick: () -> Unit) {
    Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF1E293B)).clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 6.dp))
}
