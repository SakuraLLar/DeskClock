package dev.sakura.deskclock.presentation.clock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    var currentTime by remember {
        mutableLongStateOf(System.currentTimeMillis())
    }

    // Time update (every second)
    LaunchedEffect(Unit) {
        while (true) {
            val now = System.currentTimeMillis()

            currentTime = now

            val delayMillis = 1000L - (now % 1000L)
            delay(delayMillis)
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

    // Determining orientation and restructuring the interface
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080808))
    ) {
        val isLandscape = maxWidth > maxHeight
        val timeFontSize = if (isLandscape) {
            minOf(
                maxHeight.value * 0.30f,
                maxWidth.value * if (is24Hour) 0.13f else 0.11f
            )
        } else {
            maxWidth.value * if (is24Hour) 0.22f else 0.17f
        }.coerceIn(40f, 112f).sp

        if (isLandscape) {

            // Horizontal orientation
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TimeText(
                    time = time,
                    fontSize = timeFontSize,
                )

                Spacer(modifier = Modifier.width(28.dp))

                Column(
                    horizontalAlignment = Alignment.Start
                ) {
                    DateText(date)

                    FormatButton(
                        is24Hour = is24Hour,
                        onClick = {
                            is24Hour = !is24Hour
                        }
                    )
                }
            }
        } else {

            // Vertical orientation
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                TimeText(
                    time = time,
                    fontSize = timeFontSize,
                )

                Spacer(modifier = Modifier.height(12.dp))

                DateText(date)

                FormatButton(
                    is24Hour = is24Hour,
                    onClick = {
                        is24Hour = !is24Hour
                    }
                )
            }
        }
    }
}

@Composable
private fun TimeText(
    time: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
) {
    Text(
        text = time,
        fontSize = fontSize,
        color = Color.White,
        fontWeight = FontWeight.Light,
        letterSpacing = (-2).sp,
        maxLines = 1,
        softWrap = false,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun DateText(date: String) {
    Text(
        text = date,
        fontSize = 18.sp,
        color = Color(0XFF888888),
        fontWeight = FontWeight.Normal,
    )
}

@Composable
private fun FormatButton(
    is24Hour: Boolean,
    onClick: () -> Unit,
) {
    TextButton(onClick = onClick) {
        Text(
            text = if (is24Hour) {
                "12-часовой формат"
            } else {
                "24-часовой формат"
            },
            color = Color(0xFFAAAAAA)
        )
    }
}
