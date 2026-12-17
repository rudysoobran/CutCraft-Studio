package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(name = "studio_prefs")

data class StudioPreferences(
    val useMetricUnits: Boolean = false,
    val snapToGrid: Boolean = true,
    val showBladeTravel: Boolean = true,
    val lastMachineName: String? = null,
    val lastMachineAddress: String? = null
)

class UserPreferencesDataStore(private val context: Context) {
    private object Keys {
        val USE_METRIC = booleanPreferencesKey("use_metric_units")
        val SNAP_TO_GRID = booleanPreferencesKey("snap_to_grid")
        val SHOW_BLADE_TRAVEL = booleanPreferencesKey("show_blade_travel")
        val LAST_MACHINE_NAME = stringPreferencesKey("last_machine_name")
        val LAST_MACHINE_ADDRESS = stringPreferencesKey("last_machine_address")
    }

    val preferencesFlow: Flow<StudioPreferences> = context.studioDataStore.data.map { prefs ->
        StudioPreferences(
            useMetricUnits = prefs[Keys.USE_METRIC] ?: false,
            snapToGrid = prefs[Keys.SNAP_TO_GRID] ?: true,
            showBladeTravel = prefs[Keys.SHOW_BLADE_TRAVEL] ?: true,
            lastMachineName = prefs[Keys.LAST_MACHINE_NAME],
            lastMachineAddress = prefs[Keys.LAST_MACHINE_ADDRESS]
        )
    }

    suspend fun setUseMetricUnits(useMetric: Boolean) {
        context.studioDataStore.edit { it[Keys.USE_METRIC] = useMetric }
    }

    suspend fun setSnapToGrid(snap: Boolean) {
        context.studioDataStore.edit { it[Keys.SNAP_TO_GRID] = snap }
    }

    suspend fun setLastMachine(name: String, address: String) {
        context.studioDataStore.edit {
            it[Keys.LAST_MACHINE_NAME] = name
            it[Keys.LAST_MACHINE_ADDRESS] = address
        }
    }
}
