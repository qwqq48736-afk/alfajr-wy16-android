package com.alfajr.wy16.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alfajr.wy16.domain.PrayerCalculator
import com.alfajr.wy16.model.AppSettings
import com.alfajr.wy16.model.DayPrayerSchedule
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WatchFaceScreen(
    settings: AppSettings,
    schedule: DayPrayerSchedule,
    onOpenQibla: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleCalendar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableStateOf(Instant.now()) }
    var elBacklightOn by remember { mutableStateOf(false) }
    var inspectedPrayerIdx by remember { mutableIntStateOf(-1) }

    LaunchedEffect(Unit) {
        while (true) {
            now = Instant.now()
            val millisIntoSecond = now.toEpochMilli() % 1000L
            delay((1000L - millisIntoSecond).coerceAtLeast(100L))
        }
    }

    LaunchedEffect(elBacklightOn) {
        if (elBacklightOn) {
            delay(4000L)
            elBacklightOn = false
        }
    }

    val zoned = remember(now) { ZonedDateTime.ofInstant(now, ZoneId.systemDefault()) }
    val timeText = remember(zoned, settings.use24HourFormat) {
        val pattern = if (settings.use24HourFormat) "HH:mm" else "hh:mm"
        zoned.format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH))
    }
    val secondsText = remember(zoned) {
        String.format(Locale.ENGLISH, "%02d", zoned.second)
    }
    val amPmText = remember(zoned, settings.use24HourFormat) {
        if (settings.use24HourFormat) "24H" else if (zoned.hour < 12) "A" else "P"
    }

    val dialTint by animateColorAsState(
        targetValue = if (elBacklightOn) Color(0xFF07243D) else Color(0xFF050608),
        label = "elBacklight"
    )
    val accentBlue = Color(0xFF38BDF8)

    val bottomEntry = if (inspectedPrayerIdx in schedule.entries.indices) {
        schedule.entries[inspectedPrayerIdx]
    } else {
        schedule.nextPrayer
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                val diameter = maxWidth
                Box(
                    modifier = Modifier
                        .size(diameter)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF23272E), Color(0xFF0C0E11), Color(0xFF040506))
                            )
                        )
                        .border(3.dp, Color(0xFF2F3640), CircleShape)
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(dialTint)
                            .border(1.5.dp, if (elBacklightOn) accentBlue else Color(0xFF3A414A), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val outerR = size.minDimension / 2f

                            for (i in 0 until 60) {
                                val angleRad = Math.toRadians((i * 6 - 90).toDouble())
                                val isQuarter = i % 15 == 0
                                val isHour = i % 5 == 0
                                val innerR = outerR - if (isHour) 9.dp.toPx() else 4.dp.toPx()
                                if (!isQuarter) {
                                    drawLine(
                                        color = if (i == zoned.second) Color.White else if (isHour) Color(0xFF94A3B8) else Color(0xFF334155),
                                        start = Offset(
                                            cx + (innerR * cos(angleRad)).toFloat(),
                                            cy + (innerR * sin(angleRad)).toFloat()
                                        ),
                                        end = Offset(
                                            cx + (outerR * cos(angleRad)).toFloat(),
                                            cy + (outerR * sin(angleRad)).toFloat()
                                        ),
                                        strokeWidth = if (isHour) 2f else 1.1f
                                    )
                                }
                            }

                            val red = Color(0xFFEF4444)
                            val triSize = 6.dp.toPx()
                            drawPath(
                                Path().apply {
                                    moveTo(cx + outerR - triSize, cy)
                                    lineTo(cx + outerR, cy - triSize * 0.7f)
                                    lineTo(cx + outerR, cy + triSize * 0.7f)
                                    close()
                                },
                                color = red
                            )
                            drawPath(
                                Path().apply {
                                    moveTo(cx - outerR + triSize, cy)
                                    lineTo(cx - outerR, cy - triSize * 0.7f)
                                    lineTo(cx - outerR, cy + triSize * 0.7f)
                                    close()
                                },
                                color = red
                            )
                            drawPath(
                                Path().apply {
                                    moveTo(cx, cy + outerR - triSize)
                                    lineTo(cx - triSize * 0.7f, cy + outerR)
                                    lineTo(cx + triSize * 0.7f, cy + outerR)
                                    close()
                                },
                                color = red
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "☾",
                                    color = Color(0xFFEF4444),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (settings.showHijriInMainWidget) schedule.hijriDateText else schedule.gregorianDateText,
                                    color = if (elBacklightOn) accentBlue else Color(0xFFE2E8F0),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onToggleCalendar() }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                                Text(
                                    text = settings.cityName,
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = amPmText,
                                    color = if (elBacklightOn) accentBlue else Color(0xFFCBD5E1),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 12.dp, end = 4.dp)
                                )
                                Text(
                                    text = timeText,
                                    style = TextStyle(
                                        color = Color.White,
                                        fontSize = 48.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = secondsText,
                                    style = TextStyle(
                                        color = Color(0xFFCBD5E1),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF10151C))
                                    .border(1.dp, Color(0xFF28323F), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (inspectedPrayerIdx == -1 && schedule.recentPrayer != null && schedule.minutesSinceRecentPrayer != null) {
                                    Text(
                                        text = "بعد ${schedule.recentPrayer.type.arabicName}: +${schedule.minutesSinceRecentPrayer} د",
                                        color = accentBlue,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                } else if (bottomEntry != null) {
                                    val prefix = if (inspectedPrayerIdx == -1) "القادمة" else "ميقات"
                                    Text(
                                        text = "$prefix: ${bottomEntry.type.arabicName}  ${PrayerCalculator.formatInstant(bottomEntry.time, settings.use24HourFormat)}",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (inspectedPrayerIdx == -1) {
                                        Text(
                                            text = "المتبقي ${PrayerCalculator.formatRemaining(now, bottomEntry.time)}",
                                            style = TextStyle(
                                                color = Color(0xFF94A3B8),
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontFeatureSettings = "tnum"
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SideWatchButton("إضاءة") { elBacklightOn = !elBacklightOn }
                SideWatchButton("القبلة") { onOpenQibla() }
                SideWatchButton("التالي") {
                    inspectedPrayerIdx = if (inspectedPrayerIdx >= schedule.entries.lastIndex) -1 else inspectedPrayerIdx + 1
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickChip("أدوات الفجر", Modifier.weight(1f)) { onOpenTools() }
            QuickChip("الإعدادات", Modifier.weight(1f)) { onOpenSettings() }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0A0D12))
                .border(1.dp, Color(0xFF1E2630), RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "مواقيت الصلاة اليوم • ${schedule.weekdayArabic}",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            schedule.entries.forEach { entry ->
                val isNext = schedule.nextPrayer?.type == entry.type
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isNext) Color(0xFF132233) else Color.Transparent)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = entry.type.arabicName,
                            color = if (isNext) accentBlue else Color.White,
                            fontSize = 15.sp,
                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium
                        )
                        if (entry.offsetMinutes != 0) {
                            Spacer(modifier = Modifier.width(6.dp))
                            val sign = if (entry.offsetMinutes > 0) "+" else ""
                            Text(
                                text = "($sign${entry.offsetMinutes}د)",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }
                    }

                    Text(
                        text = PrayerCalculator.formatInstant(entry.time, settings.use24HourFormat),
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SideWatchButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF181D25))
            .border(1.dp, Color(0xFF394352), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun QuickChip(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF11161E))
            .border(1.dp, Color(0xFF283240), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
