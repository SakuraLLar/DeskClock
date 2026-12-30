package dev.sakura.deskclock.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.sakura.deskclock.domain.model.ClockFontStyle
import dev.sakura.deskclock.domain.model.ClockSettings
import dev.sakura.deskclock.domain.repoistory.ClockSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class DataStoreClockSettingsRepository(
    private val dataStore: DataStore<Preferences>,
    private val defaultSettings: ClockSettings = ClockSettings(),
) : ClockSettingsRepository {
    private object Keys {
        val TEXT_COLOR = longPreferencesKey("text_color")
        val BACKGROUND_COLOR = longPreferencesKey("background_color")
        val FONT_STYLE = stringPreferencesKey("font_style")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val SHOW_DATE = booleanPreferencesKey("show_date")
        val IS_24_HOUR = booleanPreferencesKey("is_24_hour")
    }

    override val settings: Flow<ClockSettings> =
        dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(androidx.datastore.preferences.core.emptyPreferences())
                } else throw exception
            }
            .map { preferences ->
                ClockSettings(
                    textColorArgb = preferences[Keys.TEXT_COLOR]
                        ?: defaultSettings.textColorArgb,

                    backgroundColorArgb = preferences[Keys.BACKGROUND_COLOR]
                        ?: defaultSettings.backgroundColorArgb,

                    fontStyle = ClockFontStyle.fromStorageKey(preferences[Keys.FONT_STYLE]),

                    fontScale = (preferences[Keys.FONT_SCALE]
                        ?: defaultSettings.fontScale).coerceIn(0.75f, 1.35f),

                    showSeconds = preferences[Keys.SHOW_SECONDS] ?: defaultSettings.showSeconds,

                    showDate = preferences[Keys.SHOW_DATE] ?: defaultSettings.showDate,

                    is24Hour = preferences[Keys.IS_24_HOUR] ?: defaultSettings.is24Hour,
                )
            }

    override suspend fun update(transform: (ClockSettings) -> ClockSettings) {
        dataStore.edit { preferences ->

            // Obtain the current settings from DataStore.
            val currentSettings = ClockSettings(
                textColorArgb = preferences[Keys.TEXT_COLOR]
                    ?: defaultSettings.textColorArgb,

                backgroundColorArgb = preferences[Keys.BACKGROUND_COLOR]
                    ?: defaultSettings.backgroundColorArgb,

                fontStyle = ClockFontStyle.fromStorageKey(preferences[Keys.FONT_STYLE]),

                fontScale = (preferences[Keys.FONT_SCALE]
                    ?: defaultSettings.fontScale).coerceIn(0.75f, 1.35f),

                showSeconds = preferences[Keys.SHOW_SECONDS] ?: defaultSettings.showSeconds,

                showDate = preferences[Keys.SHOW_DATE] ?: defaultSettings.showDate,

                is24Hour = preferences[Keys.IS_24_HOUR] ?: defaultSettings.is24Hour,
            )

            // Change only the necessary parameters.
            val updatedSettings = transform(currentSettings).let {
                it.copy(
                    fontScale = it.fontScale.coerceIn(0.75f, 1.35f)
                )
            }

            preferences[Keys.TEXT_COLOR] = updatedSettings.textColorArgb
            preferences[Keys.BACKGROUND_COLOR] = updatedSettings.backgroundColorArgb
            preferences[Keys.FONT_STYLE] = updatedSettings.fontStyle.storageKey
            preferences[Keys.FONT_SCALE] = updatedSettings.fontScale
            preferences[Keys.SHOW_SECONDS] = updatedSettings.showSeconds
            preferences[Keys.SHOW_DATE] = updatedSettings.showDate
            preferences[Keys.IS_24_HOUR] = updatedSettings.is24Hour
        }
    }
}
