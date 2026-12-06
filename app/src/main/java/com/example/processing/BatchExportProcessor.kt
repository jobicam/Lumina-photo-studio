package com.example.processing

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.provider.OpenableColumns
import com.example.model.AdjustmentState
import com.example.model.BatchExportState
import com.example.model.BatchRecipeSource
import com.example.model.ColorGradeState
import com.example.model.CurvesState
import com.example.model.CustomPreset
import com.example.model.ExportFormat
import com.example.model.FilterPreset
import com.example.model.FilterPresets
import com.example.model.FrameStyle
import com.example.model.HslState
import com.example.model.Lut3D
import com.example.model.ProjectRecipe
import com.example.model.SmartEnhanceState
import com.example.model.StudioStampState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BatchExportResult(
    val totalCount: Int,
    val succeededCount: Int,
    val failedCount: Int,
    val cancelled: Boolean
)

object BatchExportProcessor {

    suspend fun runBatchExport(
        context: Context,
        batchState: BatchExportState,
        currentRecipe: ProjectRecipe,
        allPresets: List<CustomPreset>,
        allLuts: List<Lut3D>,
        onProgress: (completed: Int, failed: Int, total: Int, currentLabel: String) -> Unit
    ): BatchExportResult = withContext(Dispatchers.IO) {
        val uris = batchState.selectedUris
        val total = uris.size
        if (total == 0) {
            return@withContext BatchExportResult(0, 0, 0, cancelled = false)
        }

        val resolvedRecipe = resolveRecipeForBatch(batchState, currentRecipe, allPresets)
        val preset = FilterPresets.ALL_PRESETS.firstOrNull { it.id == resolvedRecipe.filterId } ?: FilterPresets.NONE
        val lut = resolvedRecipe.lutId?.let { id ->
            (allLuts + BuiltInLuts.ALL).firstOrNull { it.id == id }
        }
        val compressFormat = if (batchState.format == ExportFormat.PNG) {
            Bitmap.CompressFormat.PNG
        } else {
            Bitmap.CompressFormat.JPEG
        }
        val targetDim = (batchState.maxDimension ?: 2048).coerceIn(720, 4096)
        val batchStamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())

        var succeeded = 0
        var failed = 0

        for ((index, uri) in uris.withIndex()) {
            ensureActive()
            val displayName = resolveFileName(context, uri) ?: "Photo ${index + 1}"
            onProgress(succeeded + failed, failed, total, displayName)

            val decoded = decodeUriForBatch(context, uri, targetDim)
            if (decoded == null) {
                failed++
                onProgress(succeeded + failed, failed, total, displayName)
                continue
            }

            var rendered: Bitmap? = null
            try {
                rendered = withContext(Dispatchers.Default) {
                    BitmapProcessor.renderAdjustments(
                        source = decoded,
                        adjustments = resolvedRecipe.adjustments,
                        preset = preset,
                        filterIntensity = resolvedRecipe.filterIntensity,
                        curves = resolvedRecipe.curves,
                        hsl = resolvedRecipe.hsl,
                        frameStyle = resolvedRecipe.activeFrame,
                        colorGrade = resolvedRecipe.colorGrade,
                        lut = lut,
                        lutIntensity = resolvedRecipe.lutIntensity,
                        stamp = resolvedRecipe.stamp,
                        smartEnhance = resolvedRecipe.smartEnhance,
                        watermark = batchState.watermark
                    )
                }
                ensureActive()

                val customName = "Lumina_${batchStamp}_${index + 1}"
                val saveRes = ImageExporter.saveToGallery(
                    context = context,
                    bitmap = rendered,
                    customFilename = customName,
                    format = compressFormat,
                    quality = batchState.quality.coerceIn(70, 100),
                    targetMaxDimension = batchState.maxDimension
                )
                if (saveRes.isSuccess) {
                    succeeded++
                } else {
                    failed++
                }
            } finally {
                if (rendered != null && rendered !== decoded && !rendered.isRecycled) {
                    rendered.recycle()
                }
                if (!decoded.isRecycled) {
                    decoded.recycle()
                }
            }
            onProgress(succeeded + failed, failed, total, displayName)
        }

        BatchExportResult(
            totalCount = total,
            succeededCount = succeeded,
            failedCount = failed,
            cancelled = false
        )
    }

    internal fun resolveRecipeForBatch(
        batchState: BatchExportState,
        currentRecipe: ProjectRecipe,
        allPresets: List<CustomPreset>
    ): ProjectRecipe {
        return when (batchState.recipeSource) {
            BatchRecipeSource.CURRENT_EDITS -> currentRecipe
            BatchRecipeSource.CUSTOM_PRESET -> {
                val p = allPresets.firstOrNull { it.id == batchState.selectedPresetId }
                if (p != null) {
                    ProjectRecipe(
                        adjustments = p.adjustments,
                        filterId = p.filterId,
                        filterIntensity = p.filterIntensity,
                        colorGrade = p.colorGrade,
                        curves = p.curves,
                        hsl = p.hsl,
                        lutId = p.lutId,
                        lutIntensity = p.lutIntensity
                    )
                } else {
                    ProjectRecipe()
                }
            }
            BatchRecipeSource.LUT_3D -> ProjectRecipe(
                lutId = batchState.selectedLutId,
                lutIntensity = 1.0f
            )
            BatchRecipeSource.WATERMARK_ONLY -> ProjectRecipe(
                adjustments = AdjustmentState(),
                filterId = FilterPresets.NONE.id,
                colorGrade = ColorGradeState(),
                curves = CurvesState(),
                hsl = HslState(),
                activeFrame = FrameStyle.NONE,
                stamp = StudioStampState(),
                smartEnhance = SmartEnhanceState()
            )
        }
    }

    private fun decodeUriForBatch(context: Context, uri: Uri, maxDim: Int): Bitmap? {
        return try {
            val orientation = runCatching {
                context.contentResolver.openInputStream(uri)?.use { s ->
                    ExifInterface(s).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                }
            }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { s ->
                BitmapFactory.decodeStream(s, null, boundsOpts)
            }
            val sampleSize = BitmapProcessor.computeSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, maxDim)
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val raw = context.contentResolver.openInputStream(uri)?.use { s ->
                BitmapFactory.decodeStream(s, null, decodeOpts)
            } ?: return null

            val oriented = applyOrientation(raw, orientation)
            val scaled = BitmapProcessor.downscaleIfNeeded(oriented, maxDim)
            if (scaled !== oriented && !oriented.isRecycled) {
                oriented.recycle()
            }
            scaled
        } catch (_: Exception) {
            null
        }
    }

    private fun applyOrientation(source: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(-90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
            else -> return source
        }
        return try {
            val rotated = Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
            if (rotated !== source && !source.isRecycled) {
                source.recycle()
            }
            rotated
        } catch (_: Exception) {
            source
        }
    }

    private fun resolveFileName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
        } catch (_: Exception) {
            uri.lastPathSegment
        }
    }
}
