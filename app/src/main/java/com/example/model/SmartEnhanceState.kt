package com.example.model

enum class SmartSceneType(val label: String) {
    BALANCED("Balanced"),
    PORTRAIT("Portrait"),
    LANDSCAPE("Landscape"),
    LOW_LIGHT("Low Light")
}

enum class SmartEnhanceMode(val label: String) {
    OFF("Off"),
    AUTO_SCENE("Auto Scene"),
    PORTRAIT_GLOW("Portrait Glow"),
    VIVID_LANDSCAPE("Vivid Landscape"),
    LOW_LIGHT_RECOVERY("Low-Light Recovery")
}

data class SmartEnhanceState(
    val mode: SmartEnhanceMode = SmartEnhanceMode.OFF,
    val detectedScene: SmartSceneType = SmartSceneType.BALANCED,
    val subjectPop: Float = 0f,     // 0f..1f offline foreground/subject clarity & contrast lift
    val subjectSmooth: Float = 0f,  // 0f..1f offline skin-protected subject smoothing strength
    val skinCoverageRatio: Float = 0f
) {
    val hasVisibleEffect: Boolean
        get() = mode != SmartEnhanceMode.OFF || subjectPop > 0.01f || subjectSmooth > 0.01f

    val isDefault: Boolean
        get() = !hasVisibleEffect
}

data class SmartSceneAnalysisResult(
    val detectedScene: SmartSceneType,
    val averageLuminance: Float,
    val dynamicRangeSpread: Float,
    val averageSaturation: Float,
    val skinCoverageRatio: Float,
    val recommendedAdjustments: AdjustmentState,
    val recommendedMode: SmartEnhanceMode,
    val recommendedSubjectPop: Float
)
