package com.example.sleepwell.dialogs

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.example.sleepwell.R
import com.example.sleepwell.database.AppDatabase
import com.example.sleepwell.models.SleepSession
import com.example.sleepwell.utils.PreferencesHelper
import com.example.sleepwell.utils.SleepUtils // Assurez-vous que cette classe existe
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class AddSleepSessionDialog : DialogFragment() {

    private lateinit var etBedtime: TextInputEditText
    private lateinit var etWakeTime: TextInputEditText
    private lateinit var spinnerQuality: AutoCompleteTextView
    private lateinit var etNotes: TextInputEditText
    private lateinit var btnSave: MaterialButton
    private lateinit var btnCancel: MaterialButton

    private lateinit var database: AppDatabase
    private lateinit var prefsHelper: PreferencesHelper

    private var bedtimeHour = 22
    private var bedtimeMinute = 0
    private var wakeTimeHour = 6
    private var wakeTimeMinute = 30

    // Callback pour notifier le rafraîchissement (utilisé par le Dashboard)
    var onSessionSaved: (() -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.dialog_add_session, container, false)

        database = AppDatabase.getDatabase(requireContext())
        prefsHelper = PreferencesHelper(requireContext())

        initViews(view)
        setupQualitySpinner()
        setupListeners()

        return view
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun initViews(view: View) {
        etBedtime = view.findViewById(R.id.et_bedtime)
        etWakeTime = view.findViewById(R.id.et_wake_time)
        spinnerQuality = view.findViewById(R.id.spinner_quality)
        etNotes = view.findViewById(R.id.et_notes)
        btnSave = view.findViewById(R.id.btn_save)
        btnCancel = view.findViewById(R.id.btn_cancel)

        // Valeurs par défaut
        etBedtime.setText(String.format("%02d:%02d", bedtimeHour, bedtimeMinute))
        etWakeTime.setText(String.format("%02d:%02d", wakeTimeHour, wakeTimeMinute))
    }

    private fun setupQualitySpinner() {
        val qualities = listOf(
            getString(R.string.quality_excellent),
            getString(R.string.quality_good),
            getString(R.string.quality_fair),
            getString(R.string.quality_poor)
        )

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            qualities
        )

        spinnerQuality.setAdapter(adapter)
        spinnerQuality.setText(qualities[1], false) // "Bon" par défaut
    }

    private fun setupListeners() {
        etBedtime.setOnClickListener {
            showTimePicker(true)
        }

        etWakeTime.setOnClickListener {
            showTimePicker(false)
        }

        btnSave.setOnClickListener {
            saveSleepSession()
        }

        btnCancel.setOnClickListener {
            dismiss()
        }
    }

    private fun showTimePicker(isBedtime: Boolean) {
        val hour = if (isBedtime) bedtimeHour else wakeTimeHour
        val minute = if (isBedtime) bedtimeMinute else wakeTimeMinute

        TimePickerDialog(
            requireContext(),
            { _, selectedHour, selectedMinute ->
                if (isBedtime) {
                    bedtimeHour = selectedHour
                    bedtimeMinute = selectedMinute
                    etBedtime.setText(String.format("%02d:%02d", selectedHour, selectedMinute))
                } else {
                    wakeTimeHour = selectedHour
                    wakeTimeMinute = selectedMinute
                    etWakeTime.setText(String.format("%02d:%02d", selectedHour, selectedMinute))
                }
            },
            hour,
            minute,
            true
        ).show()
    }

    private fun saveSleepSession() {
        val bedtime = etBedtime.text.toString()
        val wakeTime = etWakeTime.text.toString()
        val quality = spinnerQuality.text.toString()
        val notes = etNotes.text.toString()

        if (bedtime.isEmpty() || wakeTime.isEmpty() || quality.isEmpty()) {
            Toast.makeText(
                requireContext(),
                R.string.error_fill_required_fields,
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Calculer la durée
        val duration = SleepUtils.calculateDuration(bedtime, wakeTime)

        // Mapper la qualité en anglais pour la base de données
        val qualityEn = when (quality) {
            getString(R.string.quality_excellent) -> "excellent"
            getString(R.string.quality_good) -> "good"
            getString(R.string.quality_fair) -> "fair"
            getString(R.string.quality_poor) -> "poor"
            else -> "good"
        }

        // Créer la session
        val userId = prefsHelper.getUserId()
        val sleepSession = SleepSession(
            userId = userId,
            bedtime = bedtime,
            wakeTime = wakeTime,
            duration = duration,
            quality = qualityEn,
            notes = notes,
            date = System.currentTimeMillis()
        )

        // Sauvegarder dans la base de données
        lifecycleScope.launch {
            try {
                database.sleepSessionDao().insert(sleepSession)

                Toast.makeText(
                    requireContext(),
                    R.string.session_saved_successfully,
                    Toast.LENGTH_SHORT
                ).show()

                // Notifier le callback pour déclencher le rafraîchissement du Dashboard et la replanification
                onSessionSaved?.invoke()

                dismiss()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Erreur lors de la sauvegarde: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}