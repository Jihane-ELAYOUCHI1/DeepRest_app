package com.example.sleepwell.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.sleepwell.R
import com.example.sleepwell.database.AppDatabase
import com.example.sleepwell.utils.NotificationHelper
import com.example.sleepwell.utils.PreferencesHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class LogAlarmReceiver : BroadcastReceiver() {

    private val NOTIFICATION_ID = 2 // ID unique pour cette notification

    override fun onReceive(context: Context, intent: Intent) {
        // Utiliser une Coroutine pour accéder à la base de données de manière asynchrone
        CoroutineScope(Dispatchers.IO).launch {
            val userId = PreferencesHelper(context).getUserId()
            val database = AppDatabase.getDatabase(context)

            // Vérifier si une session a déjà été enregistrée pour AUJOURD'HUI
            val today = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            // On vérifie s'il y a une session enregistrée après minuit.
            val lastSession = database.sleepSessionDao().getLastSession(userId)

            // Si la dernière session a été enregistrée AVANT aujourd'hui à minuit, on notifie.
            if (lastSession == null || lastSession.date < today) {
                NotificationHelper.showNotification(
                    context,
                    NOTIFICATION_ID,
                    context.getString(R.string.notification_log_title), // 📝 N'oubliez pas d'enregistrer !
                    context.getString(R.string.notification_log_message) // Comment s'est passée votre nuit ?
                )
            }
        }
    }
}