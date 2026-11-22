package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.voice.SettingsScreen
import com.example.myapplication.voice.SettingsViewModel
import com.example.myapplication.voice.SettingsViewModelFactory
import com.example.myapplication.voice.SosTheme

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
                val alertMode by viewModel.alertMode.collectAsState()

                SosTheme {
                    SettingsScreen(
                        alertMode = alertMode,
                        onAlertModeSelected = { viewModel.onAlertModeSelected(it) }
                    )
                }
            }
        }
    }
}
