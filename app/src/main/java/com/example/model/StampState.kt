package com.example.model

import android.graphics.Color
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class StudioStampStyle(val label: String) {
    NONE("Off"),
    CIRCULAR_SEAL("Studio Seal"),
    EXIF_BADGE("Camera Tag"),
    FILM_BORDER_MARK("35mm Code"),
    EDITION_BLOCK("Edition Box"),
    VERIFIED_TICK("Verified")
}

enum class StampPosition(val shortCode: String, val label: String) {
    TOP_LEFT("TL", "Top Left"),
    TOP_CENTER("TC", "Top Center"),
    TOP_RIGHT("TR", "Top Right"),
    CENTER("C", "Center"),
    BOTTOM_LEFT("BL", "Bottom Left"),
    BOTTOM_CENTER("BC", "Bottom Center"),
    BOTTOM_RIGHT("BR", "Bottom Right")
}

enum class StampInkColor(val argb: Int, val label: String) {
    WHITE(Color.WHITE, "White"),
    OBSIDIAN(Color.rgb(18, 20, 26), "Obsidian"),
    CYAN(Color.rgb(0, 229, 255), "Cyan"),
    GOLD(Color.rgb(255, 214, 102), "Gold"),
    FILM_AMBER(Color.rgb(255, 126, 46), "Film Amber")
}

data class StudioStampState(
    val style: StudioStampStyle = StudioStampStyle.NONE,
    val label: String = DEFAULT_STAMP_LABEL,
    val position: StampPosition = StampPosition.BOTTOM_LEFT,
    val color: StampInkColor = StampInkColor.WHITE,
    val opacity: Float = 0.88f,
    val sizeScale: Float = 1.0f,
    val rotationDegrees: Float = 0f,
    val includeDate: Boolean = false,
    val placeInFrameMargin: Boolean = false
) {
    val isDefault: Boolean
        get() = style == StudioStampStyle.NONE

    val hasVisibleEffect: Boolean
        get() = style != StudioStampStyle.NONE

    fun resolvedStampLabel(dateOverride: String? = null): String {
        val clean = label.trim().ifEmpty { DEFAULT_STAMP_LABEL }.uppercase(Locale.US)
        if (!includeDate) return clean
        val stampDate = dateOverride ?: SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date())
        return "$clean · $stampDate"
    }

    companion object {
        const val DEFAULT_STAMP_LABEL = "SHOT ON LUMINA"
        val QUICK_LABELS = listOf(
            "SHOT ON LUMINA",
            "35MM FILM",
            "RAW ARCHIVE",
            "EDITION 01",
            "STUDIO PROOF",
            "PORTRAIT"
        )

        fun deviceShotOnLabel(): String {
            val rawModel = android.os.Build.MODEL?.trim().orEmpty()
            val valid = rawModel.isNotEmpty() &&
                !rawModel.equals("unknown", ignoreCase = true) &&
                !rawModel.equals("android", ignoreCase = true)
            return if (valid) {
                "SHOT ON ${rawModel.uppercase(Locale.US).take(18)}"
            } else {
                DEFAULT_STAMP_LABEL
            }
        }

        fun defaultCameraShotOnStamp(enabled: Boolean = false): StudioStampState = StudioStampState(
            style = if (enabled) StudioStampStyle.EXIF_BADGE else StudioStampStyle.NONE,
            label = deviceShotOnLabel(),
            position = StampPosition.BOTTOM_LEFT,
            color = StampInkColor.WHITE,
            includeDate = true
        )
    }
}

enum class StampPreset(
    val style: StudioStampStyle,
    val label: String,
    val position: StampPosition,
    val color: StampInkColor,
    val opacity: Float,
    val sizeScale: Float,
    val rotationDegrees: Float,
    val includeDate: Boolean
) {
    GALLERY_EDITION(
        style = StudioStampStyle.EDITION_BLOCK,
        label = "EDITION 01",
        position = StampPosition.BOTTOM_LEFT,
        color = StampInkColor.GOLD,
        opacity = 0.90f,
        sizeScale = 1.0f,
        rotationDegrees = 0f,
        includeDate = false
    ),
    ANALOG_35MM(
        style = StudioStampStyle.FILM_BORDER_MARK,
        label = "35MM FILM",
        position = StampPosition.BOTTOM_RIGHT,
        color = StampInkColor.FILM_AMBER,
        opacity = 0.92f,
        sizeScale = 1.05f,
        rotationDegrees = 0f,
        includeDate = true
    ),
    STUDIO_SEAL(
        style = StudioStampStyle.CIRCULAR_SEAL,
        label = "STUDIO PROOF",
        position = StampPosition.BOTTOM_RIGHT,
        color = StampInkColor.WHITE,
        opacity = 0.90f,
        sizeScale = 1.05f,
        rotationDegrees = -6f,
        includeDate = false
    ),
    CAMERA_TAG(
        style = StudioStampStyle.EXIF_BADGE,
        label = "SHOT ON LUMINA",
        position = StampPosition.BOTTOM_LEFT,
        color = StampInkColor.CYAN,
        opacity = 0.90f,
        sizeScale = 1.0f,
        rotationDegrees = 0f,
        includeDate = true
    )
}
