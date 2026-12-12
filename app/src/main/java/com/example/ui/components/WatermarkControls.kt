package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.BrandingWatermark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
import com.example.model.StampInkColor
import com.example.model.WatermarkPosition
import com.example.model.WatermarkState
import com.example.model.WatermarkStyle
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.TextDisabled
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings
import kotlin.math.roundToInt

@Composable
fun WatermarkControls(
    watermark: WatermarkState,
    lang: AppLanguage,
    hapticFeedback: Boolean = true,
    onToggleEnabled: (Boolean) -> Unit,
    onUpdateWatermark: (coalesce: Boolean, (WatermarkState) -> WatermarkState) -> Unit,
    onEditFinished: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val haptics = LocalHapticFeedback.current
    var lastOpacityStep by remember { mutableIntStateOf((watermark.opacity * 20).roundToInt()) }
    var lastScaleStep by remember { mutableIntStateOf((watermark.scale * 10).roundToInt()) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("watermark_controls"),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        // Header + Year Toggle + On/Off Chip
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
                    imageVector = Icons.AutoMirrored.Filled.BrandingWatermark,
                    contentDescription = null,
                    tint = if (watermark.enabled) AccentCyan else TextSecondary,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = AppStrings.watermarkTitle(lang),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1
                    )
                    if (watermark.hasVisibleEffect) {
                        Text(
                            text = watermark.resolvedText(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AccentCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (watermark.includeYear && watermark.enabled) AccentAmber.copy(alpha = 0.18f) else StudioCard)
                        .border(
                            1.dp,
                            if (watermark.includeYear && watermark.enabled) AccentAmber else StudioBorder,
                            RoundedCornerShape(9.dp)
                        )
                        .bounceClickable(pressedScale = 0.94f) {
                            onUpdateWatermark(false) {
                                it.copy(enabled = true, includeYear = !it.includeYear)
                            }
                        }
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                        .testTag("watermark_year_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = AppStrings.watermarkIncludeYear(lang),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (watermark.includeYear && watermark.enabled) AccentAmber else TextSecondary
                    )
                }

                val toggleBg by animateColorAsState(
                    targetValue = if (watermark.enabled) AccentCyan else StudioCard,
                    animationSpec = tween(150),
                    label = "watermark_toggle_bg"
                )
                Box(
                    modifier = Modifier
                        .heightIn(min = 32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(toggleBg)
                        .border(1.dp, if (watermark.enabled) AccentCyan else StudioBorder, RoundedCornerShape(9.dp))
                        .bounceClickable(pressedScale = 0.93f) { onToggleEnabled(!watermark.enabled) }
                        .padding(horizontal = 11.dp, vertical = 5.dp)
                        .testTag("watermark_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = AppStrings.cameraShotOnStateLabel(watermark.enabled, lang),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (watermark.enabled) Color.Black else TextSecondary
                    )
                }
            }
        }

        // Text Field + Quick Chips
        OutlinedTextField(
            value = watermark.text,
            onValueChange = { next ->
                onUpdateWatermark(false) { it.copy(enabled = true, text = next.take(40)) }
            },
            singleLine = true,
            placeholder = {
                Text(
                    text = AppStrings.watermarkTextHint(lang),
                    fontSize = 12.sp,
                    color = TextDisabled
                )
            },
            trailingIcon = {
                if (watermark.text.isNotEmpty()) {
                    IconButton(
                        onClick = { onUpdateWatermark(false) { it.copy(text = "") } },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = AppStrings.clear(lang),
                            tint = TextSecondary,
                            modifier = Modifier.size(15.dp)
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
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("watermark_text_input")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WatermarkState.QUICK_WATERMARKS.forEach { presetText ->
                val active = watermark.text == presetText && watermark.enabled
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) AccentCyan.copy(alpha = 0.16f) else StudioCard)
                        .border(1.dp, if (active) AccentCyan else StudioBorder, RoundedCornerShape(8.dp))
                        .bounceClickable(pressedScale = 0.94f) {
                            onUpdateWatermark(false) { it.copy(enabled = true, text = presetText) }
                        }
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = presetText,
                        fontSize = 10.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) AccentCyan else TextSecondary
                    )
                }
            }
        }

        // Style Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            WatermarkStyle.values().forEach { style ->
                val isSelected = watermark.style == style
                Box(
                    modifier = Modifier
                        .heightIn(min = 32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (isSelected) AccentCyan else StudioCard)
                        .border(1.dp, if (isSelected) AccentCyan else StudioBorder, RoundedCornerShape(9.dp))
                        .bounceClickable(pressedScale = 0.94f) {
                            onUpdateWatermark(false) { it.copy(enabled = true, style = style) }
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("watermark_style_${style.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = AppStrings.watermarkStyleLabel(style, lang),
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.Black else TextPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // Position Chips + Ink Color Swatches
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                WatermarkPosition.values().forEach { pos ->
                    val selected = watermark.position == pos
                    Box(
                        modifier = Modifier
                            .heightIn(min = 30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) AccentAmber else StudioCard)
                            .border(1.dp, if (selected) AccentAmber else StudioBorder, RoundedCornerShape(8.dp))
                            .bounceClickable(pressedScale = 0.92f) {
                                onUpdateWatermark(false) { it.copy(enabled = true, position = pos) }
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("watermark_pos_${pos.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = pos.shortCode,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.Black else TextSecondary
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                StampInkColor.values().forEach { ink ->
                    val selected = watermark.inkColor == ink
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(ink.argb))
                            .border(
                                width = if (selected) 2.2.dp else 1.dp,
                                color = if (selected) AccentCyan else StudioBorder,
                                shape = CircleShape
                            )
                            .bounceClickable(pressedScale = 0.90f) {
                                onUpdateWatermark(false) { it.copy(enabled = true, inkColor = ink) }
                            }
                            .testTag("watermark_color_${ink.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = ink.label,
                                tint = if (ink == StampInkColor.OBSIDIAN) Color.White else StudioBackground,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }
            }
        }

        // Scale + Opacity Sliders
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(StudioCard)
                .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(AppStrings.watermarkScaleLabel(lang), fontSize = 11.sp, color = TextSecondary)
                    Text("${(watermark.scale * 100).roundToInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentCyan)
                }
                Slider(
                    value = watermark.scale,
                    onValueChange = { next ->
                        val step = (next * 10).roundToInt()
                        if (hapticFeedback && step != lastScaleStep) {
                            lastScaleStep = step
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onUpdateWatermark(true) { it.copy(enabled = true, scale = next.coerceIn(0.6f, 1.8f)) }
                    },
                    onValueChangeFinished = onEditFinished,
                    valueRange = 0.6f..1.8f,
                    colors = SliderDefaults.colors(
                        thumbColor = AccentCyan,
                        activeTrackColor = AccentCyan,
                        inactiveTrackColor = StudioSurfaceVariant
                    ),
                    modifier = Modifier
                        .height(26.dp)
                        .testTag("watermark_scale_slider")
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(AppStrings.stampOpacityLabel(lang), fontSize = 11.sp, color = TextSecondary)
                    Text("${(watermark.opacity * 100).roundToInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentCyan)
                }
                Slider(
                    value = watermark.opacity,
                    onValueChange = { next ->
                        val step = (next * 20).roundToInt()
                        if (hapticFeedback && step != lastOpacityStep) {
                            lastOpacityStep = step
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onUpdateWatermark(true) { it.copy(enabled = true, opacity = next.coerceIn(0.15f, 1.0f)) }
                    },
                    onValueChangeFinished = onEditFinished,
                    valueRange = 0.15f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = AccentCyan,
                        activeTrackColor = AccentCyan,
                        inactiveTrackColor = StudioSurfaceVariant
                    ),
                    modifier = Modifier
                        .height(26.dp)
                        .testTag("watermark_opacity_slider")
                )
            }
        }
    }
}
