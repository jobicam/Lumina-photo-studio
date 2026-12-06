package com.example.processing

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.example.model.StampInkColor
import com.example.model.WatermarkPosition
import com.example.model.WatermarkState
import com.example.model.WatermarkStyle
import kotlin.math.min
import kotlin.math.roundToInt

object WatermarkRenderer {

    fun applyWatermark(
        source: Bitmap,
        watermark: WatermarkState,
        yearOverride: String? = null
    ): Bitmap {
        if (!watermark.hasVisibleEffect || source.width <= 1 || source.height <= 1) return source
        val out = source.copy(Bitmap.Config.ARGB_8888, true)
        drawWatermarkOnCanvas(Canvas(out), out.width, out.height, watermark, yearOverride)
        return out
    }

    fun drawWatermarkOnCanvas(
        canvas: Canvas,
        width: Int,
        height: Int,
        watermark: WatermarkState,
        yearOverride: String? = null
    ) {
        if (!watermark.hasVisibleEffect || width <= 4 || height <= 4) return
        val minDim = min(width, height).toFloat()
        val alphaInt = (watermark.opacity.coerceIn(0.05f, 1f) * 255f).roundToInt().coerceIn(14, 255)
        val scale = watermark.scale.coerceIn(0.6f, 1.8f)
        val label = watermark.resolvedText(yearOverride)

        when (watermark.style) {
            WatermarkStyle.CORNER_TAG -> drawCornerTag(canvas, width, height, minDim, label, watermark, alphaInt, scale)
            WatermarkStyle.CENTER_BADGE -> drawCenterBadge(canvas, width, height, minDim, label, watermark, alphaInt, scale)
            WatermarkStyle.DIAGONAL_TILE -> drawDiagonalTile(canvas, width, height, minDim, label, watermark, alphaInt, scale)
            WatermarkStyle.SIGNATURE -> drawSignature(canvas, width, height, minDim, label, watermark, alphaInt, scale)
        }
    }

    private fun drawCornerTag(
        canvas: Canvas,
        w: Int,
        h: Int,
        minDim: Float,
        label: String,
        state: WatermarkState,
        alphaInt: Int,
        scale: Float
    ) {
        val textSize = (minDim * 0.026f * scale).coerceAtLeast(10f)
        val ink = withAlpha(state.inkColor.argb, alphaInt)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            this.textSize = textSize
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.06f
        }
        val textW = textPaint.measureText(label)
        val padH = (textSize * 0.78f).coerceAtLeast(8f)
        val padV = (textSize * 0.44f).coerceAtLeast(5f)
        val boxW = textW + padH * 2f
        val boxH = textSize + padV * 2f
        val (ox, oy) = anchorOrigin(w, h, minDim, boxW, boxH, state.position)
        val rect = RectF(ox, oy, ox + boxW, oy + boxH)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = if (state.inkColor == StampInkColor.OBSIDIAN) {
                Color.argb((alphaInt * 0.62f).roundToInt(), 245, 246, 250)
            } else {
                Color.argb((alphaInt * 0.45f).roundToInt(), 10, 12, 18)
            }
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (minDim * 0.002f).coerceAtLeast(1f)
            color = withAlpha(state.inkColor.argb, (alphaInt * 0.55f).roundToInt())
        }
        val radius = boxH * 0.45f
        canvas.drawRoundRect(rect, radius, radius, bgPaint)
        canvas.drawRoundRect(rect, radius, radius, borderPaint)

        val fm = textPaint.fontMetrics
        val baseline = rect.centerY() - (fm.ascent + fm.descent) / 2f
        canvas.drawText(label, rect.left + padH, baseline, textPaint)
    }

    private fun drawCenterBadge(
        canvas: Canvas,
        w: Int,
        h: Int,
        minDim: Float,
        label: String,
        state: WatermarkState,
        alphaInt: Int,
        scale: Float
    ) {
        val textSize = (minDim * 0.036f * scale).coerceAtLeast(12f)
        val ink = withAlpha(state.inkColor.argb, alphaInt)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            this.textSize = textSize
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            letterSpacing = 0.16f
            textAlign = Paint.Align.CENTER
            setShadowLayer(textSize * 0.25f, 0f, 1.5f, Color.argb((alphaInt * 0.55f).roundToInt(), 0, 0, 0))
        }
        val cx = w * 0.5f
        val cy = h * 0.5f
        val fm = textPaint.fontMetrics
        val baseline = cy - (fm.ascent + fm.descent) / 2f
        canvas.drawText(label.uppercase(), cx, baseline, textPaint)

        val lineHalf = (textPaint.measureText(label.uppercase()) * 0.55f).coerceAtLeast(minDim * 0.12f)
        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(state.inkColor.argb, (alphaInt * 0.72f).roundToInt())
            strokeWidth = (textSize * 0.08f).coerceAtLeast(1.2f)
        }
        val offset = textSize * 0.95f
        canvas.drawLine(cx - lineHalf, cy - offset, cx + lineHalf, cy - offset, rulePaint)
        canvas.drawLine(cx - lineHalf, cy + offset, cx + lineHalf, cy + offset, rulePaint)
    }

    private fun drawDiagonalTile(
        canvas: Canvas,
        w: Int,
        h: Int,
        minDim: Float,
        label: String,
        state: WatermarkState,
        alphaInt: Int,
        scale: Float
    ) {
        val textSize = (minDim * 0.028f * scale).coerceAtLeast(11f)
        val tileAlpha = (alphaInt * 0.55f).roundToInt().coerceIn(12, 220)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(state.inkColor.argb, tileAlpha)
            this.textSize = textSize
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.10f
            setShadowLayer(textSize * 0.15f, 0f, 1f, Color.argb((tileAlpha * 0.45f).roundToInt(), 0, 0, 0))
        }

        val textW = textPaint.measureText(label).coerceAtLeast(60f)
        val stepX = textW + minDim * 0.18f
        val stepY = textSize * 5.2f

        canvas.save()
        canvas.rotate(-28f, w * 0.5f, h * 0.5f)
        val diagSpan = (w + h).toFloat()
        var rowIdx = 0
        var y = -diagSpan * 0.4f
        while (y < diagSpan * 1.4f) {
            val rowOffset = if (rowIdx % 2 == 0) 0f else stepX * 0.5f
            var x = -diagSpan * 0.4f + rowOffset
            while (x < diagSpan * 1.4f) {
                canvas.drawText(label, x, y, textPaint)
                x += stepX
            }
            y += stepY
            rowIdx++
        }
        canvas.restore()
    }

    private fun drawSignature(
        canvas: Canvas,
        w: Int,
        h: Int,
        minDim: Float,
        label: String,
        state: WatermarkState,
        alphaInt: Int,
        scale: Float
    ) {
        val textSize = (minDim * 0.032f * scale).coerceAtLeast(11f)
        val ink = withAlpha(state.inkColor.argb, alphaInt)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            this.textSize = textSize
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
            letterSpacing = 0.05f
            setShadowLayer(textSize * 0.24f, 0f, 1.5f, Color.argb((alphaInt * 0.6f).roundToInt(), 0, 0, 0))
        }
        val textW = textPaint.measureText(label)
        val boxH = textSize * 1.35f
        val (ox, oy) = anchorOrigin(w, h, minDim, textW, boxH, state.position)
        val fm = textPaint.fontMetrics
        val baseline = oy + boxH * 0.5f - (fm.ascent + fm.descent) / 2f
        canvas.drawText(label, ox, baseline, textPaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(state.inkColor.argb, (alphaInt * 0.70f).roundToInt())
            strokeWidth = (textSize * 0.065f).coerceAtLeast(1f)
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(ox, baseline + textSize * 0.22f, ox + textW * 0.82f, baseline + textSize * 0.22f, linePaint)
    }

    private fun anchorOrigin(
        w: Int,
        h: Int,
        minDim: Float,
        boxW: Float,
        boxH: Float,
        position: WatermarkPosition
    ): Pair<Float, Float> {
        val margin = (minDim * 0.040f).coerceAtLeast(10f)
        val maxX = (w - boxW - margin).coerceAtLeast(margin)
        val maxY = (h - boxH - margin).coerceAtLeast(margin)
        val cx = ((w - boxW) * 0.5f).coerceAtLeast(margin)
        val cy = ((h - boxH) * 0.5f).coerceAtLeast(margin)

        val x = when (position) {
            WatermarkPosition.TOP_LEFT, WatermarkPosition.BOTTOM_LEFT -> margin
            WatermarkPosition.CENTER -> cx
            WatermarkPosition.TOP_RIGHT, WatermarkPosition.BOTTOM_RIGHT -> maxX
        }
        val y = when (position) {
            WatermarkPosition.TOP_LEFT, WatermarkPosition.TOP_RIGHT -> margin
            WatermarkPosition.CENTER -> cy
            WatermarkPosition.BOTTOM_LEFT, WatermarkPosition.BOTTOM_RIGHT -> maxY
        }
        return x to y
    }

    private fun withAlpha(argb: Int, alpha: Int): Int {
        return Color.argb(
            alpha.coerceIn(0, 255),
            Color.red(argb),
            Color.green(argb),
            Color.blue(argb)
        )
    }
}
