package com.example.data.local

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import com.example.data.model.ApVillages
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.roundToInt

data class LiveLocationResult(
    val latitude: Double,
    val longitude: Double,
    val placeName: String,
    val placeNameTe: String = "తిరుపతి",
    val district: String,
    val isFallbackDefault: Boolean = false
)

object LocationHelper {

    private const val RECENT_CACHE_MAX_AGE_MS = 10 * 60 * 1000L // 10 minutes
    private const val FRESH_FIX_TIMEOUT_MS = 6000L

    fun tirupatiFallback(): LiveLocationResult {
        val tirupati = ApVillages.defaultVillage
        return LiveLocationResult(
            latitude = tirupati.latitude,
            longitude = tirupati.longitude,
            placeName = tirupati.nameEn,
            placeNameTe = tirupati.nameTe,
            district = "${tirupati.district}, Andhra Pradesh",
            isFallbackDefault = true
        )
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): Result<LiveLocationResult> {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return Result.success(tirupatiFallback())

        val hasGps = runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val hasNet = runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)

        if (!hasGps && !hasNet) {
            return Result.success(tirupatiFallback())
        }

        val lastKnownBest = getBestLastKnownLocation(manager)
        val now = System.currentTimeMillis()
        val usableRecent = lastKnownBest?.takeIf { (now - it.time) in 0..RECENT_CACHE_MAX_AGE_MS }

        val resolvedLocation = usableRecent ?: requestFreshLocation(manager, hasGps, hasNet) ?: lastKnownBest

        // If GPS fails or returns coordinates outside Andhra Pradesh, default safely to Tirupati, AP
        if (resolvedLocation == null ||
            !ApVillages.isInsideAndhraPradesh(resolvedLocation.latitude, resolvedLocation.longitude)
        ) {
            return Result.success(tirupatiFallback())
        }

        val nearestAp = ApVillages.findNearestVillage(resolvedLocation.latitude, resolvedLocation.longitude)
        val geocodedPlace = reverseGeocodeApLocality(context, resolvedLocation.latitude, resolvedLocation.longitude)

        val placeEn = geocodedPlace ?: nearestAp.nameEn
        val districtLabel = "${nearestAp.district}, Andhra Pradesh"

        return Result.success(
            LiveLocationResult(
                latitude = resolvedLocation.latitude,
                longitude = resolvedLocation.longitude,
                placeName = placeEn,
                placeNameTe = nearestAp.nameTe,
                district = districtLabel,
                isFallbackDefault = false
            )
        )
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(manager: LocationManager): Location? {
        val candidates = listOfNotNull(
            runCatching { manager.getLastKnownLocation(LocationManager.GPS_PROVIDER) }.getOrNull(),
            runCatching { manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) }.getOrNull(),
            runCatching { manager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER) }.getOrNull()
        )
        return candidates.maxByOrNull { it.time }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestFreshLocation(
        manager: LocationManager,
        hasGps: Boolean,
        hasNet: Boolean
    ): Location? = withTimeoutOrNull(FRESH_FIX_TIMEOUT_MS) {
        suspendCancellableCoroutine { cont ->
            val providers = buildList {
                if (hasNet) add(LocationManager.NETWORK_PROVIDER)
                if (hasGps) add(LocationManager.GPS_PROVIDER)
            }
            val listeners = mutableListOf<LocationListener>()

            val cleanup = {
                listeners.forEach { listener ->
                    runCatching { manager.removeUpdates(listener) }
                }
            }

            providers.forEach { provider ->
                val listener = object : LocationListener {
                    override fun onLocationChanged(loc: Location) {
                        cleanup()
                        if (cont.isActive) cont.resume(loc)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }
                listeners.add(listener)
                runCatching {
                    manager.requestLocationUpdates(
                        provider,
                        0L,
                        0f,
                        listener,
                        Looper.getMainLooper()
                    )
                }
            }

            cont.invokeOnCancellation { cleanup() }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocodeApLocality(
        context: Context,
        lat: Double,
        lon: Double
    ): String? = withContext(Dispatchers.IO) {
        try {
            if (!Geocoder.isPresent() || !ApVillages.isInsideAndhraPradesh(lat, lon)) {
                return@withContext null
            }
            val geocoder = Geocoder(context, Locale.forLanguageTag("en-IN"))
            val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(lat, lon, 1) { list ->
                        if (cont.isActive) cont.resume(list)
                    }
                }
            } else {
                geocoder.getFromLocation(lat, lon, 1).orEmpty()
            }
            val addr = addresses.firstOrNull() ?: return@withContext null
            val countryCode = addr.countryCode.orEmpty()
            val adminArea = addr.adminArea.orEmpty()
            if (countryCode.isNotEmpty() && !countryCode.equals("IN", ignoreCase = true)) {
                return@withContext null
            }
            if (adminArea.isNotEmpty() && !adminArea.contains("Andhra", ignoreCase = true)) {
                return@withContext null
            }
            addr.locality ?: addr.subLocality
        } catch (_: Exception) {
            null
        }
    }

    fun calculateDistanceKm(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        return try {
            val result = FloatArray(1)
            Location.distanceBetween(lat1, lon1, lat2, lon2, result)
            ((result[0] / 100.0).roundToInt()) / 10.0
        } catch (_: Exception) {
            ApVillages.distanceKm(lat1, lon1, lat2, lon2)
        }
    }
}
