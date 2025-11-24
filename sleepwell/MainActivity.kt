package com.example.sleepwell

import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.sleepwell.fragments.AccountFragment
import com.example.sleepwell.fragments.DashboardFragment
import com.example.sleepwell.fragments.GoalsFragment
import com.example.sleepwell.fragments.TipsFragment
import com.example.sleepwell.dialogs.AddSleepSessionDialog
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    // Navigation items
    private lateinit var navDashboard: LinearLayout
    private lateinit var navGoals: LinearLayout
    private lateinit var navTips: LinearLayout
    private lateinit var navAccount: LinearLayout

    // Icons and labels
    private lateinit var iconDashboard: ImageView
    private lateinit var iconGoals: ImageView
    private lateinit var iconTips: ImageView
    private lateinit var iconAccount: ImageView

    private lateinit var labelDashboard: TextView
    private lateinit var labelGoals: TextView
    private lateinit var labelTips: TextView
    private lateinit var labelAccount: TextView

    private lateinit var fabAddSession: FloatingActionButton

    private var currentFragment: Fragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        initializeViews()
        setupNavigation()

        // Charger le fragment initial
        if (savedInstanceState == null) {
            loadFragment(DashboardFragment())
            selectNavItem(0)
        }
    }

    private fun initializeViews() {
        // Navigation items
        navDashboard = findViewById(R.id.nav_dashboard)
        navGoals = findViewById(R.id.nav_goals)
        navTips = findViewById(R.id.nav_tips)
        navAccount = findViewById(R.id.nav_account)

        // Icons
        iconDashboard = findViewById(R.id.icon_dashboard)
        iconGoals = findViewById(R.id.icon_goals)
        iconTips = findViewById(R.id.icon_tips)
        iconAccount = findViewById(R.id.icon_account)

        // Labels
        labelDashboard = findViewById(R.id.label_dashboard)
        labelGoals = findViewById(R.id.label_goals)
        labelTips = findViewById(R.id.label_tips)
        labelAccount = findViewById(R.id.label_account)

        // FAB
        fabAddSession = findViewById(R.id.fab_add_session)
    }

    private fun setupNavigation() {
        navDashboard.setOnClickListener {
            loadFragment(DashboardFragment())
            selectNavItem(0)
        }

        navGoals.setOnClickListener {
            loadFragment(GoalsFragment())
            selectNavItem(1)
        }

        navTips.setOnClickListener {
            loadFragment(TipsFragment())
            selectNavItem(2)
        }

        navAccount.setOnClickListener {
            loadFragment(AccountFragment())
            selectNavItem(3)
        }

        fabAddSession.setOnClickListener {
            showAddSessionDialog()
        }
    }

    private fun loadFragment(fragment: Fragment) {
        currentFragment = fragment
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )
            .replace(R.id.nav_host_fragment, fragment)
            .commit()
    }

    private fun selectNavItem(position: Int) {
        // Couleurs
        val colorActive = ContextCompat.getColor(this, R.color.icon_active)
        val colorInactive = ContextCompat.getColor(this, R.color.icon_inactive)

        // Reset tous les items
        setNavItemState(iconDashboard, labelDashboard, false, colorInactive)
        setNavItemState(iconGoals, labelGoals, false, colorInactive)
        setNavItemState(iconTips, labelTips, false, colorInactive)
        setNavItemState(iconAccount, labelAccount, false, colorInactive)

        // Activer l'item sélectionné
        when (position) {
            0 -> setNavItemState(iconDashboard, labelDashboard, true, colorActive)
            1 -> setNavItemState(iconGoals, labelGoals, true, colorActive)
            2 -> setNavItemState(iconTips, labelTips, true, colorActive)
            3 -> setNavItemState(iconAccount, labelAccount, true, colorActive)
        }
    }

    private fun setNavItemState(icon: ImageView, label: TextView, isActive: Boolean, color: Int) {
        icon.setColorFilter(color)
        label.setTextColor(color)

        // Animation légère pour rendre l'interface plus vivante
        val scale = if (isActive) 1.1f else 1.0f
        icon.animate()
            .scaleX(scale)
            .scaleY(scale)
            .setDuration(200)
            .start()

        label.animate()
            .alpha(if (isActive) 1.0f else 0.7f)
            .setDuration(200)
            .start()
    }

    private fun showAddSessionDialog() {
        val dialog = AddSleepSessionDialog()
        dialog.show(supportFragmentManager, "AddSessionDialog")
    }


}