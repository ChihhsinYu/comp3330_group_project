package com.example.myapplication.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import com.example.myapplication.HomeFragment
import com.example.myapplication.MainActivity
import com.example.myapplication.voice.SosTheme

class WelcomeAuthFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                SosTheme {
                    WelcomeAuthScreen(
                        onLoginClick = { (activity as? MainActivity)?.navigateTo(LoginFragment()) },
                        onSignUpClick = { (activity as? MainActivity)?.navigateTo(SignUpFragment()) },
                        onGuestClick = {
                            val profileStore = UserProfileStore(requireContext())
                            profileStore.setGuest(true)
                            profileStore.setOnboardingComplete(true)
                            (activity as? MainActivity)?.navigateTo(HomeFragment())
                        }
                    )
                }
            }
        }
    }
}
