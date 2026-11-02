package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import com.example.myapplication.ui.checkin.CheckInScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CheckInFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val poiName = arguments?.getString("ARG_POI_NAME") ?: "Central MTR Station"

        return ComposeView(requireContext()).apply {
            setContent {
                CheckInScreen(
                    placeName = poiName,
                    latitude = 22.2819,
                    longitude = 114.1581,
                    userId = "user123",
                    onDone = {
                        activity?.onBackPressedDispatcher?.onBackPressed()
                    }
                )
            }
        }
    }

    companion object {
        fun newInstance(poiName: String): CheckInFragment {
            val fragment = CheckInFragment()
            val args = Bundle().apply { putString("ARG_POI_NAME", poiName) }
            fragment.arguments = args
            return fragment
        }
    }
}
