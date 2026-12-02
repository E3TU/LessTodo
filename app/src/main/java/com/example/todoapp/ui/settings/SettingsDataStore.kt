package com.example.todoapp.ui.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

private const val SETTINGS_FILE = "settings"

/**
 * Settings backed by a preferences DataStore.
 *
 * The store is built with [PreferenceDataStoreFactory] instead of the
 * `Context.preferencesDataStore` property delegate, so there is exactly one instance in
 * the process no matter how many files read these settings.
 */
object SettingsDataStore {
    private val MATERIAL_YOU_ENABLED = booleanPreferencesKey("material_you_enabled")

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile
    private var store: DataStore<Preferences>? = null

    @Volatile
    private var materialYouState: StateFlow<Boolean>? = null

    private fun store(context: Context): DataStore<Preferences> {
        store?.let { return it }
        synchronized(this) {
            store?.let { return it }
            val dataDir = File(context.applicationContext.filesDir, "datastore")
            if (!dataDir.exists()) {
                dataDir.mkdirs()
            }
            val created = PreferenceDataStoreFactory.create(
                scope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
                produceFile = { File(dataDir, "$SETTINGS_FILE.preferences_pb") }
            )
            store = created
            return created
        }
    }

    /**
     * A single cached flow shared by every caller, so the theme wrapper and the
     * settings screen observe one collection instead of one each.
     */
    fun materialYouEnabled(context: Context): StateFlow<Boolean> {
        materialYouState?.let { return it }
        synchronized(this) {
            materialYouState?.let { return it }
            val flow = store(context).data
                .map { preferences -> preferences[MATERIAL_YOU_ENABLED] ?: false }
                .distinctUntilChanged()
                .stateIn(
                    scope = scope,
                    started = SharingStarted.Eagerly,
                    initialValue = false
                )
            materialYouState = flow
            return flow
        }
    }

    fun setMaterialYouEnabled(context: Context, enabled: Boolean) {
        scope.launch {
            store(context).edit { preferences ->
                preferences[MATERIAL_YOU_ENABLED] = enabled
            }
        }
    }
}
