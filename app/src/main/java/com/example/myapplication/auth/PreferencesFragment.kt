package com.example.myapplication.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import com.example.myapplication.HomeFragment
import com.example.myapplication.MainActivity
import com.example.myapplication.SettingsFragment
import com.example.myapplication.voice.AlertMode
import com.example.myapplication.voice.AlertModeSettings
import com.example.myapplication.voice.SosTheme

/**
 * Shown once after Sign Up (onboarding) or any time from Settings (edit mode) to
 * pick accessibility preferences that drive the default alert mode.
 */
class PreferencesFragment : Fragment() {

    private val isEditMode: Boolean
        get() = requireArguments().getBoolean(ARG_EDIT_MODE)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val profileStore = UserProfileStore(requireContext())
        return ComposeView(requireContext()).apply {
            setContent {
                SosTheme {
                    PreferencesScreen(
                        initial = profileStore.getPreferences(),
                        isEditMode = isEditMode,
                        onSaveClick = { preferences ->
                            applyPreferences(preferences)
                            val destination = if (isEditMode) SettingsFragment() else HomeFragment()
                            (activity as? MainActivity)?.navigateTo(destination)
                        }
                    )
                }
            }
        }
    }

    /**
     * Picks a sensible default alert mode from the preferences so first-time users don't have
     * to find Settings themselves. They can still change it any time in Settings.
     */
    private fun applyPreferences(preferences: AccessibilityPreferences) {
        val context = requireContext()
        UserProfileStore(context).apply {
            setPreferences(preferences)
            setOnboardingComplete(true)
        }

        val defaultMode = when {
            preferences.visionImpaired && preferences.hearingImpaired -> AlertMode.BOTH
            preferences.visionImpaired -> AlertMode.VOICE_ONLY
            preferences.hearingImpaired -> AlertMode.VIBRATION_ONLY
            else -> AlertMode.BOTH
        }
        AlertModeSettings(context).setMode(defaultMode)
    }

    companion object {
        private const val ARG_EDIT_MODE = "edit_mode"

        fun newInstance(isEditMode: Boolean): PreferencesFragment = PreferencesFragment().apply {
            arguments = Bundle().apply { putBoolean(ARG_EDIT_MODE, isEditMode) }
        }
    }
}
