package dev.sakura.deskclock.data.settings

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

val Context.clockSettingsDateStore by preferencesDataStore(
    name = "clock_settings"
)
