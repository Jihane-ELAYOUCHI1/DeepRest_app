package com.example.sleepwell.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.sleepwell.utils.AlarmScheduler
import com.example.sleepwell.database.AppDatabase
import com.example.sleepwell.utils.PreferencesHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Vérifie si l'action est bien le démarrage complet
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {

            // Les rappels d'alarme doivent être replanifiés
            // Cela nécessite d'accéder à la BDD pour le Rappel de l'Heure du Coucher (qui dépend des données)
            // et de replanifier le Rappel d'Enregistrement (qui est à heure fixe)

            // 1. Replanifier le Rappel d'Enregistrement (Log Reminder) à 9h00 (heure fixe)
            AlarmScheduler.scheduleLogReminderAlarm(context, 9, 0)

            // 2. Replanifier le Rappel de l'Heure du Coucher (Bedtime Reminder)
            // Le calcul de l'heure moyenne DOIT se faire sur un thread non-UI (Dispatcher.IO)
            CoroutineScope(Dispatchers.IO).launch {
                val database = AppDatabase.getDatabase(context)
                val prefsHelper = PreferencesHelper(context)
                val userId = prefsHelper.getUserId()

                // Charger les sessions pour calculer la moyenne
                val sessions = database.sleepSessionDao().getLastSevenSessions(userId)

                if (sessions.isNotEmpty()) {
                    // Calculer l'heure de coucher moyenne en millisecondes depuis minuit
                    val averageBedtimeMs = com.example.sleepwell.utils.SleepUtils.calculateAverageBedtime(sessions)

                    // Définir la marge (30 minutes avant l'heure moyenne)
                    val reminderOffsetMs = TimeUnit.MINUTES.toMillis(30)
                    val targetTimeMs = averageBedtimeMs - reminderOffsetMs

                    if (targetTimeMs > 0) {
                        AlarmScheduler.scheduleBedtimeAlarm(context, targetTimeMs)
                    }
                }
            }
        }
    }
}