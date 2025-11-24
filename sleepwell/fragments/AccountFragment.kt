package com.example.sleepwell.fragments

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.sleepwell.R
import com.example.sleepwell.LoginActivity
import com.example.sleepwell.utils.PreferencesHelper
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import java.util.Locale

class AccountFragment : Fragment() {

    private lateinit var tvUserName: TextView
    private lateinit var tvUserEmail: TextView
    private lateinit var switchNotifications: SwitchMaterial
    private lateinit var spinnerLanguage: AutoCompleteTextView
    private lateinit var btnLogout: MaterialButton
    private lateinit var prefsHelper: PreferencesHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_account, container, false)

        prefsHelper = PreferencesHelper(requireContext())

        initViews(view)
        setupData()
        setupListeners()

        return view
    }

    private fun initViews(view: View) {
        tvUserName = view.findViewById(R.id.tv_user_name)
        tvUserEmail = view.findViewById(R.id.tv_user_email)
        switchNotifications = view.findViewById(R.id.switch_notifications)
        spinnerLanguage = view.findViewById(R.id.spinner_language)
        btnLogout = view.findViewById(R.id.btn_logout)
    }

    private fun setupData() {
        val username = prefsHelper.getUserUsername() ?: "Utilisateur"
        val email = prefsHelper.getUserEmail() ?: "email@example.com"

        tvUserName.text = username
        tvUserEmail.text = email

        switchNotifications.isChecked = prefsHelper.areNotificationsEnabled()

        setupLanguageSpinner()
    }

    private fun setupLanguageSpinner() {
        // Liste des langues avec leurs codes
        val languageOptions = listOf(
            LanguageOption("en", "English"),
            LanguageOption("fr", "Français"),
            LanguageOption("ar", "العربية")
        )

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            languageOptions.map { it.displayName }
        )

        spinnerLanguage.setAdapter(adapter)

        // Sélectionner la langue actuelle
        val currentLanguage = prefsHelper.getLanguage()
        val currentOption = languageOptions.find { it.code == currentLanguage }
        currentOption?.let {
            spinnerLanguage.setText(it.displayName, false)
        }

        // Listener pour changement de langue
        spinnerLanguage.setOnItemClickListener { _, _, position, _ ->
            val selectedLanguage = languageOptions[position]
            if (selectedLanguage.code != prefsHelper.getLanguage()) {
                changeLanguage(selectedLanguage.code)
            }
        }
    }

    private fun setupListeners() {
        switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            prefsHelper.setNotificationsEnabled(isChecked)
        }

        btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun changeLanguage(languageCode: String) {
        prefsHelper.setLanguage(languageCode)

        val locale = Locale(languageCode)
        Locale.setDefault(locale)

        val config = Configuration(resources.configuration)
        config.setLocale(locale)

        requireActivity().resources.updateConfiguration(config, resources.displayMetrics)

        // Redémarrer l'activité pour appliquer les changements
        requireActivity().recreate()
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.logout)
            .setMessage(R.string.logout_confirmation)
            .setPositiveButton(R.string.yes) { _, _ ->
                performLogout()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun performLogout() {
        prefsHelper.clearUserData()

        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    // Classe pour gérer les options de langue
    private data class LanguageOption(
        val code: String,
        val displayName: String
    )
}