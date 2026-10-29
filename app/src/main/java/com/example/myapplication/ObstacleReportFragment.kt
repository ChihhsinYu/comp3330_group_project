package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import com.example.myapplication.ui.report.ReportScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ObstacleReportFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                ReportScreen(
                    latitude = 22.2819,
                    longitude = 114.1581,
                    reporterId = "user123",
                    onSubmitted = {
                        // Handle post-submit navigation or feedback
                    }
                )
            }
        }
    }
}
