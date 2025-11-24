package com.example.sleepwell.utils

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.sleepwell.receivers.BedtimeAlarmReceiver
import com.example.sleepwell.receivers.LogAlarmReceiver
import java.util.Calendar
import java.util.concurrent.TimeUnit

object AlarmScheduler {

    private const val BEDTIME_REQUEST_CODE = 100
    private const val LOG_REQUEST_CODE = 101

    // Obtenir le service AlarmManager
    private fun getAlarmManager(context: Context): AlarmManager {
        return context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    }

    /**
     * Planifie le rappel de l'heure du coucher, basé sur la moyenne de l'utilisateur.
     * @param targetTimeMs Millisecondes depuis minuit (00:00) pour le déclenchement.
     */
    fun scheduleBedtimeAlarm(context: Context, targetTimeMs: Long) {
        val alarmManager = getAlarmManager(context)
        val intent = Intent(context, BedtimeAlarmReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            context, BEDTIME_REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Fix: Utilisation correcte des conversions
        val hours = (targetTimeMs / (60 * 60 * 1000)).toInt()
        val minutes = ((targetTimeMs % (60 * 60 * 1000)) / (60 * 1000)).toInt()

        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, hours)
            set(Calendar.MINUTE, minutes)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }
    /**
     * Planifie le rappel d'enregistrement (Log Reminder) à une heure fixe (ex: 9h00).
     */
    fun scheduleLogReminderAlarm(context: Context, hour: Int, minute: Int) {
        val alarmManager = getAlarmManager(context)
        val intent = Intent(context, LogAlarmReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            LOG_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Si l'heure est déjà passée aujourd'hui, planifier pour demain
        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        // Planifier l'alarme à répéter quotidiennement
        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }
}