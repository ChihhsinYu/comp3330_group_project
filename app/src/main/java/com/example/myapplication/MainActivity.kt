package com.example.myapplication

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.myapplication.auth.DemographicFragment
import com.example.myapplication.auth.LoginFragment
import com.example.myapplication.auth.SignUpFragment
import com.example.myapplication.auth.UserProfileStore
import com.example.myapplication.auth.WelcomeAuthFragment
import com.example.myapplication.util.LocaleHelper
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(
            LocaleHelper.setLocale(newBase, LocaleHelper.getLanguage(newBase))
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Check runtime permissions and show bilingual explanation first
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
            showBilingualPermissionPrePrompt(missingPermissions.toTypedArray())
        }

        // Apply system window insets for top title bar & make NAV EASE title return to HomeFragment
        val topTitleBar = findViewById<View>(R.id.top_title_bar)
        if (topTitleBar != null) {
            ViewCompat.setOnApplyWindowInsetsListener(topTitleBar) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
                insets
            }
            wireAppTitleHomeClick(topTitleBar)
        }

        // Apply system window insets for bottom bar
        val bottomBar = findViewById<View>(R.id.accessibility_bottom_bar)
        if (bottomBar != null) {
            ViewCompat.setOnApplyWindowInsetsListener(bottomBar) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(v.paddingLeft, v.paddingTop, v.paddingRight, systemBars.bottom)
                insets
            }
        }

        // Fresh start: skip straight to the home hub for returning/guest users,
        // otherwise show the login / sign up / guest choice first.
        if (savedInstanceState == null) {
            val hasOnboarded = UserProfileStore(this).isOnboardingComplete()
            val isSignedIn = FirebaseAuth.getInstance().currentUser != null
            loadFragment(if (hasOnboarded || isSignedIn) HomeFragment() else WelcomeAuthFragment())
        }

        // Bottom Navigation Listeners
        findViewById<Button>(R.id.btn_nav_map)?.setOnClickListener {
            loadFragment(MapNavigationFragment())
        }

        findViewById<Button>(R.id.btn_nav_obstacle)?.setOnClickListener {
            loadFragment(ObstacleReportFragment())
        }

        findViewById<Button>(R.id.btn_nav_sos)?.setOnClickListener {
            loadFragment(SosFragment())
        }

        // Top Language Button Listener -> Displays language selection dialog
        findViewById<Button>(R.id.btn_setting)?.setOnClickListener {
            showLanguageDialog()
        }

        // Top Settings Button Listener -> Opens alert mode (voice/vibration/both) settings
        findViewById<Button>(R.id.btn_open_settings)?.setOnClickListener {
            loadFragment(SettingsFragment())
        }
    }

    /**
     * Finds the "NAV EASE" title TextView inside [topTitleBar] (excluding Buttons like Language)
     * and navigates back to [HomeFragment] when tapped.
     */
    private fun wireAppTitleHomeClick(root: View) {
        if (root is TextView && root !is Button) {
            root.isClickable = true
            root.isFocusable = true
            root.setOnClickListener {
                loadFragment(HomeFragment())
            }
        } else if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                wireAppTitleHomeClick(root.getChildAt(i))
            }
        }
    }

    private fun showBilingualPermissionPrePrompt(permissionsToRequest: Array<String>) {
        val title = "Permissions Needed / 所需權限"
        val message = """
            ${getString(R.string.perm_camera_title)}
            ${getString(R.string.perm_camera_desc)}

            ────────────────────

            ${getString(R.string.perm_location_title)}
            ${getString(R.string.perm_location_desc)}

            ────────────────────

            ${getString(R.string.perm_notif_title)}
            ${getString(R.string.perm_notif_desc)}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton(getString(R.string.perm_continue_btn)) { dialog, _ ->
                dialog.dismiss()
                ActivityCompat.requestPermissions(this, permissionsToRequest, 101)
            }
            .show()
    }

    private fun showLanguageDialog() {
        val languages = arrayOf("English", "廣東話 (Cantonese)")
        val currentLang = LocaleHelper.getLanguage(this)
        val checkedItem = if (currentLang == "zh") 1 else 0

        AlertDialog.Builder(this)
            .setTitle(if (currentLang == "zh") "選擇語言 / Select Language" else "Select Language / 選擇語言")
            .setSingleChoiceItems(languages, checkedItem) { dialog, which ->
                val selectedLang = if (which == 1) "zh" else "en"
                if (selectedLang != currentLang) {
                    LocaleHelper.setLocale(this, selectedLang)
                    dialog.dismiss()
                    recreate()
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

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
        setChromeVisible(fragment !is WelcomeAuthFragment && fragment !is LoginFragment &&
            fragment !is SignUpFragment && fragment !is DemographicFragment)
    }

    /** Hides the top title bar and bottom nav bar during the login/sign-up/demographic flow
     *  so those screens can't be bypassed by tapping MAP/OBSTACLE/SOS underneath them. */
    private fun setChromeVisible(visible: Boolean) {
        val visibility = if (visible) View.VISIBLE else View.GONE
        findViewById<View>(R.id.top_title_bar)?.visibility = visibility
        findViewById<View>(R.id.top_bar_border)?.visibility = visibility
        findViewById<View>(R.id.accessibility_bottom_bar)?.visibility = visibility
    }

    /** Lets auth-flow fragments (login/sign up/demographic) move to the next screen. */
    fun navigateTo(fragment: Fragment) = loadFragment(fragment)
}
