package com.example.myapplication.voice

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import android.provider.Telephony
import androidx.core.content.FileProvider
import com.example.myapplication.util.GeoPoint
import com.example.myapplication.util.LocaleHelper
import java.io.File
import java.io.FileOutputStream

/**
 * Builds a pre-filled MMS intent to a saved emergency contact, containing a
 * Google Maps link and an SOS location card image so Google Messages opens in
 * full MMS mode (allowing additional photo, video, and voice attachments).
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

        // Attach either the caller's URI or an auto-generated SOS GPS card image
        // so Messages opens the thread as MMS instead of plain SMS-only mode
        val mediaUri = attachmentUri ?: createSosLocationCardUri(context, location, isCantonese)

        val intent = Intent(Intent.ACTION_SEND).apply {
            putExtra("address", cleanNumber)
            putExtra("sms_body", body)
            putExtra(Intent.EXTRA_TEXT, body)

            if (mediaUri != null) {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, mediaUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
                type = "text/plain"
            }

            val defaultSmsPackage = Telephony.Sms.getDefaultSmsPackage(context)
            if (!defaultSmsPackage.isNullOrBlank()) {
                setPackage(defaultSmsPackage)
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = Intent(intent).apply { setPackage(null) }
            context.startActivity(
                Intent.createChooser(fallback, null).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
    }

    private fun createSosLocationCardUri(
        context: Context,
        location: GeoPoint,
        isCantonese: Boolean
    ): Uri? {
        return try {
            val bitmap = Bitmap.createBitmap(800, 420, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.parseColor("#B71C1C"))

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 54f
                isFakeBoldText = true
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 36f
            }

            val header = if (isCantonese) "NAV EASE 緊急求助 (SOS)" else "NAV EASE EMERGENCY SOS"
            val coords = "GPS: %.5f, %.5f".format(location.latitude, location.longitude)
            val sub = if (isCantonese) "請立即查看地圖位置並聯絡我" else "Please check my location & contact me"

            canvas.drawText(header, 48f, 110f, titlePaint)
            canvas.drawText(coords, 48f, 210f, bodyPaint)
            canvas.drawText(sub, 48f, 290f, bodyPaint)

            val file = File(context.cacheDir, "sos_location_card.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            bitmap.recycle()

            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (_: Exception) {
            null
        }
    }
}
