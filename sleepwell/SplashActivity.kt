package com.example.sleepwell

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.sleepwell.utils.PreferencesHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private val TAG = "SplashActivity"
    private val splashDelay: Long = 2500
    private lateinit var prefsHelper: PreferencesHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate started")

        setContentView(R.layout.activity_splash)
        Log.d(TAG, "Layout set")

        prefsHelper = PreferencesHelper(this)
        Log.d(TAG, "PreferencesHelper initialized")

        // Initialiser les animations (si les vues existent)
        try {
            initAnimations()
            Log.d(TAG, "Animations initialized")
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing animations: ${e.message}")
        }

        // Naviguer après le délai
        lifecycleScope.launch {
            Log.d(TAG, "Starting delay of $splashDelay ms")
            delay(splashDelay)
            Log.d(TAG, "Delay finished, navigating")
            navigateToNextScreen()
        }
    }

    private fun initAnimations() {
        // Animation du logo (si existe)
        val imgLogo = findViewById<ImageView>(R.id.img_logo)
        if (imgLogo != null) {
            val fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
            fadeIn.duration = 1000
            imgLogo.startAnimation(fadeIn)
            Log.d(TAG, "Logo animation started")
        } else {
            Log.w(TAG, "img_logo not found in layout")
        }

        // Animation du texte (si existe)
        val tvAppName = findViewById<TextView>(R.id.app_name)
        if (tvAppName != null) {
            val slideUp = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)
            slideUp.duration = 800
            slideUp.startOffset = 300
            tvAppName.startAnimation(slideUp)
            Log.d(TAG, "App name animation started")
        } else {
            Log.w(TAG, "tv_app_name not found in layout")
        }
    }

    private fun navigateToNextScreen() {
        val isOnboardingCompleted = prefsHelper.isOnboardingCompleted()
        val isUserLoggedIn = prefsHelper.isUserLoggedIn()

        Log.d(TAG, "Onboarding completed: $isOnboardingCompleted")
        Log.d(TAG, "User logged in: $isUserLoggedIn")

        val intent = when {
            !isOnboardingCompleted -> {
                Log.d(TAG, "Navigating to OnboardingActivity")
                Intent(this, OnboardingActivity::class.java)
            }
            !isUserLoggedIn -> {
                Log.d(TAG, "Navigating to LoginActivity")
                Intent(this, LoginActivity::class.java)
            }
            else -> {
                Log.d(TAG, "Navigating to MainActivity")
                Intent(this, MainActivity::class.java)
            }
        }

        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
        Log.d(TAG, "Navigation completed")
    }
}