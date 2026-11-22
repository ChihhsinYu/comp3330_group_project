package com.example.myapplication.auth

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
import com.example.myapplication.HomeFragment
import com.example.myapplication.MainActivity
import com.example.myapplication.voice.SosTheme

class LoginFragment : Fragment() {

    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                val status by viewModel.status.collectAsState()

                LaunchedEffect(status) {
                    if (status is AuthStatus.Success) {
                        val profileStore = UserProfileStore(requireContext())
                        profileStore.setGuest(false)
                        profileStore.setOnboardingComplete(true)
                        (activity as? MainActivity)?.navigateTo(HomeFragment())
                    }
                }

                SosTheme {
                    LoginScreen(
                        status = status,
                        onLoginClick = { email, password -> viewModel.login(email, password) },
                        onBackClick = { (activity as? MainActivity)?.navigateTo(WelcomeAuthFragment()) }
                    )
                }
            }
        }
    }
}
