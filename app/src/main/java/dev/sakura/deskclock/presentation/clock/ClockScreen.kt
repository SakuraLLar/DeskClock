package dev.sakura.deskclock.presentation.clock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import dev.sakura.deskclock.presentation.clock.model.ClockAppearance
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.text.format.DateFormat as AndroidDateFormat

@Composable
fun ClockScreen() {

    val context = LocalContext.current

    // Time format according to system settings
    var is24Hour by rememberSaveable {
        mutableStateOf(
            AndroidDateFormat.is24HourFormat(context)
        )
    }

    // Current time
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Text and background color
    var textColorArgb by rememberSaveable { mutableLongStateOf(0xFFFFFFFFL) }
    var backgroundColorArgb by rememberSaveable { mutableLongStateOf(0xFF080808L) }

    // Time update (every second)
    LaunchedEffect(Unit) {
        while (true) {
            val now = System.currentTimeMillis()
            currentTime = now
            delay(1000L - (now % 1000L))
        }
    }

    // Time formatting
    val time = remember(currentTime, is24Hour) {
        val pattern = if (is24Hour) {
            "HH:mm:ss"
        } else {
            "h:mm:ss a"
        }

        SimpleDateFormat(
            pattern,
            Locale.getDefault()
        ).format(Date(currentTime))
    }

    // Date formatting
    val date = remember(currentTime) {
        SimpleDateFormat(
            "EEEE, d MMMM",
            Locale.getDefault()
        ).format(Date(currentTime))
    }

    val appearance = ClockAppearance(
        textColorArgb = textColorArgb,
        backgroundColorArgb = backgroundColorArgb,
    )

    ClockContent(
        time = time,
        date = date,
        is24Hour = is24Hour,
        appearance = appearance,
        onToggleFormat = { is24Hour = !is24Hour },
        onTextColorChange = { color -> textColorArgb = color },
        onBackgroundColorChange = { color -> backgroundColorArgb = color }
    )
}
