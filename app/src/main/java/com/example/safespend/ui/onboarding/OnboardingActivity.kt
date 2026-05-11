package com.example.safespend.ui.onboarding

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.safespend.R
import com.example.safespend.adapter.OnboardingAdapter
import com.example.safespend.databinding.ActivityOnboardingBinding
import com.example.safespend.ui.auth.LoginActivity
import com.example.safespend.ui.dashboard.DashboardActivity
import com.example.safespend.utils.PreferenceHelper

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private lateinit var dots: Array<ImageView>
    private val totalSlides = 3

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!PreferenceHelper.isFirstLaunch(this)) {
            if (PreferenceHelper.isLoggedIn(this)) {
                goToDashboard()
            } else {
                goToLogin()
            }
            return
        }

        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewPager()
        setupDots()
        setupListeners()
    }

    private fun setupViewPager() {
        val slides = listOf(
            OnboardingSlide(
                title = "Money goes poof?\nNot anymore.",
                description = "Track every chai, cab, and “just one snack” before your wallet starts giving silent treatment.",
                iconRes = R.drawable.ic_wallet
            ),
            OnboardingSlide(
                title = "Subscriptions are\nsneaky ninjas.",
                description = "Netflix, Spotify, random free trials — SafeSpend spots them before they quietly eat your budget.",
                iconRes = R.drawable.ic_subscription_detect
            ),
            OnboardingSlide(
                title = "Budget like royalty.\nSpend like a legend.",
                description = "Set goals, watch progress, and get smart insights before your bank balance starts acting dramatic.",
                iconRes = R.drawable.ic_savings_goal
            )
        )

        binding.viewPager.adapter = OnboardingAdapter(slides)

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateDots(position)
                updateButtonLabel(position)
            }
        })
    }

    private fun setupDots() {
        dots = Array(totalSlides) { ImageView(this) }

        dots.forEach { dot ->
            dot.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.dot_inactive))

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginEnd = 10
            }

            binding.dotIndicatorLayout.addView(dot, params)
        }

        updateDots(0)
    }

    private fun updateDots(activeIndex: Int) {
        dots.forEachIndexed { index, dot ->
            dot.setImageDrawable(
                ContextCompat.getDrawable(
                    this,
                    if (index == activeIndex) R.drawable.dot_active else R.drawable.dot_inactive
                )
            )
        }
    }

    private fun updateButtonLabel(position: Int) {
        if (position == totalSlides - 1) {
            binding.btnNext.text = "Start Saving"
            binding.tvSkip.visibility = View.INVISIBLE
        } else {
            binding.btnNext.text = "Next"
            binding.tvSkip.visibility = View.VISIBLE
        }
    }

    private fun setupListeners() {
        binding.btnNext.setOnClickListener {
            val currentItem = binding.viewPager.currentItem

            if (currentItem < totalSlides - 1) {
                binding.viewPager.currentItem = currentItem + 1
            } else {
                finishOnboarding()
            }
        }

        binding.tvSkip.setOnClickListener {
            finishOnboarding()
        }
    }

    private fun finishOnboarding() {
        PreferenceHelper.setFirstLaunchDone(this)
        goToLogin()
    }

    private fun goToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private fun goToDashboard() {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }
}