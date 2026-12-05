package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Filter
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppLanguage
import com.example.model.ExportFormat
import com.example.model.FrameStyle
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SaveOptionsModal(
    displayBitmap: Bitmap,
    initialFormat: ExportFormat = ExportFormat.JPEG,
    initialQuality: Int = 95,
    hasStamp: Boolean = false,
    activeFrame: FrameStyle = FrameStyle.NONE,
    lang: AppLanguage = AppLanguage.SYSTEM,
    onSave: (filename: String, format: ExportFormat, quality: Int, targetMaxDimension: Int?) -> Unit,
    onDismiss: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val defaultFilename = remember {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        "Lumina_$stamp"
    }

    var filename by remember { mutableStateOf(defaultFilename) }
    var selectedFormat by remember { mutableStateOf(initialFormat) }
    var jpegQuality by remember { mutableStateOf(initialQuality) }
    var selectedResolution by remember { mutableStateOf<Int?>(null) } // null = original

    // Resolution options with live computed output pixel dimensions
    val origW = displayBitmap.width
    val origH = displayBitmap.height
    val maxOriginal = maxOf(origW, origH)
    val resolutionOptions = remember(origW, origH, lang) {
        fun scaledDimensions(maxDim: Int): String {
            val scale = maxDim.toFloat() / maxOriginal.coerceAtLeast(1).toFloat()
            val w = (origW * scale).roundToInt().coerceAtLeast(1)
            val h = (origH * scale).roundToInt().coerceAtLeast(1)
            return "$w × $h px"
        }
        val originalLabel = if (AppStrings.isKhmer(lang)) {
            "ទំហំដើម ($origW × $origH px)"
        } else {
            "Original ($origW × $origH px)"
        }
        listOfNotNull(
            null to originalLabel,
            if (maxOriginal > 1920) 1920 to "HD · ${scaledDimensions(1920)}" else null,
            if (maxOriginal > 1080) 1080 to "Social · ${scaledDimensions(1080)}" else null
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .safeDrawingPadding()
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, StudioBorder, RoundedCornerShape(24.dp))
                .testTag("save_options_modal"),
            color = StudioBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(AccentCyan.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                tint = AccentCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = AppStrings.saveToDeviceGallery(lang),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = AppStrings.galleryAlbumHeader(lang),
                                fontSize = 11.sp,
                                color = AccentCyan
                            )
                        }
                    }

                    val closeInteraction = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = onDismiss,
                        interactionSource = closeInteraction,
                        modifier = Modifier.pressBounce(closeInteraction, pressedScale = 0.88f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = AppStrings.cancel(lang),
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Thumbnail & Album Banner + Active Overlay Status Badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(StudioCard)
                        .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                    ) {
                        Image(
                            bitmap = displayBitmap.asImageBitmap(),
                            contentDescription = "Preview thumbnail",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(56.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                tint = AccentCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = AppStrings.galleryAlbumLocation(lang),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = AppStrings.visibleInGallery(lang),
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        if (hasStamp || activeFrame != FrameStyle.NONE) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (hasStamp) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(AccentPurple.copy(alpha = 0.16f))
                                            .border(1.dp, AccentPurple.copy(alpha = 0.38f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                            .testTag("save_modal_stamp_badge")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Verified,
                                            contentDescription = null,
                                            tint = AccentPurple,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = AppStrings.stampActiveBadge(lang),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentPurple
                                        )
                                    }
                                }
                                if (activeFrame != FrameStyle.NONE) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(AccentAmber.copy(alpha = 0.14f))
                                            .border(1.dp, AccentAmber.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                            .testTag("save_modal_frame_badge")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Filter,
                                            contentDescription = null,
                                            tint = AccentAmber,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = AppStrings.frameLabel(activeFrame, lang),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentAmber
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // File Name Input
                Text(
                    text = AppStrings.fileNameHeader(lang),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = filename,
                    onValueChange = { filename = it },
                    singleLine = true,
                    placeholder = { Text(AppStrings.enterPhotoName(lang), color = TextDisabled, fontSize = 13.sp) },
                    trailingIcon = {
                        Text(
                            text = ".${selectedFormat.extension}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentCyan,
                            modifier = Modifier.padding(end = 12.dp)
                        )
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
                        .testTag("save_filename_input")
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Format Selector
                Text(
                    text = AppStrings.formatHeader(lang),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExportFormat.values().forEach { fmt ->
                        val isSelected = selectedFormat == fmt
                        val tileBg by animateColorAsState(
                            targetValue = if (isSelected) AccentCyan else StudioCard,
                            animationSpec = tween(160),
                            label = "export_fmt_bg_${fmt.name}"
                        )
                        val tileBorder by animateColorAsState(
                            targetValue = if (isSelected) AccentCyan else StudioBorder,
                            animationSpec = tween(160),
                            label = "export_fmt_border_${fmt.name}"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(tileBg)
                                .border(1.dp, tileBorder, RoundedCornerShape(12.dp))
                                .bounceClickable(pressedScale = 0.95f) { selectedFormat = fmt }
                                .padding(vertical = 10.dp)
                                .testTag("save_format_${fmt.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = fmt.displayName,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isSelected) Color.Black else TextPrimary
                                )
                                Text(
                                    text = if (fmt == ExportFormat.JPEG) {
                                        AppStrings.compactWeb(lang)
                                    } else {
                                        AppStrings.losslessPrint(lang)
                                    },
                                    fontSize = 10.sp,
                                    color = if (isSelected) Color.Black.copy(alpha = 0.75f) else TextSecondary
                                )
                            }
                        }
                    }
                }

                // JPEG Quality Slider + Quick Preset Chips (smooth animated reveal)
                AnimatedVisibility(
                    visible = selectedFormat == ExportFormat.JPEG,
                    enter = fadeIn(tween(180)) + expandVertically(tween(200)),
                    exit = fadeOut(tween(140)) + shrinkVertically(tween(160))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = AppStrings.qualityHeader(lang),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "$jpegQuality% · ${AppStrings.qualityTierLabel(jpegQuality, lang)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentCyan
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(80, 90, 95, 100).forEach { presetQ ->
                                val isQSelected = jpegQuality == presetQ
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isQSelected) AccentCyan.copy(alpha = 0.18f) else StudioCard)
                                        .border(
                                            1.dp,
                                            if (isQSelected) AccentCyan else StudioBorder,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .bounceClickable(pressedScale = 0.93f) { jpegQuality = presetQ }
                                        .padding(vertical = 5.dp)
                                        .testTag("save_quality_preset_$presetQ"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$presetQ%",
                                        fontSize = 11.sp,
                                        fontWeight = if (isQSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isQSelected) AccentCyan else TextSecondary
                                    )
                                }
                            }
                        }
                        Slider(
                            value = jpegQuality.toFloat(),
                            onValueChange = { jpegQuality = it.toInt() },
                            valueRange = 70f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = AccentCyan,
                                activeTrackColor = AccentCyan,
                                inactiveTrackColor = StudioBorder
                            ),
                            modifier = Modifier.testTag("save_quality_slider")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Resolution Selector
                Text(
                    text = AppStrings.resolutionHeader(lang),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    resolutionOptions.forEach { (res, label) ->
                        val isSelected = selectedResolution == res
                        val rowBg by animateColorAsState(
                            targetValue = if (isSelected) StudioSurfaceVariant else StudioCard,
                            animationSpec = tween(160),
                            label = "res_bg_${res ?: 0}"
                        )
                        val rowBorder by animateColorAsState(
                            targetValue = if (isSelected) AccentCyan else StudioBorder,
                            animationSpec = tween(160),
                            label = "res_border_${res ?: 0}"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(rowBg)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = rowBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .bounceClickable(pressedScale = 0.97f) { selectedResolution = res }
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) AccentCyan else TextPrimary
                            )
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(AccentCyan, CircleShape)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val cancelInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = onDismiss,
                        interactionSource = cancelInteraction,
                        colors = ButtonDefaults.buttonColors(containerColor = StudioCard),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .pressBounce(cancelInteraction, pressedScale = 0.94f)
                            .testTag("save_cancel_button")
                    ) {
                        Text(AppStrings.cancel(lang), color = TextSecondary, fontSize = 13.sp)
                    }

                    val saveInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            onSave(filename, selectedFormat, jpegQuality, selectedResolution)
                        },
                        interactionSource = saveInteraction,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(2f)
                            .height(48.dp)
                            .pressBounce(saveInteraction, pressedScale = 0.94f)
                            .testTag("confirm_save_to_gallery_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppStrings.saveToGalleryBtn(lang),
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
