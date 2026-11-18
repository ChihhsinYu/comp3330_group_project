package com.example.myapplication.voice

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.myapplication.util.GeoPoint

/**
 * Builds a pre-filled SMS intent to a saved emergency contact, containing a
 * Google Maps link to the user's last known location. The user still has to
 * tap send in their SMS app — this never sends a message on its own, and so
 * needs no SEND_SMS permission.
 */
object SosHelper {

    fun launchSosMessage(context: Context, contactPhoneNumber: String, location: GeoPoint) {
        val mapsLink = "https://maps.google.com/?q=${location.latitude},${location.longitude}"
        val body = "I need help. My last known location: $mapsLink"

        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$contactPhoneNumber")
            putExtra("sms_body", body)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }
}