package com.example.sleepwell.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sleepwell.R
import com.example.sleepwell.adapters.GoalHistoryAdapter
import com.example.sleepwell.database.AppDatabase
import com.example.sleepwell.models.Goal
import com.example.sleepwell.models.SleepSession
import com.example.sleepwell.utils.GoalUtils
import com.example.sleepwell.utils.PreferencesHelper
import com.example.sleepwell.utils.SleepUtils
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class GoalsFragment : Fragment() {

    private lateinit var etTargetHours: TextInputEditText
    private lateinit var etTargetQuality: TextInputEditText
    private lateinit var btnSaveGoal: MaterialButton
    private lateinit var progressDuration: LinearProgressIndicator
    private lateinit var progressQuality: LinearProgressIndicator
    private lateinit var tvDurationProgress: TextView
    private lateinit var tvQualityProgress: TextView
    private lateinit var tvWeeklyAchievement: TextView
    private lateinit var tvProgressMessage: TextView
    private lateinit var tvCurrentGoalTitle: TextView
    private lateinit var recyclerGoalHistory: RecyclerView

    private lateinit var database: AppDatabase
    private lateinit var prefsHelper: PreferencesHelper
    private lateinit var goalHistoryAdapter: GoalHistoryAdapter

    private var currentGoal: Goal? = null
    private var sessions: List<SleepSession> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_goals, container, false)

        database = AppDatabase.getDatabase(requireContext())
        prefsHelper = PreferencesHelper(requireContext())

        initViews(view)
        setupRecyclerView()
        setupListeners()
        loadData()

        return view
    }

    private fun initViews(view: View) {
        etTargetHours = view.findViewById(R.id.et_target_hours)
        etTargetQuality = view.findViewById(R.id.et_target_quality)
        btnSaveGoal = view.findViewById(R.id.btn_save_goal)
        progressDuration = view.findViewById(R.id.progress_duration)
        progressQuality = view.findViewById(R.id.progress_quality)
        tvDurationProgress = view.findViewById(R.id.tv_duration_progress)
        tvQualityProgress = view.findViewById(R.id.tv_quality_progress)
        tvWeeklyAchievement = view.findViewById(R.id.tv_weekly_achievement)
        tvProgressMessage = view.findViewById(R.id.tv_progress_message)
        tvCurrentGoalTitle = view.findViewById(R.id.tv_current_goal_title)
        recyclerGoalHistory = view.findViewById(R.id.recycler_goal_history)
    }

    private fun setupRecyclerView() {
        goalHistoryAdapter = GoalHistoryAdapter()
        recyclerGoalHistory.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = goalHistoryAdapter
        }
    }

    private fun setupListeners() {
        btnSaveGoal.setOnClickListener {
            saveGoal()
        }
    }

    private fun loadData() {
        val userId = prefsHelper.getUserId()

        lifecycleScope.launch {
            // Charger l'objectif actif
            currentGoal = database.goalDao().getActiveGoal(userId)

            // Charger les sessions de la semaine
            sessions = database.sleepSessionDao().getLastSevenSessions(userId)

            if (currentGoal != null) {
                displayCurrentGoal(currentGoal!!)
                calculateAndDisplayProgress()
            } else {
                displayEmptyState()
            }

            // Charger l'historique des objectifs
            loadGoalHistory()
        }
    }

    private fun displayCurrentGoal(goal: Goal) {
        // Afficher les valeurs de l'objectif actuel
        etTargetHours.setText(goal.targetDuration.toInt().toString())
        etTargetQuality.setText(goal.targetQuality.toString())

        val period = GoalUtils.formatGoalPeriod(goal)
        val daysRemaining = GoalUtils.getDaysRemaining(goal)
        tvCurrentGoalTitle.text = "Current Goal ($period) - $daysRemaining days left"

        btnSaveGoal.text = getString(R.string.update_goal)
    }

    private fun calculateAndDisplayProgress() {
        val goal = currentGoal ?: return

        // Filtrer les sessions pour la période de l'objectif
        val goalSessions = GoalUtils.filterSessionsForGoal(sessions, goal)

        if (goalSessions.isEmpty()) {
            displayNoProgressYet()
            return
        }

        // Calculer la progression de durée
        val durationProgress = GoalUtils.calculateDurationProgress(goalSessions, goal.targetDuration)
        val averageDuration = SleepUtils.calculateAverage(goalSessions)

        progressDuration.progress = durationProgress
        tvDurationProgress.text = "${SleepUtils.formatDuration(averageDuration)} / ${SleepUtils.formatDuration(goal.targetDuration)}"

        // Calculer la progression de qualité
        val qualityProgress = GoalUtils.calculateQualityProgress(goalSessions, goal.targetQuality)
        val qualityScores = goalSessions.map { SleepUtils.getQualityScore(it.quality) }
        val averageQuality = if (qualityScores.isNotEmpty()) qualityScores.average().toInt() else 0

        progressQuality.progress = qualityProgress
        tvQualityProgress.text = "$averageQuality% / ${goal.targetQuality}%"

        // Calculer les jours réussis
        val daysAchieved = GoalUtils.calculateDaysAchieved(goalSessions, goal.targetDuration, goal.targetQuality)
        val totalDays = goalSessions.size
        tvWeeklyAchievement.text = "$daysAchieved of $totalDays days successful"

        // Message de progression avec émojis modernes
        val overallProgress = GoalUtils.calculateOverallProgress(goalSessions, goal.targetDuration, goal.targetQuality)
        val message = getModernProgressMessage(daysAchieved, totalDays, overallProgress)
        tvProgressMessage.text = message

        // Vérifier si l'objectif est atteint
        lifecycleScope.launch {
            val isAchieved = GoalUtils.isGoalAchieved(goalSessions, goal)
            if (isAchieved && !goal.achieved) {
                database.goalDao().updateAchievement(goal.id, true)
                Toast.makeText(
                    requireContext(),
                    "🎉 Congratulations! Goal achieved!",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun getModernProgressMessage(daysAchieved: Int, totalDays: Int, overallProgress: Int): String {
        val percentage = if (totalDays > 0) (daysAchieved * 100) / totalDays else 0

        return when {
            percentage >= 90 -> "🌟 Excellent work! You're crushing your goals!"
            percentage >= 70 -> "💪 Great job! Keep up the momentum!"
            percentage >= 50 -> "👍 Good progress! You're on the right track!"
            percentage >= 30 -> "🎯 Keep going! Every step counts!"
            else -> "💤 Start tracking your sleep to see progress!"
        }
    }

    private fun displayNoProgressYet() {
        progressDuration.progress = 0
        progressQuality.progress = 0
        tvDurationProgress.text = "-- / ${currentGoal?.let { SleepUtils.formatDuration(it.targetDuration) }}"
        tvQualityProgress.text = "-- / ${currentGoal?.targetQuality}%"
        tvWeeklyAchievement.text = "0 of 0 days successful"
        tvProgressMessage.text = "Start tracking your sleep sessions to monitor your progress"
    }

    private fun displayEmptyState() {
        etTargetHours.setText("8")
        etTargetQuality.setText("70")

        tvCurrentGoalTitle.text = "No Active Goal"
        progressDuration.progress = 0
        progressQuality.progress = 0
        tvDurationProgress.text = "-- / 8h"
        tvQualityProgress.text = "-- / 70%"
        tvWeeklyAchievement.text = "Set a goal to get started"
        tvProgressMessage.text = "Create your first sleep goal!"

        btnSaveGoal.text = getString(R.string.create_goal)
    }

    private fun saveGoal() {
        val targetHours = etTargetHours.text.toString().toFloatOrNull()
        val targetQuality = etTargetQuality.text.toString().toIntOrNull()

        if (targetHours == null || targetQuality == null) {
            Toast.makeText(
                requireContext(),
                getString(R.string.error_fill_all_fields),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (targetHours < 4 || targetHours > 12) {
            Toast.makeText(
                requireContext(),
                "Duration must be between 4 and 12 hours",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (targetQuality < 30 || targetQuality > 100) {
            Toast.makeText(
                requireContext(),
                "Quality must be between 30 and 100%",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        lifecycleScope.launch {
            val userId = prefsHelper.getUserId()

            // Désactiver tous les objectifs précédents
            database.goalDao().deactivateAllGoals(userId)

            // Créer le nouvel objectif
            val newGoal = Goal(
                userId = userId,
                targetDuration = targetHours,
                targetQuality = targetQuality,
                isActive = true
            )

            database.goalDao().insert(newGoal)

            Toast.makeText(
                requireContext(),
                getString(R.string.goal_saved_successfully),
                Toast.LENGTH_SHORT
            ).show()

            // Recharger les données
            loadData()
        }
    }

    private fun loadGoalHistory() {
        val userId = prefsHelper.getUserId()

        lifecycleScope.launch {
            val allGoals = database.goalDao().getAllGoalsList(userId)
            val inactiveGoals = allGoals.filter { !it.isActive }

            goalHistoryAdapter.submitList(inactiveGoals)
        }
    }

    override fun onResume() {
        super.onResume()
        // Recharger les données quand on revient sur le fragment
        loadData()
    }
}