package dev.sakura.deskclock.domain.model

enum class ClockFontStyle(
    val title: String,
    val storageKey: String,
) {
    // Types of fonts for text.
    SANS_SERIF("Sans", "sans"),
    SERIF("Serif", "serif"),
    MONOSPACE("Mono", "monospace"),
    CURSIVE("Cursive", "cursive");

    companion object {
        fun fromStorageKey(key: String?): ClockFontStyle {
            return entries.firstOrNull {
                it.storageKey == key
            } ?: SANS_SERIF
        }
    }
}

data class ClockSettings(
    val textColorArgb: Long = 0xFFFFFFFFL,
    val backgroundColorArgb: Long = 0xFF080808L,
    val fontStyle: ClockFontStyle = ClockFontStyle.SANS_SERIF,
    val fontScale: Float = 1f,
    val showSeconds: Boolean = true,
    val showDate: Boolean = true,
    val is24Hour: Boolean = true,
)
