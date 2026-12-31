package com.example.data.remote

import com.example.data.model.ApVillage
import com.example.data.model.LocalWeather
import com.example.data.model.RainAlertLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WeatherService {

    /**
     * Fetches real-time current temperature, humidity, wind, precipitation, and
     * next-6-hour rain probability for an Andhra Pradesh village using Open-Meteo
     * (free public weather API, no API key required).
     */
    suspend fun fetchVillageWeather(village: ApVillage): Result<LocalWeather> =
        fetchWeatherByCoordinates(
            latitude = village.latitude,
            longitude = village.longitude,
            displayVillage = village
        )

    suspend fun fetchWeatherByCoordinates(
        latitude: Double,
        longitude: Double,
        displayVillage: ApVillage
    ): Result<LocalWeather> = withContext(Dispatchers.IO) {
        val insideAp = com.example.data.model.ApVillages.isInsideAndhraPradesh(latitude, longitude)
        val safeVillage = if (insideAp) displayVillage else com.example.data.model.ApVillages.defaultVillage
        val safeLat = if (insideAp) latitude else com.example.data.model.ApVillages.defaultVillage.latitude
        val safeLon = if (insideAp) longitude else com.example.data.model.ApVillages.defaultVillage.longitude

        val urlStr =
            "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$safeLat&longitude=$safeLon" +
                "&current=temperature_2m,relative_humidity_2m,precipitation,weather_code,wind_speed_10m" +
                "&hourly=precipitation_probability" +
                "&forecast_days=1" +
                "&timezone=Asia%2FKolkata"

        var connection: HttpURLConnection? = null
        try {
            connection = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/json")
            }

            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                return@withContext Result.failure(Exception("HTTP $code"))
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val current = json.getJSONObject("current")

            val tempC = current.optDouble("temperature_2m", 0.0)
            val humidity = current.optInt("relative_humidity_2m", 0)
            val precipitation = current.optDouble("precipitation", 0.0)
            val weatherCode = current.optInt("weather_code", 0)
            val windSpeed = current.optDouble("wind_speed_10m", 0.0)

            val istZone = java.util.TimeZone.getTimeZone("Asia/Kolkata")
            // Look at peak rain probability across the next 6 hours from current IST hour
            var maxRainProb = 0
            val hourly = json.optJSONObject("hourly")
            val probs = hourly?.optJSONArray("precipitation_probability")
            if (probs != null && probs.length() > 0) {
                val hourFmt = SimpleDateFormat("HH", Locale.US).apply { timeZone = istZone }
                val currentHour = hourFmt.format(Date()).toIntOrNull() ?: 0
                val endIndex = (currentHour + 6).coerceAtMost(probs.length() - 1)
                for (i in currentHour..endIndex) {
                    val p = probs.optInt(i, 0)
                    if (p > maxRainProb) maxRainProb = p
                }
            }

            val (conditionEn, conditionTe) = mapWeatherCode(weatherCode)
            val (alertLevel, alertEn, alertTe) = buildRainAlert(weatherCode, precipitation, maxRainProb)
            val updatedAt = SimpleDateFormat("h:mm a", Locale.getDefault())
                .apply { timeZone = istZone }
                .format(Date()) + " IST"

            Result.success(
                LocalWeather(
                    village = safeVillage,
                    temperatureC = tempC,
                    humidityPercent = humidity,
                    windSpeedKmh = windSpeed,
                    weatherCode = weatherCode,
                    conditionEn = conditionEn,
                    conditionTe = conditionTe,
                    precipitationMm = precipitation,
                    rainProbabilityNext6h = maxRainProb,
                    rainAlertLevel = alertLevel,
                    rainAlertEn = alertEn,
                    rainAlertTe = alertTe,
                    updatedAtLabel = updatedAt
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    internal fun mapWeatherCode(code: Int): Pair<String, String> = when (code) {
        0 -> "Clear Sky" to "నిర్మలమైన ఆకాశం"
        1, 2 -> "Partly Cloudy" to "కొద్దిగా మేఘావృతం"
        3 -> "Cloudy" to "మేఘావృతం"
        45, 48 -> "Morning Fog" to "మంచు పొగ"
        51, 53, 55 -> "Light Drizzle" to "చిరుజల్లులు"
        61, 63 -> "Moderate Rain" to "వర్షం"
        65, 82 -> "Heavy Rain" to "భారీ వర్షం"
        80, 81 -> "Rain Showers" to "వర్షపు జల్లులు"
        95, 96, 99 -> "Thunderstorm" to "ఉరుములతో కూడిన వర్షం"
        else -> "Fair Weather" to "సాధారణ వాతావరణం"
    }

    internal fun buildRainAlert(
        weatherCode: Int,
        precipitationMm: Double,
        rainProbNext6h: Int
    ): Triple<RainAlertLevel, String, String> {
        val isStormOrHeavy = weatherCode in listOf(65, 82, 95, 96, 99) || precipitationMm >= 5.0 || rainProbNext6h >= 70
        val isLightRain = weatherCode in listOf(51, 53, 55, 61, 63, 80, 81) || precipitationMm > 0.0 || rainProbNext6h >= 35

        return when {
            isStormOrHeavy -> Triple(
                RainAlertLevel.HEAVY_RAIN,
                "Rain Alert ($rainProbNext6h% chance)! Avoid spraying pesticides today and protect harvested crops.",
                "వర్ష హెచ్చరిక ($rainProbNext6h% అవకాశం)! ఈరోజు మందు పిచికారీ చేయకండి, ధాన్యాన్ని కాపాడుకోండి."
            )
            isLightRain -> Triple(
                RainAlertLevel.LIGHT_RAIN,
                "Light Rain Possible ($rainProbNext6h% chance). Plan spraying & drying work carefully.",
                "చిరుజల్లులు పడే అవకాశం ఉంది ($rainProbNext6h%). పిచికారీ పనులు జాగ్రత్తగా ప్లాన్ చేయండి."
            )
            else -> Triple(
                RainAlertLevel.NONE,
                "No rain alert ($rainProbNext6h% chance). Good weather for spraying & field work.",
                "వర్ష సూచన లేదు ($rainProbNext6h% అవకాశం). పొలం పనులకు, పిచికారీకి అనుకూలం."
            )
        }
    }
}
