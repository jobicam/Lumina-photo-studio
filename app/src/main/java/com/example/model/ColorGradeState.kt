package com.example.model

import kotlin.math.abs

enum class ColorGradeTone {
    SHADOWS,
    MIDTONES,
    HIGHLIGHTS
}

enum class ColorGradePreset {
    NEUTRAL,
    TEAL_ORANGE,
    GOLDEN_HOUR,
    NORDIC_COOL,
    FUJI_WARM,
    NOIR_SPLIT;

    fun toColorGradeState(activeTone: ColorGradeTone = ColorGradeTone.SHADOWS): ColorGradeState = when (this) {
        NEUTRAL -> ColorGradeState(activeTone = activeTone)
        TEAL_ORANGE -> ColorGradeState(
            activeTone = activeTone,
            shadows = ColorWheelValue(hueDegrees = 195f, saturation = 0.48f, luminance = -4f),
            midtones = ColorWheelValue(hueDegrees = 34f, saturation = 0.14f, luminance = 2f),
            highlights = ColorWheelValue(hueDegrees = 32f, saturation = 0.46f, luminance = 6f),
            balance = 8f,
            intensity = 0.85f
        )
        GOLDEN_HOUR -> ColorGradeState(
            activeTone = activeTone,
            shadows = ColorWheelValue(hueDegrees = 28f, saturation = 0.24f, luminance = 6f),
            midtones = ColorWheelValue(hueDegrees = 38f, saturation = 0.42f, luminance = 8f),
            highlights = ColorWheelValue(hueDegrees = 48f, saturation = 0.48f, luminance = 10f),
            balance = 16f,
            intensity = 0.85f
        )
        NORDIC_COOL -> ColorGradeState(
            activeTone = activeTone,
            shadows = ColorWheelValue(hueDegrees = 222f, saturation = 0.45f, luminance = -8f),
            midtones = ColorWheelValue(hueDegrees = 205f, saturation = 0.18f, luminance = 0f),
            highlights = ColorWheelValue(hueDegrees = 192f, saturation = 0.24f, luminance = 6f),
            balance = -12f,
            intensity = 0.85f
        )
        FUJI_WARM -> ColorGradeState(
            activeTone = activeTone,
            shadows = ColorWheelValue(hueDegrees = 152f, saturation = 0.28f, luminance = 4f),
            midtones = ColorWheelValue(hueDegrees = 42f, saturation = 0.18f, luminance = 4f),
            highlights = ColorWheelValue(hueDegrees = 36f, saturation = 0.36f, luminance = 4f),
            balance = 4f,
            intensity = 0.85f
        )
        NOIR_SPLIT -> ColorGradeState(
            activeTone = activeTone,
            shadows = ColorWheelValue(hueDegrees = 236f, saturation = 0.52f, luminance = -18f),
            midtones = ColorWheelValue(hueDegrees = 215f, saturation = 0.14f, luminance = -4f),
            highlights = ColorWheelValue(hueDegrees = 40f, saturation = 0.30f, luminance = 8f),
            balance = -10f,
            intensity = 0.90f
        )
    }

    fun matches(state: ColorGradeState, tolerance: Float = 0.02f): Boolean {
        val target = toColorGradeState(state.activeTone)
        return wheelsMatch(state.shadows, target.shadows, tolerance) &&
            wheelsMatch(state.midtones, target.midtones, tolerance) &&
            wheelsMatch(state.highlights, target.highlights, tolerance) &&
            abs(state.balance - target.balance) <= 1.5f &&
            abs(state.intensity - target.intensity) <= tolerance
    }

    private fun wheelsMatch(a: ColorWheelValue, b: ColorWheelValue, tol: Float): Boolean {
        if (a.isDefault && b.isDefault) return true
        val hueDiff = abs(((a.hueDegrees - b.hueDegrees + 540f) % 360f) - 180f)
        val hueOk = (a.saturation <= 0.01f && b.saturation <= 0.01f) || hueDiff <= 3f
        return hueOk &&
            abs(a.saturation - b.saturation) <= tol &&
            abs(a.luminance - b.luminance) <= 1.5f
    }
}

data class ColorWheelValue(
    val hueDegrees: Float = 0f,   // 0f..360f
    val saturation: Float = 0f,   // 0f..1f
    val luminance: Float = 0f     // -100f..100f
) {
    val isDefault: Boolean
        get() = saturation <= 0.005f && abs(luminance) < 0.5f
}

data class ColorGradeState(
    val activeTone: ColorGradeTone = ColorGradeTone.SHADOWS,
    val shadows: ColorWheelValue = ColorWheelValue(),
    val midtones: ColorWheelValue = ColorWheelValue(),
    val highlights: ColorWheelValue = ColorWheelValue(),
    val balance: Float = 0f,      // -100f..100f shifts shadow/highlight crossover
    val intensity: Float = 1.0f   // 0f..1f global grade mix
) {
    val hasVisibleEffect: Boolean
        get() = intensity > 0.005f && (!shadows.isDefault || !midtones.isDefault || !highlights.isDefault)

    val isDefault: Boolean
        get() = shadows.isDefault && midtones.isDefault && highlights.isDefault &&
            abs(balance) < 0.5f && abs(intensity - 1.0f) < 0.005f

    fun editedToneCount(): Int {
        var count = 0
        if (!shadows.isDefault) count++
        if (!midtones.isDefault) count++
        if (!highlights.isDefault) count++
        return count
    }

    fun getWheel(tone: ColorGradeTone): ColorWheelValue = when (tone) {
        ColorGradeTone.SHADOWS -> shadows
        ColorGradeTone.MIDTONES -> midtones
        ColorGradeTone.HIGHLIGHTS -> highlights
    }

    fun getActiveWheel(): ColorWheelValue = getWheel(activeTone)

    fun updateActiveWheel(value: ColorWheelValue): ColorGradeState = when (activeTone) {
        ColorGradeTone.SHADOWS -> copy(shadows = value)
        ColorGradeTone.MIDTONES -> copy(midtones = value)
        ColorGradeTone.HIGHLIGHTS -> copy(highlights = value)
    }

    fun resetActiveWheel(): ColorGradeState = updateActiveWheel(ColorWheelValue())

    fun resetAll(): ColorGradeState = ColorGradeState(activeTone = activeTone)
}
