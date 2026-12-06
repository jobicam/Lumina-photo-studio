package com.example.model

data class ProjectRecipe(
    val recipeVersion: Int = 1,
    val adjustments: AdjustmentState = AdjustmentState(),
    val filterId: String = "original",
    val filterIntensity: Float = 1.0f,
    val colorGrade: ColorGradeState = ColorGradeState(),
    val curves: CurvesState = CurvesState(),
    val hsl: HslState = HslState(),
    val lutId: String? = null,
    val lutIntensity: Float = 1.0f,
    val activeFrame: FrameStyle = FrameStyle.NONE,
    val stamp: StudioStampState = StudioStampState(),
    val watermark: WatermarkState = WatermarkState(),
    val smartEnhance: SmartEnhanceState = SmartEnhanceState(),
    val hasRetouchEdits: Boolean = false,
    val hasGeometryEdits: Boolean = false,
    val isMagicEnhanced: Boolean = false
)

data class SavedProject(
    val id: String,
    val title: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val sourceName: String,
    val width: Int,
    val height: Int,
    val originalPath: String,
    val workingPath: String,
    val thumbnailPath: String,
    val activeLookLabel: String,
    val isAutoDraft: Boolean,
    val recipe: ProjectRecipe
)
