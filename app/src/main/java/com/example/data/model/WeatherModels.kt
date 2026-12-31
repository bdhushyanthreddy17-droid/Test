package com.example.data.model

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class ApVillage(
    val nameEn: String,
    val nameTe: String,
    val district: String,
    val latitude: Double,
    val longitude: Double
)

enum class RainAlertLevel {
    NONE,
    LIGHT_RAIN,
    HEAVY_RAIN
}

data class LocalWeather(
    val village: ApVillage,
    val temperatureC: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val weatherCode: Int,
    val conditionEn: String,
    val conditionTe: String,
    val precipitationMm: Double,
    val rainProbabilityNext6h: Int,
    val rainAlertLevel: RainAlertLevel,
    val rainAlertEn: String,
    val rainAlertTe: String,
    val updatedAtLabel: String
)

sealed class WeatherUiState {
    data object Loading : WeatherUiState()
    data class Success(val weather: LocalWeather) : WeatherUiState()
    data class Error(val village: ApVillage, val messageEn: String, val messageTe: String) : WeatherUiState()
}

object ApVillages {
    const val MIN_AP_LAT = 12.55
    const val MAX_AP_LAT = 19.25
    const val MIN_AP_LON = 76.65
    const val MAX_AP_LON = 84.95

    val list: List<ApVillage> = listOf(
        ApVillage("Tirupati", "తిరుపతి", "Tirupati", 13.6288, 79.4192),
        ApVillage("Chandragiri", "చంద్రగిరి", "Tirupati", 13.5844, 79.3186),
        ApVillage("Renigunta", "రేణిగుంట", "Tirupati", 13.6500, 79.5167),
        ApVillage("Puttur", "పుత్తూరు", "Tirupati", 13.4419, 79.5529),
        ApVillage("Srikalahasti", "శ్రీకాళహస్తి", "Tirupati", 13.7498, 79.6984),
        ApVillage("Pakala", "పాకాల", "Tirupati", 13.4525, 79.1157),
        ApVillage("Chittoor", "చిత్తూరు", "Chittoor", 13.2172, 79.1003),
        ApVillage("Gudur", "గూడూరు", "Tirupati", 14.1463, 79.8504),
        ApVillage("Nellore", "నెల్లూరు", "Nellore", 14.4426, 79.9865),
        ApVillage("Kadapa", "కడప", "YSR Kadapa", 14.4673, 78.8242),
        ApVillage("Anantapur", "అనంతపురం", "Anantapur", 14.6819, 77.6006),
        ApVillage("Ongole", "ఒంగోలు", "Prakasam", 15.5057, 80.0499),
        ApVillage("Nandyal", "నంద్యాల", "Nandyal", 15.4777, 78.4836),
        ApVillage("Kurnool", "కర్నూలు", "Kurnool", 15.8281, 78.0373),
        ApVillage("Tenali", "తెనాలి", "Guntur", 16.2428, 80.6400),
        ApVillage("Guntur", "గుంటూరు", "Guntur", 16.3067, 80.4365),
        ApVillage("Mangalagiri", "మంగళగిరి", "Guntur", 16.4307, 80.5680),
        ApVillage("Vijayawada", "విజయవాడ", "NTR", 16.5062, 80.6480),
        ApVillage("Bhimavaram", "భీమవరం", "West Godavari", 16.5449, 81.5212),
        ApVillage("Eluru", "ఏలూరు", "Eluru", 16.7107, 81.0952),
        ApVillage("Rajahmundry", "రాజమండ్రి", "East Godavari", 17.0005, 81.8040),
        ApVillage("Kakinada", "కాకినాడ", "Kakinada", 16.9891, 82.2475),
        ApVillage("Visakhapatnam", "విశాఖపట్నం", "Visakhapatnam", 17.6868, 83.2185)
    )

    val defaultVillage: ApVillage = list.first() // Tirupati, Andhra Pradesh, India

    fun isInsideAndhraPradesh(lat: Double, lon: Double): Boolean {
        return lat in MIN_AP_LAT..MAX_AP_LAT && lon in MIN_AP_LON..MAX_AP_LON
    }

    fun findByName(name: String): ApVillage {
        val clean = name.trim()
        if (clean.isBlank()) return defaultVillage
        return list.firstOrNull {
            it.nameEn.equals(clean, ignoreCase = true) ||
                clean.contains(it.nameTe) ||
                it.district.equals(clean, ignoreCase = true)
        } ?: defaultVillage
    }

    /**
     * Resolves a farmer-typed village name strictly within Andhra Pradesh.
     * Matches known AP towns when available, or wraps the custom name with Tirupati coordinates
     * so weather always stays in Andhra Pradesh, India.
     */
    fun resolveManualVillage(typedName: String): ApVillage {
        val clean = typedName.trim()
        if (clean.isBlank()) return defaultVillage
        val matched = list.firstOrNull {
            it.nameEn.equals(clean, ignoreCase = true) ||
                clean.contains(it.nameEn, ignoreCase = true) ||
                clean.contains(it.nameTe)
        }
        return matched ?: ApVillage(
            nameEn = clean,
            nameTe = clean,
            district = "Tirupati, Andhra Pradesh",
            latitude = defaultVillage.latitude,
            longitude = defaultVillage.longitude
        )
    }

    fun findNearestVillage(lat: Double, lon: Double): ApVillage {
        if (!isInsideAndhraPradesh(lat, lon)) return defaultVillage
        return list.minByOrNull { village ->
            distanceKm(lat, lon, village.latitude, village.longitude)
        } ?: defaultVillage
    }

    private val blockedForeignTokens = listOf("ukiah", "mendocino", "california", "united states", "usa", "live gps")

    fun isBlockedForeignLocation(value: String): Boolean {
        val lower = value.trim().lowercase()
        return lower.isNotEmpty() && blockedForeignTokens.any { lower.contains(it) }
    }

    fun sanitizeVillageOrDefault(
        raw: String,
        fallback: String = "Tirupati, Andhra Pradesh"
    ): String {
        val clean = raw.trim()
        return if (clean.isBlank() || isBlockedForeignLocation(clean)) fallback else clean
    }

    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return ((r * c * 10.0).roundToInt()) / 10.0
    }
}
