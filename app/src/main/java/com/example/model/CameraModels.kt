package com.example.model

import android.graphics.Bitmap
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

enum class CameraAspectRatio(val label: String, val portraitRatio: Float?) {
    FULL("Full", null),
    RATIO_4_3("4:3", 3f / 4f),
    RATIO_16_9("16:9", 9f / 16f),
    RATIO_1_1("1:1", 1f);

    /**
     * Returns the target width/height ratio matching the source orientation so
     * portrait frames stay vertical (e.g. 3:4) and landscape frames stay horizontal (e.g. 4:3).
     */
    fun targetWidthToHeight(width: Int, height: Int): Float? {
        val base = portraitRatio ?: return null
        if (base == 1f) return 1f
        return if (width > height) 1f / base else base
    }
}

enum class CameraTimerMode(val seconds: Int, val shortLabel: String) {
    OFF(0, "Off"),
    SEC_3(3, "3s"),
    SEC_10(10, "10s")
}

enum class CameraGridMode {
    OFF,
    RULE_OF_THIRDS,
    GOLDEN_RATIO,
    CROSSHAIR
}

enum class CameraFlashMode {
    OFF,
    AUTO,
    ON,
    TORCH
}

data class CameraFocusPoint(
    val x: Float,
    val y: Float,
    val locked: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)

object CameraStudioUtils {

    fun cropBitmapToAspectRatio(
        source: Bitmap,
        aspectRatio: CameraAspectRatio
    ): Bitmap {
        val targetRatio = aspectRatio.targetWidthToHeight(source.width, source.height) ?: return source
        val srcW = source.width
        val srcH = source.height
        if (srcW <= 1 || srcH <= 1) return source

        val srcRatio = srcW.toFloat() / srcH.toFloat()
        if (abs(srcRatio - targetRatio) < 0.01f) return source

        val cropW: Int
        val cropH: Int
        if (srcRatio > targetRatio) {
            cropH = srcH
            cropW = (srcH * targetRatio).roundToInt().coerceIn(1, srcW)
        } else {
            cropW = srcW
            cropH = (srcW / targetRatio).roundToInt().coerceIn(1, srcH)
        }

        val left = ((srcW - cropW) / 2).coerceAtLeast(0)
        val top = ((srcH - cropH) / 2).coerceAtLeast(0)
        return Bitmap.createBitmap(source, left, top, cropW, cropH)
    }

    fun buildZoomPresets(minZoom: Float, maxZoom: Float): List<Float> {
        val safeMin = minZoom.coerceAtLeast(0.4f)
        val safeMax = maxZoom.coerceAtLeast(safeMin)
        val candidates = mutableListOf<Float>()
        if (safeMin < 0.92f) {
            candidates.add((safeMin * 10f).roundToInt() / 10f)
        }
        listOf(1.0f, 2.0f, 3.0f, 5.0f).forEach { target ->
            if (target >= safeMin - 0.05f && target <= safeMax + 0.05f) {
                candidates.add(target.coerceIn(safeMin, safeMax))
            }
        }
        if (candidates.isEmpty()) {
            candidates.add(1.0f.coerceIn(safeMin, safeMax))
        }
        return candidates.distinctBy { (it * 10f).roundToInt() }
    }

    fun formatZoomLabel(zoom: Float): String {
        val rounded = (zoom * 10f).roundToInt() / 10f
        return if (abs(rounded - rounded.roundToInt()) < 0.05f && rounded >= 1f) {
            "${rounded.roundToInt()}x"
        } else {
            String.format(Locale.US, "%.1fx", rounded)
        }
    }

    fun formatExposureEv(index: Int, stepEv: Float): String {
        val ev = index * stepEv
        return if (abs(ev) < 0.05f) {
            "0.0 EV"
        } else {
            String.format(Locale.US, "%+.1f EV", ev)
        }
    }
}
