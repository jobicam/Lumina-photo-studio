package com.example.processing

import android.graphics.Bitmap
import com.example.model.AdjustmentState
import com.example.model.SmartEnhanceMode
import com.example.model.SmartEnhanceState
import com.example.model.SmartSceneAnalysisResult
import com.example.model.SmartSceneType
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * 100% on-device offline Scene Analyzer & Subject Isolation Engine.
 * Zero network / cloud AI calls; runs in milliseconds via strided sampling and 240px mask buffers.
 */
object SmartSceneAnalyzer {

    fun analyzeScene(bitmap: Bitmap): SmartSceneAnalysisResult {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 1 || h <= 1 || bitmap.isRecycled) {
            return SmartSceneAnalysisResult(
                detectedScene = SmartSceneType.BALANCED,
                averageLuminance = 128f,
                dynamicRangeSpread = 140f,
                averageSaturation = 0.25f,
                skinCoverageRatio = 0f,
                recommendedAdjustments = AdjustmentState(),
                recommendedMode = SmartEnhanceMode.AUTO_SCENE,
                recommendedSubjectPop = 0.25f
            )
        }

        val rowStep = max(1, h / 160)
        val colStep = max(1, w / 160)
        val rowPixels = IntArray(w)
        val lumHist = IntArray(256)

        var sampleCount = 0
        var lumSum = 0.0
        var satSum = 0.0
        var skinHits = 0f
        var skyOrFoliageHits = 0

        var y = 0
        while (y < h) {
            bitmap.getPixels(rowPixels, 0, w, 0, y, w, 1)
            val ny = y.toFloat() / h
            var x = 0
            while (x < w) {
                val c = rowPixels[x]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF

                val lum = ((r * 299) + (g * 587) + (b * 114)) / 1000
                lumHist[lum]++
                lumSum += lum

                val maxC = max(r, max(g, b))
                val minC = min(r, min(g, b))
                val sat = if (maxC > 0) (maxC - minC).toFloat() / maxC.toFloat() else 0f
                satSum += sat

                val skinProb = RetouchProcessor.computeSkinProbability(r, g, b)
                if (skinProb > 0.45f) {
                    skinHits += skinProb
                }
                // Detect sky blues in upper half or lush greens in scenery
                val isSky = ny < 0.62f && b > r + 14 && b >= g - 4 && sat > 0.14f
                val isFoliage = g > r + 10 && g > b + 6 && sat > 0.16f
                if (isSky || isFoliage) {
                    skyOrFoliageHits++
                }

                sampleCount++
                x += colStep
            }
            y += rowStep
        }

        val safeCount = sampleCount.coerceAtLeast(1)
        val avgLum = (lumSum / safeCount).toFloat()
        val avgSat = (satSum / safeCount).toFloat()
        val skinRatio = (skinHits / safeCount).coerceIn(0f, 1f)
        val sceneryRatio = skyOrFoliageHits.toFloat() / safeCount.toFloat()

        // Percentiles p5, p50, p95
        var p5 = 0
        var p50 = 128
        var p95 = 255
        var cum = 0
        val t5 = (safeCount * 0.05f).toInt()
        val t50 = (safeCount * 0.50f).toInt()
        val t95 = (safeCount * 0.95f).toInt()
        var found5 = false
        var found50 = false
        for (i in 0..255) {
            cum += lumHist[i]
            if (!found5 && cum >= t5) { p5 = i; found5 = true }
            if (!found50 && cum >= t50) { p50 = i; found50 = true }
            if (cum >= t95) { p95 = i; break }
        }
        val spread = (p95 - p5).toFloat().coerceAtLeast(1f)

        val scene = when {
            skinRatio >= 0.07f -> SmartSceneType.PORTRAIT
            p50 < 82 || avgLum < 84f -> SmartSceneType.LOW_LIGHT
            sceneryRatio >= 0.18f -> SmartSceneType.LANDSCAPE
            else -> SmartSceneType.BALANCED
        }

        val recommendedMode = when (scene) {
            SmartSceneType.PORTRAIT -> SmartEnhanceMode.PORTRAIT_GLOW
            SmartSceneType.LANDSCAPE -> SmartEnhanceMode.VIVID_LANDSCAPE
            SmartSceneType.LOW_LIGHT -> SmartEnhanceMode.LOW_LIGHT_RECOVERY
            SmartSceneType.BALANCED -> SmartEnhanceMode.AUTO_SCENE
        }

        val rawAnalysis = SmartSceneAnalysisResult(
            detectedScene = scene,
            averageLuminance = avgLum,
            dynamicRangeSpread = spread,
            averageSaturation = avgSat,
            skinCoverageRatio = skinRatio,
            recommendedAdjustments = AdjustmentState(),
            recommendedMode = recommendedMode,
            recommendedSubjectPop = when (scene) {
                SmartSceneType.PORTRAIT -> 0.42f
                SmartSceneType.LANDSCAPE -> 0.30f
                SmartSceneType.LOW_LIGHT -> 0.28f
                SmartSceneType.BALANCED -> 0.32f
            }
        )
        return rawAnalysis.copy(
            recommendedAdjustments = buildAdjustmentsForMode(rawAnalysis, recommendedMode)
        )
    }

    fun buildAdjustmentsForMode(
        analysis: SmartSceneAnalysisResult,
        mode: SmartEnhanceMode,
        baseAdjustments: AdjustmentState = AdjustmentState()
    ): AdjustmentState {
        if (mode == SmartEnhanceMode.OFF) {
            return baseAdjustments.copy(
                exposure = 0f,
                contrast = 0f,
                highlights = 0f,
                shadows = 0f,
                whites = 0f,
                blacks = 0f,
                temperature = 0f,
                saturation = 0f,
                vibrance = 0f,
                clarity = 0f,
                sharpness = 0f,
                softGlow = 0f
            )
        }

        val exposureTarget = ((126f - analysis.averageLuminance) / 3.1f).coerceIn(-22f, 28f)
        val contrastTarget = ((168f - analysis.dynamicRangeSpread) / 5.2f).coerceIn(4f, 22f)
        val vibranceTarget = ((0.38f - analysis.averageSaturation) * 68f).coerceIn(8f, 34f)

        return when (mode) {
            SmartEnhanceMode.OFF -> baseAdjustments
            SmartEnhanceMode.AUTO_SCENE -> baseAdjustments.copy(
                exposure = exposureTarget,
                contrast = contrastTarget,
                highlights = if (analysis.averageLuminance > 150f) -18f else -8f,
                shadows = if (analysis.averageLuminance < 115f) 24f else 12f,
                whites = 8f,
                blacks = if (analysis.dynamicRangeSpread < 130f) -6f else 0f,
                vibrance = vibranceTarget,
                saturation = (vibranceTarget * 0.25f).coerceIn(0f, 10f),
                clarity = 12f,
                sharpness = 10f
            )
            SmartEnhanceMode.PORTRAIT_GLOW -> baseAdjustments.copy(
                exposure = (exposureTarget * 0.7f + 4f).coerceIn(-12f, 20f),
                contrast = 8f,
                highlights = -12f,
                shadows = 22f,
                temperature = 6f,
                vibrance = 16f,
                saturation = 4f,
                clarity = -6f,
                softGlow = 14f,
                sharpness = 6f
            )
            SmartEnhanceMode.VIVID_LANDSCAPE -> baseAdjustments.copy(
                exposure = (exposureTarget * 0.5f).coerceIn(-16f, 16f),
                contrast = (contrastTarget + 6f).coerceIn(10f, 26f),
                highlights = -24f,
                shadows = 18f,
                whites = 10f,
                blacks = -8f,
                vibrance = (vibranceTarget + 10f).coerceIn(18f, 42f),
                saturation = 10f,
                clarity = 22f,
                sharpness = 16f
            )
            SmartEnhanceMode.LOW_LIGHT_RECOVERY -> baseAdjustments.copy(
                exposure = (exposureTarget + 10f).coerceIn(8f, 36f),
                contrast = 10f,
                highlights = -10f,
                shadows = 38f,
                whites = 6f,
                blacks = 10f,
                vibrance = 18f,
                clarity = 8f,
                sharpness = 12f
            )
        }
    }

    /**
     * Applies non-destructive offline Subject Pop (salient foreground separation + micro-contrast)
     * and Subject Skin Polish in-place on [bitmap] using a lightweight 240px mask buffer.
     */
    fun applySubjectEnhancementInPlace(
        bitmap: Bitmap,
        smartEnhance: SmartEnhanceState
    ) {
        val pop = smartEnhance.subjectPop.coerceIn(0f, 1f)
        val smooth = smartEnhance.subjectSmooth.coerceIn(0f, 1f)
        if (pop <= 0.01f && smooth <= 0.01f) return

        val width = bitmap.width
        val height = bitmap.height
        if (width <= 8 || height <= 8 || bitmap.isRecycled) return

        // 1. Build 240px max-dimension subject + skin isolation mask
        val maxSide = max(width, height)
        val scale = (220f / maxSide.toFloat()).coerceIn(0.10f, 1f)
        val smallW = (width * scale).roundToInt().coerceAtLeast(16)
        val smallH = (height * scale).roundToInt().coerceAtLeast(16)

        val smallBmp = if (smallW == width && smallH == height) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            Bitmap.createScaledBitmap(bitmap, smallW, smallH, true)
        }

        val smallTotal = smallW * smallH
        val smallPixels = IntArray(smallTotal)
        smallBmp.getPixels(smallPixels, 0, smallW, 0, 0, smallW, smallH)
        if (smallBmp !== bitmap && !smallBmp.isRecycled) smallBmp.recycle()

        val skinMask = FloatArray(smallTotal)
        val subjectMask = FloatArray(smallTotal)

        for (sy in 0 until smallH) {
            val ny = sy.toFloat() / smallH.toFloat()
            val dy = (ny - 0.45f) / 0.42f
            val rowOffset = sy * smallW
            for (sx in 0 until smallW) {
                val nx = sx.toFloat() / smallW.toFloat()
                val dx = (nx - 0.50f) / 0.38f
                val idx = rowOffset + sx
                val c = smallPixels[idx]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF

                val skin = RetouchProcessor.computeSkinProbability(r, g, b)
                skinMask[idx] = skin

                // Center-weighted saliency prior + local contrast cue
                val centerPrior = exp(-0.5f * (dx * dx + dy * dy)).coerceIn(0f, 1f)
                val neighbor = if (sx + 1 < smallW) smallPixels[idx + 1] else c
                val edgeDiff = (abs(r - ((neighbor shr 16) and 0xFF)) +
                    abs(g - ((neighbor shr 8) and 0xFF)) +
                    abs(b - (neighbor and 0xFF))) / (3f * 255f)
                val edgeSalience = (edgeDiff * 3.2f).coerceIn(0f, 1f)

                val combined = (skin * 0.85f + centerPrior * 0.58f + edgeSalience * 0.28f * centerPrior)
                    .coerceIn(0f, 1f)
                subjectMask[idx] = combined
            }
        }

        // Feather masks smoothly
        val featheredSubject = blurMask(subjectMask, smallW, smallH, radius = 3)
        val featheredSkin = if (smooth > 0.01f) blurMask(skinMask, smallW, smallH, radius = 2) else null

        // Optional lightweight smoothed reference for skin polish
        val smoothedFull = if (smooth > 0.01f) {
            RetouchProcessor.applyPortraitSkinSmoothing(
                source = bitmap,
                intensity = (smooth * 0.72f).coerceIn(0f, 0.85f),
                texturePreserve = 0.38f
            )
        } else {
            null
        }

        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        val smoothPixels = if (smoothedFull != null) {
            IntArray(width * height).also {
                smoothedFull.getPixels(it, 0, width, 0, 0, width, height)
                if (smoothedFull !== bitmap && !smoothedFull.isRecycled) smoothedFull.recycle()
            }
        } else {
            null
        }

        val scaleX = (smallW - 1f) / (width - 1).coerceAtLeast(1)
        val scaleY = (smallH - 1f) / (height - 1).coerceAtLeast(1)
        val liftBoost = pop * 18f
        val contrastScale = 1f + pop * 0.16f
        val bgDimFactor = 1f - pop * 0.09f

        for (y in 0 until height) {
            val sy = y * scaleY
            val sy0 = sy.toInt().coerceIn(0, smallH - 1)
            val sy1 = min(sy0 + 1, smallH - 1)
            val fy = sy - sy0
            val sRow0 = sy0 * smallW
            val sRow1 = sy1 * smallW
            val rowOffset = y * width

            for (x in 0 until width) {
                val idx = rowOffset + x
                val sx = x * scaleX
                val sx0 = sx.toInt().coerceIn(0, smallW - 1)
                val sx1 = min(sx0 + 1, smallW - 1)
                val fx = sx - sx0

                val subjWeight = sampleBilinear(featheredSubject, sRow0, sRow1, sx0, sx1, fx, fy)
                var c = pixels[idx]
                val a = (c ushr 24) and 0xFF
                var r = ((c shr 16) and 0xFF).toFloat()
                var g = ((c shr 8) and 0xFF).toFloat()
                var b = (c and 0xFF).toFloat()

                // Blend subject skin polish first if active
                if (smoothPixels != null && featheredSkin != null) {
                    val skinW = sampleBilinear(featheredSkin, sRow0, sRow1, sx0, sx1, fx, fy) * smooth
                    if (skinW > 0.01f) {
                        val sc = smoothPixels[idx]
                        r += (((sc shr 16) and 0xFF) - r) * skinW
                        g += (((sc shr 8) and 0xFF) - g) * skinW
                        b += ((sc and 0xFF) - b) * skinW
                    }
                }

                // Apply subject pop separation
                if (pop > 0.01f) {
                    val bgWeight = 1f - subjWeight
                    val localScale = subjWeight * contrastScale + bgWeight * bgDimFactor
                    val mid = 128f
                    r = (r - mid) * localScale + mid + subjWeight * liftBoost * 0.45f
                    g = (g - mid) * localScale + mid + subjWeight * liftBoost * 0.45f
                    b = (b - mid) * localScale + mid + subjWeight * liftBoost * 0.45f
                }

                val outR = r.roundToInt().coerceIn(0, 255)
                val outG = g.roundToInt().coerceIn(0, 255)
                val outB = b.roundToInt().coerceIn(0, 255)
                pixels[idx] = (a shl 24) or (outR shl 16) or (outG shl 8) or outB
            }
        }

        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
    }

    private fun blurMask(mask: FloatArray, width: Int, height: Int, radius: Int): FloatArray {
        val temp = FloatArray(mask.size)
        val out = FloatArray(mask.size)
        val win = (radius * 2 + 1).toFloat()
        for (y in 0 until height) {
            val row = y * width
            for (x in 0 until width) {
                var sum = 0f
                for (dx in -radius..radius) {
                    sum += mask[row + (x + dx).coerceIn(0, width - 1)]
                }
                temp[row + x] = sum / win
            }
        }
        for (y in 0 until height) {
            val row = y * width
            for (x in 0 until width) {
                var sum = 0f
                for (dy in -radius..radius) {
                    sum += temp[(y + dy).coerceIn(0, height - 1) * width + x]
                }
                out[row + x] = (sum / win).coerceIn(0f, 1f)
            }
        }
        return out
    }

    private fun sampleBilinear(
        arr: FloatArray,
        row0: Int,
        row1: Int,
        x0: Int,
        x1: Int,
        fx: Float,
        fy: Float
    ): Float {
        val top = arr[row0 + x0] + (arr[row0 + x1] - arr[row0 + x0]) * fx
        val bot = arr[row1 + x0] + (arr[row1 + x1] - arr[row1 + x0]) * fx
        return (top + (bot - top) * fy).coerceIn(0f, 1f)
    }
}
