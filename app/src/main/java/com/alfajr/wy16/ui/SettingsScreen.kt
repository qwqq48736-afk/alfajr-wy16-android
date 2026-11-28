package com.alfajr.wy16.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alfajr.wy16.alarm.PrayerAlarmScheduler
import com.alfajr.wy16.data.OfflineCities
import com.alfajr.wy16.data.OfflineCity
import com.alfajr.wy16.model.AppSettings
import com.alfajr.wy16.model.CalculationMethodOption
import com.alfajr.wy16.model.MadhabOption
import com.alfajr.wy16.model.PrayerType
import com.alfajr.wy16.model.WidgetShapeOption
import java.util.Locale

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onRefreshGps: () -> Unit,
    onSelectCity: (OfflineCity) -> Unit,
    onToggleGps: (Boolean) -> Unit,
    onSelectMethod: (CalculationMethodOption) -> Unit,
    onSelectMadhab: (MadhabOption) -> Unit,
    onSelectWidgetShape: (WidgetShapeOption) -> Unit,
    onChangeOffset: (PrayerType, Int) -> Unit,
    onChangeHijriOffset: (Int) -> Unit,
    onToggle24h: (Boolean) -> Unit,
    onToggleAlarms: (Boolean) -> Unit,
    onTogglePrayerAlarm: (PrayerType, Boolean) -> Unit,
    onToggleAlarmSound: (Boolean) -> Unit,
    onSelectThemeColors: (String, String) -> Unit,
    onUpdateCustomText: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val exactAlarmsAllowed = PrayerAlarmScheduler.canScheduleExactAlarms(context)
    var showCityMenu by remember { mutableStateOf(false) }
    var showMethodMenu by remember { mutableStateOf(false) }
    var showMadhabMenu by remember { mutableStateOf(false) }
    var showShapeMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "إعدادات ALFAJR WY-16 (بدون إنترنت)",
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        SectionCard(title = "المدينة والموقع الجغرافي (بدون إنترنت)") {
            Text(
                text = "المدينة الحالية: ${settings.cityName}",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = String.format(Locale.ENGLISH, "خط العرض: %.4f  •  خط الطول: %.4f", settings.latitude, settings.longitude),
                color = Color(0xFF94A3B8),
                fontSize = 12.sp
            )

            Column {
                Text("اختر المدينة من القائمة المحلية:", color = Color(0xFF94A3B8), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = settings.cityName,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF161B22))
                        .clickable { showCityMenu = true }
                        .padding(12.dp)
                )
                DropdownMenu(expanded = showCityMenu, onDismissRequest = { showCityMenu = false }) {
                    OfflineCities.all.forEach { city ->
                        DropdownMenuItem(
                            text = { Text(city.name) },
                            onClick = {
                                showCityMenu = false
                                onSelectCity(city)
                            }
                        )
                    }
                }
            }

            SwitchRow("تحديث الموقع عبر GPS بدون إنترنت", settings.useGpsLocation, onToggleGps)
            Button(
                onClick = onRefreshGps,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("التقاط الموقع الآن عبر أقمار GPS", color = Color.White, fontSize = 12.sp)
            }
        }

        SectionCard(title = "شكل الويدجت على الشاشة الرئيسية") {
            Column {
                Text("الشكل المختار لجميع بطاقات الويدجت (9 بطاقات):", color = Color(0xFF94A3B8), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = settings.widgetShape.arabicName,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF161B22))
                        .clickable { showShapeMenu = true }
                        .padding(12.dp)
                )
                DropdownMenu(expanded = showShapeMenu, onDismissRequest = { showShapeMenu = false }) {
                    WidgetShapeOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.arabicName) },
                            onClick = {
                                showShapeMenu = false
                                onSelectWidgetShape(option)
                            }
                        )
                    }
                }
            }
        }


        SectionCard(title = "التصميم والتعديل (الألوان والبطاقة المخصصة)") {
            Text("اختر نمط الألوان للويدجت والساعة:", color = Color(0xFF94A3B8), fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { onSelectThemeColors("#FFFFFF", "#38BDF8") }, modifier = Modifier.weight(1f)) {
                    Text("كلاسيك", fontSize = 11.sp)
                }
                Button(onClick = { onSelectThemeColors("#FDE047", "#F59E0B") }, modifier = Modifier.weight(1f)) {
                    Text("ذهبي", fontSize = 11.sp)
                }
                Button(onClick = { onSelectThemeColors("#4ADE80", "#22C55E") }, modifier = Modifier.weight(1f)) {
                    Text("زمردي", fontSize = 11.sp)
                }
            }
            OutlinedTextField(
                value = settings.customSignature,
                onValueChange = { onUpdateCustomText(it, settings.customCardTitle, settings.customCardBody) },
                label = { Text("توقيع أو ذكر على الساعة الرئيسية (اختياري)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = settings.customCardTitle,
                onValueChange = { onUpdateCustomText(settings.customSignature, it, settings.customCardBody) },
                label = { Text("عنوان بطاقتي المخصصة (الويدجت العاشر)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = settings.customCardBody,
                onValueChange = { onUpdateCustomText(settings.customSignature, settings.customCardTitle, it) },
                label = { Text("محتوى بطاقتي المخصصة") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        SectionCard(title = "طريقة حساب مواقيت الصلاة") {
            Column {
                Text("الطريقة المختارة:", color = Color(0xFF94A3B8), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = settings.calculationMethod.arabicName,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF161B22))
                        .clickable { showMethodMenu = true }
                        .padding(12.dp)
                )
                DropdownMenu(expanded = showMethodMenu, onDismissRequest = { showMethodMenu = false }) {
                    CalculationMethodOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.arabicName) },
                            onClick = {
                                showMethodMenu = false
                                onSelectMethod(option)
                            }
                        )
                    }
                }
            }

            Column {
                Text("مذهب صلاة العصر:", color = Color(0xFF94A3B8), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = settings.madhab.arabicName,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF161B22))
                        .clickable { showMadhabMenu = true }
                        .padding(12.dp)
                )
                DropdownMenu(expanded = showMadhabMenu, onDismissRequest = { showMadhabMenu = false }) {
                    MadhabOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.arabicName) },
                            onClick = {
                                showMadhabMenu = false
                                onSelectMadhab(option)
                            }
                        )
                    }
                }
            }
        }

        SectionCard(title = "تعديل أوقات الصلاة بالدقائق (-30 إلى +30)") {
            PrayerType.entries.forEach { type ->
                val offset = settings.offsetFor(type)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(type.arabicName, color = Color.White, fontSize = 14.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SmallStepButton("-") { onChangeOffset(type, offset - 1) }
                        Text(
                            text = "${if (offset > 0) "+" else ""}$offset د",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(56.dp),
                            textAlign = TextAlign.Center
                        )
                        SmallStepButton("+") { onChangeOffset(type, offset + 1) }
                    }
                }
            }
        }

        SectionCard(title = "التاريخ الهجري وتنسيق الساعة") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("تعديل التاريخ الهجري بالأيام", color = Color.White, fontSize = 14.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SmallStepButton("-") { onChangeHijriOffset(settings.hijriOffsetDays - 1) }
                    Text(
                        text = "${if (settings.hijriOffsetDays > 0) "+" else ""}${settings.hijriOffsetDays}",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(40.dp),
                        textAlign = TextAlign.Center
                    )
                    SmallStepButton("+") { onChangeHijriOffset(settings.hijriOffsetDays + 1) }
                }
            }
            SwitchRow("نظام 24 ساعة", settings.use24HourFormat, onToggle24h)
        }

        SectionCard(title = "تنبيهات الأذان والصلوات") {
            SwitchRow("تفعيل تنبيهات الأذان", settings.alarmsEnabled, onToggleAlarms)
            SwitchRow("تشغيل صوت الإشعار", settings.playAlarmSound, onToggleAlarmSound)
            HorizontalDivider(color = Color(0xFF1E2630))
            PrayerType.entries.filter { it.isObligatory }.forEach { type ->
                SwitchRow(
                    label = "تنبيه صلاة ${type.arabicName}",
                    checked = settings.isAlarmEnabledFor(type),
                    onCheckedChange = { onTogglePrayerAlarm(type, it) }
                )
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !exactAlarmsAllowed) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                    Uri.parse("package:${context.packageName}")
                                )
                            )
                        }.onFailure {
                            context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB45309)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("السماح بالمنبهات الدقيقة (Android 15)", color = Color.White, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0A0D12))
            .border(1.dp, Color(0xFF1E2630), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, color = Color(0xFF38BDF8), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        content()
    }
}

@Composable
private fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SmallStepButton(symbol: String, onClick: () -> Unit) {
    Text(
        text = symbol,
        color = Color.White,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF1E293B))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}
