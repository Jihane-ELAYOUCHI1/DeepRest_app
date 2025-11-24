package com.example.sleepwell.utils

import com.example.sleepwell.models.SleepSession
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.abs

object SleepUtils {

    /**
     * Calcule la durée de sommeil entre deux heures
     */
    fun calculateDuration(bedtime: String, wakeTime: String): Float {
        try {
            val format = SimpleDateFormat("HH:mm", Locale.getDefault())
            val bedDate = format.parse(bedtime)
            val wakeDate = format.parse(wakeTime)

            if (bedDate != null && wakeDate != null) {
                var diff = wakeDate.time - bedDate.time

                // Si l'heure de réveil est avant l'heure du coucher,
                // ajouter 24h (passage à minuit)
                if (diff < 0) {
                    diff += 24 * 60 * 60 * 1000
                }

                return diff / (1000f * 60 * 60) // Convertir en heures
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return 0f
    }

    /**
     * Formate la durée en heures et minutes (ex: "7h 15m")
     */
    fun formatDuration(hours: Float): String {
        val h = hours.toInt()
        val m = ((hours - h) * 60).toInt()
        return "${h}h ${m}m"
    }

    /**
     * Calcule la moyenne de durée de sommeil
     */
    fun calculateAverage(sessions: List<SleepSession>): Float {
        if (sessions.isEmpty()) return 0f
        return sessions.map { it.duration }.average().toFloat()
    }

    /**
     * Calcule la tendance (différence avec la semaine précédente)
     */
    fun calculateTrend(currentWeek: List<SleepSession>, previousWeek: List<SleepSession>): Float {
        val currentAvg = calculateAverage(currentWeek)
        val previousAvg = calculateAverage(previousWeek)
        return currentAvg - previousAvg
    }

    /**
     * Formate la tendance pour affichage
     */
    fun formatTrend(trendHours: Float): String {
        val minutes = (abs(trendHours) * 60).toInt()
        val sign = if (trendHours > 0) "+" else ""
        return "$sign$minutes min"
    }

    /**
     * Calcule le score de qualité en pourcentage
     */
    fun getQualityScore(quality: String): Int {
        return when (quality.lowercase()) {
            "excellent" -> 95
            "good" -> 80
            "fair" -> 60
            "poor" -> 35
            else -> 0
        }
    }

    /**
     * Génère un insight basé sur les données
     */
    fun generateInsight(
        sessions: List<SleepSession>,
        average: Float,
        trend: Float
    ): String {
        if (sessions.isEmpty()) {
            return "Commencez à enregistrer vos sessions de sommeil pour obtenir des insights personnalisés"
        }

        // Analyser l'heure de coucher
        val bedtimes = sessions.map { it.bedtime }
        val latestBedtime = bedtimes.maxOrNull()
        val earliestBedtime = bedtimes.minOrNull()

        return when {
            trend > 0.5f -> "Excellent ! Vous dormez ${formatDuration(trend)} de plus qu'avant. Continuez !"
            trend < -0.5f -> "Vous dormez ${formatDuration(abs(trend))} de moins qu'avant. Essayez de vous coucher plus tôt."
            average < 6f -> "Votre moyenne de sommeil est de ${formatDuration(average)}. Essayez de viser 7-9 heures."
            average > 9f -> "Vous dormez beaucoup ! Assurez-vous que c'est un sommeil de qualité."
            sessions.last().quality.lowercase() == "poor" -> "Votre dernière nuit n'était pas optimale. Consultez nos conseils pour améliorer votre sommeil."
            else -> "Votre sommeil est stable. Maintenez vos bonnes habitudes !"
        }
    }

    /**
     * Obtient les 7 derniers jours pour le graphique
     */
    fun getLastSevenDaysLabels(): List<String> {
        val labels = mutableListOf<String>()
        val calendar = Calendar.getInstance()
        val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())

        for (i in 6 downTo 0) {
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            labels.add(dayFormat.format(calendar.time))
            calendar.add(Calendar.DAY_OF_YEAR, i)
        }

        return labels
    }

    /**
     * Formate une date en string lisible
     */
    fun formatDate(timestamp: Long): String {
        val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return format.format(Date(timestamp))
    }
    /**
     * Calcule l'heure moyenne de coucher en millisecondes depuis minuit
     */
    fun calculateAverageBedtime(sessions: List<SleepSession>): Long {
        if (sessions.isEmpty()) return 0L

        val format = SimpleDateFormat("HH:mm", Locale.getDefault())
        val totalMs = sessions.mapNotNull { session ->
            try {
                val bedDate = format.parse(session.bedtime)
                bedDate?.let {
                    val cal = Calendar.getInstance().apply { time = it }
                    val hours = cal.get(Calendar.HOUR_OF_DAY)
                    val minutes = cal.get(Calendar.MINUTE)
                    TimeUnit.HOURS.toMillis(hours.toLong()) + TimeUnit.MINUTES.toMillis(minutes.toLong())
                }
            } catch (e: Exception) {
                null
            }
        }.sum()

        return totalMs / sessions.size
    }
}