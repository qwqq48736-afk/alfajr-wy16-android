package com.alfajr.wy16.ui

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alfajr.wy16.domain.PrayerCalculator
import com.alfajr.wy16.model.AppSettings
import com.alfajr.wy16.model.DayPrayerSchedule
import com.alfajr.wy16.model.WidgetPage
import com.alfajr.wy16.model.WidgetShapeOption
import com.alfajr.wy16.widget.WidgetBezelRenderer

@Composable
fun DesignStudioScreen(
    settings: AppSettings,
    schedule: DayPrayerSchedule,
    onSelectShape: (WidgetShapeOption) -> Unit,
    onChangeBgAlpha: (Int) -> Unit,
    onSelectDialColor: (String) -> Unit,
    onSelectBezelColor: (String) -> Unit,
    onSelectTextColor: (String) -> Unit,
    onSelectAccentColor: (String) -> Unit,
    onApplyPreset: (String, String, String, String, Int) -> Unit,
    onChangeClockSize: (Int) -> Unit,
    onChangeClockOffset: (Int) -> Unit,
    onToggleTicks: (Boolean) -> Unit,
    onToggleMarkers: (Boolean) -> Unit,
    onToggleCompassLabels: (Boolean) -> Unit,
    onToggleNavArrows: (Boolean) -> Unit,
    onToggleDateMain: (Boolean) -> Unit,
    onToggleNextMain: (Boolean) -> Unit,
    onMovePage: (Int, Int) -> Unit,
    onTogglePageVisibility: (WidgetPage) -> Unit,
    onUpdateCustomText: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val previewBmp = remember(
        settings.widgetShape,
        settings.widgetBgAlphaPercent,
        settings.dialColorHex,
        settings.bezelColorHex,
        settings.accentColorHex,
        settings.showBezelTicks,
        settings.showBezelMarkers,
        settings.showCompassLabels
    ) {
        WidgetBezelRenderer.render(settings, 420).asImageBitmap()
    }

    val clockColor = Color(WidgetBezelRenderer.parseColorSafe(settings.textColorHex, AndroidColor.WHITE))
    val accentColor = Color(WidgetBezelRenderer.parseColorSafe(settings.accentColorHex, 0xFFEF4444.toInt()))

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("استوديو تصميم الويدجت والقوائم", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)

        // معاينة حية مطابقة للويدجت الحقيقي
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF0E1D2F))
                .border(1.dp, Color(0xFF1F334D), RoundedCornerShape(18.dp))
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(modifier = Modifier.size(210.dp), contentAlignment = Alignment.Center) {
                Image(bitmap = previewBmp, contentDescription = "معاينة الويدجت", modifier = Modifier.fillMaxSize())
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    if (settings.showDateOnMain) {
                        Text(
                            text = if (settings.showHijriInMainWidget) schedule.hijriDateText else schedule.gregorianDateText,
                            color = Color(0xFFE2E8F0),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Text(
                        text = "04:09",
                        color = clockColor,
                        fontSize = (settings.clockFontSizeSp * 0.72f).sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(
                            top = if (settings.clockVerticalOffsetDp > 0) settings.clockVerticalOffsetDp.dp else 0.dp,
                            bottom = if (settings.clockVerticalOffsetDp < 0) (-settings.clockVerticalOffsetDp).dp else 0.dp
                        )
                    )
                    if (settings.showNextOnMain) {
                        Text(
                            text = "القادمة: ${schedule.nextPrayer?.type?.arabicName ?: "--"} ${schedule.nextPrayer?.let { PrayerCalculator.formatInstant(it.time, settings.use24HourFormat) } ?: ""}",
                            color = accentColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }

        // 1. قوالب سريعة
        StudioCard("قوالب سريعة") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { onApplyPreset("#050608", "#343D4A", "#FFFFFF", "#EF4444", 100) }, modifier = Modifier.weight(1f)) {
                    Text("WY-16", fontSize = 11.sp)
                }
                Button(onClick = { onApplyPreset("#050608", "#38BDF8", "#FFFFFF", "#38BDF8", 0) }, modifier = Modifier.weight(1f)) {
                    Text("شفاف", fontSize = 11.sp)
                }
                Button(onClick = { onApplyPreset("#120F08", "#D4AF37", "#FDE047", "#F59E0B", 95) }, modifier = Modifier.weight(1f)) {
                    Text("ذهبي", fontSize = 11.sp)
                }
                Button(onClick = { onApplyPreset("#051C14", "#22C55E", "#FFFFFF", "#4ADE80", 90) }, modifier = Modifier.weight(1f)) {
                    Text("زمردي", fontSize = 11.sp)
                }
            }
        }

        // 2. الشكل والشفافية
        StudioCard("الشكل والخلفية الشفافة") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                WidgetShapeOption.entries.forEach { shape ->
                    val sel = settings.widgetShape == shape
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (sel) Color(0xFF16324F) else Color(0xFF141A23))
                            .border(1.dp, if (sel) Color(0xFF38BDF8) else Color(0xFF283240), RoundedCornerShape(10.dp))
                            .clickable { onSelectShape(shape) }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (shape) {
                                WidgetShapeOption.CIRCLE -> "دائري"
                                WidgetShapeOption.ROUNDED_SQUARE -> "مربع منحني"
                                WidgetShapeOption.TRANSPARENT_NONE -> "بدون إطار"
                            },
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Text("شفافية الخلفية: ${settings.widgetBgAlphaPercent}% (0% = شفاف بالكامل)", color = Color(0xFFCBD5E1), fontSize = 12.sp)
            Slider(
                value = settings.widgetBgAlphaPercent.toFloat(),
                onValueChange = { onChangeBgAlpha(it.toInt()) },
                valueRange = 0f..100f
            )
        }

        // 3. الألوان الكاملة
        StudioCard("الألوان (الميناء • الإطار • الأرقام • الهلال)") {
            ColorPickerRow("خلفية الميناء", settings.dialColorHex, listOf("#050608", "#071426", "#051C14", "#1A1408", "#1E1B2E"), onSelectDialColor)
            ColorPickerRow("لون الإطار", settings.bezelColorHex, listOf("#343D4A", "#D4AF37", "#CBD5E1", "#38BDF8", "#22C55E", "#EF4444"), onSelectBezelColor)
            ColorPickerRow("أرقام الساعة", settings.textColorHex, listOf("#FFFFFF", "#FDE047", "#4ADE80", "#38BDF8", "#F472B6"), onSelectTextColor)
            ColorPickerRow("الهلال واللمسات", settings.accentColorHex, listOf("#EF4444", "#F59E0B", "#22C55E", "#38BDF8", "#FFFFFF"), onSelectAccentColor)
        }

        // 4. حجم وموقع الساعة
        StudioCard("حجم وموقع الساعة والعناصر") {
            Text("حجم أرقام الساعة: ${settings.clockFontSizeSp}sp", color = Color(0xFFCBD5E1), fontSize = 12.sp)
            Slider(
                value = settings.clockFontSizeSp.toFloat(),
                onValueChange = { onChangeClockSize(it.toInt()) },
                valueRange = 22f..48f
            )
            Text("موقع الساعة عمودياً (أعلى / وسط / أسفل): ${settings.clockVerticalOffsetDp}dp", color = Color(0xFFCBD5E1), fontSize = 12.sp)
            Slider(
                value = settings.clockVerticalOffsetDp.toFloat(),
                onValueChange = { onChangeClockOffset(it.toInt()) },
                valueRange = -24f..24f
            )
            StudioSwitch("إظهار الهلال والمثلثات", settings.showBezelMarkers, onToggleMarkers)
            StudioSwitch("إظهار علامات الـ 60 ثانية", settings.showBezelTicks, onToggleTicks)
            StudioSwitch("إظهار حروف NW/NE/SW/SE", settings.showCompassLabels, onToggleCompassLabels)
            StudioSwitch("أسهم التنقل ‹ › داخل الويدجت", settings.showWidgetNavArrows, onToggleNavArrows)
            StudioSwitch("عرض التاريخ في الشاشة الرئيسية", settings.showDateOnMain, onToggleDateMain)
            StudioSwitch("عرض الصلاة القادمة", settings.showNextOnMain, onToggleNextMain)
        }

        // 5. ترتيب وإخفاء صفحات الويدجت
        StudioCard("ترتيب وتعديل قوائم الويدجت (التنقل بالأسهم ‹ ›)") {
            val allPages = settings.orderedAllPages()
            val hidden = settings.hiddenPageSet()
            allPages.forEachIndexed { idx, page ->
                val isShown = page.id !in hidden
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF121822))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${idx + 1}. ${page.arabicTitle}",
                        color = if (isShown) Color.White else Color(0xFF64748B),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MiniBtn("▲") { onMovePage(idx, -1) }
                        MiniBtn("▼") { onMovePage(idx, 1) }
                        MiniBtn(if (isShown) "ظاهر" else "مخفي", highlight = isShown) { onTogglePageVisibility(page) }
                    }
                }
            }
        }

        // 6. التوقيع وبطاقتي المخصصة
        StudioCard("التوقيع الشخصي وبطاقتي المخصصة") {
            OutlinedTextField(
                value = settings.customSignature,
                onValueChange = { onUpdateCustomText(it, settings.customCardTitle, settings.customCardBody) },
                label = { Text("توقيع أو ذكر أعلى الميناء (اختياري)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = settings.customCardTitle,
                onValueChange = { onUpdateCustomText(settings.customSignature, it, settings.customCardBody) },
                label = { Text("عنوان بطاقتي المخصصة") },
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
    }
}

@Composable
private fun StudioCard(title: String, content: @Composable () -> Unit) {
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
private fun ColorPickerRow(label: String, selectedHex: String, colors: List<String>, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.White, fontSize = 13.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            colors.forEach { hex ->
                val c = Color(WidgetBezelRenderer.parseColorSafe(hex, AndroidColor.WHITE))
                val isSel = selectedHex.equals(hex, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(if (isSel) 2.5.dp else 1.dp, if (isSel) Color(0xFF38BDF8) else Color(0xFF475569), CircleShape)
                        .clickable { onSelect(hex) }
                )
            }
        }
    }
}

@Composable
private fun StudioSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun MiniBtn(text: String, highlight: Boolean = false, onClick: () -> Unit) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(if (highlight) Color(0xFF14532D) else Color(0xFF1E293B))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp)
    )
}
