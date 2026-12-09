package com.example.model

import android.content.Context
import android.graphics.Color
import android.os.Build
import android.provider.Settings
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
        private const val MAX_DEVICE_NAME_CHARS = 20

        val QUICK_LABELS = listOf(
            "SHOT ON LUMINA",
            "35MM FILM",
            "RAW ARCHIVE",
            "EDITION 01",
            "STUDIO PROOF",
            "PORTRAIT"
        )

        private val GENERIC_TOKENS = setOf(
            "unknown",
            "android",
            "generic",
            "localhost",
            "null",
            "none",
            "n/a",
            "phone",
            "device",
            "aosp",
            "qti",
            "qualcomm",
            "mediatek",
            "mtk"
        )

        private val SELF_BRANDED_PREFIXES = listOf(
            "pixel",
            "galaxy",
            "redmi",
            "poco",
            "oneplus",
            "xiaomi",
            "oppo",
            "vivo",
            "realme",
            "iqoo",
            "nothing",
            "xperia",
            "moto",
            "motorola",
            "rog",
            "zenfone",
            "honor",
            "huawei",
            "nokia",
            "fairphone",
            "tecno",
            "infinix",
            "nexus",
            "iphone",
            "ipad",
            "robolectric"
        )

        private fun cleanToken(raw: String?): String {
            return raw?.trim()
                ?.replace('_', ' ')
                ?.replace(Regex("\\s+"), " ")
                ?.trim()
                .orEmpty()
        }

        private fun isUsableToken(token: String): Boolean {
            if (token.isBlank()) return false
            val lower = token.lowercase(Locale.US)
            if (lower in GENERIC_TOKENS) return false
            if (lower.startsWith("sdk gphone") ||
                lower.startsWith("android sdk") ||
                lower.startsWith("aosp on") ||
                lower.startsWith("emulator")
            ) {
                return false
            }
            return true
        }

        private fun isLikelyOpaqueModelCode(model: String): Boolean {
            val trimmed = model.trim()
            if (trimmed.isEmpty()) return false
            if (!trimmed.contains(' ') && (trimmed.contains('-') || trimmed.any { it.isDigit() })) {
                val lower = trimmed.lowercase(Locale.US)
                if (SELF_BRANDED_PREFIXES.none { lower.startsWith(it) }) {
                    return true
                }
            }
            return false
        }

        private fun startsWithSelfBrandedName(value: String): Boolean {
            val lower = value.lowercase(Locale.US)
            return SELF_BRANDED_PREFIXES.any { prefix ->
                lower == prefix || lower.startsWith("$prefix ")
            }
        }

        fun formatDeviceShotOnLabel(
            deviceName: String?,
            brand: String?,
            manufacturer: String?,
            model: String?
        ): String {
            val cleanDeviceName = cleanToken(deviceName).takeIf { isUsableToken(it) }
            val cleanBrand = cleanToken(brand).takeIf { isUsableToken(it) }
            val cleanManufacturer = cleanToken(manufacturer).takeIf { isUsableToken(it) }
            val cleanModel = cleanToken(model).takeIf { isUsableToken(it) }

            val maker = when {
                cleanBrand != null && cleanManufacturer != null -> {
                    if (cleanBrand.equals(cleanManufacturer, ignoreCase = true)) {
                        cleanManufacturer
                    } else if (cleanBrand.equals("google", ignoreCase = true)) {
                        cleanBrand
                    } else {
                        // Prefer distinct sub-brand like Redmi / POCO / iQOO over parent maker
                        cleanBrand
                    }
                }
                cleanBrand != null -> cleanBrand
                else -> cleanManufacturer
            }

            // 1. Prefer user-facing Settings.Global.DEVICE_NAME when it isn't just a bare hardware model code
            val candidate = when {
                cleanDeviceName != null && !isLikelyOpaqueModelCode(cleanDeviceName) -> cleanDeviceName
                cleanModel != null -> {
                    val alreadyHasMaker = maker != null &&
                        cleanModel.lowercase(Locale.US).contains(maker.lowercase(Locale.US))
                    val selfBranded = startsWithSelfBrandedName(cleanModel)
                    if (maker != null && !alreadyHasMaker && (!selfBranded || isLikelyOpaqueModelCode(cleanModel))) {
                        "$maker $cleanModel"
                    } else {
                        cleanModel
                    }
                }
                cleanDeviceName != null -> {
                    if (maker != null && !cleanDeviceName.lowercase(Locale.US).contains(maker.lowercase(Locale.US))) {
                        "$maker $cleanDeviceName"
                    } else {
                        cleanDeviceName
                    }
                }
                maker != null -> maker
                else -> return DEFAULT_STAMP_LABEL
            }

            val normalized = candidate
                .replace(Regex("\\s+"), " ")
                .trim()
                .uppercase(Locale.US)
                .take(MAX_DEVICE_NAME_CHARS)
                .trimEnd()
            return if (normalized.isNotEmpty()) {
                "SHOT ON $normalized"
            } else {
                DEFAULT_STAMP_LABEL
            }
        }

        fun legacyModelOnlyShotOnLabel(): String {
            val rawModel = Build.MODEL?.trim().orEmpty()
            val valid = rawModel.isNotEmpty() &&
                !rawModel.equals("unknown", ignoreCase = true) &&
                !rawModel.equals("android", ignoreCase = true)
            return if (valid) {
                "SHOT ON ${rawModel.uppercase(Locale.US).take(18)}"
            } else {
                DEFAULT_STAMP_LABEL
            }
        }

        fun deviceShotOnLabel(context: Context? = null): String {
            val globalDeviceName = if (context != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
                runCatching {
                    Settings.Global.getString(context.contentResolver, Settings.Global.DEVICE_NAME)
                }.getOrNull()
            } else {
                null
            }
            return formatDeviceShotOnLabel(
                deviceName = globalDeviceName,
                brand = Build.BRAND,
                manufacturer = Build.MANUFACTURER,
                model = Build.MODEL
            )
        }

        fun resolveCameraStampLabel(existingLabel: String?, context: Context? = null): String {
            val detected = deviceShotOnLabel(context)
            val trimmed = existingLabel?.trim().orEmpty()
            if (trimmed.isEmpty()) return detected
            val legacy = legacyModelOnlyShotOnLabel()
            if ((trimmed.equals(DEFAULT_STAMP_LABEL, ignoreCase = true) ||
                    trimmed.equals(legacy, ignoreCase = true)) &&
                detected != DEFAULT_STAMP_LABEL
            ) {
                return detected
            }
            return trimmed
        }

        fun defaultCameraShotOnStamp(
            enabled: Boolean = false,
            context: Context? = null
        ): StudioStampState = StudioStampState(
            style = if (enabled) StudioStampStyle.EXIF_BADGE else StudioStampStyle.NONE,
            label = deviceShotOnLabel(context),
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
