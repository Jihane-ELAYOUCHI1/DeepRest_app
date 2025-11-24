package com.example.sleepwell.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.room.Entity
import androidx.room.PrimaryKey

// Modèle pour l'onboarding
data class OnboardingItem(
    @DrawableRes val image: Int,
    @StringRes val title: Int,
    @StringRes val description: Int
)

// Modèle pour les sessions de sommeil
@Entity(tableName = "sleep_sessions")
data class SleepSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val bedtime: String, // Format "HH:mm"
    val wakeTime: String, // Format "HH:mm"
    val duration: Float, // en heures
    val quality: String, // excellent, good, fair, poor
    val notes: String = "",
    val date: Long = System.currentTimeMillis()
)

// Modèle pour les objectifs
@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val targetDuration: Float, // en heures (ex: 8.0 pour 8h)
    val targetQuality: Int, // pourcentage (ex: 70 pour 70%)
    val startDate: Long = System.currentTimeMillis(),
    val endDate: Long = System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000), // 7 jours par défaut
    val isActive: Boolean = true,
    val achieved: Boolean = false
)

// Modèle pour les conseils
data class Tip(
    @DrawableRes val icon: Int,
    @StringRes val title: Int,
    @StringRes val description: Int,
    val resourceUrl: String? = null
)

// Modèle pour les utilisateurs
@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String,
    val email: String,
    val password: String, // En production, utiliser un hash
    val dateOfBirth: Long, // Timestamp
    val createdAt: Long = System.currentTimeMillis()
)