package com.example.myapplication

import android.app.Application
import androidx.preference.PreferenceManager
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.HiltAndroidApp
import org.osmdroid.config.Configuration

@HiltAndroidApp
class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // 1. Load osmdroid configuration (must run before any MapView)
        val ctx = applicationContext
        Configuration.getInstance().load(
            ctx,
            PreferenceManager.getDefaultSharedPreferences(ctx)
        )

        // 2. Set explicit unique User-Agent complying with OSM Tile Usage Policy
        Configuration.getInstance().userAgentValue = "NavEase/1.0 (tvesha@connect.hku.hk)"

        // 3. Firebase anonymous auth
        FirebaseApp.initializeApp(this)
        if (FirebaseApp.getApps(this).isNotEmpty()) {
            val auth = FirebaseAuth.getInstance()
            if (auth.currentUser == null) {
                auth.signInAnonymously()
            }
        }
    }
}