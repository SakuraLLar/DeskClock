package dev.sakura.deskclock.presentation.clock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import dev.sakura.deskclock.domain.repoistory.ClockSettingsRepository

class ClockViewModelFactory(
    private val repository: ClockSettingsRepository,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(
        modelClass: Class<T>,
    ): T {
        if (modelClass.isAssignableFrom(ClockViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClockViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
