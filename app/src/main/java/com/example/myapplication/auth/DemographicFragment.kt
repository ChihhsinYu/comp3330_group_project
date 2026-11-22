package com.example.myapplication.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import com.example.myapplication.HomeFragment
import com.example.myapplication.MainActivity
import com.example.myapplication.voice.AlertMode
import com.example.myapplication.voice.AlertModeSettings
import com.example.myapplication.voice.SosTheme

class DemographicFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                SosTheme {
                    DemographicScreen(
                        onContinueClick = { demographic ->
                            applyDemographicDefaults(demographic)
                            (activity as? MainActivity)?.navigateTo(HomeFragment())
                        }
                    )
                }
            }
        }
    }

    /**
     * Picks a sensible default alert mode per demographic so first-time users don't have
     * to find Settings themselves. They can still change it any time in Settings.
     */
    private fun applyDemographicDefaults(demographic: Demographic) {
        val context = requireContext()
        UserProfileStore(context).apply {
            setDemographic(demographic)
            setOnboardingComplete(true)
        }

        val defaultMode = when (demographic) {
            Demographic.VISION_IMPAIRED -> AlertMode.VOICE_ONLY
            Demographic.HEARING_IMPAIRED -> AlertMode.VIBRATION_ONLY
            Demographic.MOBILITY_IMPAIRED -> AlertMode.BOTH
            Demographic.ELDERLY -> AlertMode.BOTH
            Demographic.NONE -> AlertMode.BOTH
        }
        AlertModeSettings(context).setMode(defaultMode)
    }
}
