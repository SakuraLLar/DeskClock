package dev.sakura.deskclock.presentation.clock.model

data class ClockAppearance(
    val textColorArgb: Long = 0xFFFFFFFFL,
    val backgroundColorArgb: Long = 0xFF080808L,
)

data class ClockColorOption(
    val name: String,
    val argb: Long,
)

object ClockColorPalette {

    val textColors = listOf(
        ClockColorOption("Белый", 0xFFFFFFFFL),
        ClockColorOption("Тёплый белый", 0xFFFFE8C2L),
        ClockColorOption("Мятный", 0xFF80CBC4L),
        ClockColorOption("Голубой", 0xFF82B1FFL),
        ClockColorOption("Жёлтый", 0xFFFFD54FL),
        ClockColorOption("Красный", 0xFFEF9A9AL)
    )

    val backgroundColors = listOf(
        ClockColorOption("Чёрный", 0xFF080808L),
        ClockColorOption("Графитовый", 0xFF202020L),
        ClockColorOption("Тёмно-синий", 0xFF101B2DL),
        ClockColorOption("Тёмно-зелёный", 0xFF10251FL),
        ClockColorOption("Бордовый", 0xFF2A171CL),
        ClockColorOption("Коричневый", 0xFF302318L)
    )
}
