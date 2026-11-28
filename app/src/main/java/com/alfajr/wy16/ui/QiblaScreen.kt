package com.alfajr.wy16.ui

import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alfajr.wy16.domain.PrayerCalculator
import com.alfajr.wy16.model.AppSettings
import com.alfajr.wy16.sensor.CompassState
import com.alfajr.wy16.sensor.QiblaCompassManager
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaScreen(
    settings: AppSettings,
    qiblaDegrees: Double,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val compassManager = remember { QiblaCompassManager(context) }
    val compassState by compassManager
        .observeHeading(settings.latitude, settings.longitude)
        .collectAsStateWithLifecycle(
            initialValue = CompassState(0f, SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM, true)
        )

    val relativeQibla = ((qiblaDegrees.toFloat() - compassState.trueHeadingDegrees) % 360f + 360f) % 360f
    val angularDiff = abs(if (relativeQibla > 180f) 360f - relativeQibla else relativeQibla)
    val isAligned = angularDiff <= 4f

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "بوصلة القبلة الحية • بدون إنترنت",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${settings.cityName} • ${qiblaDegrees.toInt()}° (${PrayerCalculator.compassDirectionArabic(qiblaDegrees)})",
            color = Color(0xFF94A3B8),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .aspectRatio(1f)
                .clip(CircleShape)
                .background(Color(0xFF06080B))
                .border(
                    width = 3.dp,
                    color = if (isAligned) Color(0xFF22C55E) else Color(0xFF2D3642),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val radius = size.minDimension / 2f

                rotate(degrees = -compassState.trueHeadingDegrees, pivot = Offset(cx, cy)) {
                    for (deg in 0 until 360 step 10) {
                        val rad = Math.toRadians((deg - 90).toDouble())
                        val major = deg % 90 == 0
                        val inner = radius - if (major) 18.dp.toPx() else 8.dp.toPx()
                        drawLine(
                            color = if (deg == 0) Color(0xFFEF4444) else Color(0xFF64748B),
                            start = Offset(cx + (inner * cos(rad)).toFloat(), cy + (inner * sin(rad)).toFloat()),
                            end = Offset(cx + (radius * cos(rad)).toFloat(), cy + (radius * sin(rad)).toFloat()),
                            strokeWidth = if (major) 3f else 1.5f
                        )
                    }
                }

                rotate(degrees = relativeQibla, pivot = Offset(cx, cy)) {
                    val arrowColor = if (isAligned) Color(0xFF22C55E) else Color.White
                    val path = Path().apply {
                        moveTo(cx, cy - radius * 0.78f)
                        lineTo(cx - 14.dp.toPx(), cy + 12.dp.toPx())
                        lineTo(cx, cy)
                        lineTo(cx + 14.dp.toPx(), cy + 12.dp.toPx())
                        close()
                    }
                    drawPath(path = path, color = arrowColor)
                }

                drawCircle(
                    color = Color(0xFF38BDF8),
                    radius = 7.dp.toPx(),
                    center = Offset(cx, cy)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = if (!compassState.hasCompassSensor) {
                "لا يتوفر حساس بوصلة مغناطيسية في هذا الجهاز"
            } else if (isAligned) {
                "أنت متجه نحو القبلة الآن ✓"
            } else {
                "أدر الهاتف أفقياً حتى يتجه السهم للأعلى"
            },
            color = if (isAligned) Color(0xFF22C55E) else Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "اتجاه الهاتف الحالي: ${compassState.trueHeadingDegrees.toInt()}°",
            color = Color(0xFF94A3B8),
            fontSize = 13.sp,
            fontFamily = FontFamily.Monospace
        )

        if (compassState.accuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "تنبيه: حرّك الهاتف على شكل رقم 8 لمعايرة البوصلة",
                color = Color(0xFFFACC15),
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
