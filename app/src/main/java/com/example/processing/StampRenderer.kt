package com.example.processing

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.example.model.FrameStyle
import com.example.model.StampInkColor
import com.example.model.StampPosition
import com.example.model.StudioStampState
import com.example.model.StudioStampStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

object StampRenderer {

    /**
     * Renders a non-destructive proportional vector Studio Stamp onto a copy of [source].
     * Returns [source] directly if [stamp] is NONE.
     */
    fun applyStudioStamp(
        source: Bitmap,
        stamp: StudioStampState,
        dateOverride: String? = null
    ): Bitmap {
        if (!stamp.hasVisibleEffect) return source
        val w = source.width
        val h = source.height
        if (w <= 1 || h <= 1) return source

        val output = source.copy(Bitmap.Config.ARGB_8888, true)
        drawStampOnCanvas(Canvas(output), w, h, stamp, dateOverride)
        return output
    }

    /**
     * Renders a transparent [width]x[height] ARGB_8888 bitmap containing only [stamp]
     * for live WYSIWYG camera viewfinder overlays. Returns null if [stamp] is NONE.
     */
    fun createStampOverlayBitmap(
        width: Int,
        height: Int,
        stamp: StudioStampState,
        dateOverride: String? = null
    ): Bitmap? {
        if (!stamp.hasVisibleEffect || width <= 1 || height <= 1) return null
        val overlay = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        drawStampOnCanvas(Canvas(overlay), width, height, stamp, dateOverride)
        return overlay
    }

    /**
     * Renders the active Studio Stamp neatly inside the bottom margin of an active [FrameStyle]
     * with frame-aware auto-contrast ink and horizontal alignment derived from [StudioStampState.position].
     */
    fun applyFrameMarginStamp(
        framedSource: Bitmap,
        frameStyle: FrameStyle,
        stamp: StudioStampState,
        dateOverride: String? = null
    ): Bitmap {
        if (frameStyle == FrameStyle.NONE || !stamp.hasVisibleEffect) return framedSource
        val w = framedSource.width
        val h = framedSource.height
        if (w <= 10 || h <= 10) return framedSource

        val output = framedSource.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(output)
        val minDim = min(w, h).toFloat()

        // Match exact margin geometry defined in BitmapProcessor.applyStudioFrame
        val marginHeight = when (frameStyle) {
            FrameStyle.POLAROID -> (minDim * 0.16f).roundToInt().coerceAtLeast(24)
            FrameStyle.CLASSIC_WHITE -> (minDim * 0.046f).roundToInt().coerceAtLeast(10)
            FrameStyle.CINEMA -> (h * 0.105f).roundToInt().coerceAtLeast(12).coerceAtMost(h / 3)
            FrameStyle.OBSIDIAN -> (minDim * 0.056f).roundToInt().coerceAtLeast(12)
            FrameStyle.NONE -> 0
        }.toFloat()
        if (marginHeight <= 6f) return output

        val isLightMatte = frameStyle == FrameStyle.POLAROID || frameStyle == FrameStyle.CLASSIC_WHITE
        val sideInset = (minDim * 0.055f).coerceAtLeast(12f)
        val centerY = h - marginHeight * 0.5f

        val autoInk = when {
            isLightMatte && stamp.color == StampInkColor.WHITE -> Color.rgb(28, 30, 38)
            !isLightMatte && stamp.color == StampInkColor.OBSIDIAN -> Color.rgb(236, 238, 244)
            else -> stamp.color.argb
        }

        val stampAlpha = (stamp.opacity.coerceIn(0.15f, 1.0f) * 255f).roundToInt().coerceIn(30, 255)
        val stampInk = withAlpha(autoInk, stampAlpha)
        val label = stamp.resolvedStampLabel(dateOverride)
        val maxStampSize = (marginHeight * 0.54f).coerceAtLeast(5f)
        val stampTextSize = (marginHeight * 0.36f * stamp.sizeScale.coerceIn(0.6f, 1.4f))
            .coerceIn(minOf(6f, maxStampSize), maxStampSize)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = stampInk
            textSize = stampTextSize
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.09f
        }
        val fm = paint.fontMetrics
        val baselineY = centerY - (fm.ascent + fm.descent) / 2f

        val pillDotR = (stampTextSize * 0.22f).coerceAtLeast(2f)
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = stampInk
            style = Paint.Style.STROKE
            strokeWidth = (stampTextSize * 0.11f).coerceAtLeast(1f)
        }
        val textW = paint.measureText(label)
        val padX = stampTextSize * 0.45f
        val padY = stampTextSize * 0.30f
        val emblemOffset = pillDotR * 3f + 4f
        val totalContentW = if (stamp.style == StudioStampStyle.EDITION_BLOCK) {
            textW + padX * 2f
        } else {
            emblemOffset + textW
        }

        val startX = when (stamp.position) {
            StampPosition.TOP_LEFT, StampPosition.BOTTOM_LEFT -> sideInset
            StampPosition.TOP_CENTER, StampPosition.CENTER, StampPosition.BOTTOM_CENTER ->
                ((w - totalContentW) / 2f).coerceAtLeast(sideInset)
            StampPosition.TOP_RIGHT, StampPosition.BOTTOM_RIGHT ->
                (w - sideInset - totalContentW).coerceAtLeast(sideInset)
        }

        if (stamp.style == StudioStampStyle.EDITION_BLOCK) {
            val topY = centerY - stampTextSize * 0.5f - padY
            val botY = centerY + stampTextSize * 0.5f + padY
            canvas.drawRect(startX, topY, startX + textW + padX * 2f, botY, badgePaint)
            canvas.drawText(label, startX + padX, baselineY, paint)
        } else {
            canvas.drawCircle(startX + pillDotR, centerY, pillDotR, badgePaint)
            canvas.drawText(label, startX + emblemOffset, baselineY, paint)
        }

        return output
    }

    private fun drawStampOnCanvas(
        canvas: Canvas,
        w: Int,
        h: Int,
        stamp: StudioStampState,
        dateOverride: String?
    ) {
        if (!stamp.hasVisibleEffect) return
        val minDim = min(w, h).toFloat()
        val alphaInt = (stamp.opacity.coerceIn(0.15f, 1.0f) * 255f).roundToInt().coerceIn(28, 255)
        val scale = stamp.sizeScale.coerceIn(0.6f, 1.8f)
        val tilt = stamp.rotationDegrees.coerceIn(-15f, 15f)
        val label = stamp.resolvedStampLabel(dateOverride)
        val yearStr = dateOverride?.take(4) ?: SimpleDateFormat("yyyy", Locale.US).format(Date())

        when (stamp.style) {
            StudioStampStyle.NONE -> Unit
            StudioStampStyle.CIRCULAR_SEAL -> drawCircularSealStamp(canvas, w, h, minDim, label, yearStr, stamp.position, stamp.color, alphaInt, scale, tilt)
            StudioStampStyle.EXIF_BADGE -> drawExifCameraBadge(canvas, w, h, minDim, label, stamp.position, stamp.color, alphaInt, scale, tilt)
            StudioStampStyle.FILM_BORDER_MARK -> drawFilm35mmCode(canvas, w, h, minDim, label, stamp.position, stamp.color, alphaInt, scale, tilt)
            StudioStampStyle.EDITION_BLOCK -> drawEditionBlockStamp(canvas, w, h, minDim, label, stamp.position, stamp.color, alphaInt, scale, tilt)
            StudioStampStyle.VERIFIED_TICK -> drawVerifiedSealStamp(canvas, w, h, minDim, label, stamp.position, stamp.color, alphaInt, scale, tilt)
        }
    }

    private fun withOptionalTilt(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        tiltDegrees: Float,
        block: () -> Unit
    ) {
        if (kotlin.math.abs(tiltDegrees) < 0.25f) {
            block()
        } else {
            canvas.save()
            canvas.rotate(tiltDegrees, cx, cy)
            block()
            canvas.restore()
        }
    }

    private fun drawCircularSealStamp(
        canvas: Canvas,
        w: Int,
        h: Int,
        minDim: Float,
        label: String,
        yearStr: String,
        position: StampPosition,
        colorPreset: StampInkColor,
        alphaInt: Int,
        scale: Float,
        tiltDegrees: Float
    ) {
        val diameter = (minDim * 0.165f * scale).coerceAtLeast(48f)
        val radius = diameter * 0.5f
        val origin = anchorBoxOrigin(w, h, minDim, diameter, diameter, position)
        val cx = origin.first + radius
        val cy = origin.second + radius

        val ink = withAlpha(colorPreset.argb, alphaInt)
        val subtleBg = if (colorPreset == StampInkColor.OBSIDIAN) {
            Color.argb((alphaInt * 0.28f).roundToInt(), 245, 246, 250)
        } else {
            Color.argb((alphaInt * 0.28f).roundToInt(), 10, 12, 18)
        }

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = subtleBg
        }
        val outerRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (diameter * 0.042f).coerceAtLeast(1.8f)
            color = ink
        }
        val innerRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (diameter * 0.020f).coerceAtLeast(1f)
            color = withAlpha(colorPreset.argb, (alphaInt * 0.72f).roundToInt())
            pathEffect = DashPathEffect(floatArrayOf(diameter * 0.07f, diameter * 0.045f), 0f)
        }

        withOptionalTilt(canvas, cx, cy, tiltDegrees) {
            canvas.drawCircle(cx, cy, radius, bgPaint)
            canvas.drawCircle(cx, cy, radius - outerRing.strokeWidth * 0.5f, outerRing)
            canvas.drawCircle(cx, cy, radius * 0.79f, innerRing)

            val barHalfH = radius * 0.25f
            val barRect = RectF(cx - radius * 0.94f, cy - barHalfH, cx + radius * 0.94f, cy + barHalfH)
            val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = if (colorPreset == StampInkColor.OBSIDIAN) {
                    Color.argb((alphaInt * 0.85f).roundToInt(), 245, 246, 248)
                } else {
                    Color.argb((alphaInt * 0.72f).roundToInt(), 14, 16, 24)
                }
            }
            canvas.drawRoundRect(barRect, barHalfH * 0.45f, barHalfH * 0.45f, barPaint)
            canvas.drawRoundRect(barRect, barHalfH * 0.45f, barHalfH * 0.45f, outerRing.apply {
                strokeWidth = (diameter * 0.022f).coerceAtLeast(1f)
            })

            val shortText = label.take(28)
            val mainTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ink
                textSize = (diameter * 0.145f).coerceAtLeast(8f)
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                letterSpacing = 0.07f
                textAlign = Paint.Align.CENTER
            }
            val maxBarTextW = barRect.width() * 0.84f
            val measured = mainTextPaint.measureText(shortText)
            if (measured > maxBarTextW && measured > 1f) {
                mainTextPaint.textSize *= (maxBarTextW / measured)
            }
            val fm = mainTextPaint.fontMetrics
            canvas.drawText(shortText, cx, cy - (fm.ascent + fm.descent) / 2f, mainTextPaint)

            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(colorPreset.argb, (alphaInt * 0.86f).roundToInt())
                textSize = (diameter * 0.115f).coerceAtLeast(6.5f)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                letterSpacing = 0.12f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("★ LUMINA ★", cx, cy - radius * 0.46f, metaPaint)
            canvas.drawText(yearStr, cx, cy + radius * 0.58f, metaPaint)
        }
    }

    private fun drawExifCameraBadge(
        canvas: Canvas,
        w: Int,
        h: Int,
        minDim: Float,
        label: String,
        position: StampPosition,
        colorPreset: StampInkColor,
        alphaInt: Int,
        scale: Float,
        tiltDegrees: Float
    ) {
        val baseTextSize = (minDim * 0.026f * scale).coerceAtLeast(9.5f)
        val margin = (minDim * 0.042f).coerceAtLeast(10f)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(colorPreset.argb, alphaInt)
            this.textSize = baseTextSize
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.06f
        }
        val maxPillW = (w - margin * 2f).coerceAtLeast(60f)
        // Overhead outside textW scales roughly with 3.7x textSize; reserve proportion cleanly
        val approxOverhead = (baseTextSize * 3.8f).coerceAtLeast(32f)
        fitTextToMaxWidth(
            paint = textPaint,
            text = label,
            maxTextWidth = (maxPillW - approxOverhead).coerceAtLeast(24f),
            minTextSize = 6.5f
        )
        val textSize = textPaint.textSize
        val textW = textPaint.measureText(label)
        val padH = (textSize * 0.72f).coerceAtLeast(6f)
        val padV = (textSize * 0.48f).coerceAtLeast(4f)
        val lensR = (textSize * 0.42f).coerceAtLeast(4f)
        val gap = lensR * 1.1f
        val dividerW = (textSize * 0.1f).coerceAtLeast(1f)

        val pillW = (padH + lensR * 2f + gap * 1.4f + dividerW + textW + padH).coerceAtMost(maxPillW)
        val pillH = textSize + padV * 2f
        val origin = anchorBoxOrigin(w, h, minDim, pillW, pillH, position)
        val rect = RectF(origin.first, origin.second, origin.first + pillW, origin.second + pillH)
        val corner = pillH * 0.28f

        val isLightInk = colorPreset != StampInkColor.OBSIDIAN
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = if (isLightInk) {
                Color.argb((alphaInt * 0.56f).roundToInt(), 12, 14, 20)
            } else {
                Color.argb((alphaInt * 0.70f).roundToInt(), 244, 245, 248)
            }
        }
        val strokeColor = withAlpha(colorPreset.argb, (alphaInt * 0.65f).roundToInt())
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (minDim * 0.0022f).coerceAtLeast(1.2f)
            color = strokeColor
        }

        withOptionalTilt(canvas, rect.centerX(), rect.centerY(), tiltDegrees) {
            canvas.drawRoundRect(rect, corner, corner, bgPaint)
            canvas.drawRoundRect(rect, corner, corner, borderPaint)

            val lensCx = rect.left + padH + lensR
            val lensCy = rect.centerY()
            val apertureColor = if (colorPreset == StampInkColor.WHITE) Color.rgb(0, 229, 255) else colorPreset.argb
            val lensOuter = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = (textSize * 0.13f).coerceAtLeast(1.3f)
                color = withAlpha(apertureColor, alphaInt)
            }
            val lensInner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = withAlpha(apertureColor, alphaInt)
            }
            canvas.drawCircle(lensCx, lensCy, lensR, lensOuter)
            canvas.drawCircle(lensCx, lensCy, lensR * 0.42f, lensInner)

            val divX = rect.left + padH + lensR * 2f + gap * 0.7f
            canvas.drawLine(divX, rect.top + padV * 0.7f, divX, rect.bottom - padV * 0.7f, borderPaint)

            val fm = textPaint.fontMetrics
            val baseline = rect.centerY() - (fm.ascent + fm.descent) / 2f
            canvas.drawText(label, divX + gap * 0.7f, baseline, textPaint)
        }
    }

    private fun drawFilm35mmCode(
        canvas: Canvas,
        w: Int,
        h: Int,
        minDim: Float,
        label: String,
        position: StampPosition,
        colorPreset: StampInkColor,
        alphaInt: Int,
        scale: Float,
        tiltDegrees: Float
    ) {
        val baseTextSize = (minDim * 0.028f * scale).coerceAtLeast(10f)
        val margin = (minDim * 0.042f).coerceAtLeast(10f)
        val effColor = if (colorPreset == StampInkColor.WHITE) StampInkColor.FILM_AMBER.argb else colorPreset.argb
        val ink = withAlpha(effColor, alphaInt)
        val displayCode = "▸ EXP 24 · $label"
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            this.textSize = baseTextSize
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.10f
        }
        val maxContentW = (w - margin * 2f).coerceAtLeast(60f)
        fitTextToMaxWidth(paint, displayCode, maxContentW, minTextSize = 6.5f)
        val textSize = paint.textSize
        paint.setShadowLayer(textSize * 0.22f, 0f, 0f, Color.argb((alphaInt * 0.65f).roundToInt(), 0, 0, 0))
        val textW = paint.measureText(displayCode)
        val sprocketH = (textSize * 0.34f).coerceAtLeast(3.5f)
        val sprocketGap = (textSize * 0.35f).coerceAtLeast(4f)
        val totalH = textSize + sprocketH + sprocketGap

        val origin = anchorBoxOrigin(w, h, minDim, textW, totalH, position)
        withOptionalTilt(canvas, origin.first + textW * 0.5f, origin.second + totalH * 0.5f, tiltDegrees) {
            val spPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = withAlpha(effColor, (alphaInt * 0.78f).roundToInt())
            }
            val holeW = (sprocketH * 1.35f).coerceAtLeast(4.5f)
            val step = holeW * 2.15f
            var sx = origin.first
            while (sx + holeW <= origin.first + textW) {
                canvas.drawRoundRect(
                    RectF(sx, origin.second, sx + holeW, origin.second + sprocketH),
                    sprocketH * 0.25f,
                    sprocketH * 0.25f,
                    spPaint
                )
                sx += step
            }
            val fm = paint.fontMetrics
            val baseline = origin.second + sprocketH + sprocketGap - fm.ascent * 0.85f
            canvas.drawText(displayCode, origin.first, baseline, paint)
        }
    }

    private fun drawEditionBlockStamp(
        canvas: Canvas,
        w: Int,
        h: Int,
        minDim: Float,
        label: String,
        position: StampPosition,
        colorPreset: StampInkColor,
        alphaInt: Int,
        scale: Float,
        tiltDegrees: Float
    ) {
        val baseTextSize = (minDim * 0.027f * scale).coerceAtLeast(10f)
        val margin = (minDim * 0.042f).coerceAtLeast(10f)
        val ink = withAlpha(colorPreset.argb, alphaInt)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            this.textSize = baseTextSize
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.14f
        }
        val maxBoxW = (w - margin * 2f).coerceAtLeast(60f)
        fitTextToMaxWidth(textPaint, label, (maxBoxW - baseTextSize * 1.7f).coerceAtLeast(24f), minTextSize = 6.5f)
        val textSize = textPaint.textSize
        val textW = textPaint.measureText(label)
        val padH = (textSize * 0.85f).coerceAtLeast(8f)
        val padV = (textSize * 0.55f).coerceAtLeast(5f)
        val boxW = (textW + padH * 2f).coerceAtMost(maxBoxW)
        val boxH = textSize + padV * 2f
        val origin = anchorBoxOrigin(w, h, minDim, boxW, boxH, position)
        val outer = RectF(origin.first, origin.second, origin.first + boxW, origin.second + boxH)
        val inset = (textSize * 0.24f).coerceAtLeast(2.5f)
        val inner = RectF(outer.left + inset, outer.top + inset, outer.right - inset, outer.bottom - inset)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = if (colorPreset == StampInkColor.OBSIDIAN) {
                Color.argb((alphaInt * 0.42f).roundToInt(), 246, 247, 250)
            } else {
                Color.argb((alphaInt * 0.36f).roundToInt(), 12, 14, 20)
            }
        }
        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (minDim * 0.0028f).coerceAtLeast(1.4f)
            color = ink
        }
        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (minDim * 0.0014f).coerceAtLeast(0.8f)
            color = withAlpha(colorPreset.argb, (alphaInt * 0.58f).roundToInt())
        }

        withOptionalTilt(canvas, outer.centerX(), outer.centerY(), tiltDegrees) {
            canvas.drawRect(outer, bgPaint)
            canvas.drawRect(outer, outerBorder)
            canvas.drawRect(inner, innerBorder)

            val fm = textPaint.fontMetrics
            val baseline = outer.centerY() - (fm.ascent + fm.descent) / 2f
            canvas.drawText(label, outer.left + padH, baseline, textPaint)
        }
    }

    private fun drawVerifiedSealStamp(
        canvas: Canvas,
        w: Int,
        h: Int,
        minDim: Float,
        label: String,
        position: StampPosition,
        colorPreset: StampInkColor,
        alphaInt: Int,
        scale: Float,
        tiltDegrees: Float
    ) {
        val baseTextSize = (minDim * 0.027f * scale).coerceAtLeast(10f)
        val margin = (minDim * 0.042f).coerceAtLeast(10f)
        val accentRgb = if (colorPreset == StampInkColor.WHITE) Color.rgb(0, 229, 255) else colorPreset.argb
        val ink = withAlpha(colorPreset.argb, alphaInt)
        val accentInk = withAlpha(accentRgb, alphaInt)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            this.textSize = baseTextSize
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val maxPillW = (w - margin * 2f).coerceAtLeast(60f)
        fitTextToMaxWidth(textPaint, label, (maxPillW - baseTextSize * 3.1f).coerceAtLeast(24f), minTextSize = 6.5f)
        val textSize = textPaint.textSize
        val textW = textPaint.measureText(label)
        val padH = (textSize * 0.72f).coerceAtLeast(6f)
        val padV = (textSize * 0.46f).coerceAtLeast(4f)
        val badgeR = (textSize * 0.48f).coerceAtLeast(4f)
        val gap = badgeR * 0.75f

        val pillW = (padH + badgeR * 2f + gap + textW + padH).coerceAtMost(maxPillW)
        val pillH = textSize + padV * 2f
        val origin = anchorBoxOrigin(w, h, minDim, pillW, pillH, position)
        val rect = RectF(origin.first, origin.second, origin.first + pillW, origin.second + pillH)
        val corner = pillH * 0.5f

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = if (colorPreset == StampInkColor.OBSIDIAN) {
                Color.argb((alphaInt * 0.68f).roundToInt(), 244, 246, 250)
            } else {
                Color.argb((alphaInt * 0.52f).roundToInt(), 12, 14, 20)
            }
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (minDim * 0.0022f).coerceAtLeast(1.2f)
            color = withAlpha(accentRgb, (alphaInt * 0.72f).roundToInt())
        }

        withOptionalTilt(canvas, rect.centerX(), rect.centerY(), tiltDegrees) {
            canvas.drawRoundRect(rect, corner, corner, bgPaint)
            canvas.drawRoundRect(rect, corner, corner, borderPaint)

            val cx = rect.left + padH + badgeR
            val cy = rect.centerY()
            val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = accentInk
            }
            canvas.drawCircle(cx, cy, badgeR, circlePaint)

            val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = (badgeR * 0.34f).coerceAtLeast(1.4f)
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                color = if (colorPreset == StampInkColor.OBSIDIAN) Color.WHITE else Color.rgb(12, 14, 20)
            }
            val checkPath = Path().apply {
                moveTo(cx - badgeR * 0.42f, cy + badgeR * 0.02f)
                lineTo(cx - badgeR * 0.10f, cy + badgeR * 0.34f)
                lineTo(cx + badgeR * 0.45f, cy - badgeR * 0.30f)
            }
            canvas.drawPath(checkPath, checkPaint)

            val fm = textPaint.fontMetrics
            val baseline = rect.centerY() - (fm.ascent + fm.descent) / 2f
            canvas.drawText(label, cx + badgeR + gap, baseline, textPaint)
        }
    }

    internal fun anchorBoxOrigin(
        w: Int,
        h: Int,
        minDim: Float,
        boxW: Float,
        boxH: Float,
        position: StampPosition
    ): Pair<Float, Float> {
        val margin = (minDim * 0.042f).coerceAtLeast(10f)
        val maxX = (w - boxW - margin).coerceAtLeast(margin)
        val maxY = (h - boxH - margin).coerceAtLeast(margin)
        val centerX = ((w - boxW) / 2f).coerceAtLeast(margin)
        val centerY = ((h - boxH) / 2f).coerceAtLeast(margin)

        val x = when (position) {
            StampPosition.TOP_LEFT, StampPosition.BOTTOM_LEFT -> margin
            StampPosition.TOP_CENTER, StampPosition.CENTER, StampPosition.BOTTOM_CENTER -> centerX
            StampPosition.TOP_RIGHT, StampPosition.BOTTOM_RIGHT -> maxX
        }
        val y = when (position) {
            StampPosition.TOP_LEFT, StampPosition.TOP_CENTER, StampPosition.TOP_RIGHT -> margin
            StampPosition.CENTER -> centerY
            StampPosition.BOTTOM_LEFT, StampPosition.BOTTOM_CENTER, StampPosition.BOTTOM_RIGHT -> maxY
        }
        return x to y
    }

    private fun fitTextToMaxWidth(
        paint: Paint,
        text: String,
        maxTextWidth: Float,
        minTextSize: Float
    ) {
        val measured = paint.measureText(text)
        if (measured > maxTextWidth && measured > 1f) {
            paint.textSize = (paint.textSize * (maxTextWidth / measured)).coerceAtLeast(minTextSize)
        }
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
