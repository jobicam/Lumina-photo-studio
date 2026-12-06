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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.SmartEnhanceMode
import com.example.model.SmartEnhanceState
import com.example.model.SmartSceneType
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPink
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartEnhanceSheet(
    smartEnhance: SmartEnhanceState,
    lang: AppLanguage,
    hapticFeedback: Boolean = true,
    onSelectMode: (SmartEnhanceMode) -> Unit,
    onSubjectPopChanged: (Float) -> Unit,
    onSubjectSmoothChanged: (Float) -> Unit,
    onEditFinished: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalHapticFeedback.current
    var lastPopStep by remember { mutableIntStateOf((smartEnhance.subjectPop * 20).roundToInt()) }
    var lastSmoothStep by remember { mutableIntStateOf((smartEnhance.subjectSmooth * 20).roundToInt()) }

    val sceneAccent = when (smartEnhance.detectedScene) {
        SmartSceneType.PORTRAIT -> AccentPink
        SmartSceneType.LANDSCAPE -> AccentCyan
        SmartSceneType.LOW_LIGHT -> AccentAmber
        SmartSceneType.BALANCED -> AccentPurple
    }
    val sceneIcon = when (smartEnhance.detectedScene) {
        SmartSceneType.PORTRAIT -> Icons.Default.Face
        SmartSceneType.LANDSCAPE -> Icons.Default.Landscape
        SmartSceneType.LOW_LIGHT -> Icons.Default.NightsStay
        SmartSceneType.BALANCED -> Icons.Default.Tune
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StudioSurface,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .testTag("smart_enhance_sheet"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(AccentCyan.copy(alpha = 0.16f))
                            .border(1.dp, AccentCyan.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoFixHigh,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = AppStrings.smartEnhanceTitle(lang),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = AppStrings.smartEnhanceSubtitle(lang),
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_smart_enhance_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = AppStrings.done(lang),
                        tint = TextSecondary
                    )
                }
            }

            // Detected Scene + On-Device Badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(StudioCard)
                    .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = sceneIcon,
                        contentDescription = null,
                        tint = sceneAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppStrings.detectedSceneBadge(smartEnhance.detectedScene, lang),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = sceneAccent,
                        modifier = Modifier.testTag("smart_scene_badge")
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AccentCyan.copy(alpha = 0.14f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = AppStrings.onDevicePrivacyBadge(lang),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentCyan
                    )
                }
            }

            // 1-Tap Smart Looks
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmartEnhanceMode.values().forEach { mode ->
                    val isSelected = smartEnhance.mode == mode
                    val bg by animateColorAsState(
                        targetValue = if (isSelected) AccentCyan else StudioCard,
                        animationSpec = tween(150),
                        label = "smart_mode_bg_${mode.name}"
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(bg)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) AccentCyan else StudioBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .bounceClickable(pressedScale = 0.94f) { onSelectMode(mode) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("smart_mode_${mode.name.lowercase()}")
                    ) {
                        if (mode != SmartEnhanceMode.OFF) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (isSelected) Color.Black else AccentCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                        }
                        Text(
                            text = AppStrings.smartModeLabel(mode, lang),
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.Black else TextPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Subject Pop & Subject Skin Polish sliders
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(StudioCard)
                    .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SmartSliderRow(
                    label = AppStrings.subjectPopLabel(lang),
                    value = smartEnhance.subjectPop,
                    accent = AccentCyan,
                    onValueChange = { next ->
                        val step = (next * 20).roundToInt()
                        if (hapticFeedback && step != lastPopStep) {
                            lastPopStep = step
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onSubjectPopChanged(next)
                    },
                    onValueChangeFinished = onEditFinished,
                    testTag = "subject_pop_slider"
                )

                SmartSliderRow(
                    label = AppStrings.subjectSmoothLabel(lang),
                    value = smartEnhance.subjectSmooth,
                    accent = AccentPink,
                    onValueChange = { next ->
                        val step = (next * 20).roundToInt()
                        if (hapticFeedback && step != lastSmoothStep) {
                            lastSmoothStep = step
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onSubjectSmoothChanged(next)
                    },
                    onValueChangeFinished = onEditFinished,
                    testTag = "subject_smooth_slider"
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun SmartSliderRow(
    label: String,
    value: Float,
    accent: Color,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = "${(value * 100).roundToInt()}%",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = StudioSurfaceVariant
            ),
            modifier = Modifier
                .height(30.dp)
                .testTag(testTag)
        )
    }
}
