package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.BatchExportState
import com.example.model.BatchRecipeSource
import com.example.model.CustomPreset
import com.example.model.ExportFormat
import com.example.model.Lut3D
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchExportModal(
    batchState: BatchExportState,
    customPresets: List<CustomPreset>,
    availableLuts: List<Lut3D>,
    lang: AppLanguage,
    onPickPhotos: (List<Uri>) -> Unit,
    onUpdateConfig: ((BatchExportState) -> BatchExportState) -> Unit,
    onStartExport: () -> Unit,
    onCancelExport: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val multiPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(20)
    ) { uris ->
        if (uris.isNotEmpty()) {
            onPickPhotos(uris)
        }
    }

    ModalBottomSheet(
        onDismissRequest = { if (!batchState.isRunning) onDismiss() },
        sheetState = sheetState,
        containerColor = StudioSurface,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState())
                .testTag("batch_export_modal"),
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
                            .background(AccentPurple.copy(alpha = 0.16f))
                            .border(1.dp, AccentPurple.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Collections,
                            contentDescription = null,
                            tint = AccentPurple,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = AppStrings.batchExportModalTitle(lang),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = AppStrings.galleryAlbumLocation(lang),
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    enabled = !batchState.isRunning,
                    modifier = Modifier.testTag("close_batch_export_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = AppStrings.cancel(lang),
                        tint = TextSecondary
                    )
                }
            }

            // Pick Photos Row (Android Photo Picker - zero storage permissions)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(StudioCard)
                    .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (batchState.selectedUris.isEmpty()) {
                            AppStrings.batchNoPhotosHint(lang)
                        } else {
                            AppStrings.batchSelectedCount(batchState.selectedUris.size, lang)
                        },
                        fontSize = 12.sp,
                        fontWeight = if (batchState.selectedUris.isEmpty()) FontWeight.Normal else FontWeight.Bold,
                        color = if (batchState.selectedUris.isEmpty()) TextSecondary else AccentCyan,
                        modifier = Modifier.testTag("batch_selected_count")
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                OutlinedButton(
                    onClick = {
                        multiPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !batchState.isRunning,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .testTag("batch_pick_photos_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        tint = AccentCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.batchSelectPhotosBtn(lang),
                        color = AccentCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Color Recipe Source Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = AppStrings.batchRecipeHeader(lang),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 0.8.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    BatchRecipeSource.values().forEach { source ->
                        val selected = batchState.recipeSource == source
                        Box(
                            modifier = Modifier
                                .heightIn(min = 34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) AccentCyan else StudioCard)
                                .border(1.dp, if (selected) AccentCyan else StudioBorder, RoundedCornerShape(10.dp))
                                .bounceClickable(enabled = !batchState.isRunning, pressedScale = 0.94f) {
                                    onUpdateConfig {
                                        it.copy(
                                            recipeSource = source,
                                            selectedPresetId = it.selectedPresetId ?: customPresets.firstOrNull()?.id,
                                            selectedLutId = it.selectedLutId ?: availableLuts.firstOrNull()?.id
                                        )
                                    }
                                }
                                .padding(horizontal = 11.dp, vertical = 6.dp)
                                .testTag("batch_source_${source.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = AppStrings.batchRecipeLabel(source, lang),
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.Black else TextPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                // Conditional Preset or LUT selector
                if (batchState.recipeSource == BatchRecipeSource.CUSTOM_PRESET) {
                    if (customPresets.isEmpty()) {
                        Text(
                            text = AppStrings.batchEmptyListHint(lang),
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            customPresets.forEach { preset ->
                                val selected = batchState.selectedPresetId == preset.id
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (selected) AccentAmber else StudioCard)
                                        .border(1.dp, if (selected) AccentAmber else StudioBorder, RoundedCornerShape(9.dp))
                                        .bounceClickable(enabled = !batchState.isRunning, pressedScale = 0.94f) {
                                            onUpdateConfig { it.copy(selectedPresetId = preset.id) }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = preset.name,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) Color.Black else TextPrimary
                                    )
                                }
                            }
                        }
                    }
                } else if (batchState.recipeSource == BatchRecipeSource.LUT_3D) {
                    if (availableLuts.isEmpty()) {
                        Text(
                            text = AppStrings.batchEmptyListHint(lang),
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            availableLuts.forEach { lut ->
                                val selected = batchState.selectedLutId == lut.id
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (selected) AccentAmber else StudioCard)
                                        .border(1.dp, if (selected) AccentAmber else StudioBorder, RoundedCornerShape(9.dp))
                                        .bounceClickable(enabled = !batchState.isRunning, pressedScale = 0.94f) {
                                            onUpdateConfig { it.copy(selectedLutId = lut.id) }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = lut.name,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) Color.Black else TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Batch Watermark Configurator
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(StudioSurfaceVariant.copy(alpha = 0.55f))
                    .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = AppStrings.batchWatermarkHeader(lang),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentCyan,
                    letterSpacing = 0.8.sp
                )
                WatermarkControls(
                    watermark = batchState.watermark,
                    lang = lang,
                    hapticFeedback = false,
                    onToggleEnabled = { enabled ->
                        onUpdateConfig { it.copy(watermark = it.watermark.copy(enabled = enabled)) }
                    },
                    onUpdateWatermark = { _, updater ->
                        onUpdateConfig { it.copy(watermark = updater(it.watermark)) }
                    }
                )
            }

            // Output Format & Resolution Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExportFormat.values().forEach { fmt ->
                        val selected = batchState.format == fmt
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selected) AccentCyan else StudioCard)
                                .border(1.dp, if (selected) AccentCyan else StudioBorder, RoundedCornerShape(9.dp))
                                .bounceClickable(enabled = !batchState.isRunning, pressedScale = 0.94f) {
                                    onUpdateConfig { it.copy(format = fmt) }
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = fmt.name,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.Black else TextPrimary
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val resOptions = listOf(1080 to "1080p", 2048 to "2K", null to "Full")
                    resOptions.forEach { (dim, label) ->
                        val selected = batchState.maxDimension == dim
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selected) AccentPurple else StudioCard)
                                .border(1.dp, if (selected) AccentPurple else StudioBorder, RoundedCornerShape(9.dp))
                                .bounceClickable(enabled = !batchState.isRunning, pressedScale = 0.94f) {
                                    onUpdateConfig { it.copy(maxDimension = dim) }
                                }
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else TextSecondary
                            )
                        }
                    }
                }
            }

            // Live Progress or Summary Banner
            if (batchState.isRunning) {
                val progress = if (batchState.totalCount > 0) {
                    ((batchState.completedCount + batchState.failedCount).toFloat() / batchState.totalCount.toFloat())
                        .coerceIn(0f, 1f)
                } else 0f

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(StudioCard)
                        .border(1.dp, AccentCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = AppStrings.batchProgressLabel(
                                batchState.completedCount + batchState.failedCount,
                                batchState.totalCount,
                                lang
                            ),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentCyan
                        )
                        if (batchState.currentItemLabel.isNotBlank()) {
                            Text(
                                text = batchState.currentItemLabel,
                                fontSize = 11.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = AccentCyan,
                        trackColor = StudioSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }
            } else if (!batchState.lastSummary.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SuccessGreen.copy(alpha = 0.14f))
                        .border(1.dp, SuccessGreen.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                        .testTag("batch_export_summary"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = batchState.lastSummary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }
            }

            // Primary Action Row
            if (batchState.isRunning) {
                OutlinedButton(
                    onClick = onCancelExport,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("batch_cancel_export_button")
                ) {
                    Text(AppStrings.cancel(lang), color = AccentAmber, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onStartExport,
                    enabled = batchState.selectedUris.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentCyan,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("batch_start_export_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppStrings.batchStartExportBtn(batchState.selectedUris.size, lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
