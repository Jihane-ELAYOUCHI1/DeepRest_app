package com.example.sleepwell.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.sleepwell.R
import com.example.sleepwell.database.AppDatabase
import com.example.sleepwell.models.SleepSession
import com.example.sleepwell.utils.AlarmScheduler // NOUVEAU
import com.example.sleepwell.utils.NotificationHelper // NOUVEAU
import com.example.sleepwell.utils.PreferencesHelper
import com.example.sleepwell.utils.SleepUtils
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch
import java.util.*
import java.util.concurrent.TimeUnit // NOUVEAU

class DashboardFragment : Fragment() {

    private lateinit var tvSleepDuration: TextView
    private lateinit var chipQuality: Chip
    private lateinit var chartWeeklyDuration: BarChart
    private lateinit var chartQualityTrend: LineChart
    private lateinit var tvInsight: TextView
    private lateinit var tvAverage: TextView
    private lateinit var tvTrend: TextView

    private lateinit var database: AppDatabase
    private lateinit var prefsHelper: PreferencesHelper

    private var sessions: List<SleepSession> = emptyList()

    // Couleurs du thème modernisé
    private object ChartColors {
        val PRIMARY = Color.parseColor("#5DD5E8")
        val PRIMARY_DARK = Color.parseColor("#4AC5D8")
        val ACCENT = Color.parseColor("#7ED321")
        val GRID = Color.parseColor("#1A3557")
        val TEXT_PRIMARY = Color.parseColor("#FFFFFF")
        val TEXT_SECONDARY = Color.parseColor("#8BA3C1")
        val BACKGROUND = Color.parseColor("#0D1F35")
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_dashboard, container, false)

        database = AppDatabase.getDatabase(requireContext())
        prefsHelper = PreferencesHelper(requireContext())

        // 🚨 Création du canal de notification au démarrage
        NotificationHelper.createNotificationChannel(requireContext())

        initViews(view)
        loadData()

        return view
    }

    private fun initViews(view: View) {
        tvSleepDuration = view.findViewById(R.id.tv_sleep_duration)
        chipQuality = view.findViewById(R.id.chip_quality)
        chartWeeklyDuration = view.findViewById(R.id.chart_weekly_duration)
        chartQualityTrend = view.findViewById(R.id.chart_quality_trend)
        tvInsight = view.findViewById(R.id.tv_insight)
        tvAverage = view.findViewById(R.id.tv_average)
        tvTrend = view.findViewById(R.id.tv_trend)
    }

    private fun loadData() {
        val userId = prefsHelper.getUserId()

        lifecycleScope.launch {
            // Charger les sessions de la dernière semaine
            sessions = database.sleepSessionDao().getLastSevenSessions(userId)

            if (sessions.isNotEmpty()) {
                displayLastNightData()
                displayStatistics()
                setupCharts()

                // NOUVEAU : Planifier les rappels ici
                scheduleBedtimeReminder()
                scheduleLogReminder()
            } else {
                displayEmptyState()
            }
        }
    }

    // --- NOUVELLES FONCTIONS DE PLANIFICATION ---

    private fun scheduleBedtimeReminder() {
        // Calculer l'heure de coucher moyenne en millisecondes depuis minuit
        val averageBedtimeMs = SleepUtils.calculateAverageBedtime(sessions)

        // Définir la marge (30 minutes avant l'heure moyenne)
        val reminderOffsetMs = TimeUnit.MINUTES.toMillis(30)

        // Heure de déclenchement : Heure moyenne - 30 minutes
        val targetTimeMs = averageBedtimeMs - reminderOffsetMs

        // Assurez-vous que le résultat est positif
        if (targetTimeMs > 0) {
            AlarmScheduler.scheduleBedtimeAlarm(requireContext(), targetTimeMs)
        }
    }

    private fun scheduleLogReminder() {
        // Planifier le rappel d'enregistrement quotidien à 9h00 (heure fixe)
        val targetHour = 9
        val targetMinute = 0
        AlarmScheduler.scheduleLogReminderAlarm(requireContext(), targetHour, targetMinute)
    }

    // --- FIN NOUVELLES FONCTIONS ---

    private fun displayLastNightData() {
        val lastSession = sessions.firstOrNull() ?: return

        // Afficher la durée
        tvSleepDuration.text = SleepUtils.formatDuration(lastSession.duration)

        // Afficher la qualité
        chipQuality.text = getQualityText(lastSession.quality)
        chipQuality.setChipBackgroundColorResource(getQualityColor(lastSession.quality))
    }

    private fun displayStatistics() {
        // Calculer la moyenne
        val average = SleepUtils.calculateAverage(sessions)
        tvAverage.text = "Average: ${SleepUtils.formatDuration(average)}"

        // Calculer la tendance
        lifecycleScope.launch {
            val userId = prefsHelper.getUserId()
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -14) // 2 semaines en arrière

            val previousWeekSessions = database.sleepSessionDao()
                .getSessionsFromDate(userId, calendar.timeInMillis)
                .take(7)

            val trend = SleepUtils.calculateTrend(sessions, previousWeekSessions)
            val trendText = SleepUtils.formatTrend(trend)
            tvTrend.text = "Trend: $trendText"

            // Générer l'insight
            val insight = SleepUtils.generateInsight(sessions, average, trend)
            tvInsight.text = insight
        }
    }

    private fun setupCharts() {
        setupWeeklyDurationChart()
        setupQualityTrendChart()
    }

    private fun setupWeeklyDurationChart() {
        val entries = mutableListOf<BarEntry>()
        val labels = SleepUtils.getLastSevenDaysLabels()

        // Créer une map des sessions par jour
        val sessionsByDay = sessions.associateBy { session ->
            val cal = Calendar.getInstance()
            cal.timeInMillis = session.date
            cal.get(Calendar.DAY_OF_YEAR)
        }

        // Remplir les données pour les 7 derniers jours
        val calendar = Calendar.getInstance()
        for (i in 6 downTo 0) {
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
            val session = sessionsByDay[dayOfYear]
            entries.add(BarEntry((6 - i).toFloat(), session?.duration ?: 0f))
            calendar.add(Calendar.DAY_OF_YEAR, i) // Reset
        }

        // Configuration moderne du dataset
        val dataSet = BarDataSet(entries, "Sleep Duration").apply {
            color = ChartColors.PRIMARY
            valueTextColor = ChartColors.TEXT_PRIMARY
            valueTextSize = 10f
            setDrawValues(false)
            highLightAlpha = 255
        }

        val barData = BarData(dataSet)
        chartWeeklyDuration.data = barData

        // Configuration moderne du graphique
        configureBarChart(chartWeeklyDuration, labels)
    }

    private fun configureBarChart(chart: BarChart, labels: List<String>) {
        chart.apply {
            // Style général
            setDrawGridBackground(true)
            setGridBackgroundColor(ChartColors.BACKGROUND)
            description.isEnabled = false
            legend.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = false
            setScaleEnabled(false)
            setPinchZoom(false)
            setDrawBarShadow(false)
            setDrawValueAboveBar(true)

            // Axes
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                textColor = ChartColors.TEXT_SECONDARY
                textSize = 11f
                granularity = 1f
                valueFormatter = IndexAxisValueFormatter(labels)
            }

            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = ChartColors.GRID
                gridLineWidth = 0.5f
                textColor = ChartColors.TEXT_SECONDARY
                textSize = 11f
                axisMinimum = 0f
            }

            axisRight.isEnabled = false

            // Animation
            animateY(1000)
            invalidate()
        }
    }

    private fun setupQualityTrendChart() {
        val entries = mutableListOf<Entry>()

        // Créer une map des sessions par jour
        val sessionsByDay = sessions.associateBy { session ->
            val cal = Calendar.getInstance()
            cal.timeInMillis = session.date
            cal.get(Calendar.DAY_OF_YEAR)
        }

        // Remplir les données pour les 7 derniers jours
        val calendar = Calendar.getInstance()
        for (i in 6 downTo 0) {
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
            val session = sessionsByDay[dayOfYear]
            val quality = session?.quality?.let { SleepUtils.getQualityScore(it).toFloat() } ?: 0f
            entries.add(Entry((6 - i).toFloat(), quality))
            calendar.add(Calendar.DAY_OF_YEAR, i) // Reset
        }

        // Configuration moderne du dataset
        val dataSet = LineDataSet(entries, "Sleep Quality").apply {
            color = ChartColors.ACCENT
            lineWidth = 3f
            setCircleColor(ChartColors.ACCENT)
            circleRadius = 5f
            circleHoleRadius = 2.5f
            setDrawCircleHole(true)
            valueTextColor = ChartColors.TEXT_PRIMARY
            valueTextSize = 0f
            setDrawValues(false)

            // Remplissage sous la ligne
            setDrawFilled(true)
            fillColor = ChartColors.ACCENT
            fillAlpha = 30

            // Mode smooth
            mode = LineDataSet.Mode.CUBIC_BEZIER
            cubicIntensity = 0.2f
        }

        val lineData = LineData(dataSet)
        chartQualityTrend.data = lineData

        // Configuration moderne du graphique
        configureLineChart(chartQualityTrend)
    }

    private fun configureLineChart(chart: LineChart) {
        chart.apply {
            // Style général
            setDrawGridBackground(true)
            setGridBackgroundColor(ChartColors.BACKGROUND)
            description.isEnabled = false
            legend.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(false)
            setPinchZoom(false)

            // Axes
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                textColor = ChartColors.TEXT_SECONDARY
                textSize = 11f
                granularity = 1f
                valueFormatter = IndexAxisValueFormatter(SleepUtils.getLastSevenDaysLabels())
            }

            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = ChartColors.GRID
                gridLineWidth = 0.5f
                textColor = ChartColors.TEXT_SECONDARY
                textSize = 11f
                axisMinimum = 0f
                axisMaximum = 100f
            }

            axisRight.isEnabled = false

            // Animation
            animateX(1000)
            invalidate()
        }
    }

    private fun displayEmptyState() {
        tvSleepDuration.text = "--h --m"
        chipQuality.text = getString(R.string.no_data)
        chipQuality.setChipBackgroundColorResource(R.color.background_dark_top)
        tvAverage.text = "Average: --h --m"
        tvTrend.text = "Trend: --"
        tvInsight.text = getString(R.string.no_sleep_data_message)
    }

    private fun getQualityText(quality: String): String {
        return when (quality.lowercase()) {
            "excellent" -> getString(R.string.quality_excellent)
            "good" -> getString(R.string.quality_good)
            "fair" -> getString(R.string.quality_fair)
            "poor" -> getString(R.string.quality_poor)
            else -> getString(R.string.no_data)
        }
    }

    private fun getQualityColor(quality: String): Int {
        return when (quality.lowercase()) {
            "excellent" -> R.color.quality_excellent
            "good" -> R.color.quality_good
            "fair" -> R.color.quality_fair
            "poor" -> R.color.quality_poor
            else -> R.color.background_dark_top
        }
    }

    override fun onResume() {
        super.onResume()
        // Recharger les données quand on revient sur le fragment
        loadData()
    }
}