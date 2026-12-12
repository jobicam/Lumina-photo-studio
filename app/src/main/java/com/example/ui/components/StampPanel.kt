package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterFrames
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.FrameStyle
import com.example.model.StampInkColor
import com.example.model.StampPosition
import com.example.model.StampPreset
import com.example.model.StudioStampState
import com.example.model.StudioStampStyle
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.TextDisabled
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun StampPanel(
    stamp: StudioStampState,
    activeFrame: FrameStyle = FrameStyle.NONE,
    watermark: com.example.model.WatermarkState = com.example.model.WatermarkState(),
    onSelectStyle: (StudioStampStyle) -> Unit,
    onLabelChanged: (String) -> Unit,
    onSelectPosition: (StampPosition) -> Unit,
    onSelectColor: (StampInkColor) -> Unit,
    onOpacityChanged: (Float) -> Unit,
    onSizeChanged: (Float) -> Unit,
    onRotationChanged: (Float) -> Unit,
    onToggleDate: () -> Unit,
    onToggleFrameMargin: () -> Unit,
    onSelectFrame: (FrameStyle) -> Unit = {},
    onApplyPreset: (StampPreset) -> Unit,
    onReset: () -> Unit,
    onToggleWatermark: (Boolean) -> Unit = {},
    onUpdateWatermark: (Boolean, (com.example.model.WatermarkState) -> com.example.model.WatermarkState) -> Unit = { _, _ -> },
    onEditFinished: () -> Unit = {},
    lang: AppLanguage = AppLanguage.SYSTEM,
    hapticFeedback: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val haptics = LocalHapticFeedback.current
    val deviceLabel = remember(context) { StudioStampState.deviceShotOnLabel(context) }
    val enabled = stamp.hasVisibleEffect

    var showWatermarkTab by remember { mutableStateOf(false) }
    var showFineTune by remember { mutableStateOf(false) }
    var lastOpacityStep by remember { mutableIntStateOf((stamp.opacity * 20).roundToInt()) }
    var lastSizeStep by remember { mutableIntStateOf((stamp.sizeScale * 10).roundToInt()) }
    var lastTiltStep by remember { mutableIntStateOf(stamp.rotationDegrees.roundToInt()) }

    val cornerPositions = remember {
        listOf(
            StampPosition.BOTTOM_LEFT,
            StampPosition.BOTTOM_RIGHT,
            StampPosition.TOP_LEFT,
            StampPosition.TOP_RIGHT
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("stamp_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Segmented Switcher: Studio Stamps vs Custom Watermark
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(StudioCard)
                .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (!showWatermarkTab) AccentCyan else Color.Transparent)
                    .bounceClickable(pressedScale = 0.96f) { showWatermarkTab = false }
                    .padding(vertical = 5.dp)
                    .testTag("stamp_mode_stamps"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = AppStrings.stampTabStamps(lang),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (!showWatermarkTab) Color.Black else TextSecondary,
                    maxLines = 1
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (showWatermarkTab) AccentCyan else Color.Transparent)
                    .bounceClickable(pressedScale = 0.96f) { showWatermarkTab = true }
                    .padding(vertical = 5.dp)
                    .testTag("stamp_mode_watermark"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (watermark.hasVisibleEffect) "${AppStrings.stampTabWatermark(lang)} •" else AppStrings.stampTabWatermark(lang),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (showWatermarkTab) Color.Black else if (watermark.hasVisibleEffect) AccentCyan else TextSecondary,
                    maxLines = 1
                )
            }
        }

        if (showWatermarkTab) {
            WatermarkControls(
                watermark = watermark,
                lang = lang,
                hapticFeedback = hapticFeedback,
                onToggleEnabled = onToggleWatermark,
                onUpdateWatermark = onUpdateWatermark,
                onEditFinished = onEditFinished
            )
        } else {
        // 1. Clean Header Row: Stamp Title / Live Preview + +Date + In Frame (if active) + On/Off Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = if (enabled) AccentCyan else TextSecondary,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = AppStrings.stampsSectionLabel(lang),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1
                    )
                    if (enabled) {
                        Text(
                            text = stamp.resolvedStampLabel(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AccentCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("stamp_live_preview_pill")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (activeFrame != FrameStyle.NONE) {
                    val isMargin = stamp.placeInFrameMargin
                    StampActionChip(
                        icon = Icons.Default.FilterFrames,
                        label = AppStrings.frameMarginCaptionLabel(lang),
                        selected = isMargin,
                        accent = AccentAmber,
                        onClick = onToggleFrameMargin,
                        modifier = Modifier.testTag("stamp_frame_margin_toggle")
                    )
                }

                StampActionChip(
                    icon = Icons.Default.CalendarToday,
                    label = AppStrings.stampDateLabel(lang),
                    selected = stamp.includeDate && enabled,
                    accent = AccentAmber,
                    onClick = onToggleDate,
                    modifier = Modifier.testTag("stamp_date_toggle")
                )

                val onOffBg by animateColorAsState(
                    targetValue = if (enabled) AccentCyan else StudioCard,
                    animationSpec = tween(160),
                    label = "stamp_on_off_bg"
                )
                Box(
                    modifier = Modifier
                        .heightIn(min = 34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(onOffBg)
                        .border(
                            width = 1.dp,
                            color = if (enabled) AccentCyan else StudioBorder,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .bounceClickable(pressedScale = 0.93f) {
                            if (enabled) {
                                onReset()
                            } else {
                                onSelectStyle(StudioStampStyle.EXIF_BADGE)
                            }
                        }
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                        .semantics(mergeDescendants = true) {}
                        .testTag("stamp_reset_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = AppStrings.cameraShotOnStateLabel(enabled, lang),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (enabled) Color.Black else TextSecondary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // 2. Clean Single-Row Style Selector (Off, Camera Tag, 35mm Code, Studio Seal, Edition Box, Verified)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            StudioStampStyle.values().forEach { style ->
                val isSelected = stamp.style == style
                val chipBg by animateColorAsState(
                    targetValue = if (isSelected) AccentCyan else StudioCard,
                    animationSpec = tween(150),
                    label = "stamp_style_chip_${style.name}"
                )
                Box(
                    modifier = Modifier
                        .heightIn(min = 34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(chipBg)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) AccentCyan else StudioBorder,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .bounceClickable(pressedScale = 0.94f) { onSelectStyle(style) }
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                        .testTag("stamp_style_${style.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = AppStrings.stampStyleLabel(style, lang),
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.Black else TextPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // 3. Clean Text Input + 1-Tap "Device" Shot-On Shortcut
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = stamp.label,
                onValueChange = onLabelChanged,
                singleLine = true,
                placeholder = {
                    Text(
                        text = AppStrings.stampTextHint(lang),
                        color = TextDisabled,
                        fontSize = 12.sp
                    )
                },
                trailingIcon = {
                    if (stamp.label.isNotEmpty()) {
                        IconButton(
                            onClick = { onLabelChanged("") },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = AppStrings.clear(lang),
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentCyan,
                    unfocusedBorderColor = StudioBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = StudioCard,
                    unfocusedContainerColor = StudioCard
                ),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        onEditFinished()
                    }
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("stamp_label_input")
            )

            val isDeviceSelected = enabled && stamp.label.equals(deviceLabel, ignoreCase = true)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDeviceSelected) AccentCyan.copy(alpha = 0.18f) else StudioCard)
                    .border(
                        width = 1.dp,
                        color = if (isDeviceSelected) AccentCyan else StudioBorder,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .bounceClickable(pressedScale = 0.94f) {
                        onLabelChanged(deviceLabel)
                        onEditFinished()
                        focusManager.clearFocus()
                    }
                    .padding(horizontal = 11.dp)
                    .semantics(mergeDescendants = true) {}
                    .testTag("stamp_device_label_chip")
            ) {
                Icon(
                    imageVector = Icons.Default.PhoneAndroid,
                    contentDescription = null,
                    tint = if (isDeviceSelected) AccentCyan else TextSecondary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = AppStrings.stampDeviceChip(lang),
                    fontSize = 11.sp,
                    fontWeight = if (isDeviceSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isDeviceSelected) AccentCyan else TextPrimary,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        // 4. Single Compact Row: 4 Corner Chips (BL, BR, TL, TR) + Ink Swatches + Size/Opacity Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                cornerPositions.forEach { pos ->
                    val isPosSelected = stamp.position == pos
                    Box(
                        modifier = Modifier
                            .heightIn(min = 32.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (isPosSelected) AccentAmber else StudioCard)
                            .border(
                                width = 1.dp,
                                color = if (isPosSelected) AccentAmber else StudioBorder,
                                shape = RoundedCornerShape(9.dp)
                            )
                            .bounceClickable(pressedScale = 0.92f) { onSelectPosition(pos) }
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                            .testTag("stamp_pos_${pos.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = pos.shortCode,
                            fontSize = 10.sp,
                            fontWeight = if (isPosSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isPosSelected) Color.Black else TextSecondary
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StampInkColor.values().forEach { colorOption ->
                    val isColorSelected = stamp.color == colorOption
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(colorOption.argb))
                            .border(
                                width = if (isColorSelected) 2.2.dp else 1.dp,
                                color = if (isColorSelected) AccentCyan else StudioBorder,
                                shape = CircleShape
                            )
                            .bounceClickable(pressedScale = 0.88f) { onSelectColor(colorOption) }
                            .testTag("stamp_color_${colorOption.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isColorSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = colorOption.label,
                                tint = if (colorOption == StampInkColor.OBSIDIAN) Color.White else StudioBackground,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }

                // Expand/Collapse fine-tune sliders
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (showFineTune) AccentPurple.copy(alpha = 0.20f) else StudioCard)
                        .border(
                            width = 1.dp,
                            color = if (showFineTune) AccentPurple else StudioBorder,
                            shape = RoundedCornerShape(9.dp)
                        )
                        .bounceClickable(pressedScale = 0.90f) { showFineTune = !showFineTune }
                        .testTag("stamp_adjust_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = AppStrings.stampFineTuneLabel(lang),
                        tint = if (showFineTune) AccentPurple else TextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        // 5. Optional Collapsible Fine-Tune Sliders (Size, Opacity, Tilt)
        AnimatedVisibility(
            visible = showFineTune,
            enter = fadeIn(tween(160)) + expandVertically(tween(180)),
            exit = fadeOut(tween(120)) + shrinkVertically(tween(150))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(StudioCard)
                    .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StampMiniSlider(
                        label = AppStrings.stampSizeLabel(lang),
                        valueText = "${(stamp.sizeScale * 100).roundToInt()}%",
                        value = stamp.sizeScale,
                        valueRange = 0.6f..1.8f,
                        onValueChange = { next ->
                            val step = (next * 10).roundToInt()
                            if (hapticFeedback && step != lastSizeStep) {
                                lastSizeStep = step
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSizeChanged(next)
                        },
                        onResetClick = {
                            onSizeChanged(1.0f)
                            onEditFinished()
                        },
                        onEditFinished = onEditFinished,
                        sliderTag = "stamp_size_slider",
                        modifier = Modifier.weight(1f)
                    )

                    StampMiniSlider(
                        label = AppStrings.stampOpacityLabel(lang),
                        valueText = "${(stamp.opacity * 100).roundToInt()}%",
                        value = stamp.opacity,
                        valueRange = 0.15f..1.0f,
                        onValueChange = { next ->
                            val step = (next * 20).roundToInt()
                            if (hapticFeedback && step != lastOpacityStep) {
                                lastOpacityStep = step
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onOpacityChanged(next)
                        },
                        onResetClick = {
                            onOpacityChanged(0.88f)
                            onEditFinished()
                        },
                        onEditFinished = onEditFinished,
                        sliderTag = "stamp_opacity_slider",
                        modifier = Modifier.weight(1f)
                    )
                }

                val tiltRounded = stamp.rotationDegrees.roundToInt()
                val tiltDisplay = when {
                    tiltRounded > 0 -> "+$tiltRounded°"
                    tiltRounded < 0 -> "$tiltRounded°"
                    else -> "0°"
                }
                StampMiniSlider(
                    label = AppStrings.stampTiltLabel(lang),
                    valueText = tiltDisplay,
                    value = stamp.rotationDegrees,
                    valueRange = -15f..15f,
                    highlightReset = abs(stamp.rotationDegrees) >= 0.5f,
                    onValueChange = { next ->
                        val step = next.roundToInt()
                        if (hapticFeedback && step != lastTiltStep) {
                            lastTiltStep = step
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onRotationChanged(next)
                    },
                    onResetClick = {
                        onRotationChanged(0f)
                        onEditFinished()
                    },
                    onEditFinished = onEditFinished,
                    sliderTag = "stamp_rotation_slider",
                    resetTag = "stamp_tilt_reset",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 6. Border / Studio Frame Row (None, White, Polaroid, Cinema, Obsidian)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = AppStrings.studioFrames(lang),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (activeFrame != FrameStyle.NONE) AccentCyan else TextSecondary,
                maxLines = 1,
                softWrap = false
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                FrameStyle.values().forEach { frame ->
                    val isSelected = activeFrame == frame
                    val frameChipBg by animateColorAsState(
                        targetValue = if (isSelected) AccentCyan.copy(alpha = 0.16f) else StudioCard,
                        animationSpec = tween(160),
                        label = "stamp_frame_bg_${frame.name}"
                    )
                    val frameChipBorder by animateColorAsState(
                        targetValue = if (isSelected) AccentCyan else StudioBorder,
                        animationSpec = tween(160),
                        label = "stamp_frame_border_${frame.name}"
                    )
                    val frameSwatchBg = when (frame) {
                        FrameStyle.NONE -> StudioSurfaceVariant
                        FrameStyle.CLASSIC_WHITE -> Color(0xFFF6F6F4)
                        FrameStyle.POLAROID -> Color(0xFFF7F4EC)
                        FrameStyle.CINEMA -> Color(0xFF0E0E12)
                        FrameStyle.OBSIDIAN -> Color(0xFF14151B)
                    }
                    val frameSwatchAccent = when (frame) {
                        FrameStyle.NONE -> StudioBorder
                        FrameStyle.CLASSIC_WHITE -> Color(0xFFCCCCCC)
                        FrameStyle.POLAROID -> Color(0xFFD0C9BA)
                        FrameStyle.CINEMA -> AccentCyan.copy(alpha = 0.7f)
                        FrameStyle.OBSIDIAN -> Color(0xFFD4AF37)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .heightIn(min = 34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(frameChipBg)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = frameChipBorder,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .bounceClickable(pressedScale = 0.94f) { onSelectFrame(frame) }
                            .padding(horizontal = 9.dp, vertical = 6.dp)
                            .testTag("frame_style_${frame.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(frameSwatchBg)
                                .border(1.5.dp, frameSwatchAccent, RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = AppStrings.frameLabel(frame, lang),
                            color = if (isSelected) AccentCyan else TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun StampActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .heightIn(min = 34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accent.copy(alpha = 0.18f) else StudioCard)
            .border(
                width = 1.dp,
                color = if (selected) accent else StudioBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .bounceClickable(pressedScale = 0.93f, onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp)
            .semantics(mergeDescendants = true) {}
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) accent else TextSecondary,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) accent else TextSecondary,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun StampMiniSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onResetClick: () -> Unit,
    onEditFinished: () -> Unit,
    sliderTag: String,
    modifier: Modifier = Modifier,
    highlightReset: Boolean = false,
    resetTag: String? = null
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                color = TextSecondary
            )
            Text(
                text = valueText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (highlightReset) AccentCyan else AccentPurple,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .bounceClickable(pressedScale = 0.92f, onClick = onResetClick)
                    .padding(horizontal = 4.dp, vertical = 1.dp)
                    .then(if (resetTag != null) Modifier.testTag(resetTag) else Modifier)
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onEditFinished,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = AccentCyan,
                activeTrackColor = AccentCyan,
                inactiveTrackColor = StudioSurfaceVariant
            ),
            modifier = Modifier
                .height(26.dp)
                .testTag(sliderTag)
        )
    }
}
