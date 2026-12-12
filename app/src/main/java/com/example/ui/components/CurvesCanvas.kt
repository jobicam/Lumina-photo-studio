package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CurveChannel
import com.example.model.CurvePoint
import com.example.model.CurvesState
import com.example.model.HistogramData
import com.example.model.SingleCurve
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

private fun channelAccentColor(channel: CurveChannel): Color = when (channel) {
    CurveChannel.RGB -> Color.White
    CurveChannel.RED -> Color(0xFFFF5252)
    CurveChannel.GREEN -> Color(0xFF69F0AE)
    CurveChannel.BLUE -> Color(0xFF448AFF)
}

@Composable
fun CurvesCanvas(
    curve: SingleCurve,
    channel: CurveChannel,
    onCurveChanged: (SingleCurve) -> Unit,
    modifier: Modifier = Modifier,
    allCurves: CurvesState? = null,
    histogram: HistogramData? = null,
    hapticFeedback: Boolean = true,
    canvasSize: Dp = 204.dp,
    onEditFinished: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    var draggedIndex by remember(channel) { mutableStateOf<Int?>(null) }
    var selectedIndex by remember(channel) { mutableStateOf<Int?>(null) }

    // Keep selectedIndex within bounds if curve points are reset/replaced externally
    LaunchedEffect(curve.points.size) {
        if (selectedIndex != null && selectedIndex!! !in curve.points.indices) {
            selectedIndex = null
        }
        if (draggedIndex != null && draggedIndex!! !in curve.points.indices) {
            draggedIndex = null
        }
    }

    val latestCurve by rememberUpdatedState(curve)
    val latestOnCurveChanged by rememberUpdatedState(onCurveChanged)
    val latestOnEditFinished by rememberUpdatedState(onEditFinished)
    val latestHapticEnabled by rememberUpdatedState(hapticFeedback)

    val curveColor = channelAccentColor(channel)

    // Precompute downsampled 64-bin normalized histogram heights for subtle backdrop
    val histogramProfile = remember(histogram, channel) {
        if (histogram == null) null
        else {
            val raw = when (channel) {
                CurveChannel.RGB -> histogram.luminance
                CurveChannel.RED -> histogram.red
                CurveChannel.GREEN -> histogram.green
                CurveChannel.BLUE -> histogram.blue
            }
            val bins = 64
            val aggregated = FloatArray(bins)
            var peak = 1f
            for (b in 0 until bins) {
                var sum = 0f
                val start = b * 4
                for (k in 0 until 4) {
                    sum += raw[(start + k).coerceIn(0, 255)]
                }
                aggregated[b] = sum
                if (sum > peak) peak = sum
            }
            // Mild root compression so quiet shadow/highlight peaks stay visible
            FloatArray(bins) { b ->
                sqrt((aggregated[b] / peak).coerceIn(0f, 1f))
            }
        }
    }

    // Single-pass monotonic spline sample cache for crisp 60fps canvas draws
    val activeSamples = remember(curve) { curve.sampleNormalized(65) }
    val ghostCurveSamples = remember(allCurves, channel) {
        if (allCurves == null) emptyList()
        else CurveChannel.values()
            .filter { it != channel }
            .mapNotNull { ch ->
                val c = allCurves.getCurve(ch)
                if (c.isLinear()) null else ch to c.sampleNormalized(49)
            }
    }

    val activeNodeIdx = draggedIndex ?: selectedIndex
    val activePoint = activeNodeIdx?.let { idx -> curve.points.getOrNull(idx) }

    Box(
        modifier = modifier
            .size(canvasSize)
            .clip(RoundedCornerShape(12.dp))
            .background(StudioCard)
            .border(1.dp, StudioBorder.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            .testTag("curves_canvas_container")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
                .testTag("curves_interactive_canvas")
                .pointerInput(channel) {
                    val hitRadiusPx = 30.dp.toPx()
                    val touchSlop = viewConfiguration.touchSlop

                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        val startCurve = latestCurve

                        fun toNormX(px: Float): Float = (px / w).coerceIn(0f, 1f)
                        fun toNormY(py: Float): Float = (1f - py / h).coerceIn(0f, 1f)

                        // Find closest existing control point within generous touch target
                        var closestIdx: Int? = null
                        var bestDist = Float.MAX_VALUE
                        startCurve.points.forEachIndexed { idx, pt ->
                            val px = pt.x * w
                            val py = (1f - pt.y) * h
                            val d = hypotDist(px - down.position.x, py - down.position.y)
                            if (d < hitRadiusPx && d < bestDist) {
                                bestDist = d
                                closestIdx = idx
                            }
                        }

                        var currentIdx = closestIdx
                        var hasDraggedPastSlop = false
                        var workingPoints = startCurve.points.toMutableList()
                        var insertedNewPoint = false

                        if (currentIdx != null) {
                            selectedIndex = currentIdx
                        }

                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val active = event.changes.firstOrNull { it.pressed }
                            if (active == null) {
                                event.changes.forEach { it.consume() }
                                break
                            }

                            val moveDist = hypotDist(
                                active.position.x - down.position.x,
                                active.position.y - down.position.y
                            )

                            if (!hasDraggedPastSlop && moveDist > touchSlop) {
                                hasDraggedPastSlop = true
                                if (currentIdx == null) {
                                    // Create a new node on drag start if space allows
                                    val newX = toNormX(down.position.x).coerceIn(0.02f, 0.98f)
                                    val newY = toNormY(down.position.y)
                                    if (workingPoints.size < 12) {
                                        val newPt = CurvePoint(newX, newY)
                                        workingPoints.add(newPt)
                                        workingPoints = workingPoints.sortedBy { it.x }.toMutableList()
                                        currentIdx = workingPoints.indexOf(newPt)
                                        insertedNewPoint = true
                                        if (latestHapticEnabled) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    }
                                }
                                draggedIndex = currentIdx
                                selectedIndex = currentIdx
                            }

                            if (hasDraggedPastSlop && currentIdx != null) {
                                active.consume()
                                val idx = currentIdx!!
                                if (idx in workingPoints.indices) {
                                    val normX = toNormX(active.position.x)
                                    val normY = toNormY(active.position.y)
                                    val newX = when (idx) {
                                        0 -> 0f
                                        workingPoints.lastIndex -> 1f
                                        else -> {
                                            val minNeighborX = (workingPoints[idx - 1].x + 0.02f).coerceAtMost(0.97f)
                                            val maxNeighborX = (workingPoints[idx + 1].x - 0.02f).coerceAtLeast(minNeighborX)
                                            normX.coerceIn(minNeighborX, maxNeighborX)
                                        }
                                    }
                                    workingPoints[idx] = CurvePoint(newX, normY)
                                    latestOnCurveChanged(SingleCurve(workingPoints.toList()))
                                }
                            } else {
                                active.consume()
                            }
                        }

                        if (!hasDraggedPastSlop) {
                            // Clean tap interaction
                            if (closestIdx != null) {
                                val tapIdx = closestIdx!!
                                if (tapIdx > 0 && tapIdx < workingPoints.lastIndex) {
                                    // Tap on existing interior node deletes it
                                    workingPoints.removeAt(tapIdx)
                                    selectedIndex = null
                                    draggedIndex = null
                                    if (latestHapticEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    latestOnCurveChanged(SingleCurve(workingPoints.toList()))
                                    latestOnEditFinished()
                                } else {
                                    // Tap on endpoint selects it for readout
                                    selectedIndex = tapIdx
                                    draggedIndex = null
                                }
                            } else if (workingPoints.size < 12) {
                                // Tap on empty space inserts a new node cleanly
                                val newX = toNormX(down.position.x).coerceIn(0.02f, 0.98f)
                                val newY = toNormY(down.position.y)
                                val newPt = CurvePoint(newX, newY)
                                val sorted = (workingPoints + newPt).sortedBy { it.x }
                                selectedIndex = sorted.indexOf(newPt)
                                draggedIndex = null
                                if (latestHapticEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                latestOnCurveChanged(SingleCurve(sorted))
                                latestOnEditFinished()
                            }
                        } else {
                            draggedIndex = null
                            if (currentIdx != null || insertedNewPoint) {
                                latestOnEditFinished()
                            }
                        }
                    }
                }
        ) {
            val width = size.width
            val height = size.height

            // 1. Live Channel Histogram Backdrop
            if (histogramProfile != null) {
                val histPath = Path()
                val bins = histogramProfile.size
                histPath.moveTo(0f, height)
                for (b in 0 until bins) {
                    val x = (b.toFloat() / (bins - 1)) * width
                    val y = height - (histogramProfile[b] * height * 0.82f)
                    histPath.lineTo(x, y)
                }
                histPath.lineTo(width, height)
                histPath.close()
                drawPath(
                    path = histPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            curveColor.copy(alpha = 0.18f),
                            curveColor.copy(alpha = 0.03f)
                        )
                    )
                )
            }

            // 2. Grid (25% / 50% / 75% tonal quadrants)
            for (i in 1..3) {
                val frac = i / 4f
                val alpha = if (i == 2) 0.55f else 0.35f
                drawLine(
                    color = StudioBorder.copy(alpha = alpha),
                    start = Offset(width * frac, 0f),
                    end = Offset(width * frac, height),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = StudioBorder.copy(alpha = alpha),
                    start = Offset(0f, height * frac),
                    end = Offset(width, height * frac),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Diagonal linear reference (dashed)
            drawLine(
                color = StudioBorder.copy(alpha = 0.45f),
                start = Offset(0f, height),
                end = Offset(width, 0f),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
            )

            // 3. Multi-channel ghost curves when other channels are edited
            ghostCurveSamples.forEach { (ghostCh, samples) ->
                val ghostPath = Path()
                val count = samples.size
                for (i in 0 until count) {
                    val normX = i.toFloat() / (count - 1)
                    val px = normX * width
                    val py = (1f - samples[i]) * height
                    if (i == 0) ghostPath.moveTo(px, py) else ghostPath.lineTo(px, py)
                }
                drawPath(
                    path = ghostPath,
                    color = channelAccentColor(ghostCh).copy(alpha = 0.28f),
                    style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // 4. Active Monotonic Spline Curve + subtle tonal fill
            val curvePath = Path()
            val fillPath = Path()
            val count = activeSamples.size
            for (i in 0 until count) {
                val normX = i.toFloat() / (count - 1)
                val px = normX * width
                val py = (1f - activeSamples[i]) * height
                if (i == 0) {
                    curvePath.moveTo(px, py)
                    fillPath.moveTo(0f, height)
                    fillPath.lineTo(px, py)
                } else {
                    curvePath.lineTo(px, py)
                    fillPath.lineTo(px, py)
                }
            }
            fillPath.lineTo(width, height)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        curveColor.copy(alpha = 0.14f),
                        Color.Transparent
                    )
                )
            )

            drawPath(
                path = curvePath,
                color = curveColor,
                style = Stroke(width = 2.75.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // 5. Active Node Crosshair Guide when dragging/selected
            if (activePoint != null) {
                val cx = activePoint.x * width
                val cy = (1f - activePoint.y) * height
                val guideAlpha = if (draggedIndex != null) 0.50f else 0.28f
                val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                drawLine(
                    color = AccentCyan.copy(alpha = guideAlpha),
                    start = Offset(cx, 0f),
                    end = Offset(cx, height),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dash
                )
                drawLine(
                    color = AccentCyan.copy(alpha = guideAlpha),
                    start = Offset(0f, cy),
                    end = Offset(width, cy),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dash
                )
            }

            // 6. Control Point Nodes
            curve.points.forEachIndexed { index, pt ->
                val px = pt.x * width
                val py = (1f - pt.y) * height
                val isDragged = (index == draggedIndex)
                val isSelected = (index == activeNodeIdx)

                drawCircle(
                    color = if (isSelected) AccentCyan.copy(alpha = if (isDragged) 0.45f else 0.30f) else curveColor.copy(alpha = 0.22f),
                    radius = when {
                        isDragged -> 12.dp.toPx()
                        isSelected -> 10.dp.toPx()
                        else -> 7.5.dp.toPx()
                    },
                    center = Offset(px, py)
                )
                drawCircle(
                    color = if (isSelected) AccentCyan else curveColor,
                    radius = if (isSelected) 5.5.dp.toPx() else 4.8.dp.toPx(),
                    center = Offset(px, py)
                )
                drawCircle(
                    color = Color.White,
                    radius = 2.dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }

        // Live numeric In -> Out readout pill while dragging or selecting a node
        if (activePoint != null) {
            val inVal = (activePoint.x * 255f).roundToInt().coerceIn(0, 255)
            val outVal = (activePoint.y * 255f).roundToInt().coerceIn(0, 255)
            val delta = outVal - inVal
            val deltaText = when {
                delta > 0 -> "+$delta"
                delta < 0 -> "$delta"
                else -> "0"
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(StudioSurface.copy(alpha = 0.88f))
                    .border(0.75.dp, curveColor.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .testTag("curves_node_readout")
            ) {
                Text(
                    text = "$inVal → $outVal ($deltaText)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (draggedIndex != null) AccentCyan else curveColor
                )
            }
        } else if (!curve.isLinear()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(StudioSurface.copy(alpha = 0.72f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${curve.points.size} pts",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
            }
        }
    }
}

private fun hypotDist(dx: Float, dy: Float): Float = sqrt(dx * dx + dy * dy)
