package dev.sakura.deskclock.domain.repoistory

import dev.sakura.deskclock.domain.model.ClockSettings
import kotlinx.coroutines.flow.Flow

interface ClockSettingsRepository {
    val settings: Flow<ClockSettings>

    suspend fun update(
        transform: (ClockSettings) -> ClockSettings,
    )
}
