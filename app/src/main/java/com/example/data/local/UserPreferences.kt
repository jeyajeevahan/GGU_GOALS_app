package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "scholar_pulse_prefs")

data class AlertSettings(
    val dailySyncEnabled: Boolean = true,
    val notifyUrgentAll: Boolean = true,
    val leadDays: Set<Int> = setOf(7, 3, 1),
    val lastSyncMillis: Long = 0L
)

class UserPreferences(private val context: Context) {
    private object Keys {
        val DAILY_SYNC_ENABLED = booleanPreferencesKey("daily_sync_enabled")
        val NOTIFY_URGENT_ALL = booleanPreferencesKey("notify_urgent_all")
        val LEAD_DAYS = stringSetPreferencesKey("alert_lead_days")
        val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
    }

    val settingsFlow: Flow<AlertSettings> = context.dataStore.data.map { prefs ->
        val leadDayStrings = prefs[Keys.LEAD_DAYS] ?: setOf("7", "3", "1")
        val parsedDays = leadDayStrings.mapNotNull { it.toIntOrNull() }.toSet()
            .ifEmpty { setOf(7, 3, 1) }

        AlertSettings(
            dailySyncEnabled = prefs[Keys.DAILY_SYNC_ENABLED] ?: true,
            notifyUrgentAll = prefs[Keys.NOTIFY_URGENT_ALL] ?: true,
            leadDays = parsedDays,
            lastSyncMillis = prefs[Keys.LAST_SYNC_MILLIS] ?: 0L
        )
    }

    suspend fun getSettingsOnce(): AlertSettings = settingsFlow.first()

    suspend fun setLastSyncMillis(millis: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_SYNC_MILLIS] = millis
        }
    }

    suspend fun setDailySyncEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DAILY_SYNC_ENABLED] = enabled
        }
    }

    suspend fun setNotifyUrgentAll(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFY_URGENT_ALL] = enabled
        }
    }

    suspend fun toggleLeadDay(day: Int) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.LEAD_DAYS] ?: setOf("7", "3", "1")).toMutableSet()
            val key = day.toString()
            if (current.contains(key) && current.size > 1) {
                current.remove(key)
            } else {
                current.add(key)
            }
            prefs[Keys.LEAD_DAYS] = current
        }
    }
}
