package com.example.sleepwell.utils

import com.example.sleepwell.models.Goal
import com.example.sleepwell.models.SleepSession
import java.util.*

object GoalUtils {

    /**
     * Calcule la progression pour un objectif de durée
     * @return pourcentage de progression (0-100+)
     */
    fun calculateDurationProgress(sessions: List<SleepSession>, targetDuration: Float): Int {
        if (sessions.isEmpty()) return 0

        val averageDuration = sessions.map { it.duration }.average().toFloat()
        val progress = (averageDuration / targetDuration) * 100

        return progress.toInt().coerceIn(0, 100)
    }

    /**
     * Calcule la progression pour un objectif de qualité
     * @return pourcentage de progression (0-100+)
     */
    fun calculateQualityProgress(sessions: List<SleepSession>, targetQuality: Int): Int {
        if (sessions.isEmpty()) return 0

        val qualityScores = sessions.map { SleepUtils.getQualityScore(it.quality) }
        val averageQuality = qualityScores.average().toInt()
        val progress = (averageQuality.toFloat() / targetQuality) * 100

        return progress.toInt().coerceIn(0, 100)
    }

    /**
     * Calcule le nombre de jours où l'objectif a été atteint
     */
    fun calculateDaysAchieved(
        sessions: List<SleepSession>,
        targetDuration: Float,
        targetQuality: Int
    ): Int {
        return sessions.count { session ->
            val durationMet = session.duration >= targetDuration
            val qualityMet = SleepUtils.getQualityScore(session.quality) >= targetQuality
            durationMet && qualityMet
        }
    }

    /**
     * Vérifie si un objectif est atteint
     */
    fun isGoalAchieved(
        sessions: List<SleepSession>,
        goal: Goal
    ): Boolean {
        if (sessions.isEmpty()) return false

        val totalDays = sessions.size
        val daysAchieved = calculateDaysAchieved(sessions, goal.targetDuration, goal.targetQuality)

        // Objectif atteint si au moins 80% des jours sont réussis
        return (daysAchieved.toFloat() / totalDays) >= 0.8f
    }

    /**
     * Calcule la progression globale (moyenne durée + qualité)
     */
    fun calculateOverallProgress(
        sessions: List<SleepSession>,
        targetDuration: Float,
        targetQuality: Int
    ): Int {
        if (sessions.isEmpty()) return 0

        val durationProgress = calculateDurationProgress(sessions, targetDuration)
        val qualityProgress = calculateQualityProgress(sessions, targetQuality)

        return ((durationProgress + qualityProgress) / 2)
    }

    /**
     * Génère un message de progression
     */
    fun getProgressMessage(
        daysAchieved: Int,
        totalDays: Int,
        overallProgress: Int
    ): String {
        return when {
            overallProgress >= 100 -> "Excellent ! Vous dépassez vos objectifs ! 🎉"
            overallProgress >= 80 -> "Très bien ! Vous êtes sur la bonne voie ! 💪"
            overallProgress >= 60 -> "Bien ! Continuez vos efforts ! 👍"
            overallProgress >= 40 -> "En progrès. Essayez d'être plus régulier. 📈"
            else -> "Vous pouvez mieux faire ! Consultez nos conseils. 💡"
        }
    }

    /**
     * Filtre les sessions pour la période de l'objectif
     */
    fun filterSessionsForGoal(sessions: List<SleepSession>, goal: Goal): List<SleepSession> {
        return sessions.filter { session ->
            session.date >= goal.startDate && session.date <= goal.endDate
        }
    }

    /**
     * Calcule les jours restants pour atteindre l'objectif
     */
    fun getDaysRemaining(goal: Goal): Int {
        val now = System.currentTimeMillis()
        val remainingMillis = goal.endDate - now
        return (remainingMillis / (24 * 60 * 60 * 1000)).toInt().coerceAtLeast(0)
    }

    /**
     * Formate la période de l'objectif
     */
    fun formatGoalPeriod(goal: Goal): String {
        val start = SleepUtils.formatDate(goal.startDate)
        val end = SleepUtils.formatDate(goal.endDate)
        return "$start - $end"
    }
}