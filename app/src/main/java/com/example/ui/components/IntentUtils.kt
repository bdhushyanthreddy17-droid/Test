package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.net.URLEncoder

object IntentUtils {

    fun dialPhone(context: Context, rawPhone: String) {
        val clean = rawPhone.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Phone dialer unavailable • కాల్ చేయలేకపోయాము", Toast.LENGTH_SHORT).show()
        }
    }

    fun openWhatsApp(context: Context, rawPhone: String, message: String) {
        val digits = rawPhone.filter { it.isDigit() }
        val international = if (digits.length == 10) "91$digits" else digits
        val encoded = urlEncode(message)
        val uri = Uri.parse("https://wa.me/$international?text=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "WhatsApp not installed • వాట్సాప్ అందుబాటులో లేదు", Toast.LENGTH_SHORT).show()
        }
    }

    fun openGoogleMapsPlace(context: Context, lat: Double, lon: Double, label: String = "") {
        val query = if (label.isNotBlank()) "$lat,$lon" else "$lat,$lon"
        val uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${urlEncode(query)}")
        launchMapsIntent(context, uri)
    }

    fun openGoogleMapsDirections(
        context: Context,
        destinationQuery: String,
        originLat: Double? = null,
        originLon: Double? = null
    ) {
        val dest = urlEncode(destinationQuery)
        val originPart = if (originLat != null && originLon != null) {
            "&origin=${originLat},${originLon}"
        } else {
            ""
        }
        val uri = Uri.parse("https://www.google.com/maps/dir/?api=1$originPart&destination=$dest&travelmode=driving")
        launchMapsIntent(context, uri)
    }

    fun openGoogleMapsDirectionsCoords(
        context: Context,
        originLat: Double,
        originLon: Double,
        destLat: Double,
        destLon: Double
    ) {
        val uri = Uri.parse(
            "https://www.google.com/maps/dir/?api=1" +
                "&origin=$originLat,$originLon" +
                "&destination=$destLat,$destLon" +
                "&travelmode=driving"
        )
        launchMapsIntent(context, uri)
    }

    private fun launchMapsIntent(context: Context, uri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW, uri)
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Google Maps / Browser unavailable", Toast.LENGTH_SHORT).show()
        }
    }

    private fun urlEncode(value: String): String = try {
        URLEncoder.encode(value, "UTF-8")
    } catch (_: Exception) {
        ""
    }
}
