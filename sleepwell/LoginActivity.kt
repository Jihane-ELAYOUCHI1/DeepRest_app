package com.example.sleepwell

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sleepwell.utils.PreferencesHelper
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnLogin: MaterialButton
    private lateinit var btnGoToRegister: MaterialButton
    private lateinit var btnForgotPassword: MaterialButton
    private lateinit var prefsHelper: PreferencesHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        prefsHelper = PreferencesHelper(this)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        etEmail = findViewById(R.id.et_email)
        etPassword = findViewById(R.id.et_password)
        btnLogin = findViewById(R.id.btn_login)
        btnGoToRegister = findViewById(R.id.btn_go_to_register)
        btnForgotPassword = findViewById(R.id.btn_forgot_password)
    }

    private fun setupListeners() {
        btnLogin.setOnClickListener {
            performLogin()
        }

        btnGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        btnForgotPassword.setOnClickListener {
            showForgotPasswordDialog()
        }
    }

    private fun performLogin() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        // Validation
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.error_fill_all_fields, Toast.LENGTH_SHORT).show()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, R.string.error_invalid_email, Toast.LENGTH_SHORT).show()
            return
        }

        // TODO: Vérifier avec la base de données
        // Pour l'instant, on simule une connexion réussie
        // En production, vérifier les credentials avec Room/Firebase

        // Simulation de connexion réussie
        val userId = 1L // À récupérer de la BD
        val username = "User" // À récupérer de la BD

        prefsHelper.saveUserData(userId, email, username)

        Toast.makeText(this, R.string.login_success, Toast.LENGTH_SHORT).show()

        // Rediriger vers MainActivity
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun showForgotPasswordDialog() {
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle(R.string.forgot_password)
        builder.setMessage(R.string.forgot_password_message)

        val input = TextInputEditText(this)
        input.hint = getString(R.string.email)
        builder.setView(input)

        builder.setPositiveButton(R.string.send) { _, _ ->
            val email = input.text.toString().trim()
            if (email.isNotEmpty() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                // TODO: Implémenter la logique de réinitialisation
                Toast.makeText(
                    this,
                    R.string.reset_email_sent,
                    Toast.LENGTH_LONG
                ).show()
            } else {
                Toast.makeText(
                    this,
                    R.string.error_invalid_email,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        builder.setNegativeButton(R.string.cancel, null)
        builder.show()
    }
}