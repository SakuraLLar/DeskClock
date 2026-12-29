package dev.sakura.deskclock.presentation.clock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import dev.sakura.deskclock.presentation.clock.model.ClockAppearance
import dev.sakura.deskclock.presentation.clock.model.ClockFontStyle
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.text.format.DateFormat as AndroidDateFormat

@Composable
fun ClockScreen() {
    val context = LocalContext.current

    // Time format according to system settings.
    var is24Hour by rememberSaveable {
        mutableStateOf(
            AndroidDateFormat.is24HourFormat(context)
        )
    }

    // Current time.
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Text and background color.
    var textColorArgb by rememberSaveable { mutableLongStateOf(0xFFFFFFFFL) }
    var backgroundColorArgb by rememberSaveable { mutableLongStateOf(0xFF080808L) }

    // The state of the font and scale
    var fontStyle by rememberSaveable { mutableStateOf(ClockFontStyle.SANS_SERIF) }
    var fontScale by rememberSaveable { mutableFloatStateOf(1f) }

    // State for displaying seconds and date.
    var showSeconds by rememberSaveable { mutableStateOf(true) }
    var showDate by rememberSaveable { mutableStateOf(true) }

    // Time update (every second).
    LaunchedEffect(showSeconds) {
        while (true) {
            val now = System.currentTimeMillis()
            currentTime = now

            val interval = if (showSeconds) {
                1_00L
            } else 60_000L

            delay(interval - (now % interval))
        }
    }

    // Time formatting.
    val time = remember(currentTime, is24Hour, showSeconds) {
        val pattern = buildString {
            append(if (is24Hour) "HH:mm" else "h:mm")

            if (showSeconds) append(":ss")
            if (!is24Hour) append(" a")
        }

        SimpleDateFormat(
            pattern,
            Locale.getDefault()
        ).format(Date(currentTime))
    }

    // Date formatting.
    val date = remember(currentTime, showDate) {
        if (showDate) {
            SimpleDateFormat(
                "EEEE, d MMMM",
                Locale.getDefault()
            ).format(Date(currentTime))
        } else ""
    }

    val appearance = ClockAppearance(
        textColorArgb = textColorArgb,
        backgroundColorArgb = backgroundColorArgb,
        fontStyle = fontStyle,
        fontScale = fontScale,
        showSeconds = showSeconds,
        showDate = showDate,
    )

    ClockContent(
        time = time,
        date = date,
        is24Hour = is24Hour,
        appearance = appearance,
        onToggleFormat = { is24Hour = !is24Hour },
        onTextColorChange = { textColorArgb = it },
        onBackgroundColorChange = { backgroundColorArgb = it },
        onFontStyleChange = { fontStyle = it },
        onFontScaleChange = { fontScale = it },
        onShowSecondsChange = { showSeconds = it},
        onShowDateChange = { showDate = it},
    )
}
