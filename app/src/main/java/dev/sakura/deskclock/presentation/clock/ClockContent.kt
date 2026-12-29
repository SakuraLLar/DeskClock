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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import dev.sakura.deskclock.presentation.clock.components.ClockAppearanceControls
import dev.sakura.deskclock.presentation.clock.components.ClockDate
import dev.sakura.deskclock.presentation.clock.components.ClockTime
import dev.sakura.deskclock.presentation.clock.model.ClockAppearance
import dev.sakura.deskclock.presentation.clock.model.ClockFontStyle

@Composable
fun ClockContent(
    time: String,
    date: String,
    is24Hour: Boolean,
    appearance: ClockAppearance,
    onToggleFormat: () -> Unit,
    onTextColorChange: (Long) -> Unit,
    onBackgroundColorChange: (Long) -> Unit,
    onFontStyleChange: (ClockFontStyle) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onShowSecondsChange: (Boolean) -> Unit,
    onShowDateChange: (Boolean) -> Unit,
) {
    var showAppearanceDialog by rememberSaveable { mutableStateOf(false) }
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    // Determining orientation and restructuring the interface.
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(appearance.backgroundColorArgb))
    ) {
        val isLandscape = maxWidth > maxHeight

        val fontFamily = when (appearance.fontStyle) {
            ClockFontStyle.SANS_SERIF -> FontFamily.SansSerif
            ClockFontStyle.SERIF -> FontFamily.Serif
            ClockFontStyle.MONOSPACE -> FontFamily.Monospace
            ClockFontStyle.CURSIVE -> FontFamily.Cursive
        }

        val baseFontSize = if (isLandscape) {
            minOf(
                maxHeight.value * 0.30f,
                maxWidth.value * 0.13f,
            )
        } else maxWidth.value * 0.22f
        val requestedFontSize = (baseFontSize * appearance.fontScale).coerceIn(32f, 140f)

        //Calculate the available width for time.
        val timeWidthBudget = if (isLandscape) {
            (maxWidth - 68.dp).coerceAtLeast(1.dp) * (1.6f / 2.6f)
        } else (maxWidth - 24.dp).coerceAtLeast(1.dp)
        val timeWidthPx = with(density) {
            timeWidthBudget.roundToPx().coerceAtLeast(1)
        }

        // Size selection based on the actual width of the text.
        val timeFontSize = remember(
            time,
            requestedFontSize,
            fontFamily,
            timeWidthPx,
        ) {
            var candidateSize = requestedFontSize

            repeat(4) {
                val layout = textMeasurer.measure(
                    text = AnnotatedString(time),
                    style = TextStyle(
                        fontSize = candidateSize.sp,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-2).sp,
                    ),
                    maxLines = 1,
                    softWrap = false,
                )

                val measureWidth = layout.size.width

                if (measureWidth > timeWidthPx && measureWidth > 0) {
                    val scaleFactor = timeWidthPx.toFloat() / measureWidth

                    candidateSize *= scaleFactor
                }
            }

            candidateSize.coerceIn(32f, 140f).sp
        }

        val textColor = Color(appearance.textColorArgb)

        if (isLandscape) {
            // Horizontal orientation.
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
                    color = textColor,
                    fontFamily = fontFamily,
                    modifier = Modifier
                        .weight(1.6f)
                        .fillMaxWidth()
                )

                Spacer(modifier = Modifier.width(28.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center,
                ) {
                    ClockDate(
                        date = date,
                        color = textColor.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start,
                    )
                }
            }
        } else {
            // Vertical orientation.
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
                    fontFamily = fontFamily,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (appearance.showDate) {
                    Spacer(modifier = Modifier.height(12.dp))

                    ClockDate(
                        date = date,
                        color = textColor.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // The customization button.
        AppearanceButton(
            color = textColor,
            onClick = {showAppearanceDialog = true},
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
        )

        if (showAppearanceDialog) {
            AppearanceDialog(
                appearance = appearance,
                is24Hour = is24Hour,
                onDismiss = { showAppearanceDialog = false },
                onToggleFormat = onToggleFormat,
                onTextColorChange = onTextColorChange,
                onBackgroundColorChange = onBackgroundColorChange,
                onFontStyleChange = onFontStyleChange,
                onFontScaleChange = onFontScaleChange,
                onShowSecondsChange = onShowSecondsChange,
                onShowDateChange = onShowDateChange,
            )
        }
    }
}

@Composable
private fun AppearanceButton(
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(onClick = onClick, modifier = modifier) {
        Text(
            text = "Aa",
            color = color.copy(alpha = 0.7f),
            fontSize = 16.sp,
        )
    }
}

@Composable
private fun AppearanceDialog(
    appearance: ClockAppearance,
    is24Hour: Boolean,
    onDismiss: () -> Unit,
    onToggleFormat: () -> Unit,
    onTextColorChange: (Long) -> Unit,
    onBackgroundColorChange: (Long) -> Unit,
    onFontStyleChange: (ClockFontStyle) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onShowSecondsChange: (Boolean) -> Unit,
    onShowDateChange: (Boolean) -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF171717),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Настройка часов",
                        color = Color.White,
                        fontSize = 20.sp,
                    )

                    TextButton(onClick = onDismiss) { Text("Ок") }
                }

                ClockAppearanceControls(
                    appearance = appearance,
                    is24Hour = is24Hour,
                    onToggleFormat = onToggleFormat,
                    onTextColorChange = onTextColorChange,
                    onBackgroundColorChange = onBackgroundColorChange,
                    onFontStyleChange = onFontStyleChange,
                    onFontScaleChange = onFontScaleChange,
                    onShowSecondsChange = onShowSecondsChange,
                    onShowDateChange = onShowDateChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                )
            }
        }
    }
}
