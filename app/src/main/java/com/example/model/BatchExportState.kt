package com.example.model

import android.net.Uri

enum class BatchRecipeSource {
    CURRENT_EDITS,
    CUSTOM_PRESET,
    LUT_3D,
    WATERMARK_ONLY
}

data class BatchExportState(
    val selectedUris: List<Uri> = emptyList(),
    val recipeSource: BatchRecipeSource = BatchRecipeSource.CURRENT_EDITS,
    val selectedPresetId: String? = null,
    val selectedLutId: String? = null,
    val watermark: WatermarkState = WatermarkState(),
    val format: ExportFormat = ExportFormat.JPEG,
    val quality: Int = 95,
    val maxDimension: Int? = 2048,
    val isRunning: Boolean = false,
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val failedCount: Int = 0,
    val currentItemLabel: String = "",
    val lastSummary: String? = null
)
