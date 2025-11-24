package com.example.sleepwell

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.sleepwell.adapters.OnboardingAdapter
import com.example.sleepwell.models.OnboardingItem
import com.example.sleepwell.utils.PreferencesHelper
import com.google.android.material.button.MaterialButton

class OnboardingActivity : AppCompatActivity() {

    private val TAG = "OnboardingActivity"

    private lateinit var viewPager: ViewPager2
    private lateinit var btnNext: MaterialButton
    private lateinit var btnSkip: MaterialButton
    private lateinit var dotsIndicator: LinearLayout
    private lateinit var prefsHelper: PreferencesHelper

    private val onboardingItems = listOf(
        OnboardingItem(
            R.drawable.img_sleep_benefits,
            R.string.onboarding_slide1_title,
            R.string.onboarding_slide1_description
        ),
        OnboardingItem(
            R.drawable.img_sleep_benefits,
            R.string.onboarding_slide2_title,
            R.string.onboarding_slide2_description
        ),
        OnboardingItem(
            R.drawable.img_goals_reminders,
            R.string.onboarding_slide3_title,
            R.string.onboarding_slide3_description
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate started")

        setContentView(R.layout.activity_onboarding)
        Log.d(TAG, "Layout inflated successfully")

        prefsHelper = PreferencesHelper(this)
        Log.d(TAG, "PreferencesHelper initialized")

        try {
            initViews()
            Log.d(TAG, "Views initialized")

            setupViewPager()
            Log.d(TAG, "ViewPager setup completed")

            setupDots(0)
            Log.d(TAG, "Dots setup completed")

            setupListeners()
            Log.d(TAG, "Listeners setup completed")

            animateEntrance()
            Log.d(TAG, "Entrance animation started")
        } catch (e: Exception) {
            Log.e(TAG, "Error during initialization", e)
            e.printStackTrace()
        }
    }

    private fun initViews() {
        viewPager = findViewById(R.id.viewpager_onboarding)
        btnNext = findViewById(R.id.btn_next)
        btnSkip = findViewById(R.id.btn_skip)
        dotsIndicator = findViewById(R.id.dots_indicator)

        Log.d(TAG, "All views found successfully")
    }

    private fun setupViewPager() {
        val adapter = OnboardingAdapter(onboardingItems)
        viewPager.adapter = adapter
        Log.d(TAG, "Adapter set with ${onboardingItems.size} items")

        // Animation entre les pages
        viewPager.setPageTransformer { page, position ->
            page.apply {
                val absPos = Math.abs(position)
                alpha = 1.0f - absPos
                scaleX = 1.0f - (absPos * 0.1f)
                scaleY = 1.0f - (absPos * 0.1f)
            }
        }

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                Log.d(TAG, "Page selected: $position")
                setupDots(position)
                updateButton(position)
                animateDots()
            }
        })
    }

    private fun setupDots(position: Int) {
        dotsIndicator.removeAllViews()
        val dots = Array(onboardingItems.size) { ImageView(this) }

        dots.forEachIndexed { index, imageView ->
            imageView.setImageDrawable(
                ContextCompat.getDrawable(
                    this,
                    if (index == position) R.drawable.dot_active else R.drawable.dot_inactive
                )
            )

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(8, 0, 8, 0)
            dotsIndicator.addView(imageView, params)
        }
        Log.d(TAG, "Dots indicator updated for position: $position")
    }

    private fun animateDots() {
        try {
            val animation = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
            animation.duration = 300
            dotsIndicator.startAnimation(animation)
        } catch (e: Exception) {
            Log.e(TAG, "Error animating dots", e)
        }
    }

    private fun updateButton(position: Int) {
        if (position == onboardingItems.size - 1) {
            btnNext.text = getString(R.string.onboarding_get_started)
            btnSkip.visibility = View.GONE
            Log.d(TAG, "Last page - showing Get Started button")
        } else {
            btnNext.text = getString(R.string.onboarding_next)
            btnSkip.visibility = View.VISIBLE
            Log.d(TAG, "Page $position - showing Next button")
        }

        // Animation du bouton
        try {
            val animation = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
            animation.duration = 200
            btnNext.startAnimation(animation)
        } catch (e: Exception) {
            Log.e(TAG, "Error animating button", e)
        }
    }

    private fun setupListeners() {
        btnNext.setOnClickListener {
            Log.d(TAG, "Next button clicked")
            if (viewPager.currentItem < onboardingItems.size - 1) {
                viewPager.currentItem += 1
                Log.d(TAG, "Moving to next page: ${viewPager.currentItem}")
            } else {
                Log.d(TAG, "Completing onboarding")
                completeOnboarding()
            }
        }

        btnSkip.setOnClickListener {
            Log.d(TAG, "Skip button clicked")
            completeOnboarding()
        }
    }

    private fun animateEntrance() {
        try {
            val slideIn = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)
            slideIn.duration = 500
            viewPager.startAnimation(slideIn)

            val fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
            fadeIn.duration = 800
            fadeIn.startOffset = 300
            btnNext.startAnimation(fadeIn)
            btnSkip.startAnimation(fadeIn)

            Log.d(TAG, "Entrance animations completed")
        } catch (e: Exception) {
            Log.e(TAG, "Error with entrance animation", e)
        }
    }

    private fun completeOnboarding() {
        Log.d(TAG, "Marking onboarding as completed")
        prefsHelper.setOnboardingCompleted(true)

        // Rediriger vers l'authentification au lieu de MainActivity
        val intent = Intent(this, LoginActivity::class.java)
        Log.d(TAG, "Starting LoginActivity")
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }
}