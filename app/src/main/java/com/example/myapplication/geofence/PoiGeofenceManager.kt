package com.example.myapplication.geofence

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng

data class IndoorPoi(
    val id: String,
    val name: String,
    val latLng: LatLng,
    val radiusMeters: Float = 100f
)

class PoiGeofenceManager(private val context: Context) {

    private val geofencingClient: GeofencingClient = LocationServices.getGeofencingClient(context.applicationContext)

    private val geofencePendingIntent: PendingIntent by lazy {
        val intent = Intent(context, GeofenceBroadcastReceiver::class.java)
        PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
    }

    // Default Hong Kong POIs (e.g., Central Station, IFC Mall)
    val defaultPois = listOf(
        IndoorPoi("poi_central_mtr", "Central MTR Station", LatLng(22.2819, 114.1581)),
        IndoorPoi("poi_ifc_mall", "IFC Mall Hong Kong", LatLng(22.2850, 114.1600))
    )

    @SuppressLint("MissingPermission")
    fun registerPois(pois: List<IndoorPoi> = defaultPois) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) return

        val geofences: List<Geofence> = pois.map { poi ->
            Geofence.Builder()
                .setRequestId(poi.name)
                .setCircularRegion(poi.latLng.latitude, poi.latLng.longitude, poi.radiusMeters)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
                .setNotificationResponsiveness(10000)
                .build()
        }

        val request = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofences(geofences)
            .build()

        geofencingClient.addGeofences(request, geofencePendingIntent)
    }
}
