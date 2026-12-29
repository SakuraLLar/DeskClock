package dev.sakura.deskclock.presentation.clock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sakura.deskclock.presentation.clock.components.ClockAppearanceControls
import dev.sakura.deskclock.presentation.clock.components.ClockDate
import dev.sakura.deskclock.presentation.clock.components.ClockFormatButton
import dev.sakura.deskclock.presentation.clock.components.ClockTime
import dev.sakura.deskclock.presentation.clock.model.ClockAppearance

@Composable
fun ClockContent(
    time: String,
    date: String,
    is24Hour: Boolean,
    appearance: ClockAppearance,
    onToggleFormat: () -> Unit,
    onTextColorChange: (Long) -> Unit,
    onBackgroundColorChange: (Long) -> Unit,
) {
    // Determining orientation and restructuring the interface
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(appearance.backgroundColorArgb))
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

        val textColor = Color(appearance.textColorArgb)

        if (isLandscape) {
            // Horizontal orientation
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ClockTime(
                    time = time,
                    fontSize = timeFontSize,
                    color = textColor
                )

                Spacer(modifier = Modifier.width(28.dp))

                Column(
                    horizontalAlignment = Alignment.Start
                ) {
                    ClockDate(
                        date = date,
                        color = textColor.copy(alpha = 0.65f),
                    )

                    ClockFormatButton(
                        is24Hour = is24Hour,
                        onClick = onToggleFormat,
                        color = textColor.copy(alpha = 0.75f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ClockAppearanceControls(
                        appearance = appearance,
                        onTextColorChange = onTextColorChange,
                        onBackgroundColorChange = onBackgroundColorChange,
                        modifier = Modifier.widthIn(max = 280.dp),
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
                ClockTime(
                    time = time,
                    fontSize = timeFontSize,
                    color = textColor,
                )

                Spacer(modifier = Modifier.height(12.dp))

                ClockDate(
                    date = date,
                    color = textColor.copy(alpha = 0.65f),
                )

                ClockFormatButton(
                    is24Hour = is24Hour,
                    onClick = onToggleFormat,
                    color = textColor.copy(alpha = 0.75f),
                )

                Spacer(modifier = Modifier.height(12.dp))

                ClockAppearanceControls(
                    appearance = appearance,
                    onTextColorChange = onTextColorChange,
                    onBackgroundColorChange = onBackgroundColorChange,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

