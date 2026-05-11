package com.example.safespend.ui.splash

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.safespend.R
import com.example.safespend.ui.auth.LoginActivity
import com.example.safespend.ui.dashboard.DashboardActivity
import com.example.safespend.ui.onboarding.OnboardingActivity
import com.example.safespend.utils.PreferenceHelper
import com.google.android.material.imageview.ShapeableImageView

class SplashActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_splash)

        setupBackground()
        startIntroAnimations()
        animateProgress()
        decideNextScreen()
    }

    private fun setupBackground() {
        val root = findViewById<ConstraintLayout>(R.id.splashRoot)

        val isDark = resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

        root.setBackgroundResource(
            if (isDark) R.drawable.bg_splash_night
            else R.drawable.bg_splash_light
        )
    }

    private fun startIntroAnimations() {
        val logo = findViewById<ShapeableImageView>(R.id.logoRing)
        val appName = findViewById<TextView>(R.id.appName)
        val divider = findViewById<View>(R.id.nameDivider)
        val tagline = findViewById<TextView>(R.id.tagline)
        val loader = findViewById<ProgressBar>(R.id.loader)

        val animatedViews = listOf<View>(logo, appName, divider, tagline, loader)

        animatedViews.forEach {
            it.alpha = 0f
        }

        logo.scaleX = 0.82f
        logo.scaleY = 0.82f

        logo.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(850)
            .setInterpolator(DecelerateInterpolator())
            .start()

        appName.translationY = 18f
        appName.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(300)
            .setDuration(650)
            .setInterpolator(DecelerateInterpolator())
            .start()

        divider.scaleX = 0f
        divider.animate()
            .alpha(1f)
            .scaleX(1f)
            .setStartDelay(650)
            .setDuration(420)
            .setInterpolator(DecelerateInterpolator())
            .start()

        tagline.translationY = 14f
        tagline.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(780)
            .setDuration(520)
            .setInterpolator(DecelerateInterpolator())
            .start()

        loader.animate()
            .alpha(1f)
            .setStartDelay(1000)
            .setDuration(350)
            .start()
    }

    private fun animateProgress() {
        val loader = findViewById<ProgressBar>(R.id.loader)
        var progressValue = 0

        val runnable = object : Runnable {
            override fun run() {
                if (progressValue <= 100) {
                    loader.progress = progressValue
                    progressValue += 2
                    handler.postDelayed(this, 26)
                }
            }
        }

        handler.postDelayed(runnable, 800)
    }

    private fun decideNextScreen() {
        handler.postDelayed({
            val nextActivity = when {
                PreferenceHelper.isFirstLaunch(this) -> OnboardingActivity::class.java
                PreferenceHelper.isLoggedIn(this) -> DashboardActivity::class.java
                else -> LoginActivity::class.java
            }

            startActivity(Intent(this, nextActivity))
            finish()
        }, 3000)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}