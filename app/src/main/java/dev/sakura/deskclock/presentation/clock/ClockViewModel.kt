package dev.sakura.deskclock.presentation.clock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.sakura.deskclock.domain.repoistory.ClockSettingsRepository
import dev.sakura.deskclock.domain.model.ClockFontStyle
import dev.sakura.deskclock.domain.model.ClockSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ClockViewModel(
    private val repository: ClockSettingsRepository,
) : ViewModel() {
    val settings: StateFlow<ClockSettings> =
        repository.settings.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ClockSettings(),
        )

    fun toggleFormat() {
        updateSettings { it.copy(is24Hour = !it.is24Hour) }
    }

    fun setTextColor(color: Long) {
        updateSettings { it.copy(textColorArgb = color) }
    }

    fun setBackgroundColor(color: Long) {
        updateSettings { it.copy(backgroundColorArgb = color) }
    }

    fun setFontStyle(style: ClockFontStyle) {
        updateSettings { it.copy(fontStyle = style) }
    }

    fun setFontScale(scale: Float) {
        updateSettings { it.copy(fontScale = scale.coerceIn(0.75f, 1.35f)) }
    }

    fun setShowSeconds(show: Boolean) {
        updateSettings { it.copy(showSeconds = show) }
    }

    fun setShowDate(show: Boolean) {
        updateSettings { it.copy(showDate = show) }
    }

    private fun updateSettings(
        transform: (ClockSettings) -> ClockSettings,
    ) {
        viewModelScope.launch { repository.update(transform) }
    }
}
