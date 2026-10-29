package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // 1. Handle top inset for the title bar (avoid status bar overlapping)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.top_title_bar)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        // 2. Handle bottom inset for the bottom navigation bar (avoid gesture bar overlapping)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.accessibility_bottom_bar)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, v.paddingTop, v.paddingRight, systemBars.bottom)
            insets
        }

        // Load default fragment (Map) on initial launch
        if (savedInstanceState == null) {
            loadFragment(MapNavigationFragment())
        }

        // Navigation tab listeners matching activity_main.xml button IDs
        findViewById<Button>(R.id.btn_nav_map)?.setOnClickListener {
            loadFragment(MapNavigationFragment())
        }

        findViewById<Button>(R.id.btn_nav_obstacle)?.setOnClickListener {
            loadFragment(ObstacleReportFragment())
        }

        findViewById<Button>(R.id.btn_nav_sos)?.setOnClickListener {
            // Optional: Handle SOS action or load an SOS fragment if available
            // loadFragment(SosFragment())
        }
    }

    // Helper method to replace fragments inside fragment_container
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}