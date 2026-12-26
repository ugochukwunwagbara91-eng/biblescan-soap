package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

private val Context.streakDataStore: DataStore<Preferences> by preferencesDataStore(name = "biblescan_prefs")

data class StreakState(
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalStudies: Int = 0,
    val lastStudyEpochDay: Long = -1L,
    val scriptureFontSizeSp: Int = 18
) {
    val studiedToday: Boolean
        get() = lastStudyEpochDay == StreakPreferences.todayEpochDay()
}

class StreakPreferences(private val context: Context) {

    private object Keys {
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val TOTAL_STUDIES = intPreferencesKey("total_studies")
        val LAST_STUDY_EPOCH_DAY = longPreferencesKey("last_study_epoch_day")
        val SCRIPTURE_FONT_SIZE = intPreferencesKey("scripture_font_size_sp")
    }

    val streakFlow: Flow<StreakState> = context.streakDataStore.data.map { prefs ->
        val today = todayEpochDay()
        val lastDay = prefs[Keys.LAST_STUDY_EPOCH_DAY] ?: -1L
        val storedStreak = prefs[Keys.CURRENT_STREAK] ?: 0
        // If user missed more than 1 full day, active streak resets visually to 0
        val effectiveStreak = when {
            lastDay < 0L -> 0
            today - lastDay <= 1L -> storedStreak
            else -> 0
        }
        StreakState(
            currentStreak = effectiveStreak,
            bestStreak = prefs[Keys.BEST_STREAK] ?: 0,
            totalStudies = prefs[Keys.TOTAL_STUDIES] ?: 0,
            lastStudyEpochDay = lastDay,
            scriptureFontSizeSp = prefs[Keys.SCRIPTURE_FONT_SIZE] ?: 18
        )
    }

    suspend fun recordDailyStudy() {
        val today = todayEpochDay()
        context.streakDataStore.edit { prefs ->
            val lastDay = prefs[Keys.LAST_STUDY_EPOCH_DAY] ?: -1L
            val storedStreak = prefs[Keys.CURRENT_STREAK] ?: 0
            val total = prefs[Keys.TOTAL_STUDIES] ?: 0
            val best = prefs[Keys.BEST_STREAK] ?: 0

            val newStreak = when {
                lastDay == today -> storedStreak.coerceAtLeast(1)
                lastDay == today - 1L -> storedStreak + 1
                else -> 1
            }

            prefs[Keys.CURRENT_STREAK] = newStreak
            prefs[Keys.BEST_STREAK] = maxOf(best, newStreak)
            prefs[Keys.LAST_STUDY_EPOCH_DAY] = today
            prefs[Keys.TOTAL_STUDIES] = total + 1
        }
    }

    suspend fun updateScriptureFontSize(sizeSp: Int) {
        val clamped = sizeSp.coerceIn(15, 24)
        context.streakDataStore.edit { prefs ->
            prefs[Keys.SCRIPTURE_FONT_SIZE] = clamped
        }
    }

    suspend fun mergeCloudStats(
        cloudCurrentStreak: Int,
        cloudBestStreak: Int,
        cloudTotalStudies: Int,
        cloudLastStudyEpochDay: Long
    ) {
        context.streakDataStore.edit { prefs ->
            val localBest = prefs[Keys.BEST_STREAK] ?: 0
            val localTotal = prefs[Keys.TOTAL_STUDIES] ?: 0
            val localLastDay = prefs[Keys.LAST_STUDY_EPOCH_DAY] ?: -1L
            val localCurrent = prefs[Keys.CURRENT_STREAK] ?: 0

            prefs[Keys.BEST_STREAK] = maxOf(localBest, cloudBestStreak.coerceAtLeast(0))
            prefs[Keys.TOTAL_STUDIES] = maxOf(localTotal, cloudTotalStudies.coerceAtLeast(0))
            if (cloudLastStudyEpochDay > localLastDay) {
                prefs[Keys.LAST_STUDY_EPOCH_DAY] = cloudLastStudyEpochDay
                prefs[Keys.CURRENT_STREAK] = cloudCurrentStreak.coerceAtLeast(0)
            } else if (cloudLastStudyEpochDay == localLastDay) {
                prefs[Keys.CURRENT_STREAK] = maxOf(localCurrent, cloudCurrentStreak.coerceAtLeast(0))
            }
        }
    }

    companion object {
        fun todayEpochDay(): Long {
            val cal = Calendar.getInstance()
            val utcMillis = cal.timeInMillis + cal.get(Calendar.ZONE_OFFSET) + cal.get(Calendar.DST_OFFSET)
            return utcMillis / (24L * 60L * 60L * 1000L)
        }
    }
}
