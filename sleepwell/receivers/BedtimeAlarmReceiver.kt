package com.example.sleepwell.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.sleepwell.R
import com.example.sleepwell.utils.NotificationHelper

class BedtimeAlarmReceiver : BroadcastReceiver() {

    private val NOTIFICATION_ID = 1 // ID unique pour cette notification

    override fun onReceive(context: Context, intent: Intent) {
        NotificationHelper.showNotification(
            context,
            NOTIFICATION_ID,
            context.getString(R.string.notification_bedtime_title), // 🛏️ Rappel de l'heure de coucher
            context.getString(R.string.notification_bedtime_message), // Commencez votre routine...
            isBedtimeReminder = true
        )
    }
}