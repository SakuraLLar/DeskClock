package dev.sakura.deskclock.presentation.clock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.sakura.deskclock.data.settings.DataStoreClockSettingsRepository
import dev.sakura.deskclock.data.settings.clockSettingsDateStore
import dev.sakura.deskclock.domain.model.ClockSettings
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.text.format.DateFormat as AndroidDateFormat

@Composable
fun ClockScreen() {
    val context = LocalContext.current.applicationContext

    // System time format on the first launch.
    val defaultSettings = remember(context) {
        ClockSettings(
            is24Hour = AndroidDateFormat.is24HourFormat(context)
        )
    }

    // Create Repository.
    val repository = remember(context) {
        DataStoreClockSettingsRepository(
            dataStore = context.clockSettingsDateStore,
            defaultSettings = defaultSettings,
        )
    }

    // Create ViewModel.
    val factory = remember(repository) {
        ClockViewModelFactory(repository)
    }
    val viewModel: ClockViewModel = viewModel(factory = factory)

    // Get the settings from ViewModel.
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    // Keep the current system time as the local screen state.
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Time update (every second).
    LaunchedEffect(settings.showSeconds) {
        while (true) {
            val now = System.currentTimeMillis()
            currentTime = now

            val interval = if (settings.showSeconds) {
                1_00L
            } else 60_000L

            delay(interval - (now % interval))
        }
    }

    // Time formatting.
    val time = remember(
        currentTime,
        settings.is24Hour,
        settings.showSeconds,
    ) {
        val pattern = buildString {
            append(if (settings.is24Hour) "HH:mm" else "h:mm")

            if (settings.showSeconds) append(":ss")
            if (!settings.is24Hour) append(" a")
        }

        SimpleDateFormat(
            pattern,
            Locale.getDefault()
        ).format(Date(currentTime))
    }

    // Date formatting.
    val date = remember(
        currentTime,
        settings.showDate,
    ) {
        if (settings.showDate) {
            SimpleDateFormat(
                "EEEE, d MMMM",
                Locale.getDefault()
            ).format(Date(currentTime))
        } else ""
    }

    ClockContent(
        time = time,
        date = date,
        settings = settings,

        onToggleFormat = viewModel::toggleFormat,
        onTextColorChange = viewModel::setTextColor,
        onBackgroundColorChange = viewModel::setBackgroundColor,
        onFontStyleChange = viewModel::setFontStyle,
        onFontScaleChange = viewModel::setFontScale,
        onShowSecondsChange = viewModel::setShowSeconds,
        onShowDateChange = viewModel::setShowDate,
    )
}
