package com.northfield.mashforge.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.WeakHashMap

data class AppPreferences(
    val activeRecipeId: String = "preset_west_coast_ipa",
    val useMetricUnits: Boolean = true,
    val useDynamicColor: Boolean = false,
    val debugProPreview: Boolean = false,
    val activeBrewStepIndex: Int = 0,
    val lastCloudSyncEpochMs: Long = 0L,
)

class PreferencesRepository(context: Context) {

    private val appContext = context.applicationContext ?: context
    private val dataStore: DataStore<Preferences> = getOrCreateDataStore(appContext)

    private object Keys {
        val ACTIVE_RECIPE_ID = stringPreferencesKey("active_recipe_id")
        val USE_METRIC = booleanPreferencesKey("use_metric_units")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val ACTIVE_BREW_STEP = intPreferencesKey("active_brew_step_index")
        val LAST_CLOUD_SYNC = longPreferencesKey("last_cloud_sync_epoch_ms")
    }

    val preferencesFlow: Flow<AppPreferences> = dataStore.data.map { prefs ->
        AppPreferences(
            activeRecipeId = prefs[Keys.ACTIVE_RECIPE_ID] ?: "preset_west_coast_ipa",
            useMetricUnits = prefs[Keys.USE_METRIC] ?: true,
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
            activeBrewStepIndex = prefs[Keys.ACTIVE_BREW_STEP] ?: 0,
            lastCloudSyncEpochMs = prefs[Keys.LAST_CLOUD_SYNC] ?: 0L,
        )
    }

    suspend fun getSnapshot(): AppPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setActiveRecipeId(id: String) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.ACTIVE_RECIPE_ID] = id }
        }
    }

    suspend fun setUseMetricUnits(metric: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.USE_METRIC] = metric }
        }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setActiveBrewStepIndex(index: Int) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.ACTIVE_BREW_STEP] = index.coerceAtLeast(0) }
        }
    }

    suspend fun setLastCloudSyncEpochMs(epochMs: Long) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.LAST_CLOUD_SYNC] = epochMs }
        }
    }

    companion object {
        private val stores = WeakHashMap<Context, DataStore<Preferences>>()

        private fun getOrCreateDataStore(appContext: Context): DataStore<Preferences> =
            synchronized(stores) {
                stores.getOrPut(appContext) {
                    PreferenceDataStoreFactory.create(
                        produceFile = { appContext.preferencesDataStoreFile("mashforge_prefs") },
                    )
                }
            }
    }
}
