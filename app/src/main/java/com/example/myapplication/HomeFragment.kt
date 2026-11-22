package com.example.myapplication

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.myapplication.auth.LoginFragment
import com.example.myapplication.auth.PreferencesFragment
import com.example.myapplication.auth.SignUpFragment
import com.example.myapplication.auth.UserProfileStore

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        // Automatically localize any TextView displaying the welcome message (including shadow layer)
        localizeWelcomeText(view)

        val shapeCircle = view.findViewById<View>(R.id.shape_circle)
        val shapeSquare = view.findViewById<View>(R.id.shape_square)
        val shapePurple = view.findViewById<View>(R.id.shape_purple)

        startFloatingAnimation(shapeCircle, -15f, 15f, 2000)
        startFloatingAnimation(shapeSquare, -20f, 20f, 2500)
        startFloatingAnimation(shapePurple, -10f, 10f, 1800)

        wireAuthButtons(view)

        return view
    }

    /**
     * Login/Sign Up/Continue as Guest live permanently on this landing page (rather than a
     * separate one-time screen) so a signed-in or guest user can always come back here --
     * by tapping the NAVEASE title -- and log in or sign up again later.
     */
    private fun wireAuthButtons(view: View) {
        view.findViewById<View>(R.id.btn_login)?.setOnClickListener {
            (activity as? MainActivity)?.navigateTo(LoginFragment())
        }
        view.findViewById<View>(R.id.btn_sign_up)?.setOnClickListener {
            (activity as? MainActivity)?.navigateTo(SignUpFragment())
        }
        view.findViewById<View>(R.id.btn_continue_as_guest)?.setOnClickListener {
            val profileStore = UserProfileStore(requireContext())
            profileStore.setGuest(true)
            profileStore.setOnboardingComplete(true)
            Toast.makeText(requireContext(), getString(R.string.auth_continuing_as_guest), Toast.LENGTH_SHORT).show()
        }
    }

    private fun localizeWelcomeText(root: View) {
        if (root is TextView) {
            val currentText = root.text.toString().replace("\n", " ").trim()
            if (currentText.equals("WELCOME TO USE APP", ignoreCase = true)) {
                root.text = getString(R.string.welcome_to_use_app)
            }
        } else if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                localizeWelcomeText(root.getChildAt(i))
            }
        }
    }

    private fun startFloatingAnimation(view: View?, minY: Float, maxY: Float, durationMillis: Long) {
        view ?: return
        val animator = ObjectAnimator.ofFloat(view, "translationY", minY, maxY).apply {
            duration = durationMillis
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
        }
        animator.start()
    }
}
