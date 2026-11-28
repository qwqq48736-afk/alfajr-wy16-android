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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    // Widget callbacks
    onSelectShape: (WidgetShapeOption) -> Unit,
    onChangeBgAlpha: (Int) -> Unit,
    onSelectDialColor: (String) -> Unit,
    onSelectBezelColor: (String) -> Unit,
    onSelectTextColor: (String) -> Unit,
    onSelectAccentColor: (String) -> Unit,
    onApplyWidgetPreset: (String, String, String, String, Int) -> Unit,
    onChangeDateSize: (Int) -> Unit,
    onChangeDateOffset: (Int) -> Unit,
    onChangeClockSize: (Int) -> Unit,
    onChangeClockOffset: (Int) -> Unit,
    onChangePrayerSize: (Int) -> Unit,
    onChangePrayerOffset: (Int) -> Unit,
    onToggleTicks: (Boolean) -> Unit,
    onToggleMarkers: (Boolean) -> Unit,
    onToggleCompassLabels: (Boolean) -> Unit,
    onToggleNavArrows: (Boolean) -> Unit,
    onToggleDateMain: (Boolean) -> Unit,
    onToggleNextMain: (Boolean) -> Unit,
    onMovePage: (Int, Int) -> Unit,
    onTogglePageVisibility: (WidgetPage) -> Unit,
    onUpdateCustomText: (String, String, String) -> Unit,
    // App Watch callbacks (independent!)
    onSelectAppDialColor: (String) -> Unit,
    onSelectAppBezelColor: (String) -> Unit,
    onSelectAppTextColor: (String) -> Unit,
    onSelectAppAccentColor: (String) -> Unit,
    onApplyAppPreset: (String, String, String, String) -> Unit,
    onChangeAppClockSize: (Int) -> Unit,
    onToggleAppTicks: (Boolean) -> Unit,
    onToggleAppMarkers: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = تصميم الويدجت, 1 = تصميم الساعة

    val previewBmp = remember(
        settings.widgetShape, settings.widgetBgAlphaPercent, settings.dialColorHex,
        settings.bezelColorHex, settings.accentColorHex, settings.showBezelTicks,
        settings.showBezelMarkers, settings.showCompassLabels
    ) {
        WidgetBezelRenderer.render(settings, 340).asImageBitmap()
    }

    val clockColor = Color(WidgetBezelRenderer.parseColorSafe(settings.textColorHex, AndroidColor.WHITE))
    val accentColor = Color(WidgetBezelRenderer.parseColorSafe(settings.accentColorHex, 0xFFEF4444.toInt()))

    Column(
        modifier = modifier.fillMaxSize().background(Color.Black).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("استوديو التصميم الكامل", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)

        // مفتاح التبديل بين: إعدادات الويدجت | إعدادات الساعة
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF0E141D)).border(1.dp, Color(0xFF223042), RoundedCornerShape(14.dp)).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SubTabBtn("تصميم الويدجت", subTab == 0, Modifier.weight(1f)) { subTab = 0 }
            SubTabBtn("تصميم الساعة (التطبيق)", subTab == 1, Modifier.weight(1f)) { subTab = 1 }
        }

        if (subTab == 0) {
            // === قسم 1: تصميم الويدجت ===
            Box(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xFF0E1D2F)).border(1.dp, Color(0xFF1F334D), RoundedCornerShape(18.dp)).padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.size(220.dp), contentAlignment = Alignment.Center) {
                    Image(bitmap = previewBmp, contentDescription = "معاينة الويدجت", modifier = Modifier.fillMaxSize())
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 30.dp, vertical = 38.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (settings.showDateOnMain) {
                            Text(
                                text = if (settings.showHijriInMainWidget) schedule.hijriDateText else schedule.gregorianDateText,
                                color = Color(0xFFE2E8F0),
                                fontSize = (settings.dateFontSizeSp * 0.85f).sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = (settings.dateOffsetDp.coerceAtLeast(0) * 0.6f).dp)
                            )
                        } else Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "04:09",
                            color = clockColor,
                            fontSize = (settings.clockFontSizeSp * 0.72f).sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(
                                top = if (settings.clockVerticalOffsetDp > 0) (settings.clockVerticalOffsetDp * 0.6f).dp else 0.dp,
                                bottom = if (settings.clockVerticalOffsetDp < 0) (-settings.clockVerticalOffsetDp * 0.6f).dp else 0.dp
                            )
                        )

                        if (settings.showNextOnMain) {
                            Text(
                                text = "القادمة: ${schedule.nextPrayer?.type?.arabicName ?: "--"} ${schedule.nextPrayer?.let { PrayerCalculator.formatInstant(it.time, settings.use24HourFormat) } ?: ""}",
                                color = accentColor,
                                fontSize = (settings.prayerFontSizeSp * 0.85f).sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = (settings.prayerOffsetDp.coerceAtLeast(0) * 0.6f).dp)
                            )
                        } else Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            StudioCard("قوالب سريعة للويدجت") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = { onApplyWidgetPreset("#050608", "#343D4A", "#FFFFFF", "#EF4444", 100) }, modifier = Modifier.weight(1f)) { Text("WY-16", fontSize = 11.sp) }
                    Button(onClick = { onApplyWidgetPreset("#050608", "#38BDF8", "#FFFFFF", "#38BDF8", 0) }, modifier = Modifier.weight(1f)) { Text("شفاف", fontSize = 11.sp) }
                    Button(onClick = { onApplyWidgetPreset("#120F08", "#D4AF37", "#FDE047", "#F59E0B", 95) }, modifier = Modifier.weight(1f)) { Text("ذهبي", fontSize = 11.sp) }
                    Button(onClick = { onApplyWidgetPreset("#051C14", "#22C55E", "#FFFFFF", "#4ADE80", 90) }, modifier = Modifier.weight(1f)) { Text("زمردي", fontSize = 11.sp) }
                }
            }

            StudioCard("الشكل والخلفية الشفافة للويدجت") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    WidgetShapeOption.entries.forEach { shape ->
                        val sel = settings.widgetShape == shape
                        Box(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(if (sel) Color(0xFF16324F) else Color(0xFF141A23)).border(1.dp, if (sel) Color(0xFF38BDF8) else Color(0xFF283240), RoundedCornerShape(10.dp)).clickable { onSelectShape(shape) }.padding(vertical = 8.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(when (shape) { WidgetShapeOption.CIRCLE -> "دائري"; WidgetShapeOption.ROUNDED_SQUARE -> "مربع منحني"; WidgetShapeOption.TRANSPARENT_NONE -> "بدون إطار" }, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text("شفافية خلفية الويدجت: ${settings.widgetBgAlphaPercent}% (0% = شفاف بالكامل)", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                Slider(value = settings.widgetBgAlphaPercent.toFloat(), onValueChange = { onChangeBgAlpha(it.toInt()) }, valueRange = 0f..100f)
            }

            StudioCard("ألوان الويدجت") {
                ColorPickerRow("خلفية الميناء", settings.dialColorHex, listOf("#050608", "#071426", "#051C14", "#1A1408", "#1E1B2E"), onSelectDialColor)
                ColorPickerRow("لون الإطار", settings.bezelColorHex, listOf("#343D4A", "#D4AF37", "#CBD5E1", "#38BDF8", "#22C55E", "#EF4444"), onSelectBezelColor)
                ColorPickerRow("أرقام الساعة", settings.textColorHex, listOf("#FFFFFF", "#FDE047", "#4ADE80", "#38BDF8", "#F472B6"), onSelectTextColor)
                ColorPickerRow("الهلال واللمسات", settings.accentColorHex, listOf("#EF4444", "#F59E0B", "#22C55E", "#38BDF8", "#FFFFFF"), onSelectAccentColor)
            }

            StudioCard("حجم وموقع كل عنصر داخل الويدجت") {
                Text("حجم التاريخ (أعلى): ${settings.dateFontSizeSp}sp • المسافة عن الحافة: ${settings.dateOffsetDp}dp", color = Color(0xFFCBD5E1), fontSize = 11.sp)
                Slider(value = settings.dateFontSizeSp.toFloat(), onValueChange = { onChangeDateSize(it.toInt()) }, valueRange = 8f..16f)
                Slider(value = settings.dateOffsetDp.toFloat(), onValueChange = { onChangeDateOffset(it.toInt()) }, valueRange = -12f..24f)

                Text("حجم الساعة (وسط): ${settings.clockFontSizeSp}sp • الموقع عمودياً: ${settings.clockVerticalOffsetDp}dp", color = Color(0xFFCBD5E1), fontSize = 11.sp)
                Slider(value = settings.clockFontSizeSp.toFloat(), onValueChange = { onChangeClockSize(it.toInt()) }, valueRange = 22f..46f)
                Slider(value = settings.clockVerticalOffsetDp.toFloat(), onValueChange = { onChangeClockOffset(it.toInt()) }, valueRange = -24f..24f)

                Text("حجم الصلاة القادمة (أسفل): ${settings.prayerFontSizeSp}sp • المسافة عن الحافة: ${settings.prayerOffsetDp}dp", color = Color(0xFFCBD5E1), fontSize = 11.sp)
                Slider(value = settings.prayerFontSizeSp.toFloat(), onValueChange = { onChangePrayerSize(it.toInt()) }, valueRange = 9f..18f)
                Slider(value = settings.prayerOffsetDp.toFloat(), onValueChange = { onChangePrayerOffset(it.toInt()) }, valueRange = -12f..24f)
            }

            StudioCard("عناصر مظهر الويدجت") {
                StudioSwitch("إظهار الهلال والمثلثات", settings.showBezelMarkers, onToggleMarkers)
                StudioSwitch("إظهار علامات الـ 60 ثانية", settings.showBezelTicks, onToggleTicks)
                StudioSwitch("إظهار حروف NW/NE/SW/SE", settings.showCompassLabels, onToggleCompassLabels)
                StudioSwitch("أسهم التنقل ‹ › داخل الويدجت", settings.showWidgetNavArrows, onToggleNavArrows)
                StudioSwitch("عرض التاريخ في الشاشة الرئيسية", settings.showDateOnMain, onToggleDateMain)
                StudioSwitch("عرض الصلاة القادمة", settings.showNextOnMain, onToggleNextMain)
            }

            StudioCard("ترتيب وتعديل قوائم الويدجت (التنقل بالأسهم ‹ ›)") {
                val allPages = settings.orderedAllPages()
                val hidden = settings.hiddenPageSet()
                allPages.forEachIndexed { idx, page ->
                    val isShown = page.id !in hidden
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFF121822)).padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${idx + 1}. ${page.arabicTitle}", color = if (isShown) Color.White else Color(0xFF64748B), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MiniBtn("▲") { onMovePage(idx, -1) }
                            MiniBtn("▼") { onMovePage(idx, 1) }
                            MiniBtn(if (isShown) "ظاهر" else "مخفي", highlight = isShown) { onTogglePageVisibility(page) }
                        }
                    }
                }
            }

            StudioCard("التوقيع الشخصي وبطاقتي المخصصة") {
                OutlinedTextField(value = settings.customSignature, onValueChange = { onUpdateCustomText(it, settings.customCardTitle, settings.customCardBody) }, label = { Text("توقيع أو ذكر أعلى الميناء (اختياري)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = settings.customCardTitle, onValueChange = { onUpdateCustomText(settings.customSignature, it, settings.customCardBody) }, label = { Text("عنوان بطاقتي المخصصة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = settings.customCardBody, onValueChange = { onUpdateCustomText(settings.customSignature, settings.customCardTitle, it) }, label = { Text("محتوى بطاقتي المخصصة") }, modifier = Modifier.fillMaxWidth())
            }
        } else {
            // === قسم 2: تصميم الساعة داخل التطبيق (مستقل تماماً عن الويدجت) ===
            StudioCard("قوالب سريعة للساعة داخل التطبيق") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = { onApplyAppPreset("#050608", "#343D4A", "#FFFFFF", "#EF4444") }, modifier = Modifier.weight(1f)) { Text("WY-16", fontSize = 11.sp) }
                    Button(onClick = { onApplyAppPreset("#071426", "#38BDF8", "#FFFFFF", "#38BDF8") }, modifier = Modifier.weight(1f)) { Text("كحلي", fontSize = 11.sp) }
                    Button(onClick = { onApplyAppPreset("#120F08", "#D4AF37", "#FDE047", "#F59E0B") }, modifier = Modifier.weight(1f)) { Text("ذهبي", fontSize = 11.sp) }
                    Button(onClick = { onApplyAppPreset("#051C14", "#22C55E", "#FFFFFF", "#4ADE80") }, modifier = Modifier.weight(1f)) { Text("زمردي", fontSize = 11.sp) }
                }
            }

            StudioCard("ألوان الساعة داخل التطبيق") {
                ColorPickerRow("خلفية الميناء", settings.appDialColorHex, listOf("#050608", "#071426", "#051C14", "#1A1408", "#1E1B2E"), onSelectAppDialColor)
                ColorPickerRow("لون الإطار", settings.appBezelColorHex, listOf("#343D4A", "#D4AF37", "#CBD5E1", "#38BDF8", "#22C55E", "#EF4444"), onSelectAppBezelColor)
                ColorPickerRow("أرقام الساعة", settings.appTextColorHex, listOf("#FFFFFF", "#FDE047", "#4ADE80", "#38BDF8", "#F472B6"), onSelectAppTextColor)
                ColorPickerRow("الهلال والمثلثات", settings.appAccentColorHex, listOf("#EF4444", "#F59E0B", "#22C55E", "#38BDF8", "#FFFFFF"), onSelectAppAccentColor)
            }

            StudioCard("حجم وعناصر الساعة داخل التطبيق") {
                Text("حجم أرقام الساعة: ${settings.appClockFontSizeSp}sp", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                Slider(value = settings.appClockFontSizeSp.toFloat(), onValueChange = { onChangeAppClockSize(it.toInt()) }, valueRange = 32f..56f)
                StudioSwitch("إظهار علامات الـ 60 ثانية", settings.appShowTicks, onToggleAppTicks)
                StudioSwitch("إظهار الهلال والمثلثات", settings.appShowMarkers, onToggleAppMarkers)
            }
        }
    }
}

@Composable
private fun SubTabBtn(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(10.dp)).background(if (selected) Color(0xFF16324F) else Color.Transparent).clickable(onClick = onClick).padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) { Text(label, color = if (selected) Color.White else Color(0xFF94A3B8), fontSize = 12.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun StudioCard(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF0A0D12)).border(1.dp, Color(0xFF1E2630), RoundedCornerShape(16.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, color = Color(0xFF38BDF8), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        content()
    }
}

@Composable
private fun ColorPickerRow(label: String, selectedHex: String, colors: List<String>, onSelect: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.White, fontSize = 13.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            colors.forEach { hex ->
                val c = Color(WidgetBezelRenderer.parseColorSafe(hex, AndroidColor.WHITE))
                val isSel = selectedHex.equals(hex, ignoreCase = true)
                Box(modifier = Modifier.size(26.dp).clip(CircleShape).background(c).border(if (isSel) 2.5.dp else 1.dp, if (isSel) Color(0xFF38BDF8) else Color(0xFF475569), CircleShape).clickable { onSelect(hex) })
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
    Text(text, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clip(RoundedCornerShape(7.dp)).background(if (highlight) Color(0xFF14532D) else Color(0xFF1E293B)).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 5.dp))
}
