package dev.sakura.deskclock.presentation.clock.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sakura.deskclock.presentation.clock.model.ClockAppearance
import dev.sakura.deskclock.presentation.clock.model.ClockColorOption
import dev.sakura.deskclock.presentation.clock.model.ClockColorPalette
import dev.sakura.deskclock.presentation.clock.model.ClockFontStyle
import kotlin.math.roundToInt

@Composable
fun ClockAppearanceControls(
    appearance: ClockAppearance,
    is24Hour: Boolean,
    onToggleFormat: () -> Unit,
    onTextColorChange: (Long) -> Unit,
    onBackgroundColorChange: (Long) -> Unit,
    onFontStyleChange: (ClockFontStyle) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onShowSecondsChange: (Boolean) -> Unit,
    onShowDateChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Time format.
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Формат времени",
                color = Color(0xFFAAAAAA),
                fontSize = 12.sp,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = is24Hour,
                    onClick = { if (!is24Hour) onToggleFormat() },
                    label = { Text("24 часа") },
                )

                FilterChip(
                    selected = !is24Hour,
                    onClick = { if (is24Hour) onToggleFormat() },
                    label = { Text("12 часов") },
                )
            }
        }
        // Seconds display.
        AppearanceSwitch(
            title = "Показывать секунды",
            checked = appearance.showSeconds,
            onCheckedChange = onShowSecondsChange
        )

        // Date display.
        AppearanceSwitch(
            title = "Показывать дату",
            checked = appearance.showDate,
            onCheckedChange = onShowDateChange
        )

        ColorPickerRow(
            title = "Цвет цифр",
            options = ClockColorPalette.textColors,
            selectedColor = appearance.textColorArgb,
            onColorSelected = onTextColorChange,
        )

        ColorPickerRow(
            title = "Цвет фона",
            options = ClockColorPalette.backgroundColors,
            selectedColor = appearance.backgroundColorArgb,
            onColorSelected = onBackgroundColorChange,
        )

        // Font selection.
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Шрифт",
                color = Color(0xFFAAAAAA),
                fontSize = 12.sp,
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClockFontStyle.values().forEach { style ->
                    FilterChip(
                        selected = appearance.fontStyle == style,
                        onClick = { onFontStyleChange(style) },
                        label = { Text(style.title) },
                    )
                }
            }
        }

        // Digit size.
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val scale = appearance.fontScale.coerceIn(0.75f, 1.35f)

            Text(
                text = "Размер цифр: ${(scale * 100).roundToInt()}%",
                color = Color(0xFFAAAAAA),
                fontSize = 12.sp,
            )

            Slider(
                value = scale,
                onValueChange = onFontScaleChange,
                valueRange = 0.75f..1.35f,
                steps = 11,
            )
        }
    }
}

@Composable
private fun AppearanceSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 14.sp,
        )

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun ColorPickerRow(
    title: String,
    options: List<ClockColorOption>,
    selectedColor: Long,
    onColorSelected: (Long) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            color = Color(0xFFAAAAAA),
            fontSize = 12.sp,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            options.forEach { option ->
                ColorSwatch(
                    option = option,
                    isSelected = selectedColor == option.argb,
                    onClick = { onColorSelected(option.argb) }
                )
            }
        }
    }
}

@Composable
private fun ColorSwatch(
    option: ClockColorOption,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val swatchColor = Color(option.argb)

    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(swatchColor)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) {
                    Color.White
                } else Color(0xFF555555),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = option.name
                selected = isSelected
            },
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Text(
                text = "✓",
                color = if (swatchColor.luminance() > 0.5f) {
                    Color.Black
                } else Color.White,
                fontSize = 16.sp
            )
        }
    }
}
