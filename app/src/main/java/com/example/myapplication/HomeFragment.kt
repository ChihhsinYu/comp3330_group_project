package com.example.myapplication

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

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

        return view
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
