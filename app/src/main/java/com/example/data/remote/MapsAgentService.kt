package com.example.data.remote

import com.example.BuildConfig
import com.example.data.model.ApVillage
import com.example.data.model.ApVillages
import com.example.data.model.MapsAgentQueryIntent
import com.example.data.model.MapsPlaceResult
import com.example.data.model.MapsRouteResult
import com.example.data.model.RouteStep
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Pulls real-time places, routes, and turn-by-turn driving directions centered on
 * Andhra Pradesh, India (Tirupati default).
 *
 * Uses Google Places API (New) and Google Routes API whenever BuildConfig.GOOGLE_MAPS_API_KEY
 * is supplied via the AI Studio Secrets panel. When no key is configured, falls back seamlessly
 * to live keyless OpenStreetMap Nominatim (places) + OSRM (real road routes & steps).
 */
class MapsAgentService(
    private val googleMapsApiKey: String = BuildConfig.GOOGLE_MAPS_API_KEY
) {
    val hasGoogleMapsKey: Boolean
        get() = googleMapsApiKey.isNotBlank() &&
            googleMapsApiKey != "YOUR_GOOGLE_MAPS_API_KEY" &&
            !googleMapsApiKey.startsWith("MY_")

    val activeSourceLabel: String
        get() = if (hasGoogleMapsKey) {
            "Google Maps API (Live)"
        } else {
            "Live OpenStreetMap + OSRM"
        }

    companion object {
        private const val GOOGLE_PLACES_URL = "https://places.googleapis.com/v1/places:searchText"
        private const val GOOGLE_ROUTES_URL = "https://routes.googleapis.com/directions/v2:computeRoutes"
        private const val NOMINATIM_URL = "https://nominatim.openstreetmap.org/search"
        private const val OSRM_ROUTE_URL = "https://router.project-osrm.org/route/v1/driving"
        private const val CONNECT_TIMEOUT_MS = 10_000
        private const val READ_TIMEOUT_MS = 12_000
        private const val USER_AGENT = "RaithuSevaAP/1.0 (Andhra Pradesh Farmer App)"

        private val teluguPlaceMap = listOf(
            "తిరుపతి" to "Tirupati",
            "చంద్రగిరి" to "Chandragiri",
            "రేణిగుంట" to "Renigunta",
            "పుత్తూరు" to "Puttur",
            "శ్రీకాళహస్తి" to "Srikalahasti",
            "పాకాల" to "Pakala",
            "చిత్తూరు" to "Chittoor",
            "నెల్లూరు" to "Nellore",
            "గూడూరు" to "Gudur",
            "ఎరువుల షాపు" to "fertilizer shop",
            "ఎరువులు" to "fertilizer shop",
            "విత్తనాలు" to "seed shop",
            "రైతు భరోసా" to "agriculture office",
            "వ్యవసాయ కార్యాలయం" to "agriculture office",
            "ట్రాక్టర్ సర్వీస్" to "tractor service",
            "ట్రాక్టర్" to "tractor dealer",
            "పెట్రోల్" to "petrol pump",
            "ఆసుపత్రి" to "hospital",
            "మార్కెట్" to "market yard"
        )

        fun normalizeTeluguTerms(raw: String): String {
            var result = raw.trim()
            teluguPlaceMap.forEach { (te, en) ->
                if (result.contains(te)) {
                    result = result.replace(te, " $en ")
                }
            }
            return result.replace(Regex("\\s+"), " ").trim()
        }

        fun parseQuery(rawInput: String, defaultVillageName: String): MapsAgentQueryIntent {
            val normalized = normalizeTeluguTerms(rawInput)
            val lower = normalized.lowercase()

            // Pattern 1: Telugu "X నుండి Y వరకు" or "X నుండి Y దారి"
            val teFromTo = Regex("(.+?)\\s*నుండి\\s*(.+?)(?:\\s*వరకు|\\s*దారి|\\s*రూట్|$)").find(normalized)
            if (teFromTo != null) {
                val origin = teFromTo.groupValues[1].replace(Regex("(?i)(route|directions|way)"), "").trim()
                val dest = teFromTo.groupValues[2].trim()
                if (dest.isNotBlank()) {
                    return MapsAgentQueryIntent.Directions(
                        originText = origin.ifBlank { null },
                        destinationText = dest
                    )
                }
            }

            // Pattern 2: English "from X to Y" or "route X to Y" or "directions from X to Y"
            val enFromTo = Regex("(?i)(?:route|directions?|way|distance)?\\s*(?:from\\s+)?([a-z0-9 ,.-]+?)\\s+to\\s+([a-z0-9 ,.-]+)").find(normalized)
            if (enFromTo != null && (lower.contains("from ") || lower.contains("route") || lower.contains("direction") || lower.contains("distance") || lower.contains("way"))) {
                val originRaw = enFromTo.groupValues[1]
                    .replace(Regex("(?i)^(show|find|get|give me|pull|check)\\s+"), "")
                    .replace(Regex("(?i)^(route|directions?|way|distance)\\s+"), "")
                    .trim()
                val destRaw = enFromTo.groupValues[2].trim()
                if (destRaw.isNotBlank()) {
                    return MapsAgentQueryIntent.Directions(
                        originText = originRaw.ifBlank { null },
                        destinationText = destRaw
                    )
                }
            }

            // Pattern 3: Single-destination directions ("directions to X", "route to X", "how to reach X")
            val destOnly = Regex("(?i)(?:directions?|route|way|navigate|how to reach|దారి|రూట్)\\s*(?:to|for|కి|కు)?\\s+(.+)").find(normalized)
            if (destOnly != null) {
                val dest = destOnly.groupValues[1].trim()
                if (dest.isNotBlank()) {
                    return MapsAgentQueryIntent.Directions(
                        originText = null,
                        destinationText = dest
                    )
                }
            }

            // Default: Places Search near farmer's selected AP village
            val cleanQuery = normalized
                .replace(Regex("(?i)^(find|search|show|nearest|nearby|where is)\\s+"), "")
                .trim()
                .ifBlank { normalized }
            return MapsAgentQueryIntent.PlacesSearch(
                query = cleanQuery,
                nearLabel = defaultVillageName
            )
        }
    }

    suspend fun searchPlaces(
        query: String,
        anchorVillage: ApVillage
    ): Result<List<MapsPlaceResult>> = withContext(Dispatchers.IO) {
        try {
            if (hasGoogleMapsKey) {
                val googleRes = searchGooglePlaces(query, anchorVillage)
                if (googleRes.isNotEmpty()) {
                    return@withContext Result.success(googleRes)
                }
            }
            val osmRes = searchNominatimPlaces(query, anchorVillage)
            Result.success(osmRes)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun computeDirections(
        originText: String?,
        destinationText: String,
        anchorVillage: ApVillage
    ): Result<MapsRouteResult> = withContext(Dispatchers.IO) {
        try {
            val originResolved = if (originText.isNullOrBlank()) {
                Triple(anchorVillage.nameEn, anchorVillage.latitude, anchorVillage.longitude)
            } else {
                resolvePlaceCoordinates(originText, anchorVillage)
                    ?: return@withContext Result.failure(
                        IllegalArgumentException("Could not find origin \"$originText\" in Andhra Pradesh.")
                    )
            }

            val destResolved = resolvePlaceCoordinates(destinationText, anchorVillage)
                ?: return@withContext Result.failure(
                    IllegalArgumentException("Could not find destination \"$destinationText\".")
                )

            if (hasGoogleMapsKey) {
                val googleRoute = computeGoogleRoute(originResolved, destResolved)
                if (googleRoute != null) {
                    return@withContext Result.success(googleRoute)
                }
            }

            val osrmRoute = computeOsrmRoute(originResolved, destResolved)
            Result.success(osrmRoute)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun searchGooglePlaces(
        query: String,
        anchor: ApVillage
    ): List<MapsPlaceResult> {
        val body = JSONObject().apply {
            put("textQuery", "$query near ${anchor.nameEn}, Andhra Pradesh, India")
            put("maxResultCount", 6)
            put("locationBias", JSONObject().apply {
                put("circle", JSONObject().apply {
                    put("center", JSONObject().apply {
                        put("latitude", anchor.latitude)
                        put("longitude", anchor.longitude)
                    })
                    put("radius", 30000.0)
                })
            })
        }

        val conn = (URL(GOOGLE_PLACES_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("X-Goog-Api-Key", googleMapsApiKey)
            setRequestProperty(
                "X-Goog-FieldMask",
                "places.displayName,places.formattedAddress,places.location,places.rating,places.primaryTypeDisplayName,places.currentOpeningHours.openNow"
            )
        }
        try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(body.toString()) }
            val code = conn.responseCode
            if (code !in 200..299) return emptyList()
            val responseText = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            val placesArr = JSONObject(responseText).optJSONArray("places") ?: JSONArray()
            val results = mutableListOf<MapsPlaceResult>()
            for (i in 0 until placesArr.length()) {
                val p = placesArr.getJSONObject(i)
                val loc = p.optJSONObject("location") ?: continue
                val lat = loc.optDouble("latitude")
                val lon = loc.optDouble("longitude")
                val name = p.optJSONObject("displayName")?.optString("text").orEmpty()
                if (name.isBlank()) continue
                val address = p.optString("formattedAddress", "Andhra Pradesh, India")
                val cat = p.optJSONObject("primaryTypeDisplayName")?.optString("text") ?: "Place"
                val rating = if (p.has("rating")) p.optDouble("rating") else null
                val openNow = p.optJSONObject("currentOpeningHours")?.let {
                    if (it.has("openNow")) it.optBoolean("openNow") else null
                }
                results.add(
                    MapsPlaceResult(
                        name = name,
                        address = address,
                        category = cat,
                        latitude = lat,
                        longitude = lon,
                        distanceKm = ApVillages.distanceKm(anchor.latitude, anchor.longitude, lat, lon),
                        rating = rating,
                        openNow = openNow,
                        sourceLabel = "Google Maps API (Live)"
                    )
                )
            }
            return results.sortedBy { it.distanceKm }
        } finally {
            conn.disconnect()
        }
    }

    private fun computeGoogleRoute(
        origin: Triple<String, Double, Double>,
        dest: Triple<String, Double, Double>
    ): MapsRouteResult? {
        val body = JSONObject().apply {
            put("origin", JSONObject().apply {
                put("location", JSONObject().apply {
                    put("latLng", JSONObject().apply {
                        put("latitude", origin.second)
                        put("longitude", origin.third)
                    })
                })
            })
            put("destination", JSONObject().apply {
                put("location", JSONObject().apply {
                    put("latLng", JSONObject().apply {
                        put("latitude", dest.second)
                        put("longitude", dest.third)
                    })
                })
            })
            put("travelMode", "DRIVE")
            put("routingPreference", "TRAFFIC_AWARE")
        }

        val conn = (URL(GOOGLE_ROUTES_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("X-Goog-Api-Key", googleMapsApiKey)
            setRequestProperty(
                "X-Goog-FieldMask",
                "routes.distanceMeters,routes.duration,routes.description,routes.legs.steps.navigationInstruction,routes.legs.steps.distanceMeters,routes.legs.steps.staticDuration"
            )
        }
        try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(body.toString()) }
            if (conn.responseCode !in 200..299) return null
            val responseText = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            val routes = JSONObject(responseText).optJSONArray("routes") ?: return null
            if (routes.length() == 0) return null
            val r = routes.getJSONObject(0)
            val distMeters = r.optDouble("distanceMeters", 0.0)
            val durStr = r.optString("duration", "0s").removeSuffix("s")
            val durSeconds = durStr.toDoubleOrNull() ?: 0.0
            val legs = r.optJSONArray("legs")
            val steps = mutableListOf<RouteStep>()
            if (legs != null && legs.length() > 0) {
                val stepsArr = legs.getJSONObject(0).optJSONArray("steps") ?: JSONArray()
                for (i in 0 until stepsArr.length().coerceAtMost(12)) {
                    val s = stepsArr.getJSONObject(i)
                    val instruction = s.optJSONObject("navigationInstruction")?.optString("instructions")
                        .orEmpty().ifBlank { "Continue on route" }
                    val sd = s.optDouble("distanceMeters", 0.0)
                    val st = s.optString("staticDuration", "0s").removeSuffix("s").toDoubleOrNull() ?: 0.0
                    steps.add(
                        RouteStep(
                            instruction = instruction,
                            distanceText = formatMeters(sd),
                            durationText = formatSeconds(st)
                        )
                    )
                }
            }
            return MapsRouteResult(
                originLabel = origin.first,
                destinationLabel = dest.first,
                originLat = origin.second,
                originLon = origin.third,
                destLat = dest.second,
                destLon = dest.third,
                distanceKm = ((distMeters / 100.0).roundToInt()) / 10.0,
                durationMinutes = (durSeconds / 60.0).roundToInt().coerceAtLeast(1),
                summary = r.optString("description").ifBlank { "Fastest traffic-aware road route" },
                steps = steps,
                sourceLabel = "Google Maps API (Live)"
            )
        } finally {
            conn.disconnect()
        }
    }

    private fun searchNominatimPlaces(
        query: String,
        anchor: ApVillage
    ): List<MapsPlaceResult> {
        val encoded = URLEncoder.encode("$query ${anchor.nameEn} Andhra Pradesh", "UTF-8")
        val viewbox = "${anchor.longitude - 0.35},${anchor.latitude + 0.35},${anchor.longitude + 0.35},${anchor.latitude - 0.35}"
        val url = "$NOMINATIM_URL?format=json&addressdetails=1&countrycodes=in&limit=6&viewbox=$viewbox&q=$encoded"
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("User-Agent", USER_AGENT)
        }
        try {
            if (conn.responseCode !in 200..299) {
                throw IllegalStateException("Places lookup failed (HTTP ${conn.responseCode})")
            }
            val text = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            val arr = JSONArray(text)
            val list = mutableListOf<MapsPlaceResult>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val lat = obj.optString("lat").toDoubleOrNull() ?: continue
                val lon = obj.optString("lon").toDoubleOrNull() ?: continue
                val rawName = obj.optString("name").ifBlank {
                    obj.optString("display_name").substringBefore(",")
                }
                val address = obj.optString("display_name", "Andhra Pradesh, India")
                val type = obj.optString("type").replace('_', ' ')
                    .replaceFirstChar { it.uppercase() }
                    .ifBlank { "Place" }
                list.add(
                    MapsPlaceResult(
                        name = rawName,
                        address = address,
                        category = type,
                        latitude = lat,
                        longitude = lon,
                        distanceKm = ApVillages.distanceKm(anchor.latitude, anchor.longitude, lat, lon),
                        sourceLabel = "OpenStreetMap (Live)"
                    )
                )
            }
            return list.sortedBy { it.distanceKm }
        } finally {
            conn.disconnect()
        }
    }

    private fun resolvePlaceCoordinates(
        placeQuery: String,
        anchor: ApVillage
    ): Triple<String, Double, Double>? {
        val clean = normalizeTeluguTerms(placeQuery)
        // 1. Exact/substring match in curated Andhra Pradesh towns for instant speed & accuracy
        val localMatch = ApVillages.list.firstOrNull {
            it.nameEn.equals(clean, ignoreCase = true) ||
                clean.contains(it.nameEn, ignoreCase = true)
        }
        if (localMatch != null) {
            return Triple(localMatch.nameEn, localMatch.latitude, localMatch.longitude)
        }
        // 2. Live Nominatim geocode strictly within India
        val encoded = URLEncoder.encode("$clean, Andhra Pradesh, India", "UTF-8")
        val url = "$NOMINATIM_URL?format=json&countrycodes=in&limit=1&q=$encoded"
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("User-Agent", USER_AGENT)
        }
        try {
            if (conn.responseCode !in 200..299) return null
            val arr = JSONArray(BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() })
            if (arr.length() == 0) return null
            val obj = arr.getJSONObject(0)
            val lat = obj.optString("lat").toDoubleOrNull() ?: return null
            val lon = obj.optString("lon").toDoubleOrNull() ?: return null
            val label = obj.optString("name").ifBlank { clean }
            return Triple(label, lat, lon)
        } finally {
            conn.disconnect()
        }
    }

    private fun computeOsrmRoute(
        origin: Triple<String, Double, Double>,
        dest: Triple<String, Double, Double>
    ): MapsRouteResult {
        val url = "$OSRM_ROUTE_URL/${origin.third},${origin.second};${dest.third},${dest.second}?overview=false&steps=true"
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("User-Agent", USER_AGENT)
        }
        try {
            if (conn.responseCode !in 200..299) {
                throw IllegalStateException("Routing service unavailable (HTTP ${conn.responseCode})")
            }
            val root = JSONObject(BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() })
            val routes = root.optJSONArray("routes")
            if (routes == null || routes.length() == 0) {
                throw IllegalStateException("No driving route found between ${origin.first} and ${dest.first}.")
            }
            val r = routes.getJSONObject(0)
            val distMeters = r.optDouble("distance", 0.0)
            val durSeconds = r.optDouble("duration", 0.0)
            val steps = mutableListOf<RouteStep>()
            val legs = r.optJSONArray("legs")
            if (legs != null && legs.length() > 0) {
                val stepsArr = legs.getJSONObject(0).optJSONArray("steps") ?: JSONArray()
                for (i in 0 until stepsArr.length().coerceAtMost(12)) {
                    val s = stepsArr.getJSONObject(i)
                    val maneuver = s.optJSONObject("maneuver")
                    val type = maneuver?.optString("type").orEmpty().replaceFirstChar { it.uppercase() }
                    val modifier = maneuver?.optString("modifier").orEmpty()
                    val roadName = s.optString("name").ifBlank { "road" }
                    val instruction = buildString {
                        if (type.equals("Arrive", ignoreCase = true)) {
                            append("Arrive at ${dest.first}")
                        } else if (type.equals("Depart", ignoreCase = true)) {
                            append("Head $modifier on $roadName".replace("  ", " "))
                        } else {
                            append("$type $modifier onto $roadName".replace("  ", " ").trim())
                        }
                    }
                    steps.add(
                        RouteStep(
                            instruction = instruction,
                            distanceText = formatMeters(s.optDouble("distance", 0.0)),
                            durationText = formatSeconds(s.optDouble("duration", 0.0))
                        )
                    )
                }
            }
            val summary = legs?.optJSONObject(0)?.optString("summary")
                ?.takeIf { it.isNotBlank() }?.let { "Via $it" }
                ?: "Fastest road route"
            return MapsRouteResult(
                originLabel = origin.first,
                destinationLabel = dest.first,
                originLat = origin.second,
                originLon = origin.third,
                destLat = dest.second,
                destLon = dest.third,
                distanceKm = ((distMeters / 100.0).roundToInt()) / 10.0,
                durationMinutes = (durSeconds / 60.0).roundToInt().coerceAtLeast(1),
                summary = summary,
                steps = steps,
                sourceLabel = "OpenStreetMap + OSRM (Live)"
            )
        } finally {
            conn.disconnect()
        }
    }

    private fun formatMeters(meters: Double): String = if (meters >= 1000.0) {
        val km = ((meters / 100.0).roundToInt()) / 10.0
        "$km km"
    } else {
        "${meters.roundToInt()} m"
    }

    private fun formatSeconds(seconds: Double): String {
        val mins = (seconds / 60.0).roundToInt()
        return if (mins <= 0) "<1 min" else "$mins min"
    }
}
