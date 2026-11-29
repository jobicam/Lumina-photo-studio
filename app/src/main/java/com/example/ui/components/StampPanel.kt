package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterFrames
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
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
    onSelectStyle: (StudioStampStyle) -> Unit,
    onLabelChanged: (String) -> Unit,
    onSelectPosition: (StampPosition) -> Unit,
    onSelectColor: (StampInkColor) -> Unit,
    onOpacityChanged: (Float) -> Unit,
    onSizeChanged: (Float) -> Unit,
    onRotationChanged: (Float) -> Unit,
    onToggleDate: () -> Unit,
    onToggleFrameMargin: () -> Unit,
    onApplyPreset: (StampPreset) -> Unit,
    onReset: () -> Unit,
    onEditFinished: () -> Unit = {},
    lang: AppLanguage = AppLanguage.SYSTEM,
    hapticFeedback: Boolean = true,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val haptics = LocalHapticFeedback.current
    var lastOpacityStep by remember { mutableIntStateOf((stamp.opacity * 20).roundToInt()) }
    var lastSizeStep by remember { mutableIntStateOf((stamp.sizeScale * 10).roundToInt()) }
    var lastTiltStep by remember { mutableIntStateOf(stamp.rotationDegrees.roundToInt()) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp)
            .testTag("stamp_panel")
    ) {
        // Header Row: Studio Stamps Pill + Live Preview Chip + In Frame Toggle + Reset
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(AccentPurple.copy(alpha = 0.16f))
                        .border(1.dp, AccentPurple.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = AccentPurple,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = AppStrings.stampsSectionLabel(lang),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentPurple,
                        maxLines = 1
                    )
                }

                // Live Preview Pill showing current stamp text + ink color
                if (stamp.hasVisibleEffect) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(StudioCard)
                            .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("stamp_live_preview_pill")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(stamp.color.argb))
                                .border(0.5.dp, StudioBorder, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stamp.resolvedStampLabel(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(
                    visible = activeFrame != FrameStyle.NONE,
                    enter = fadeIn(tween(160)),
                    exit = fadeOut(tween(120))
                ) {
                    val isMargin = stamp.placeInFrameMargin
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .heightIn(min = 32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isMargin) AccentAmber.copy(alpha = 0.20f) else StudioCard)
                            .border(
                                1.dp,
                                if (isMargin) AccentAmber else StudioBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .bounceClickable(pressedScale = 0.92f, onClick = onToggleFrameMargin)
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                            .testTag("stamp_frame_margin_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterFrames,
                            contentDescription = AppStrings.frameMarginCaptionLabel(lang),
                            tint = if (isMargin) AccentAmber else TextSecondary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = AppStrings.frameMarginCaptionLabel(lang),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isMargin) AccentAmber else TextSecondary
                        )
                    }
                }

                AnimatedVisibility(
                    visible = stamp.hasVisibleEffect,
                    enter = fadeIn(tween(150)),
                    exit = fadeOut(tween(120))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .heightIn(min = 32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(StudioCard)
                            .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                            .bounceClickable(pressedScale = 0.92f, onClick = onReset)
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                            .testTag("stamp_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = AppStrings.resetCrop(lang),
                            tint = TextSecondary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = AppStrings.resetCrop(lang),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Row 1: 4 Curated 1-Tap Quick Looks
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = AccentPurple,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = AppStrings.stampPresetsTitle(lang),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentPurple
                )
            }
            StampPreset.values().forEach { preset ->
                val isPresetActive = stamp.style == preset.style &&
                    stamp.label == preset.label &&
                    stamp.color == preset.color &&
                    stamp.position == preset.position
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isPresetActive) AccentPurple.copy(alpha = 0.22f) else StudioCard)
                        .border(
                            1.dp,
                            if (isPresetActive) AccentPurple else StudioBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .bounceClickable(pressedScale = 0.93f) { onApplyPreset(preset) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("stamp_preset_${preset.name.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(preset.color.argb))
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = AppStrings.stampPresetLabel(preset, lang),
                        fontSize = 10.sp,
                        fontWeight = if (isPresetActive) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isPresetActive) AccentPurple else TextPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Row 2: 6 Visual Studio Stamp Style Tiles
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            StudioStampStyle.values().forEach { style ->
                val isSelected = stamp.style == style
                val icon = when (style) {
                    StudioStampStyle.NONE -> Icons.Default.Block
                    StudioStampStyle.CIRCULAR_SEAL -> Icons.Default.Verified
                    StudioStampStyle.EXIF_BADGE -> Icons.Default.CameraAlt
                    StudioStampStyle.FILM_BORDER_MARK -> Icons.Default.Movie
                    StudioStampStyle.EDITION_BLOCK -> Icons.Default.Bookmarks
                    StudioStampStyle.VERIFIED_TICK -> Icons.Default.CheckCircle
                }
                val styleBg by animateColorAsState(
                    targetValue = if (isSelected) AccentPurple else StudioCard,
                    animationSpec = tween(160),
                    label = "stamp_style_bg_${style.name}"
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(styleBg)
                        .border(
                            1.dp,
                            if (isSelected) AccentPurple else StudioBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .bounceClickable(pressedScale = 0.93f) { onSelectStyle(style) }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                        .testTag("stamp_style_${style.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) Color.Black else AccentPurple,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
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

        Spacer(modifier = Modifier.height(8.dp))

        // Row 3: Custom Stamp Label Field + +Date Toggle + Quick Tag Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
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
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = TextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentPurple,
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

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (stamp.includeDate) AccentAmber.copy(alpha = 0.18f) else StudioCard)
                    .border(
                        1.dp,
                        if (stamp.includeDate) AccentAmber else StudioBorder,
                        RoundedCornerShape(12.dp)
                    )
                    .bounceClickable(pressedScale = 0.92f, onClick = onToggleDate)
                    .padding(horizontal = 10.dp)
                    .testTag("stamp_date_toggle")
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = if (stamp.includeDate) AccentAmber else TextSecondary,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = AppStrings.stampDateLabel(lang),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (stamp.includeDate) AccentAmber else TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StudioStampState.QUICK_LABELS.forEach { quickLabel ->
                val isTagSelected = stamp.label.equals(quickLabel, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isTagSelected) AccentPurple.copy(alpha = 0.18f) else StudioSurfaceVariant)
                        .border(
                            1.dp,
                            if (isTagSelected) AccentPurple else StudioBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .bounceClickable(pressedScale = 0.93f) {
                            onLabelChanged(quickLabel)
                            onEditFinished()
                        }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = quickLabel,
                        fontSize = 9.sp,
                        fontWeight = if (isTagSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isTagSelected) AccentPurple else TextSecondary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Row 4: Visual Mini Frame Placement Pad + Stamp Ink Swatches
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Visual Mini-Frame Placement Pad (TL / TC / TR, C, BL / BC / BR)
            Column(
                modifier = Modifier
                    .weight(1.15f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(StudioCard)
                    .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.stampPositionLabel(lang),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                    Text(
                        text = stamp.position.shortCode,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentPurple
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        StampPadCell(
                            pos = StampPosition.TOP_LEFT,
                            selected = stamp.position == StampPosition.TOP_LEFT,
                            onClick = { onSelectPosition(StampPosition.TOP_LEFT) },
                            modifier = Modifier.weight(1f)
                        )
                        StampPadCell(
                            pos = StampPosition.TOP_CENTER,
                            selected = stamp.position == StampPosition.TOP_CENTER,
                            onClick = { onSelectPosition(StampPosition.TOP_CENTER) },
                            modifier = Modifier.weight(1f)
                        )
                        StampPadCell(
                            pos = StampPosition.TOP_RIGHT,
                            selected = stamp.position == StampPosition.TOP_RIGHT,
                            onClick = { onSelectPosition(StampPosition.TOP_RIGHT) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        StampPadCell(
                            pos = StampPosition.CENTER,
                            selected = stamp.position == StampPosition.CENTER,
                            onClick = { onSelectPosition(StampPosition.CENTER) },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        StampPadCell(
                            pos = StampPosition.BOTTOM_LEFT,
                            selected = stamp.position == StampPosition.BOTTOM_LEFT,
                            onClick = { onSelectPosition(StampPosition.BOTTOM_LEFT) },
                            modifier = Modifier.weight(1f)
                        )
                        StampPadCell(
                            pos = StampPosition.BOTTOM_CENTER,
                            selected = stamp.position == StampPosition.BOTTOM_CENTER,
                            onClick = { onSelectPosition(StampPosition.BOTTOM_CENTER) },
                            modifier = Modifier.weight(1f)
                        )
                        StampPadCell(
                            pos = StampPosition.BOTTOM_RIGHT,
                            selected = stamp.position == StampPosition.BOTTOM_RIGHT,
                            onClick = { onSelectPosition(StampPosition.BOTTOM_RIGHT) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Ink Color Selector Card
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(StudioCard)
                    .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.stampInkLabel(lang),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                    Text(
                        text = stamp.color.label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AccentPurple
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StampInkColor.values().forEach { colorOption ->
                        val isColorSelected = stamp.color == colorOption
                        val swatchColor = Color(colorOption.argb)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(
                                    width = if (isColorSelected) 2.5.dp else 1.dp,
                                    color = if (isColorSelected) AccentPurple else StudioBorder,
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
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (stamp.placeInFrameMargin && activeFrame != FrameStyle.NONE) {
                        AppStrings.frameMarginCaptionLabel(lang)
                    } else {
                        "${(stamp.opacity * 100).roundToInt()}% · ${(stamp.sizeScale * 100).roundToInt()}%"
                    },
                    fontSize = 9.sp,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Row 5: Opacity, Size & Tilt Sliders
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.stampOpacityLabel(lang),
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "${(stamp.opacity * 100).roundToInt()}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentPurple,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .bounceClickable(pressedScale = 0.92f) {
                                onOpacityChanged(0.88f)
                                onEditFinished()
                            }
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
                Slider(
                    value = stamp.opacity,
                    onValueChange = { next ->
                        val step = (next * 20).roundToInt()
                        if (hapticFeedback && step != lastOpacityStep) {
                            lastOpacityStep = step
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onOpacityChanged(next)
                    },
                    onValueChangeFinished = onEditFinished,
                    valueRange = 0.15f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = AccentPurple,
                        activeTrackColor = AccentPurple,
                        inactiveTrackColor = StudioSurfaceVariant
                    ),
                    modifier = Modifier
                        .height(28.dp)
                        .testTag("stamp_opacity_slider")
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.stampSizeLabel(lang),
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "${(stamp.sizeScale * 100).roundToInt()}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentPurple,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .bounceClickable(pressedScale = 0.92f) {
                                onSizeChanged(1.0f)
                                onEditFinished()
                            }
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
                Slider(
                    value = stamp.sizeScale,
                    onValueChange = { next ->
                        val step = (next * 10).roundToInt()
                        if (hapticFeedback && step != lastSizeStep) {
                            lastSizeStep = step
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onSizeChanged(next)
                    },
                    onValueChangeFinished = onEditFinished,
                    valueRange = 0.6f..1.8f,
                    colors = SliderDefaults.colors(
                        thumbColor = AccentPurple,
                        activeTrackColor = AccentPurple,
                        inactiveTrackColor = StudioSurfaceVariant
                    ),
                    modifier = Modifier
                        .height(28.dp)
                        .testTag("stamp_size_slider")
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Tilt (-15°..+15°) Slider with tap-to-reset 0°
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            val tiltRounded = stamp.rotationDegrees.roundToInt()
            val tiltDisplay = when {
                tiltRounded > 0 -> "+$tiltRounded°"
                tiltRounded < 0 -> "$tiltRounded°"
                else -> "0°"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.stampTiltLabel(lang),
                    fontSize = 11.sp,
                    color = TextSecondary
                )
                Text(
                    text = tiltDisplay,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (abs(stamp.rotationDegrees) >= 0.5f) AccentPurple else TextSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (abs(stamp.rotationDegrees) >= 0.5f) AccentPurple.copy(alpha = 0.14f) else Color.Transparent)
                        .bounceClickable(pressedScale = 0.92f) {
                            onRotationChanged(0f)
                            onEditFinished()
                        }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .testTag("stamp_tilt_reset")
                )
            }
            Slider(
                value = stamp.rotationDegrees,
                onValueChange = { next ->
                    val step = next.roundToInt()
                    if (hapticFeedback && step != lastTiltStep) {
                        lastTiltStep = step
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onRotationChanged(next)
                },
                onValueChangeFinished = onEditFinished,
                valueRange = -15f..15f,
                colors = SliderDefaults.colors(
                    thumbColor = AccentPurple,
                    activeTrackColor = AccentPurple,
                    inactiveTrackColor = StudioSurfaceVariant
                ),
                modifier = Modifier
                    .height(28.dp)
                    .testTag("stamp_rotation_slider")
            )
        }
    }
}

@Composable
private fun StampPadCell(
    pos: StampPosition,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) AccentPurple.copy(alpha = 0.24f) else StudioSurfaceVariant,
        animationSpec = tween(140),
        label = "stamp_pad_${pos.name}"
    )
    Box(
        modifier = modifier
            .height(28.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(bg)
            .border(
                1.dp,
                if (selected) AccentPurple else StudioBorder,
                RoundedCornerShape(7.dp)
            )
            .bounceClickable(pressedScale = 0.91f, onClick = onClick)
            .testTag("stamp_pos_${pos.name.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = pos.shortCode,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) AccentPurple else TextSecondary
        )
    }
}
