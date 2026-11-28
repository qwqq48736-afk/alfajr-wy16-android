package com.alfajr.wy16.data

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class OfflineCity(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val zoneId: String
)

object OfflineCities {
    val all: List<OfflineCity> = listOf(
        // اليمن
        OfflineCity("عمران، اليمن", 15.6621, 43.9341, "Asia/Aden"),
        OfflineCity("ذمار، اليمن", 14.5426, 44.4051, "Asia/Aden"),
        OfflineCity("صنعاء، اليمن", 15.3694, 44.1910, "Asia/Aden"),
        OfflineCity("عدن، اليمن", 12.7855, 45.0187, "Asia/Aden"),
        OfflineCity("تعز، اليمن", 13.5779, 44.0170, "Asia/Aden"),
        OfflineCity("إب، اليمن", 13.9667, 44.1833, "Asia/Aden"),
        OfflineCity("الحديدة، اليمن", 14.7978, 42.9545, "Asia/Aden"),
        OfflineCity("المكلا، حضرموت", 14.5425, 49.1242, "Asia/Aden"),
        OfflineCity("سيئون، حضرموت", 15.9432, 48.7873, "Asia/Aden"),
        OfflineCity("مأرب، اليمن", 15.4625, 45.3258, "Asia/Aden"),
        OfflineCity("صعدة، اليمن", 16.9402, 43.7639, "Asia/Aden"),
        OfflineCity("حجة، اليمن", 15.6917, 43.6028, "Asia/Aden"),
        OfflineCity("المحويت، اليمن", 15.4701, 43.5448, "Asia/Aden"),
        OfflineCity("البيضاء، اليمن", 13.9852, 45.5727, "Asia/Aden"),
        OfflineCity("الضالع، اليمن", 13.6957, 44.7314, "Asia/Aden"),
        OfflineCity("لحج، اليمن", 13.0567, 44.8819, "Asia/Aden"),
        OfflineCity("أبين (زنجبار)، اليمن", 13.1287, 45.3807, "Asia/Aden"),
        OfflineCity("شبوة (عتق)، اليمن", 14.5377, 46.8319, "Asia/Aden"),
        OfflineCity("المهرة (الغيضة)، اليمن", 16.2079, 52.1760, "Asia/Aden"),
        OfflineCity("ريمة، اليمن", 14.6820, 43.7140, "Asia/Aden"),
        OfflineCity("الجوف (الحزم)، اليمن", 16.1641, 44.7769, "Asia/Aden"),
        OfflineCity("سقطرى، اليمن", 12.6500, 54.0167, "Asia/Aden"),
        // مدن عربية وعالمية للتوقيت الثاني أو السفر
        OfflineCity("مكة المكرمة", 21.4225, 39.8262, "Asia/Riyadh"),
        OfflineCity("المدينة المنورة", 24.4672, 39.6112, "Asia/Riyadh"),
        OfflineCity("الرياض", 24.7136, 46.6753, "Asia/Riyadh"),
        OfflineCity("جدة", 21.4858, 39.1925, "Asia/Riyadh"),
        OfflineCity("القاهرة", 30.0444, 31.2357, "Africa/Cairo"),
        OfflineCity("دبي", 25.2048, 55.2708, "Asia/Dubai"),
        OfflineCity("الدوحة", 25.2854, 51.5310, "Asia/Qatar"),
        OfflineCity("الكويت", 29.3759, 47.9774, "Asia/Kuwait"),
        OfflineCity("مسقط", 23.5880, 58.3829, "Asia/Muscat"),
        OfflineCity("عمّان", 31.9454, 35.9284, "Asia/Amman"),
        OfflineCity("إسطنبول", 41.0082, 28.9784, "Europe/Istanbul"),
        OfflineCity("لندن", 51.5072, -0.1276, "Europe/London"),
        OfflineCity("نيويورك", 40.7128, -74.0060, "America/New_York"),
        OfflineCity("كوالالمبور", 3.1390, 101.6869, "Asia/Kuala_Lumpur")
    )

    fun findNearestCityName(lat: Double, lon: Double, maxDistanceKm: Double = 65.0): String? {
        var bestCity: OfflineCity? = null
        var bestDist = Double.MAX_VALUE
        for (city in all) {
            val d = haversineKm(lat, lon, city.latitude, city.longitude)
            if (d < bestDist) {
                bestDist = d
                bestCity = city
            }
        }
        return if (bestDist <= maxDistanceKm) bestCity?.name else null
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 2 * r * atan2(sqrt(a), sqrt(1 - a))
    }
}
