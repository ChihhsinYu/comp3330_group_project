package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.auth.LoginFragment
import com.example.myapplication.auth.PreferencesFragment
import com.example.myapplication.util.AccessibilityPrefs
import com.example.myapplication.voice.SettingsScreen
import com.example.myapplication.voice.SettingsViewModel
import com.example.myapplication.voice.SettingsViewModelFactory
import com.example.myapplication.voice.SosTheme
import com.google.firebase.auth.FirebaseAuth

class SettingsFragment : Fragment() {

    private val viewModel: SettingsViewModel by lazy {
        ViewModelProvider(this, SettingsViewModelFactory(requireContext()))[SettingsViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                LaunchedEffect(Unit) {
                    AccessibilityPrefs.init(requireContext())
                }

                val alertMode by viewModel.alertMode.collectAsState()
                val ttsEnabled by AccessibilityPrefs.ttsEnabledFlow.collectAsState()
                val ttsRate by AccessibilityPrefs.ttsRateFlow.collectAsState()
                val fontScale by AccessibilityPrefs.fontScaleFlow.collectAsState()

                SosTheme {
                    SettingsScreen(
                        alertMode = alertMode,
                        onAlertModeSelected = { viewModel.onAlertModeSelected(it) },
                        ttsEnabled = ttsEnabled,
                        onTtsEnabledChanged = { AccessibilityPrefs.setTtsEnabled(requireContext(), it) },
                        ttsRate = ttsRate,
                        onTtsRateSelected = { AccessibilityPrefs.setTtsRate(requireContext(), it) },
                        fontScale = fontScale,
                        onFontScaleSelected = { AccessibilityPrefs.setFontScale(requireContext(), it) },
                        userEmail = FirebaseAuth.getInstance().currentUser?.email,
                        onEditPreferencesClick = {
                            (activity as? MainActivity)?.navigateTo(PreferencesFragment.newInstance(isEditMode = true))
                        },
                        onLogOutClick = {
                            FirebaseAuth.getInstance().signOut()
                            (activity as? MainActivity)?.navigateTo(HomeFragment())
                        },
                        onLogInClick = {
                            (activity as? MainActivity)?.navigateTo(LoginFragment())
                        }
                    )
                }
            }
        }
    }
}
