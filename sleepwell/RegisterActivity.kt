package com.example.sleepwell

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sleepwell.utils.PreferencesHelper
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.util.*

class RegisterActivity : AppCompatActivity() {

    private lateinit var etUsername: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etConfirmPassword: TextInputEditText
    private lateinit var etDateOfBirth: TextInputEditText
    private lateinit var btnRegister: MaterialButton
    private lateinit var btnGoToLogin: MaterialButton
    private lateinit var prefsHelper: PreferencesHelper

    private var selectedDateOfBirth: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        prefsHelper = PreferencesHelper(this)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        etUsername = findViewById(R.id.et_username)
        etEmail = findViewById(R.id.et_email)
        etPassword = findViewById(R.id.et_password)
        etConfirmPassword = findViewById(R.id.et_confirm_password)
        etDateOfBirth = findViewById(R.id.et_date_of_birth)
        btnRegister = findViewById(R.id.btn_register)
        btnGoToLogin = findViewById(R.id.btn_go_to_login)
    }

    private fun setupListeners() {
        etDateOfBirth.setOnClickListener {
            showDatePicker()
        }

        btnRegister.setOnClickListener {
            performRegister()
        }

        btnGoToLogin.setOnClickListener {
            finish()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR) - 18 // Par défaut 18 ans en arrière
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                selectedDateOfBirth = selectedCalendar.timeInMillis

                // Afficher la date sélectionnée
                val dateString = "$selectedDay/${selectedMonth + 1}/$selectedYear"
                etDateOfBirth.setText(dateString)
            },
            year,
            month,
            day
        )

        // Définir une date maximale (aujourd'hui)
        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()

        datePickerDialog.show()
    }

    private fun performRegister() {
        val username = etUsername.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        // Validation
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() ||
            confirmPassword.isEmpty() || selectedDateOfBirth == 0L) {
            Toast.makeText(this, R.string.error_fill_all_fields, Toast.LENGTH_SHORT).show()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, R.string.error_invalid_email, Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, R.string.error_password_too_short, Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, R.string.error_passwords_not_match, Toast.LENGTH_SHORT).show()
            return
        }

        // Vérifier l'âge (≥ 18 ans)
        if (!isAtLeast18YearsOld(selectedDateOfBirth)) {
            Toast.makeText(this, R.string.error_must_be_18, Toast.LENGTH_SHORT).show()
            return
        }

        // TODO: Sauvegarder dans la base de données
        // val user = User(
        //     username = username,
        //     email = email,
        //     password = password, // Hash en production!
        //     dateOfBirth = selectedDateOfBirth
        // )
        // userDao.insert(user)

        // Simulation d'inscription réussie
        val userId = 1L // À récupérer après insertion dans la BD
        prefsHelper.saveUserData(userId, email, username)

        Toast.makeText(this, R.string.register_success, Toast.LENGTH_SHORT).show()

        // Rediriger vers MainActivity
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun isAtLeast18YearsOld(birthDateTimestamp: Long): Boolean {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = birthDateTimestamp

        val today = Calendar.getInstance()

        var age = today.get(Calendar.YEAR) - calendar.get(Calendar.YEAR)

        if (today.get(Calendar.DAY_OF_YEAR) < calendar.get(Calendar.DAY_OF_YEAR)) {
            age--
        }

        return age >= 18
    }
}