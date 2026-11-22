package com.example.myapplication

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.voice.SosScreen
import com.example.myapplication.voice.SosTheme
import com.example.myapplication.voice.SosViewModel
import com.example.myapplication.voice.SosViewModelFactory

class SosFragment : Fragment() {

    // androidx.fragment:fragment-ktx (the `by viewModels {}` delegate) isn't declared as a
    // dependency in this project yet, so this uses ViewModelProvider directly instead —
    // same result, no new dependency needed.
    private val viewModel: SosViewModel by lazy {
        ViewModelProvider(this, SosViewModelFactory(requireContext()))[SosViewModel::class.java]
    }

    // Must be registered before onCreate() runs, hence as a field initializer.
    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) viewModel.sendSos(requireContext())
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                val uiState by viewModel.uiState.collectAsState()

                SosTheme {
                    SosScreen(
                        uiState = uiState,
                        onContactChanged = { viewModel.onContactChanged(it) },
                        onSosClick = { requestLocationThenSend() },
                        onSaveContactClick = { viewModel.onSaveContact() },
                        onContactSelected = { viewModel.onContactSelected(it) },
                        onRemoveContact = { viewModel.onRemoveContact(it) }
                    )
                }
            }
        }
    }

    private fun requestLocationThenSend() {
        val context = requireContext()
        val hasPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            viewModel.sendSos(context)
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }
}
