package com.example.myapplication

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.myapplication.geofence.PoiGeofenceManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Request runtime permissions for location, camera, and notifications
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.CAMERA
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val missingPermissions = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missingPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missingPermissions.toTypedArray(), 101)
        } else {
            // Register indoor POI geofences
            PoiGeofenceManager(this).registerPois()
        }

        // 1. Handle top inset for the title bar
        val topTitleBar = findViewById<View>(R.id.top_title_bar)
        if (topTitleBar != null) {
            ViewCompat.setOnApplyWindowInsetsListener(topTitleBar) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
                insets
            }
        }

        // 2. Handle bottom inset for the bottom navigation bar
        val bottomBar = findViewById<View>(R.id.accessibility_bottom_bar)
        if (bottomBar != null) {
            ViewCompat.setOnApplyWindowInsetsListener(bottomBar) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(v.paddingLeft, v.paddingTop, v.paddingRight, systemBars.bottom)
                insets
            }
        }

        // Load default fragment or handle notification check-in navigation
        if (savedInstanceState == null) {
            val navigateTo = intent?.getStringExtra("EXTRA_NAVIGATE_TO")
            val poiName = intent?.getStringExtra("EXTRA_POI_NAME") ?: "Central MTR Station"
            if (navigateTo == "CHECK_IN") {
                loadFragment(CheckInFragment.newInstance(poiName))
            } else {
                // 修改處：App 打開時預設進入 HomeFragment (Welcome page)
                loadFragment(HomeFragment())
            }
        }

        // Navigation tab listeners matching activity_main.xml button IDs
        findViewById<Button>(R.id.btn_nav_map)?.setOnClickListener {
            loadFragment(MapNavigationFragment())
        }

        findViewById<Button>(R.id.btn_nav_obstacle)?.setOnClickListener {
            loadFragment(ObstacleReportFragment())
        }

        findViewById<Button>(R.id.btn_nav_sos)?.setOnClickListener {
            loadFragment(SosFragment())
        }

        // 頂部 Setting 按鈕點擊事件
        findViewById<Button>(R.id.btn_setting)?.setOnClickListener {
            // TODO: setting listener
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            PoiGeofenceManager(this).registerPois()
        }
    }

    // Helper method to replace fragments inside fragment_container
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}