package dev.sakura.deskclock.presentation.clock.components

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp


@Composable
fun ClockTime(
    time: String,
    fontSize: TextUnit,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = time,
        modifier = modifier,
        fontSize = fontSize,
        color = color,
        fontWeight = FontWeight.Light,
        letterSpacing = (-2).sp,
        maxLines = 1,
        softWrap = false,
        textAlign = TextAlign.Center,
    )
}

@Composable
fun ClockDate(
    date: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = date,
        modifier = modifier,
        fontSize = 18.sp,
        color = color,
        fontWeight = FontWeight.Normal,
    )
}

@Composable
fun ClockFormatButton(
    is24Hour: Boolean,
    onClick: () -> Unit,
    color: Color,
    modifier: Modifier = Modifier,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
    ) {
        Text(
            text = if (is24Hour) {
                "12-часовой формат"
            } else {
                "24-часовой формат"
            },
            color = color
        )
    }
}
