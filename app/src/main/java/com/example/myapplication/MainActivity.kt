package com.example.myapplication

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.myapplication.util.LocaleHelper
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    // Option 1: Sets locale directly using setLocale and getLanguage
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(
            LocaleHelper.setLocale(newBase, LocaleHelper.getLanguage(newBase))
        )
    }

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

        // Load default fragment on fresh start
        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }

        // Navigation tab listeners
        findViewById<Button>(R.id.btn_nav_map)?.setOnClickListener {
            loadFragment(MapNavigationFragment())
        }

        findViewById<Button>(R.id.btn_nav_obstacle)?.setOnClickListener {
            loadFragment(ObstacleReportFragment())
        }

        findViewById<Button>(R.id.btn_nav_sos)?.setOnClickListener {
            loadFragment(SosFragment())
        }

        // Top Settings Button Listener -> Displays language selection dialog
        findViewById<Button>(R.id.btn_setting)?.setOnClickListener {
            showLanguageDialog()
        }
    }

    // Displays high-contrast language picker for elderly testing
    private fun showLanguageDialog() {
        val languages = arrayOf("廣東話 (Cantonese)", "English")
        val currentLang = LocaleHelper.getLanguage(this)
        val checkedItem = if (currentLang == "zh") 0 else 1

        AlertDialog.Builder(this)
            .setTitle(if (currentLang == "zh") "選擇語言 / Language" else "Select Language")
            .setSingleChoiceItems(languages, checkedItem) { dialog, which ->
                val selectedLang = if (which == 0) "zh" else "en"
                if (selectedLang != currentLang) {
                    LocaleHelper.setLocale(this, selectedLang)
                    dialog.dismiss()
                    recreate() // Reload activity with updated language strings
                }
            }
            .setNegativeButton(if (currentLang == "zh") "取消" else "Cancel", null)
            .show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    // Helper method to replace fragments inside fragment_container
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
