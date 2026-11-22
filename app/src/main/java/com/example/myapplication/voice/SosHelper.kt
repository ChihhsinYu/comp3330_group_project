package com.example.myapplication.voice

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Telephony
import com.example.myapplication.util.GeoPoint
import com.example.myapplication.util.LocaleHelper

/**
 * Builds a pre-filled MMS/SMS intent to a saved emergency contact, containing a
 * Google Maps link to the user's last known location. Uses [Intent.ACTION_SEND]
 * instead of `smsto:` so the Messages app allows photo, video, and voice attachments.
 */
object SosHelper {

    fun launchSosMessage(
        context: Context,
        contactPhoneNumber: String,
        location: GeoPoint,
        attachmentUri: Uri? = null
    ) {
        val cleanNumber = contactPhoneNumber.trim()
        val mapsLink = "https://maps.google.com/?q=${location.latitude},${location.longitude}"
        val isCantonese = LocaleHelper.getLanguage(context) == "zh"

        val body = if (isCantonese) {
            "我需要緊急協助！我的最後已知位置：$mapsLink"
        } else {
            "I need help. My last known location: $mapsLink"
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            putExtra("address", cleanNumber)
            putExtra("sms_body", body)
            putExtra(Intent.EXTRA_TEXT, body)

            if (attachmentUri != null) {
                type = "image/*"
                putExtra(Intent.EXTRA_STREAM, attachmentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
                // Allows Messages to open an MMS-capable thread where photos, videos,
                // and voice messages can be attached without "Attachment not supported"
                type = "text/plain"
            }

            // Open the default SMS/MMS app directly rather than an app chooser sheet
            val defaultSmsPackage = Telephony.Sms.getDefaultSmsPackage(context)
            if (!defaultSmsPackage.isNullOrBlank()) {
                setPackage(defaultSmsPackage)
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            // Fallback if the default SMS app rejects package-targeted ACTION_SEND
            val fallback = Intent(intent).apply { setPackage(null) }
            context.startActivity(
                Intent.createChooser(fallback, null).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
    }
}
