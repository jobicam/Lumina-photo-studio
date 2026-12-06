package com.example.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class WatermarkStyle(val label: String) {
    CORNER_TAG("Corner Tag"),
    CENTER_BADGE("Center Badge"),
    DIAGONAL_TILE("Diagonal Tile"),
    SIGNATURE("Signature")
}

enum class WatermarkPosition(val shortCode: String, val label: String) {
    TOP_LEFT("TL", "Top Left"),
    TOP_RIGHT("TR", "Top Right"),
    CENTER("C", "Center"),
    BOTTOM_LEFT("BL", "Bottom Left"),
    BOTTOM_RIGHT("BR", "Bottom Right")
}

data class WatermarkState(
    val enabled: Boolean = false,
    val text: String = DEFAULT_WATERMARK_TEXT,
    val style: WatermarkStyle = WatermarkStyle.CORNER_TAG,
    val position: WatermarkPosition = WatermarkPosition.BOTTOM_RIGHT,
    val opacity: Float = 0.76f,
    val scale: Float = 1.0f,
    val inkColor: StampInkColor = StampInkColor.WHITE,
    val includeYear: Boolean = true
) {
    val hasVisibleEffect: Boolean
        get() = enabled && text.isNotBlank() && opacity > 0.02f

    fun resolvedText(yearOverride: String? = null): String {
        val clean = text.trim().ifEmpty { DEFAULT_WATERMARK_TEXT }
        if (!includeYear) return clean
        val year = yearOverride ?: SimpleDateFormat("yyyy", Locale.US).format(Date())
        return if (clean.contains(year)) clean else "© $year $clean"
    }

    companion object {
        const val DEFAULT_WATERMARK_TEXT = "Lumina Studio"
        val QUICK_WATERMARKS = listOf(
            "Lumina Studio",
            "RAW Archive",
            "Portrait Studio",
            "@LuminaPhoto"
        )
    }
}
