package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore by preferencesDataStore(name = "maths_war_room_prefs")

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val studentName: String = "",
    val examDateEpochDay: Long = LocalDate.now().plusDays(45).toEpochDay(),
    val dailyStudyHours: Float = 2.5f,
    val sessionDurationMinutes: Int = 45,
    val targetMarks: Int = 72,
    val weakChapterIdsCsv: String = "",
    val lastOpenedChapterId: Int = 1,
    val streakDays: Int = 0,
    val lastActiveEpochDay: Long = 0L
) {
    val weakChapterIds: Set<Int>
        get() = weakChapterIdsCsv.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()
}

class PreferencesManager(private val context: Context) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val STUDENT_NAME = stringPreferencesKey("student_name")
        val EXAM_DATE_EPOCH = longPreferencesKey("exam_date_epoch_day")
        val DAILY_HOURS = floatPreferencesKey("daily_study_hours")
        val SESSION_MINUTES = intPreferencesKey("session_duration_minutes")
        val TARGET_MARKS = intPreferencesKey("target_marks")
        val WEAK_CHAPTERS = stringPreferencesKey("weak_chapter_ids_csv")
        val LAST_OPENED_CHAPTER = intPreferencesKey("last_opened_chapter_id")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_ACTIVE_DAY = longPreferencesKey("last_active_epoch_day")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            studentName = prefs[Keys.STUDENT_NAME] ?: "",
            examDateEpochDay = prefs[Keys.EXAM_DATE_EPOCH] ?: LocalDate.now().plusDays(45).toEpochDay(),
            dailyStudyHours = prefs[Keys.DAILY_HOURS] ?: 2.5f,
            sessionDurationMinutes = prefs[Keys.SESSION_MINUTES] ?: 45,
            targetMarks = prefs[Keys.TARGET_MARKS] ?: 72,
            weakChapterIdsCsv = prefs[Keys.WEAK_CHAPTERS] ?: "",
            lastOpenedChapterId = prefs[Keys.LAST_OPENED_CHAPTER] ?: 1,
            streakDays = prefs[Keys.STREAK_DAYS] ?: 0,
            lastActiveEpochDay = prefs[Keys.LAST_ACTIVE_DAY] ?: 0L
        )
    }

    suspend fun saveSetup(
        studentName: String,
        examDateEpochDay: Long,
        dailyStudyHours: Float,
        sessionMinutes: Int,
        targetMarks: Int,
        weakChapterIds: Set<Int>
    ) {
        val today = LocalDate.now().toEpochDay()
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.STUDENT_NAME] = studentName.trim()
            prefs[Keys.EXAM_DATE_EPOCH] = examDateEpochDay
            prefs[Keys.DAILY_HOURS] = dailyStudyHours.coerceIn(0.5f, 10f)
            prefs[Keys.SESSION_MINUTES] = sessionMinutes.coerceIn(15, 120)
            prefs[Keys.TARGET_MARKS] = targetMarks.coerceIn(28, 80)
            prefs[Keys.WEAK_CHAPTERS] = weakChapterIds.sorted().joinToString(",")
            prefs[Keys.LAST_ACTIVE_DAY] = today
            if ((prefs[Keys.STREAK_DAYS] ?: 0) == 0) {
                prefs[Keys.STREAK_DAYS] = 1
            }
        }
    }

    suspend fun setLastOpenedChapter(chapterId: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_OPENED_CHAPTER] = chapterId
        }
    }

    suspend fun recordDailyActivity() {
        val today = LocalDate.now().toEpochDay()
        context.dataStore.edit { prefs ->
            val last = prefs[Keys.LAST_ACTIVE_DAY] ?: 0L
            val streak = prefs[Keys.STREAK_DAYS] ?: 0
            when {
                last == today -> Unit
                last == today - 1 -> {
                    prefs[Keys.STREAK_DAYS] = streak + 1
                    prefs[Keys.LAST_ACTIVE_DAY] = today
                }
                else -> {
                    prefs[Keys.STREAK_DAYS] = 1
                    prefs[Keys.LAST_ACTIVE_DAY] = today
                }
            }
        }
    }

    suspend fun resetAll() {
        context.dataStore.edit { it.clear() }
    }
}
