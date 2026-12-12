package com.example.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.ColorGradePreset
import com.example.model.ColorGradeState
import com.example.model.ColorGradeTone
import com.example.model.ColorWheelValue
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ColorGradePanel(
    colorGrade: ColorGradeState,
    onSelectTone: (ColorGradeTone) -> Unit,
    onWheelChanged: (ColorWheelValue) -> Unit,
    onBalanceChanged: (Float) -> Unit,
    onResetWheel: () -> Unit,
    onResetAll: () -> Unit,
    modifier: Modifier = Modifier,
    lang: AppLanguage = AppLanguage.SYSTEM,
    hapticFeedback: Boolean = true,
    onIntensityChanged: (Float) -> Unit = {},
    onApplyPreset: ((ColorGradePreset) -> Unit)? = null,
    onEditFinished: () -> Unit = {}
) {
    val activeWheel = colorGrade.getActiveWheel()
    val haptics = LocalHapticFeedback.current
    var lastLumStep by remember(colorGrade.activeTone) { mutableIntStateOf(activeWheel.luminance.roundToInt()) }
    var lastBalStep by remember { mutableIntStateOf(colorGrade.balance.roundToInt()) }
    var lastMixStep by remember { mutableIntStateOf((colorGrade.intensity * 100f).roundToInt()) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .testTag("color_grade_panel")
    ) {
        val wheelSize = if (constraints.hasBoundedHeight) {
            (maxHeight - 130.dp).coerceIn(112.dp, 154.dp)
        } else {
            154.dp
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
        // Tone selector chips + Reset controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ColorGradeTone.values().forEach { tone ->
                    val isSelected = colorGrade.activeTone == tone
                    val wheel = colorGrade.getWheel(tone)
                    val chipBg by animateColorAsState(
                        targetValue = if (isSelected) AccentCyan else StudioCard,
                        animationSpec = tween(160),
                        label = "grade_tone_bg_${tone.name}"
                    )
                    val chipText by animateColorAsState(
                        targetValue = if (isSelected) Color.Black else TextPrimary,
                        animationSpec = tween(160),
                        label = "grade_tone_text_${tone.name}"
                    )
                    // Show colored swatch when chroma is set, or neutral indicator when only luminance is adjusted
                    val swatchColor = when {
                        wheel.saturation > 0.02f -> Color(
                            AndroidColor.HSVToColor(
                                floatArrayOf(wheel.hueDegrees, wheel.saturation.coerceIn(0.28f, 1f), 1f)
                            )
                        )
                        !wheel.isDefault -> if (isSelected) Color.Black.copy(alpha = 0.75f) else AccentCyan
                        else -> null
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(chipBg)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) AccentCyan else if (!wheel.isDefault) AccentCyan.copy(alpha = 0.45f) else StudioBorder,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .bounceClickable(pressedScale = 0.94f) { onSelectTone(tone) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("grade_tone_${tone.name.lowercase()}")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (swatchColor != null) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(1.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                            }
                            Text(
                                text = AppStrings.colorGradeToneLabel(tone, lang),
                                color = chipText,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!colorGrade.isDefault) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(StudioCard)
                            .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                            .bounceClickable(pressedScale = 0.92f) {
                                if (hapticFeedback) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onResetAll()
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("reset_all_grade_button")
                    ) {
                        Text(
                            text = AppStrings.resetAllGradeLabel(lang),
                            color = AccentAmber,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(StudioSurfaceVariant)
                        .border(
                            width = 1.dp,
                            color = if (!activeWheel.isDefault) AccentCyan.copy(alpha = 0.6f) else StudioBorder,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .bounceClickable(pressedScale = 0.92f) {
                            if (hapticFeedback) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onResetWheel()
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("reset_color_wheel_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = AppStrings.resetWheelLabel(lang),
                            tint = if (!activeWheel.isDefault) AccentCyan else TextSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = AppStrings.resetWheelLabel(lang),
                            color = if (!activeWheel.isDefault) TextPrimary else TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Interactive Color Wheel + Luma/Balance/Mix Sliders
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TonalColorWheel(
                colorGrade = colorGrade,
                onWheelChanged = onWheelChanged,
                onEditFinished = onEditFinished,
                hapticFeedback = hapticFeedback,
                modifier = Modifier
                    .size(wheelSize)
                    .testTag("color_grade_wheel_canvas")
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                GradeSliderRow(
                    label = AppStrings.sliderLuminance(lang),
                    valueText = "${if (activeWheel.luminance >= 0.5f) "+" else ""}${activeWheel.luminance.roundToInt()}",
                    value = activeWheel.luminance,
                    range = -100f..100f,
                    isModified = abs(activeWheel.luminance) >= 0.5f,
                    onValueChange = { v ->
                        val step = v.roundToInt()
                        if (hapticFeedback && step != lastLumStep) {
                            lastLumStep = step
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onWheelChanged(activeWheel.copy(luminance = v))
                    },
                    onReset = {
                        if (abs(activeWheel.luminance) >= 0.5f) {
                            onWheelChanged(activeWheel.copy(luminance = 0f))
                            onEditFinished()
                        }
                    },
                    onEditFinished = onEditFinished,
                    sliderTag = "slider_grade_luminance"
                )

                GradeSliderRow(
                    label = AppStrings.colorGradeBalance(lang),
                    valueText = "${if (colorGrade.balance >= 0.5f) "+" else ""}${colorGrade.balance.roundToInt()}",
                    value = colorGrade.balance,
                    range = -100f..100f,
                    isModified = abs(colorGrade.balance) >= 0.5f,
                    onValueChange = { v ->
                        val step = v.roundToInt()
                        if (hapticFeedback && step != lastBalStep) {
                            lastBalStep = step
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onBalanceChanged(v)
                    },
                    onReset = {
                        if (abs(colorGrade.balance) >= 0.5f) {
                            onBalanceChanged(0f)
                            onEditFinished()
                        }
                    },
                    onEditFinished = onEditFinished,
                    sliderTag = "slider_grade_balance"
                )

                GradeSliderRow(
                    label = AppStrings.colorGradeIntensity(lang),
                    valueText = "${(colorGrade.intensity * 100f).roundToInt()}%",
                    value = colorGrade.intensity * 100f,
                    range = 0f..100f,
                    isModified = abs(colorGrade.intensity - 1.0f) >= 0.005f,
                    onValueChange = { v ->
                        val step = v.roundToInt()
                        if (hapticFeedback && step != lastMixStep) {
                            lastMixStep = step
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onIntensityChanged((v / 100f).coerceIn(0f, 1f))
                    },
                    onReset = {
                        if (abs(colorGrade.intensity - 1.0f) >= 0.005f) {
                            onIntensityChanged(1.0f)
                            onEditFinished()
                        }
                    },
                    onEditFinished = onEditFinished,
                    sliderTag = "slider_grade_intensity"
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Quick 1-Tap Cinematic Grade Presets Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ColorGradePreset.values().forEach { preset ->
                val isActivePreset = preset.matches(colorGrade)
                val presetBg by animateColorAsState(
                    targetValue = if (isActivePreset) AccentCyan.copy(alpha = 0.16f) else StudioCard,
                    animationSpec = tween(150),
                    label = "grade_preset_bg_${preset.name}"
                )
                val presetBorder by animateColorAsState(
                    targetValue = if (isActivePreset) AccentCyan else StudioBorder,
                    animationSpec = tween(150),
                    label = "grade_preset_border_${preset.name}"
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(presetBg)
                        .border(1.dp, presetBorder, RoundedCornerShape(10.dp))
                        .bounceClickable(pressedScale = 0.94f) {
                            if (hapticFeedback) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            if (onApplyPreset != null) {
                                onApplyPreset(preset)
                            } else {
                                val next = preset.toColorGradeState(colorGrade.activeTone)
                                onWheelChanged(next.getActiveWheel())
                                onBalanceChanged(next.balance)
                                onIntensityChanged(next.intensity)
                                onEditFinished()
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("grade_preset_${preset.name.lowercase()}")
                ) {
                    Text(
                        text = AppStrings.colorGradePresetLabel(preset, lang),
                        fontSize = 11.sp,
                        fontWeight = if (isActivePreset) FontWeight.Bold else FontWeight.Medium,
                        color = if (isActivePreset) AccentCyan else TextPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = AppStrings.colorGradeWheelHint(lang),
            fontSize = 10.sp,
            color = TextSecondary,
            maxLines = 1
        )
        }
    }
}

@Composable
private fun GradeSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    isModified: Boolean,
    onValueChange: (Float) -> Unit,
    onReset: () -> Unit,
    onEditFinished: () -> Unit,
    sliderTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                color = if (isModified) TextPrimary else TextSecondary,
                fontWeight = if (isModified) FontWeight.Medium else FontWeight.Normal,
                maxLines = 1
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isModified) AccentCyan.copy(alpha = 0.14f) else Color.Transparent)
                    .clickable(enabled = isModified, onClick = onReset)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = valueText,
                    fontSize = 11.sp,
                    color = if (isModified) AccentCyan else TextSecondary,
                    fontWeight = if (isModified) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1
                )
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onEditFinished,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = AccentCyan,
                activeTrackColor = AccentCyan,
                inactiveTrackColor = StudioBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .testTag(sliderTag)
        )
    }
}

@Composable
private fun TonalColorWheel(
    colorGrade: ColorGradeState,
    onWheelChanged: (ColorWheelValue) -> Unit,
    onEditFinished: () -> Unit,
    hapticFeedback: Boolean,
    modifier: Modifier = Modifier
) {
    val wheelValue = colorGrade.getActiveWheel()
    val haptics = LocalHapticFeedback.current
    val hueColors = remember {
        listOf(
            Color(0xFFFF3B30), // 0° Red
            Color(0xFFFFCC00), // 60° Yellow
            Color(0xFF34C759), // 120° Green
            Color(0xFF00C7BE), // 180° Cyan
            Color(0xFF007AFF), // 240° Blue
            Color(0xFFFF2D55), // 300° Magenta
            Color(0xFFFF3B30)  // 360° Red
        )
    }

    val latestWheel by rememberUpdatedState(wheelValue)
    val latestOnWheelChanged by rememberUpdatedState(onWheelChanged)
    val latestOnEditFinished by rememberUpdatedState(onEditFinished)
    val latestHapticEnabled by rememberUpdatedState(hapticFeedback)
    var isDragging by remember { mutableStateOf(false) }
    var lastTapTimeMs by remember { mutableLongStateOf(0L) }
    var lastTapPos by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .pointerInput(colorGrade.activeTone) {
                val marginPx = 10.dp.toPx()
                val touchSlop = viewConfiguration.touchSlop
                val doubleTapWindowMs = 280L
                val doubleTapSlopPx = 28.dp.toPx()

                fun applyTouchPosition(pos: Offset, snapCenter: Boolean): Boolean {
                    val w = size.width.toFloat()
                    val h = size.height.toFloat()
                    val cx = w / 2f
                    val cy = h / 2f
                    val maxR = (min(w, h) / 2f) - marginPx
                    if (maxR <= 1f) return false
                    val dx = pos.x - cx
                    val dy = pos.y - cy
                    val dist = hypot(dx, dy)
                    val sat = (dist / maxR).coerceIn(0f, 1f)
                    if (snapCenter && sat < 0.045f) {
                        val wasColored = latestWheel.saturation > 0.005f
                        latestOnWheelChanged(latestWheel.copy(hueDegrees = 0f, saturation = 0f))
                        return wasColored
                    }
                    var angleDeg = atan2(dy, dx) * (180f / PI.toFloat())
                    if (angleDeg < 0f) angleDeg += 360f
                    latestOnWheelChanged(
                        latestWheel.copy(
                            hueDegrees = angleDeg,
                            saturation = sat
                        )
                    )
                    return false
                }

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    val startPos = down.position
                    val now = down.uptimeMillis
                    val isDoubleTapCandidate = (now - lastTapTimeMs) <= doubleTapWindowMs &&
                        hypot(startPos.x - lastTapPos.x, startPos.y - lastTapPos.y) <= doubleTapSlopPx

                    var movedBeyondSlop = false
                    var snappedToCenterOnce = false
                    isDragging = true

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                        if (change == null || !change.pressed) {
                            change?.consume()
                            break
                        }
                        val distMoved = hypot(change.position.x - startPos.x, change.position.y - startPos.y)
                        if (distMoved > touchSlop) {
                            movedBeyondSlop = true
                        }
                        if (movedBeyondSlop) {
                            change.consume()
                            val snapped = applyTouchPosition(change.position, snapCenter = true)
                            if (snapped && !snappedToCenterOnce && latestHapticEnabled) {
                                snappedToCenterOnce = true
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            } else if (!snapped) {
                                snappedToCenterOnce = false
                            }
                        }
                    }

                    isDragging = false
                    if (!movedBeyondSlop) {
                        if (isDoubleTapCandidate) {
                            lastTapTimeMs = 0L
                            latestOnWheelChanged(latestWheel.copy(hueDegrees = 0f, saturation = 0f))
                            if (latestHapticEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        } else {
                            lastTapTimeMs = now
                            lastTapPos = startPos
                            val snapped = applyTouchPosition(startPos, snapCenter = true)
                            if (snapped && latestHapticEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                    }
                    latestOnEditFinished()
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val marginPx = 10.dp.toPx()
            val radius = (min(size.width, size.height) / 2f) - marginPx
            val center = Offset(size.width / 2f, size.height / 2f)

            // Sweep rainbow hue wheel
            drawCircle(
                brush = Brush.sweepGradient(colors = hueColors, center = center),
                radius = radius,
                center = center
            )
            // Crisp desaturated neutral silver-white center fade (avoids muddy dark wash)
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFFE6EAF2).copy(alpha = 0.85f),
                        0.45f to Color(0xFF9EA6B8).copy(alpha = 0.35f),
                        0.85f to Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )

            // Subtle concentric saturation guide rings (33% & 66%) + crosshair axes
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                radius = radius * 0.33f,
                center = center,
                style = Stroke(width = 0.8.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                radius = radius * 0.66f,
                center = center,
                style = Stroke(width = 0.8.dp.toPx())
            )
            drawLine(
                color = Color.White.copy(alpha = 0.14f),
                start = Offset(center.x - radius, center.y),
                end = Offset(center.x + radius, center.y),
                strokeWidth = 0.8.dp.toPx()
            )
            drawLine(
                color = Color.White.copy(alpha = 0.14f),
                start = Offset(center.x, center.y - radius),
                end = Offset(center.x, center.y + radius),
                strokeWidth = 0.8.dp.toPx()
            )

            // Outer rim & center dot
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = radius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.65f),
                radius = 2.5.dp.toPx(),
                center = center
            )

            // Ghost micro-dots for inactive tonal wheels so multi-tone harmony is visible at a glance
            ColorGradeTone.values().forEach { tone ->
                if (tone != colorGrade.activeTone) {
                    val other = colorGrade.getWheel(tone)
                    if (other.saturation > 0.02f) {
                        val otherRad = other.hueDegrees * (PI.toFloat() / 180f)
                        val otherR = other.saturation.coerceIn(0f, 1f) * radius
                        val otherPos = Offset(
                            x = center.x + cos(otherRad) * otherR,
                            y = center.y + sin(otherRad) * otherR
                        )
                        val otherColor = Color(
                            AndroidColor.HSVToColor(floatArrayOf(other.hueDegrees, other.saturation, 1f))
                        )
                        drawCircle(
                            color = otherColor.copy(alpha = 0.72f),
                            radius = 3.5.dp.toPx(),
                            center = otherPos
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.65f),
                            radius = 3.5.dp.toPx(),
                            center = otherPos,
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
            }

            // Active handle puck
            val rad = wheelValue.hueDegrees * (PI.toFloat() / 180f)
            val puckR = wheelValue.saturation.coerceIn(0f, 1f) * radius
            val puckCenter = Offset(
                x = center.x + cos(rad) * puckR,
                y = center.y + sin(rad) * puckR
            )
            val puckColor = if (wheelValue.saturation > 0.02f) {
                Color(AndroidColor.HSVToColor(floatArrayOf(wheelValue.hueDegrees, wheelValue.saturation, 1f)))
            } else {
                Color.White
            }

            if (puckR > 2f) {
                drawLine(
                    color = Color.White.copy(alpha = 0.6f),
                    start = center,
                    end = puckCenter,
                    strokeWidth = 1.5.dp.toPx()
                )
            }
            if (isDragging) {
                drawCircle(
                    color = AccentCyan.copy(alpha = 0.25f),
                    radius = 13.dp.toPx(),
                    center = puckCenter
                )
            }
            drawCircle(
                color = Color.Black.copy(alpha = 0.5f),
                radius = 9.5.dp.toPx(),
                center = puckCenter
            )
            drawCircle(
                color = puckColor,
                radius = 7.5.dp.toPx(),
                center = puckCenter
            )
            drawCircle(
                color = Color.White,
                radius = 7.5.dp.toPx(),
                center = puckCenter,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        // Live Hue° • Sat% readout pill while dragging or tinted
        if (isDragging || wheelValue.saturation > 0.02f) {
            val deg = ((wheelValue.hueDegrees.roundToInt() % 360) + 360) % 360
            val satPct = (wheelValue.saturation * 100f).roundToInt()
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .clip(RoundedCornerShape(6.dp))
                    .background(StudioSurface.copy(alpha = 0.88f))
                    .border(1.dp, StudioBorder.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 1.5.dp)
                    .testTag("grade_wheel_readout")
            ) {
                Text(
                    text = "${deg}° • ${satPct}%",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AccentCyan,
                    maxLines = 1
                )
            }
        }
    }
}
