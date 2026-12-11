package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Exposure
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.CameraAspectRatio
import com.example.model.CameraFocusPoint
import com.example.model.CameraGridMode
import com.example.model.CameraStudioUtils
import com.example.model.CameraTimerMode
import com.example.model.StampPosition
import com.example.model.StudioStampState
import com.example.model.StudioStampStyle
import com.example.processing.StampRenderer
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.TextDisabled
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Animated letterboxing matte mask and corner viewfinder brackets matching [aspectRatio].
 */
@Composable
fun CameraAspectRatioMask(
    aspectRatio: CameraAspectRatio,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val maxW = with(density) { maxWidth.toPx() }
        val maxH = with(density) { maxHeight.toPx() }

        val targetRatio = aspectRatio.targetWidthToHeight(
            width = maxW.roundToInt().coerceAtLeast(1),
            height = maxH.roundToInt().coerceAtLeast(1)
        )

        val (targetBarH, targetBarW) = if (targetRatio == null || maxW <= 0f || maxH <= 0f) {
            0.dp to 0.dp
        } else {
            val containerRatio = maxW / maxH
            if (containerRatio < targetRatio) {
                // Container is taller than desired aspect ratio -> letterbox top & bottom
                val activeH = maxW / targetRatio
                val barPx = ((maxH - activeH) / 2f).coerceAtLeast(0f)
                with(density) { barPx.toDp() } to 0.dp
            } else {
                // Container is wider than desired aspect ratio -> pillarbox left & right
                val activeW = maxH * targetRatio
                val barPx = ((maxW - activeW) / 2f).coerceAtLeast(0f)
                0.dp to with(density) { barPx.toDp() }
            }
        }

        val animatedBarH by animateDpAsState(
            targetValue = targetBarH,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "camera_mask_bar_h"
        )
        val animatedBarW by animateDpAsState(
            targetValue = targetBarW,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "camera_mask_bar_w"
        )

        val matteColor = Color.Black.copy(alpha = 0.72f)
        if (animatedBarH > 0.5.dp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(animatedBarH)
                    .align(Alignment.TopCenter)
                    .background(matteColor)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(animatedBarH)
                    .align(Alignment.BottomCenter)
                    .background(matteColor)
            )
        }
        if (animatedBarW > 0.5.dp) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(animatedBarW)
                    .align(Alignment.CenterStart)
                    .background(matteColor)
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(animatedBarW)
                    .align(Alignment.CenterEnd)
                    .background(matteColor)
            )
        }

        if (aspectRatio != CameraAspectRatio.FULL) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = animatedBarW, vertical = animatedBarH)
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.35f)
                    )
            )
        }
    }
}

/**
 * Composition guides (3x3 Rule of Thirds, Golden Ratio, or Center Level Crosshair) fitted to the
 * active [aspectRatio] frame.
 */
@Composable
fun CameraGridOverlay(
    gridMode: CameraGridMode,
    aspectRatio: CameraAspectRatio,
    modifier: Modifier = Modifier
) {
    if (gridMode == CameraGridMode.OFF) return

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("camera_grid_overlay")
    ) {
        val targetRatio = aspectRatio.targetWidthToHeight(
            width = size.width.roundToInt().coerceAtLeast(1),
            height = size.height.roundToInt().coerceAtLeast(1)
        )
        val (left, top, frameW, frameH) = if (targetRatio == null || size.width <= 0f || size.height <= 0f) {
            listOf(0f, 0f, size.width, size.height)
        } else {
            val containerRatio = size.width / size.height
            if (containerRatio < targetRatio) {
                val activeH = size.width / targetRatio
                val barY = ((size.height - activeH) / 2f).coerceAtLeast(0f)
                listOf(0f, barY, size.width, activeH)
            } else {
                val activeW = size.height * targetRatio
                val barX = ((size.width - activeW) / 2f).coerceAtLeast(0f)
                listOf(barX, 0f, activeW, size.height)
            }
        }
        val right = left + frameW
        val bottom = top + frameH
        val lineColor = Color.White.copy(alpha = 0.34f)
        val strokePx = 1.dp.toPx()

        when (gridMode) {
            CameraGridMode.OFF -> Unit
            CameraGridMode.RULE_OF_THIRDS -> {
                val xs = listOf(left + frameW / 3f, left + frameW * 2f / 3f)
                val ys = listOf(top + frameH / 3f, top + frameH * 2f / 3f)
                xs.forEach { x ->
                    drawLine(lineColor, Offset(x, top), Offset(x, bottom), strokeWidth = strokePx)
                }
                ys.forEach { y ->
                    drawLine(lineColor, Offset(left, y), Offset(right, y), strokeWidth = strokePx)
                }
            }

            CameraGridMode.GOLDEN_RATIO -> {
                val xs = listOf(left + frameW * 0.382f, left + frameW * 0.618f)
                val ys = listOf(top + frameH * 0.382f, top + frameH * 0.618f)
                xs.forEach { x ->
                    drawLine(
                        AccentAmber.copy(alpha = 0.42f),
                        Offset(x, top),
                        Offset(x, bottom),
                        strokeWidth = strokePx
                    )
                }
                ys.forEach { y ->
                    drawLine(
                        AccentAmber.copy(alpha = 0.42f),
                        Offset(left, y),
                        Offset(right, y),
                        strokeWidth = strokePx
                    )
                }
            }

            CameraGridMode.CROSSHAIR -> {
                val cx = left + frameW / 2f
                val cy = top + frameH / 2f
                val arm = 26.dp.toPx()
                val levelTick = 54.dp.toPx()
                drawLine(
                    AccentCyan.copy(alpha = 0.72f),
                    Offset(cx - levelTick, cy),
                    Offset(cx + levelTick, cy),
                    strokeWidth = 1.4.dp.toPx()
                )
                drawLine(
                    AccentCyan.copy(alpha = 0.72f),
                    Offset(cx, cy - arm),
                    Offset(cx, cy + arm),
                    strokeWidth = 1.4.dp.toPx()
                )
                drawCircle(
                    color = AccentCyan.copy(alpha = 0.78f),
                    radius = 12.dp.toPx(),
                    center = Offset(cx, cy),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.4.dp.toPx())
                )
            }
        }
    }
}

/**
 * Animated focus & exposure metering reticle positioned at the tapped viewfinder coordinates.
 */
@Composable
fun FocusReticleOverlay(
    focusPoint: CameraFocusPoint?,
    modifier: Modifier = Modifier
) {
    if (focusPoint == null) return

    val scaleAnim = remember { Animatable(1.38f) }
    LaunchedEffect(focusPoint.timestampMs) {
        scaleAnim.snapTo(1.38f)
        scaleAnim.animateTo(
            targetValue = 1.0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    val ringColor by animateColorAsState(
        targetValue = if (focusPoint.locked) AccentAmber else AccentCyan,
        animationSpec = tween(180),
        label = "focus_reticle_color"
    )

    val density = LocalDensity.current
    val reticleSize = 72.dp
    val reticlePx = with(density) { reticleSize.toPx() }
    val halfSizePx = reticlePx / 2f

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val maxW = with(density) { maxWidth.toPx() }
        val maxH = with(density) { maxHeight.toPx() }
        val clampedX = (focusPoint.x - halfSizePx).coerceIn(0f, (maxW - reticlePx).coerceAtLeast(0f))
        val clampedY = (focusPoint.y - halfSizePx).coerceIn(0f, (maxH - reticlePx).coerceAtLeast(0f))

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = clampedX.roundToInt(),
                        y = clampedY.roundToInt()
                    )
                }
                .size(reticleSize)
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                }
                .testTag("camera_focus_reticle"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 2.dp.toPx()
                val corner = 14.dp.toPx()
                val w = size.width
                val h = size.height

                // Outer corner brackets
                drawLine(ringColor, Offset(0f, 0f), Offset(corner, 0f), stroke)
                drawLine(ringColor, Offset(0f, 0f), Offset(0f, corner), stroke)
                drawLine(ringColor, Offset(w, 0f), Offset(w - corner, 0f), stroke)
                drawLine(ringColor, Offset(w, 0f), Offset(w, corner), stroke)
                drawLine(ringColor, Offset(0f, h), Offset(corner, h), stroke)
                drawLine(ringColor, Offset(0f, h), Offset(0f, h - corner), stroke)
                drawLine(ringColor, Offset(w, h), Offset(w - corner, h), stroke)
                drawLine(ringColor, Offset(w, h), Offset(w, h - corner), stroke)

                // Inner metering dot
                drawCircle(
                    color = ringColor.copy(alpha = 0.88f),
                    radius = 3.dp.toPx(),
                    center = Offset(w / 2f, h / 2f)
                )
            }
        }
    }
}

/**
 * Full-screen countdown overlay with frosted dial and tap-to-cancel behavior.
 */
@Composable
fun CameraCountdownOverlay(
    secondsRemaining: Int,
    lang: AppLanguage,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .clickable(onClick = onCancel)
            .testTag("camera_countdown_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(128.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC12151E))
                    .border(2.dp, AccentCyan, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = secondsRemaining,
                    transitionSpec = {
                        (scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn()) togetherWith
                            (scaleOut() + fadeOut())
                    },
                    label = "camera_countdown_digit"
                ) { sec ->
                    Text(
                        text = sec.toString(),
                        color = Color.White,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.72f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = AccentAmber,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = AppStrings.cameraTimerCancelHint(lang),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * Compact zoom pill bar supporting hardware-clamped presets plus live pinch readout.
 */
@Composable
fun CameraZoomPillBar(
    zoomRatio: Float,
    presets: List<Float>,
    onSelectZoom: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    if (presets.isEmpty()) return

    val closestPreset = remember(zoomRatio, presets) {
        presets.minByOrNull { abs(it - zoomRatio) }
    }
    val showLiveCustomPill = closestPreset != null && abs(closestPreset - zoomRatio) > 0.16f

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Color.Black.copy(alpha = 0.58f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag("camera_zoom_bar"),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        presets.forEach { preset ->
            val label = CameraStudioUtils.formatZoomLabel(preset)
            val isSelected = !showLiveCustomPill && closestPreset == preset
            Box(
                modifier = Modifier
                    .heightIn(min = 34.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) AccentCyan else Color.Transparent)
                    .clickable { onSelectZoom(preset) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .semantics(mergeDescendants = true) {}
                    .testTag("camera_zoom_pill_$label"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (isSelected) Color.Black else Color.White,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        if (showLiveCustomPill) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(AccentAmber)
                    .padding(horizontal = 9.dp, vertical = 5.dp)
                    .testTag("camera_zoom_live_pill"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = CameraStudioUtils.formatZoomLabel(zoomRatio),
                    color = Color.Black,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * Expandable Pro Camera Control Drawer for Aspect Ratio, Timer, Grid, EV Exposure,
 * Mirror Selfie, and Quick Review toggle.
 */
@Composable
fun CameraProControlDrawer(
    visible: Boolean,
    aspectRatio: CameraAspectRatio,
    timerMode: CameraTimerMode,
    gridMode: CameraGridMode,
    exposureSupported: Boolean,
    exposureIndex: Int,
    exposureMin: Int,
    exposureMax: Int,
    exposureStep: Float,
    mirrorFrontCamera: Boolean,
    quickReviewEnabled: Boolean,
    lang: AppLanguage,
    onSelectAspectRatio: (CameraAspectRatio) -> Unit,
    onSelectTimerMode: (CameraTimerMode) -> Unit,
    onSelectGridMode: (CameraGridMode) -> Unit,
    onExposureChange: (Int) -> Unit,
    onToggleMirrorFront: () -> Unit,
    onToggleQuickReview: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.96f, animationSpec = tween(180)),
        exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.96f, animationSpec = tween(140)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xDF10131C))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
                .testTag("camera_pro_drawer"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Aspect Ratio row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AspectRatio,
                        contentDescription = null,
                        tint = AccentCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.cameraRatioTitle(lang),
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CameraAspectRatio.values().forEach { ratio ->
                        val selected = ratio == aspectRatio
                        ProOptionChip(
                            label = AppStrings.cameraRatioLabel(ratio, lang),
                            selected = selected,
                            accent = AccentCyan,
                            onClick = { onSelectAspectRatio(ratio) },
                            modifier = Modifier.testTag("camera_ratio_${ratio.name.lowercase()}")
                        )
                    }
                }
            }

            // Timer row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = AccentAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.cameraTimerTitle(lang),
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CameraTimerMode.values().forEach { mode ->
                        val selected = mode == timerMode
                        ProOptionChip(
                            label = AppStrings.cameraTimerLabel(mode, lang),
                            selected = selected,
                            accent = AccentAmber,
                            onClick = { onSelectTimerMode(mode) },
                            modifier = Modifier.testTag("camera_timer_${mode.name.lowercase()}")
                        )
                    }
                }
            }

            // Grid row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.GridOn,
                        contentDescription = null,
                        tint = AccentPurple,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.cameraGridTitle(lang),
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CameraGridMode.values().forEach { mode ->
                        val selected = mode == gridMode
                        ProOptionChip(
                            label = AppStrings.cameraGridLabel(mode, lang),
                            selected = selected,
                            accent = AccentPurple,
                            onClick = { onSelectGridMode(mode) },
                            modifier = Modifier.testTag("camera_grid_${mode.name.lowercase()}")
                        )
                    }
                }
            }

            // Exposure EV compensation slider (hardware supported)
            if (exposureSupported && exposureMax > exposureMin) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Exposure,
                                contentDescription = null,
                                tint = AccentAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.cameraExposureLabel(lang),
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = CameraStudioUtils.formatExposureEv(exposureIndex, exposureStep),
                                color = if (exposureIndex != 0) AccentAmber else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (exposureIndex != 0) {
                                Text(
                                    text = AppStrings.resetCrop(lang),
                                    color = AccentCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onExposureChange(0) }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .testTag("camera_ev_reset")
                                )
                            }
                        }
                    }

                    Slider(
                        value = exposureIndex.toFloat(),
                        onValueChange = { onExposureChange(it.roundToInt().coerceIn(exposureMin, exposureMax)) },
                        valueRange = exposureMin.toFloat()..exposureMax.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = AccentAmber,
                            activeTrackColor = AccentAmber,
                            inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .testTag("camera_ev_slider")
                    )
                }
            }

            // Mirror Selfie & Quick Review Toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProToggleChip(
                    icon = Icons.Default.Flip,
                    label = AppStrings.cameraMirrorSelfieLabel(lang),
                    checked = mirrorFrontCamera,
                    accent = AccentCyan,
                    onClick = onToggleMirrorFront,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("camera_mirror_toggle")
                )

                ProToggleChip(
                    icon = Icons.Default.Visibility,
                    label = AppStrings.cameraQuickReviewLabel(lang),
                    checked = quickReviewEnabled,
                    accent = AccentPurple,
                    onClick = onToggleQuickReview,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("camera_review_toggle")
                )
            }
        }
    }
}

@Composable
private fun ProOptionChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 32.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accent else Color.White.copy(alpha = 0.08f))
            .border(
                width = 1.dp,
                color = if (selected) accent else Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .semantics(mergeDescendants = true) {},
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.Black else Color.White,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun ProToggleChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    checked: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(if (checked) accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f))
            .border(
                width = 1.dp,
                color = if (checked) accent.copy(alpha = 0.72f) else StudioBorder,
                shape = RoundedCornerShape(11.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) accent else TextSecondary,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = if (checked) TextPrimary else TextSecondary,
            fontSize = 11.sp,
            fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Live transparent vector "Shot On" stamp preview rendered by [StampRenderer] and aligned
 * cleanly inside the active [aspectRatio] viewfinder frame.
 */
@Composable
fun CameraShotOnStampOverlay(
    stamp: StudioStampState,
    aspectRatio: CameraAspectRatio,
    modifier: Modifier = Modifier
) {
    if (!stamp.hasVisibleEffect) return

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("camera_shot_on_overlay"),
        contentAlignment = Alignment.Center
    ) {
        val density = LocalDensity.current
        val maxW = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val maxH = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val targetRatio = aspectRatio.targetWidthToHeight(
            width = maxW.roundToInt().coerceAtLeast(1),
            height = maxH.roundToInt().coerceAtLeast(1)
        )

        val (frameW, frameH) = if (targetRatio == null) {
            maxW to maxH
        } else {
            val containerRatio = maxW / maxH
            if (containerRatio < targetRatio) {
                maxW to (maxW / targetRatio)
            } else {
                (maxH * targetRatio) to maxH
            }
        }

        val scaleFactor = 720f / maxOf(frameW, frameH).coerceAtLeast(1f)
        val ovW = (frameW * scaleFactor).roundToInt().coerceIn(160, 960)
        val ovH = (frameH * scaleFactor).roundToInt().coerceIn(160, 960)

        val overlayBitmap = remember(stamp, ovW, ovH) {
            StampRenderer.createStampOverlayBitmap(
                width = ovW,
                height = ovH,
                stamp = stamp
            )
        }

        if (overlayBitmap != null && !overlayBitmap.isRecycled) {
            val frameWidthDp = with(density) { frameW.toDp() }
            val frameHeightDp = with(density) { frameH.toDp() }
            Image(
                bitmap = overlayBitmap.asImageBitmap(),
                contentDescription = stamp.resolvedStampLabel(),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(width = frameWidthDp, height = frameHeightDp)
            )
        }
    }
}

/**
 * Minimal drawer for toggling "Shot On <Device Name> + Date" Camera Stamps inside the viewfinder.
 */
@Composable
fun CameraShotOnStampDrawer(
    visible: Boolean,
    stamp: StudioStampState,
    lang: AppLanguage,
    onStampChange: (StudioStampState) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val deviceLabel = remember(context) { StudioStampState.deviceShotOnLabel(context) }
    val effectiveLabel = remember(stamp.label, deviceLabel) {
        StudioStampState.resolveCameraStampLabel(stamp.label, context)
    }
    val cornerPositions = remember {
        listOf(
            StampPosition.BOTTOM_LEFT,
            StampPosition.BOTTOM_RIGHT,
            StampPosition.TOP_LEFT,
            StampPosition.TOP_RIGHT
        )
    }
    val enabled = stamp.hasVisibleEffect
    val previewText = remember(stamp.label, effectiveLabel, stamp.includeDate) {
        StudioStampState(
            style = StudioStampStyle.EXIF_BADGE,
            label = if (stamp.label.isBlank()) StudioStampState.DEFAULT_STAMP_LABEL else effectiveLabel,
            includeDate = stamp.includeDate
        ).resolvedStampLabel()
    }
    val preserveLabel = stamp.label.takeIf { it.isNotBlank() }?.let {
        StudioStampState.resolveCameraStampLabel(it, context)
    } ?: effectiveLabel

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.96f, animationSpec = tween(180)),
        exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.96f, animationSpec = tween(140)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xE310131C))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
                .testTag("camera_stamp_drawer"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Row 1: Title + On/Off Pill + Date Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = if (enabled) AccentCyan else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.cameraShotOnTitle(lang),
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Date toggle chip
                    Row(
                        modifier = Modifier
                            .heightIn(min = 32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (stamp.includeDate) AccentAmber.copy(alpha = 0.22f)
                                else Color.White.copy(alpha = 0.08f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (stamp.includeDate) AccentAmber else Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                onStampChange(
                                    stamp.copy(
                                        style = StudioStampStyle.EXIF_BADGE,
                                        label = preserveLabel,
                                        includeDate = !stamp.includeDate
                                    )
                                )
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .semantics(mergeDescendants = true) {}
                            .testTag("camera_stamp_date_toggle"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = if (stamp.includeDate) AccentAmber else TextSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = AppStrings.stampDateLabel(lang),
                            color = if (stamp.includeDate) AccentAmber else TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // On / Off toggle chip
                    ProOptionChip(
                        label = AppStrings.cameraShotOnStateLabel(enabled, lang),
                        selected = enabled,
                        accent = AccentCyan,
                        onClick = {
                            val nextStyle = if (enabled) StudioStampStyle.NONE else StudioStampStyle.EXIF_BADGE
                            onStampChange(
                                stamp.copy(
                                    style = nextStyle,
                                    label = preserveLabel
                                )
                            )
                        },
                        modifier = Modifier.testTag("camera_stamp_enable_toggle")
                    )
                }
            }

            // Row 2: Live Device + Date Stamp Badge Preview & Corner Position Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.38f))
                        .border(
                            width = 1.dp,
                            color = if (enabled) AccentCyan.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = previewText,
                        color = if (enabled) AccentCyan else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("camera_stamp_preview_text")
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    cornerPositions.forEach { pos ->
                        ProOptionChip(
                            label = pos.shortCode,
                            selected = stamp.position == pos,
                            accent = AccentAmber,
                            onClick = {
                                onStampChange(
                                    stamp.copy(
                                        style = StudioStampStyle.EXIF_BADGE,
                                        label = preserveLabel,
                                        position = pos
                                    )
                                )
                            },
                            modifier = Modifier.testTag("camera_stamp_pos_${pos.shortCode.lowercase()}")
                        )
                    }
                }
            }

            // Row 3: Custom Shot-On Label Input + 1-Tap Device Name Shortcut
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = stamp.label,
                    onValueChange = { raw ->
                        val clipped = raw.take(32)
                        onStampChange(
                            stamp.copy(
                                style = if (clipped.isNotBlank()) StudioStampStyle.EXIF_BADGE else stamp.style,
                                label = clipped
                            )
                        )
                    },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = AppStrings.cameraShotOnHint(lang),
                            color = TextDisabled,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    trailingIcon = {
                        if (stamp.label.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    onStampChange(stamp.copy(label = ""))
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = AppStrings.clear(lang),
                                    tint = TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentCyan,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = Color.Black.copy(alpha = 0.32f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.24f)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .testTag("camera_stamp_label_input")
                )

                val isDeviceSelected = stamp.label.equals(deviceLabel, ignoreCase = true)
                Row(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isDeviceSelected) AccentCyan.copy(alpha = 0.20f)
                            else Color.White.copy(alpha = 0.08f)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isDeviceSelected) AccentCyan else Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            focusManager.clearFocus()
                            onStampChange(
                                stamp.copy(
                                    style = StudioStampStyle.EXIF_BADGE,
                                    label = deviceLabel
                                )
                            )
                        }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .semantics(mergeDescendants = true) {}
                        .testTag("camera_stamp_device_chip"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PhoneAndroid,
                        contentDescription = null,
                        tint = if (isDeviceSelected) AccentCyan else TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = AppStrings.stampDeviceChip(lang),
                        color = if (isDeviceSelected) AccentCyan else TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = if (isDeviceSelected) FontWeight.Bold else FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/**
 * Optional post-capture Quick Review sheet allowing users to inspect the captured frame, filter,
 * and active Shot-On Stamp before transferring to Photo Editor or retaking.
 */
@Composable
fun CameraQuickReviewOverlay(
    bitmap: Bitmap,
    colorFilter: ColorFilter?,
    aspectRatio: CameraAspectRatio,
    stamp: StudioStampState = StudioStampState(),
    lang: AppLanguage,
    onRetake: () -> Unit,
    onUsePhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stampOverlay = remember(bitmap.width, bitmap.height, stamp) {
        if (!stamp.hasVisibleEffect || bitmap.width <= 1 || bitmap.height <= 1) {
            null
        } else {
            val scale = 720f / maxOf(bitmap.width, bitmap.height).coerceAtLeast(1)
            val w = (bitmap.width * scale).roundToInt().coerceIn(160, 960)
            val h = (bitmap.height * scale).roundToInt().coerceIn(160, 960)
            StampRenderer.createStampOverlayBitmap(w, h, stamp)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("camera_quick_review")
    ) {
        val isLandscape = maxWidth > maxHeight
        val stampNote = if (stamp.hasVisibleEffect) " • ${stamp.style.label}" else ""
        val badgeText = "${AppStrings.cameraRatioLabel(aspectRatio, lang)} • ${bitmap.width}×${bitmap.height}$stampNote"

        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = AppStrings.cameraQuickReviewLabel(lang),
                        contentScale = ContentScale.Fit,
                        colorFilter = colorFilter,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (stampOverlay != null && !stampOverlay.isRecycled) {
                        Image(
                            bitmap = stampOverlay.asImageBitmap(),
                            contentDescription = stamp.resolvedStampLabel(),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .width(204.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xE60B0D13))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xCC12151E))
                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onUsePhoto,
                            colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("camera_use_photo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.cameraReviewUsePhoto(lang),
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        OutlinedButton(
                            onClick = onRetake,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("camera_retake_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.cameraReviewRetake(lang),
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Bottom))
                    .padding(top = 56.dp, bottom = 92.dp, start = 12.dp, end = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = AppStrings.cameraQuickReviewLabel(lang),
                    contentScale = ContentScale.Fit,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize()
                )
                if (stampOverlay != null && !stampOverlay.isRecycled) {
                    Image(
                        bitmap = stampOverlay.asImageBitmap(),
                        contentDescription = stamp.resolvedStampLabel(),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Top info pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xCC12151E))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Bottom actions: Retake & Edit Photo
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color(0xE60B0D13))
                    .windowInsetsPadding(
                        WindowInsets.navigationBars
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onRetake,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("camera_retake_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.cameraReviewRetake(lang),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }

                Button(
                    onClick = onUsePhoto,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("camera_use_photo_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.cameraReviewUsePhoto(lang),
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
