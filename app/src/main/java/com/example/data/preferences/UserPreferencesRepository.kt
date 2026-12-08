package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.migajaDataStore: DataStore<Preferences> by preferencesDataStore(name = "migaja_prefs")

data class AppPreferencesState(
    val bcvRate: Double = 52.40,
    val isManualRateOverride: Boolean = false,
    val lastBcvSyncTimestamp: Long? = null,
    val lastBcvOfficialSourceDate: String? = null,
    val onboardingCompleted: Boolean = false,
    val backupBannerDismissed: Boolean = false,
    val hasSeededInitialData: Boolean = false,
    val hasUserActivity: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val BCV_RATE = doublePreferencesKey("bcv_rate")
        val IS_MANUAL_RATE_OVERRIDE = booleanPreferencesKey("is_manual_rate_override")
        val LAST_BCV_SYNC_TIMESTAMP = longPreferencesKey("last_bcv_sync_timestamp")
        val LAST_BCV_SOURCE_DATE = stringPreferencesKey("last_bcv_source_date")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val BACKUP_BANNER_DISMISSED = booleanPreferencesKey("backup_banner_dismissed")
        val HAS_SEEDED_INITIAL_DATA = booleanPreferencesKey("has_seeded_initial_data")
        val HAS_USER_ACTIVITY = booleanPreferencesKey("has_user_activity")
    }

    val preferencesFlow: Flow<AppPreferencesState> = context.migajaDataStore.data.map { prefs ->
        AppPreferencesState(
            bcvRate = prefs[Keys.BCV_RATE] ?: 52.40,
            isManualRateOverride = prefs[Keys.IS_MANUAL_RATE_OVERRIDE] ?: false,
            lastBcvSyncTimestamp = prefs[Keys.LAST_BCV_SYNC_TIMESTAMP],
            lastBcvOfficialSourceDate = prefs[Keys.LAST_BCV_SOURCE_DATE],
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            backupBannerDismissed = prefs[Keys.BACKUP_BANNER_DISMISSED] ?: false,
            hasSeededInitialData = prefs[Keys.HAS_SEEDED_INITIAL_DATA] ?: false,
            hasUserActivity = prefs[Keys.HAS_USER_ACTIVITY] ?: false
        )
    }

    suspend fun updateBcvRateManual(newRate: Double) {
        if (newRate <= 0.0) return
        context.migajaDataStore.edit { prefs ->
            prefs[Keys.BCV_RATE] = newRate
            prefs[Keys.IS_MANUAL_RATE_OVERRIDE] = true
        }
    }

    suspend fun applyOfficialBcvRate(
        newRate: Double,
        sourceDateIso: String?,
        syncedAtMillis: Long = System.currentTimeMillis()
    ) {
        if (newRate <= 0.0) return
        context.migajaDataStore.edit { prefs ->
            prefs[Keys.BCV_RATE] = newRate
            prefs[Keys.IS_MANUAL_RATE_OVERRIDE] = false
            prefs[Keys.LAST_BCV_SYNC_TIMESTAMP] = syncedAtMillis
            if (!sourceDateIso.isNullOrBlank()) {
                prefs[Keys.LAST_BCV_SOURCE_DATE] = sourceDateIso
            }
        }
    }

    suspend fun setOnboardingCompleted() {
        context.migajaDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun dismissBackupBanner() {
        context.migajaDataStore.edit { prefs ->
            prefs[Keys.BACKUP_BANNER_DISMISSED] = true
        }
    }

    suspend fun markSeeded() {
        context.migajaDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEDED_INITIAL_DATA] = true
        }
    }

    suspend fun markUserActivity() {
        context.migajaDataStore.edit { prefs ->
            prefs[Keys.HAS_USER_ACTIVITY] = true
        }
    }
}
