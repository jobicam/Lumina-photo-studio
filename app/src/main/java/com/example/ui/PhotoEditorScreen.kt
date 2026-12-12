package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.Surface
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.core.content.ContextCompat
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CenterFocusWeak
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerticalSplit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import com.example.BuildConfig
import com.example.ui.components.CameraCaptureView
import com.example.ui.components.ColorGradePanel
import com.example.ui.components.SavePresetDialog
import com.example.ui.components.UpdateCheckerModal
import com.example.ui.components.WhatsNewModal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AdjustPanel
import com.example.ui.components.BatchExportModal
import com.example.ui.components.CropPanel
import com.example.ui.components.CurvesPanel
import com.example.ui.components.FiltersPanel
import com.example.ui.components.HslPanel
import com.example.ui.components.PhotoCanvas
import com.example.ui.components.PhotoPickerModal
import com.example.ui.components.ReorderTabsModal
import com.example.ui.components.RetouchPanel
import com.example.ui.components.SaveOptionsModal
import com.example.ui.components.SaveProjectDialog
import com.example.ui.components.SaveSuccessModal
import com.example.ui.components.SmartEnhanceSheet
import com.example.ui.components.StampPanel
import com.example.ui.components.StudioMotion
import com.example.ui.components.bounceClickable
import com.example.ui.components.editorTabIcon
import com.example.ui.components.editorTabLabel
import com.example.ui.components.pressBounce
import com.example.util.AppStrings
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.DarkroomGlass
import com.example.ui.theme.DarkroomPillBorder
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.TextDisabled
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AppScreen
import com.example.viewmodel.EditorTab
import com.example.viewmodel.PhotoEditorViewModel

@Composable
fun PhotoEditorScreen(
    viewModel: PhotoEditorViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lang = uiState.settings.appLanguage
    var showWhatsNew by rememberSaveable { mutableStateOf(false) }
    var showSavePresetDialog by rememberSaveable { mutableStateOf(false) }
    var showReorderTabsModal by rememberSaveable { mutableStateOf(false) }
    var showSmartEnhanceSheet by rememberSaveable { mutableStateOf(false) }
    var showSaveProjectDialog by rememberSaveable { mutableStateOf(false) }
    val orderedTabs = remember(uiState.settings.editorTabOrder) {
        com.example.model.UserSettings.normalizeTabOrder(uiState.settings.editorTabOrder)
    }

    val importPresetLutLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importPresetOrLut(uri)
        }
    }

    val storagePermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.openSaveModal()
        } else {
            Toast.makeText(context, AppStrings.storagePermDeniedToast(lang), Toast.LENGTH_SHORT).show()
        }
    }

    val requestSaveAction: () -> Unit = {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        ) {
            storagePermLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            viewModel.openSaveModal()
        }
    }

    val activeEditsCount = remember(
        uiState.activePreset,
        uiState.activeLut,
        uiState.hasRetouchEdits,
        uiState.hasGeometryEdits,
        uiState.pendingCropRect,
        uiState.pendingStraightenDegrees,
        uiState.adjustments,
        uiState.colorGrade,
        uiState.curves,
        uiState.hsl,
        uiState.activeFrame,
        uiState.stamp,
        uiState.watermark,
        uiState.smartEnhance
    ) {
        var c = 0
        if (uiState.activePreset != com.example.model.FilterPresets.NONE || uiState.activeLut != null) c++
        if (uiState.hasRetouchEdits) c++
        if (uiState.hasGeometryEdits || !uiState.pendingCropRect.isFull || kotlin.math.abs(uiState.pendingStraightenDegrees) >= 0.1f) c++
        if (!uiState.adjustments.isDefault) c++
        if (!uiState.colorGrade.isDefault) c++
        if (!uiState.curves.isDefault) c++
        if (!uiState.hsl.isDefault) c++
        if (uiState.activeFrame != com.example.model.FrameStyle.NONE) c++
        if (uiState.stamp.hasVisibleEffect) c++
        if (uiState.watermark.hasVisibleEffect) c++
        if (uiState.smartEnhance.hasVisibleEffect) c++
        c
    }

    // Intercept back button: exit Zen Focus Mode first if active, otherwise return to Home
    BackHandler(enabled = !uiState.isCameraOpen) {
        if (uiState.isZenFocusMode) {
            viewModel.setZenFocusMode(false)
        } else {
            viewModel.navigateTo(AppScreen.HOME)
        }
    }

    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBackground)
    ) {
        val isLandscapeSideBySide = maxWidth > maxHeight && maxWidth >= 560.dp
        val isCompactLandscape = maxWidth > maxHeight && maxHeight < 540.dp && !isLandscapeSideBySide
        val maxLandscapeDrawerHeight = (maxHeight * 0.42f).coerceIn(136.dp, 260.dp)
        val expandedSideInspectorWidth = (maxWidth * 0.45f).coerceIn(316.dp, 420.dp)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.statusBars
                        .union(WindowInsets.displayCutout)
                        .union(WindowInsets.navigationBars)
                        .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                )
        ) {
        val isCropMode = uiState.activeTab == EditorTab.CROP
        val cropSourceBmp = uiState.workingBitmap ?: uiState.displayBitmap
        val lockedCropRatio = cropSourceBmp?.let { bmp ->
            com.example.model.CropRect.effectiveRatio(
                bitmapWidth = bmp.width,
                bitmapHeight = bmp.height,
                aspectRatio = uiState.selectedCropRatio,
                invertOrientation = uiState.isCropRatioInverted
            )
        }

        val isBlurFocusMode = uiState.activeTab == EditorTab.ADJUST &&
            uiState.activeAdjustCategory == com.example.model.AdjustCategory.EFFECTS &&
            (
                uiState.adjustments.backgroundBlur > 0f ||
                    (uiState.adjustments.motionBlurIntensity > 0f &&
                        uiState.adjustments.motionBlurTarget != com.example.model.MotionBlurTarget.SCENE)
            )

        val dockReservedBottom by animateDpAsState(
            targetValue = when {
                isLandscapeSideBySide -> 0.dp
                uiState.isZenFocusMode -> 16.dp
                uiState.isToolDockCollapsed -> if (isCompactLandscape) 68.dp else 82.dp
                isCompactLandscape -> maxLandscapeDrawerHeight + 68.dp
                else -> 252.dp
            },
            animationSpec = StudioMotion.PanelHeightSpring,
            label = "canvas_bottom_padding"
        )

        val canvasStageContent: @Composable (Modifier) -> Unit = { stageModifier ->
            Box(modifier = stageModifier) {
                PhotoCanvas(
                    displayBitmap = uiState.displayBitmap,
                    originalBitmap = uiState.originalBitmap,
                    isRetouchMode = uiState.activeTab == EditorTab.RETOUCH,
                    retouchType = uiState.activeRetouchTool,
                    brushRadius = uiState.brushRadius,
                    brushIntensity = uiState.brushIntensity,
                    brushHardness = uiState.brushHardness,
                    sculptMode = uiState.sculptMode,
                    isEraser = uiState.isEraser,
                    isComparing = uiState.isComparing,
                    isSplitView = uiState.isSplitView,
                    splitRatio = uiState.splitRatio,
                    showGridOverlay = uiState.settings.showGridOverlay,
                    isCropMode = isCropMode,
                    cropRect = uiState.pendingCropRect,
                    lockedCropRatio = lockedCropRatio,
                    straightenDegrees = uiState.pendingStraightenDegrees,
                    cropGridStyle = uiState.cropGridStyle,
                    isBlurFocusMode = isBlurFocusMode,
                    blurFocusX = uiState.adjustments.blurFocusX,
                    blurFocusY = uiState.adjustments.blurFocusY,
                    blurFocusRadius = uiState.adjustments.blurFocusRadius,
                    lang = lang,
                    onCropRectChanged = { viewModel.updatePendingCropRect(it) },
                    onBlurFocusChanged = { nx, ny -> viewModel.setBlurFocusPoint(nx, ny) },
                    onSplitRatioChanged = { viewModel.setSplitRatio(it) },
                    onRetouchStroke = { viewModel.applyRetouchStroke(it) },
                    onUndoGesture = { viewModel.undo() },
                    onRedoGesture = { viewModel.redo() },
                    onCompareChanged = { viewModel.setComparing(it) }
                )

                // Secondary Darkroom HUD Row: Smart Scene Pill (left) + Canvas Metadata & Save Draft (right)
                val activeBmp = if (uiState.isDisplayProxy) {
                    uiState.workingBitmap ?: uiState.displayBitmap
                } else {
                    uiState.displayBitmap
                }
                AnimatedVisibility(
                    visible = !uiState.isZenFocusMode && !uiState.isSplitView && activeBmp != null,
                    enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.94f),
                    exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.94f),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (isLandscapeSideBySide) 10.dp else 12.dp,
                            vertical = if (isLandscapeSideBySide) 6.dp else 10.dp
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isLandscapeSideBySide) Modifier.horizontalScroll(rememberScrollState())
                                else Modifier
                            ),
                        horizontalArrangement = if (isLandscapeSideBySide) {
                            Arrangement.spacedBy(6.dp)
                        } else {
                            Arrangement.SpaceBetween
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Smart Scene / Subject Enhance pill
                        val smartActive = uiState.smartEnhance.hasVisibleEffect || uiState.isMagicEnhanced
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(DarkroomGlass)
                                .border(
                                    1.dp,
                                    if (smartActive) AccentCyan.copy(alpha = 0.65f) else DarkroomPillBorder,
                                    RoundedCornerShape(18.dp)
                                )
                                .bounceClickable(pressedScale = 0.94f) { showSmartEnhanceSheet = true }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("smart_enhance_pill"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = AppStrings.smartEnhanceTitle(lang),
                                tint = if (smartActive) AccentCyan else AccentAmber,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = AppStrings.smartSceneLabel(uiState.smartEnhance.detectedScene, lang),
                                color = if (smartActive) AccentCyan else TextPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Save Editable Project Pill
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(DarkroomGlass)
                                    .border(
                                        1.dp,
                                        if (uiState.currentProjectId != null) AccentCyan.copy(alpha = 0.45f) else DarkroomPillBorder,
                                        RoundedCornerShape(18.dp)
                                    )
                                    .bounceClickable(pressedScale = 0.94f) { showSaveProjectDialog = true }
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                                    .testTag("save_project_pill"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.BookmarkAdd,
                                        contentDescription = AppStrings.saveProjectBtn(lang),
                                        tint = AccentCyan,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = AppStrings.saveProjectBtn(lang),
                                        color = TextPrimary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            // Compact Canvas Metadata & Active Look Pill
                            activeBmp?.let { bmp ->
                                val lookName = uiState.activeLut?.name
                                    ?: if (uiState.activePreset != com.example.model.FilterPresets.NONE) uiState.activePreset.name else null
                                val infoLabel = buildString {
                                    append("${bmp.width}×${bmp.height}")
                                    if (lookName != null) {
                                        append(" • ")
                                        append(lookName)
                                    } else if (activeEditsCount > 0) {
                                        append(" • ")
                                        append(AppStrings.activeEditsCount(activeEditsCount, lang))
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(DarkroomGlass)
                                        .border(
                                            1.dp,
                                            if (activeEditsCount > 0) AccentCyan.copy(alpha = 0.45f) else DarkroomPillBorder,
                                            RoundedCornerShape(18.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                        .testTag("canvas_info_badge"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (activeEditsCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .background(AccentCyan, CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = infoLabel,
                                        color = TextPrimary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                // Hold to Compare floating pill
                val compareScale by animateFloatAsState(
                    targetValue = if (uiState.isComparing) 0.93f else 1f,
                    animationSpec = StudioMotion.PressSpring,
                    label = "compare_pill_scale"
                )
                val compareBorder by animateColorAsState(
                    targetValue = if (uiState.isComparing) AccentAmber else DarkroomPillBorder,
                    animationSpec = tween(150),
                    label = "compare_pill_border"
                )
                AnimatedVisibility(
                    visible = !uiState.isSplitView && uiState.activeTab != EditorTab.CROP,
                    enter = fadeIn(tween(180)) + slideInVertically { it / 3 },
                    exit = fadeOut(tween(140)) + slideOutVertically { it / 3 },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(if (isLandscapeSideBySide) 12.dp else 16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = compareScale
                                scaleY = compareScale
                            }
                            .clip(RoundedCornerShape(24.dp))
                            .background(DarkroomGlass)
                            .border(1.dp, compareBorder, RoundedCornerShape(24.dp))
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        viewModel.setComparing(true)
                                        tryAwaitRelease()
                                        viewModel.setComparing(false)
                                    }
                                )
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("hold_to_compare_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Compare,
                                contentDescription = AppStrings.holdOriginal(lang),
                                tint = if (uiState.isComparing) AccentAmber else AccentCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.holdOriginal(lang),
                                color = if (uiState.isComparing) AccentAmber else TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                // Processing Indicator
                AnimatedVisibility(
                    visible = uiState.isProcessing,
                    enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.85f),
                    exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.85f),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(DarkroomGlass, RoundedCornerShape(16.dp))
                            .border(1.dp, DarkroomPillBorder, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = AccentCyan,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }

        val toolContentPane: @Composable (Modifier) -> Unit = { contentModifier ->
            AnimatedContent(
                targetState = uiState.activeTab,
                transitionSpec = {
                    val toRight = orderedTabs.indexOf(targetState) > orderedTabs.indexOf(initialState)
                    val slideIn = slideInHorizontally(
                        animationSpec = StudioMotion.SlideSpring
                    ) { width -> if (toRight) width / 8 else -width / 8 }
                    val slideOut = slideOutHorizontally(
                        animationSpec = tween(140)
                    ) { width -> if (toRight) -width / 10 else width / 10 }
                    (fadeIn(tween(200)) + slideIn) togetherWith (fadeOut(tween(140)) + slideOut)
                },
                modifier = contentModifier,
                label = "editor_tab_content"
            ) { tab ->
                val hapticsEnabled = uiState.settings.hapticFeedback
                when (tab) {
                    EditorTab.FILTERS -> FiltersPanel(
                        activePreset = uiState.activePreset,
                        filterIntensity = uiState.filterIntensity,
                        onSelectPreset = { viewModel.selectFilter(it) },
                        onIntensityChanged = { viewModel.setFilterIntensity(it) },
                        lang = lang,
                        hapticFeedback = hapticsEnabled,
                        onEditFinished = { viewModel.finishContinuousEdit() },
                        browserMode = uiState.filterBrowserMode,
                        onSelectBrowserMode = { viewModel.setFilterBrowserMode(it) },
                        customPresets = uiState.customPresets,
                        availableLuts = uiState.availableLuts,
                        activeLut = uiState.activeLut,
                        lutIntensity = uiState.lutIntensity,
                        onSelectLut = { viewModel.selectLut(it) },
                        onLutIntensityChanged = { viewModel.setLutIntensity(it) },
                        onApplyCustomPreset = { viewModel.applyCustomPreset(it) },
                        onShareCustomPreset = { preset ->
                            viewModel.shareCustomPreset(preset) { intent ->
                                runCatching { context.startActivity(intent) }
                            }
                        },
                        onDeleteCustomPreset = { viewModel.deleteCustomPreset(it) },
                        onShareLut = { lut ->
                            viewModel.shareLut(lut) { intent ->
                                runCatching { context.startActivity(intent) }
                            }
                        },
                        onDeleteLut = { viewModel.deleteCustomLut(it) },
                        onSavePresetClick = { showSavePresetDialog = true },
                        onImportPresetOrLutClick = {
                            importPresetLutLauncher.launch(arrayOf("*/*"))
                        }
                    )
                    EditorTab.RETOUCH -> RetouchPanel(
                        activeTool = uiState.activeRetouchTool,
                        brushRadius = uiState.brushRadius,
                        brushIntensity = uiState.brushIntensity,
                        onSelectTool = { viewModel.selectRetouchTool(it) },
                        onRadiusChanged = { viewModel.setBrushRadius(it) },
                        onIntensityChanged = { viewModel.setBrushIntensity(it) },
                        isEraser = uiState.isEraser,
                        onToggleEraser = { viewModel.toggleEraser() },
                        texturePreserve = uiState.texturePreserve,
                        onTexturePreserveChanged = { viewModel.setTexturePreserve(it) },
                        brushHardness = uiState.brushHardness,
                        onHardnessChanged = { viewModel.setBrushHardness(it) },
                        sculptMode = uiState.sculptMode,
                        onSelectSculptMode = { viewModel.selectSculptMode(it) },
                        hasRetouchEdits = uiState.hasRetouchEdits,
                        onResetRetouch = { viewModel.resetRetouchLayer() },
                        onAutoSkinSmooth = { viewModel.applyAutoSkinSmoothing() },
                        onOpenBackgroundBlur = { viewModel.openBackgroundBlurTool() },
                        lang = lang,
                        hapticFeedback = hapticsEnabled
                    )
                    EditorTab.ADJUST -> AdjustPanel(
                        adjustments = uiState.adjustments,
                        activeCategory = uiState.activeAdjustCategory,
                        isMagicEnhanced = uiState.isMagicEnhanced,
                        onSelectCategory = { viewModel.selectAdjustCategory(it) },
                        onAdjustmentsChanged = { viewModel.updateAdjustments(it) },
                        onReset = { viewModel.resetAdjustments() },
                        onAutoEnhance = { viewModel.magicEnhance() },
                        lang = lang,
                        hapticFeedback = hapticsEnabled,
                        onEditFinished = { viewModel.finishContinuousEdit() }
                    )
                    EditorTab.COLOR_GRADE -> ColorGradePanel(
                        colorGrade = uiState.colorGrade,
                        onSelectTone = { viewModel.selectColorGradeTone(it) },
                        onWheelChanged = { viewModel.updateActiveColorWheel(it) },
                        onBalanceChanged = { viewModel.updateColorGradeBalance(it) },
                        onResetWheel = { viewModel.resetActiveColorWheel() },
                        onResetAll = { viewModel.resetAllColorGrade() },
                        lang = lang,
                        hapticFeedback = hapticsEnabled,
                        onIntensityChanged = { viewModel.updateColorGradeIntensity(it) },
                        onApplyPreset = { viewModel.applyColorGradePreset(it) },
                        onEditFinished = { viewModel.finishContinuousEdit() }
                    )
                    EditorTab.CURVES -> CurvesPanel(
                        curves = uiState.curves,
                        onSelectChannel = { viewModel.selectCurveChannel(it) },
                        onCurveChanged = { viewModel.updateActiveCurve(it) },
                        onResetChannel = { viewModel.resetActiveCurve() },
                        lang = lang,
                        histogram = uiState.curvesHistogram,
                        hapticFeedback = hapticsEnabled,
                        onApplyPreset = { viewModel.applyCurvePreset(it) },
                        onResetAll = { viewModel.resetAllCurves() },
                        onEditFinished = { viewModel.finishContinuousEdit() }
                    )
                    EditorTab.HSL -> HslPanel(
                        hsl = uiState.hsl,
                        onSelectChannel = { viewModel.selectHslChannel(it) },
                        onAdjustmentChanged = { viewModel.updateHslAdjustment(it) },
                        onResetChannel = { viewModel.resetActiveHslChannel() },
                        lang = lang,
                        hapticFeedback = hapticsEnabled,
                        onEditFinished = { viewModel.finishContinuousEdit() }
                    )
                    EditorTab.CROP -> CropPanel(
                        onRotate = { viewModel.rotateClockwise() },
                        onRotateLeft = { viewModel.rotateCounterClockwise() },
                        onFlipH = { viewModel.flipHorizontal() },
                        onFlipV = { viewModel.flipVertical() },
                        selectedRatio = uiState.selectedCropRatio,
                        isRatioInverted = uiState.isCropRatioInverted,
                        cropRect = uiState.pendingCropRect,
                        straightenDegrees = uiState.pendingStraightenDegrees,
                        cropGridStyle = uiState.cropGridStyle,
                        onSelectRatio = { viewModel.selectCropRatio(it) },
                        onSwapRatioOrientation = { viewModel.swapCropRatioOrientation() },
                        onStraightenChanged = { viewModel.setPendingStraighten(it) },
                        onCycleGridStyle = { viewModel.cycleCropGridStyle() },
                        onApplyCrop = { viewModel.applyPendingCrop() },
                        onResetCrop = { viewModel.resetPendingCropRect() },
                        lang = lang,
                        hapticFeedback = hapticsEnabled
                    )
                    EditorTab.STAMPS -> StampPanel(
                        stamp = uiState.stamp,
                        activeFrame = uiState.activeFrame,
                        watermark = uiState.watermark,
                        onSelectStyle = { viewModel.selectStampStyle(it) },
                        onLabelChanged = { viewModel.setStampLabel(it) },
                        onSelectPosition = { viewModel.selectStampPosition(it) },
                        onSelectColor = { viewModel.selectStampColor(it) },
                        onOpacityChanged = { viewModel.setStampOpacity(it) },
                        onSizeChanged = { viewModel.setStampSize(it) },
                        onRotationChanged = { viewModel.setStampRotation(it) },
                        onToggleDate = { viewModel.toggleStampDate() },
                        onToggleFrameMargin = { viewModel.toggleStampFrameMargin() },
                        onSelectFrame = { viewModel.selectFrame(it) },
                        onApplyPreset = { viewModel.applyStampPreset(it) },
                        onReset = { viewModel.resetStamp() },
                        onToggleWatermark = { viewModel.toggleWatermark(it) },
                        onUpdateWatermark = { coalesce, updater -> viewModel.updateWatermark(coalesce, updater) },
                        onEditFinished = { viewModel.finishContinuousEdit() },
                        lang = lang,
                        hapticFeedback = hapticsEnabled
                    )
                }
            }
        }

        val hasTabEditsFor: (EditorTab) -> Boolean = { tab ->
            when (tab) {
                EditorTab.FILTERS -> uiState.activePreset != com.example.model.FilterPresets.NONE || uiState.activeLut != null
                EditorTab.RETOUCH -> uiState.hasRetouchEdits
                EditorTab.ADJUST -> !uiState.adjustments.isDefault
                EditorTab.COLOR_GRADE -> !uiState.colorGrade.isDefault
                EditorTab.CURVES -> !uiState.curves.isDefault
                EditorTab.HSL -> !uiState.hsl.isDefault
                EditorTab.CROP -> !uiState.pendingCropRect.isFull ||
                    kotlin.math.abs(uiState.pendingStraightenDegrees) >= 0.1f
                EditorTab.STAMPS -> uiState.stamp.hasVisibleEffect ||
                    uiState.watermark.hasVisibleEffect ||
                    uiState.activeFrame != com.example.model.FrameStyle.NONE
            }
        }

        val magicBg by animateColorAsState(
            targetValue = if (uiState.isMagicEnhanced) AccentCyan else AccentCyan.copy(alpha = 0.14f),
            animationSpec = tween(160),
            label = "magic_enhance_bg"
        )
        val magicBorder by animateColorAsState(
            targetValue = if (uiState.isMagicEnhanced) AccentCyan else AccentCyan.copy(alpha = 0.48f),
            animationSpec = tween(160),
            label = "magic_enhance_border"
        )

        if (isLandscapeSideBySide) {
            // ---------------------------------------------
            // LANDSCAPE STUDIO WORKSPACE (Canvas Left + Inspector Dock Right)
            // ---------------------------------------------
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = if (uiState.isZenFocusMode) 6.dp else 62.dp)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                canvasStageContent(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )

                val sideDockWidth by animateDpAsState(
                    targetValue = if (uiState.isToolDockCollapsed) 66.dp else expandedSideInspectorWidth,
                    animationSpec = StudioMotion.PanelHeightSpring,
                    label = "landscape_side_dock_width"
                )

                AnimatedVisibility(
                    visible = !uiState.isZenFocusMode,
                    enter = fadeIn(tween(180)) + slideInHorizontally { it / 3 },
                    exit = fadeOut(tween(140)) + slideOutHorizontally { it / 3 }
                ) {
                    Surface(
                        color = StudioSurface.copy(alpha = 0.96f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .width(sideDockWidth)
                            .fillMaxHeight()
                            .padding(end = 8.dp, bottom = 6.dp)
                            .border(
                                1.dp,
                                DarkroomPillBorder,
                                RoundedCornerShape(20.dp)
                            )
                            .testTag("landscape_inspector_dock")
                    ) {
                        if (uiState.isToolDockCollapsed) {
                            // Collapsed Slim Vertical Tool Rail
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(34.dp)
                                        .bounceClickable(pressedScale = 0.94f) {
                                            viewModel.toggleToolDockCollapsed()
                                        }
                                        .testTag("tool_dock_handle"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = AppStrings.dockToggleHint(true, lang),
                                        tint = AccentCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                        .fillMaxWidth()
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(magicBg)
                                        .border(1.dp, magicBorder, RoundedCornerShape(12.dp))
                                        .bounceClickable(
                                            enabled = !uiState.isProcessing && uiState.workingBitmap != null,
                                            pressedScale = 0.92f,
                                            onClick = { viewModel.magicEnhance() }
                                        )
                                        .testTag("magic_enhance_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoFixHigh,
                                        contentDescription = AppStrings.magicEnhance(lang),
                                        tint = if (uiState.isMagicEnhanced) Color.Black else AccentCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                        .height(1.dp)
                                        .background(StudioBorder.copy(alpha = 0.6f))
                                )

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState()),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    orderedTabs.forEach { tab ->
                                        val isSelected = uiState.activeTab == tab
                                        val hasTabEdits = hasTabEditsFor(tab)
                                        val tabTint by animateColorAsState(
                                            targetValue = if (isSelected) AccentCyan else if (hasTabEdits) TextPrimary else TextSecondary,
                                            animationSpec = tween(160),
                                            label = "rail_tab_tint_${tab.name}"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (isSelected) AccentCyan.copy(alpha = 0.16f) else Color.Transparent)
                                                .bounceClickable(pressedScale = 0.90f) {
                                                    viewModel.selectTab(tab)
                                                    viewModel.setToolDockCollapsed(false)
                                                }
                                                .testTag("tab_${tab.name.lowercase()}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = editorTabIcon(tab),
                                                contentDescription = editorTabLabel(tab, lang),
                                                tint = tabTint,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // Expanded Side Inspector Dock: Tab Strip Header + Full Height Tool Content
                            Column(modifier = Modifier.fillMaxSize()) {
                                val selectedTabIndex = orderedTabs.indexOf(uiState.activeTab).coerceAtLeast(0)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(StudioSurfaceVariant)
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(30.dp)
                                            .height(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .pointerInput(Unit) {
                                                var dragDelta = 0f
                                                detectHorizontalDragGestures(
                                                    onDragStart = { dragDelta = 0f },
                                                    onHorizontalDrag = { _, dx -> dragDelta += dx },
                                                    onDragEnd = {
                                                        if (dragDelta > 24f) {
                                                            viewModel.setToolDockCollapsed(true)
                                                        }
                                                    }
                                                )
                                            }
                                            .bounceClickable(pressedScale = 0.92f) {
                                                viewModel.toggleToolDockCollapsed()
                                            }
                                            .testTag("tool_dock_handle"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = AppStrings.dockToggleHint(false, lang),
                                            tint = TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    ScrollableTabRow(
                                        selectedTabIndex = selectedTabIndex,
                                        containerColor = StudioSurfaceVariant,
                                        contentColor = AccentCyan,
                                        edgePadding = 2.dp,
                                        modifier = Modifier.weight(1f),
                                        indicator = { tabPositions ->
                                            if (selectedTabIndex in tabPositions.indices) {
                                                TabRowDefaults.SecondaryIndicator(
                                                    Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                                                    color = AccentCyan,
                                                    height = 2.5.dp
                                                )
                                            }
                                        },
                                        divider = {}
                                    ) {
                                        orderedTabs.forEach { tab ->
                                            val isSelected = uiState.activeTab == tab
                                            val hasTabEdits = hasTabEditsFor(tab)
                                            val tabInteraction = remember { MutableInteractionSource() }
                                            val tabTint by animateColorAsState(
                                                targetValue = if (isSelected) AccentCyan else if (hasTabEdits) TextPrimary else TextSecondary,
                                                animationSpec = tween(180),
                                                label = "land_tab_tint_${tab.name}"
                                            )
                                            val icon = editorTabIcon(tab)
                                            val tabLabel = editorTabLabel(tab, lang)

                                            Tab(
                                                selected = isSelected,
                                                onClick = { viewModel.selectTab(tab) },
                                                interactionSource = tabInteraction,
                                                modifier = Modifier
                                                    .height(44.dp)
                                                    .pressBounce(tabInteraction, pressedScale = 0.92f)
                                                    .testTag("tab_${tab.name.lowercase()}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = icon,
                                                        contentDescription = tabLabel,
                                                        tint = tabTint,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Text(
                                                        text = tabLabel,
                                                        fontSize = 11.sp,
                                                        fontWeight = if (isSelected || hasTabEdits) FontWeight.Bold else FontWeight.Medium,
                                                        color = tabTint,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                    if (hasTabEdits) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .background(AccentCyan, CircleShape)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .padding(start = 4.dp, end = 4.dp)
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(magicBg)
                                            .border(1.dp, magicBorder, RoundedCornerShape(11.dp))
                                            .bounceClickable(
                                                enabled = !uiState.isProcessing && uiState.workingBitmap != null,
                                                pressedScale = 0.92f,
                                                onClick = { viewModel.magicEnhance() }
                                            )
                                            .padding(horizontal = 8.dp)
                                            .testTag("magic_enhance_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoFixHigh,
                                            contentDescription = AppStrings.magicEnhance(lang),
                                            tint = if (uiState.isMagicEnhanced) Color.Black else AccentCyan,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = AppStrings.magicEnhanceShort(lang),
                                            color = if (uiState.isMagicEnhanced) Color.Black else AccentCyan,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(StudioBorder.copy(alpha = 0.6f))
                                )

                                toolContentPane(
                                    Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // ---------------------------------------------
            // PORTRAIT / STACKED DARKROOM CANVAS & BOTTOM DOCK
            // ---------------------------------------------
            canvasStageContent(
                Modifier
                    .fillMaxSize()
                    .padding(
                        top = if (uiState.isZenFocusMode) 8.dp else 66.dp,
                        bottom = dockReservedBottom
                    )
            )
        }

        // ---------------------------------------------
        // FLOATING DARKROOM TOP COMMAND PILL
        // ---------------------------------------------
        AnimatedVisibility(
            visible = !uiState.isZenFocusMode,
            enter = fadeIn(tween(180)) + slideInVertically { -it / 2 },
            exit = fadeOut(tween(150)) + slideOutVertically { -it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(
                    horizontal = 10.dp,
                    vertical = if (isLandscapeSideBySide) 4.dp else 6.dp
                )
        ) {
            TopEditorBar(
                canUndo = uiState.canUndo,
                canRedo = uiState.canRedo,
                isSplitView = uiState.isSplitView,
                hasAnyEdits = activeEditsCount > 0,
                lang = lang,
                onNavigateHome = { viewModel.navigateTo(AppScreen.HOME) },
                onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                onOpenPicker = { viewModel.openEditorPhotoPicker() },
                onOpenCamera = { viewModel.openCamera() },
                onOpenSmartEnhance = { showSmartEnhanceSheet = true },
                onSaveProject = { showSaveProjectDialog = true },
                onOpenBatchExport = { viewModel.openBatchExportModal() },
                onToggleFocusMode = { viewModel.toggleZenFocusMode() },
                onOpenReorderTabs = { showReorderTabsModal = true },
                onResetAllEdits = { viewModel.resetAllEdits() },
                onOpenWhatsNew = { showWhatsNew = true },
                onCheckUpdates = { viewModel.checkForUpdates(openDialog = true) },
                onUndo = { viewModel.undo() },
                onRedo = { viewModel.redo() },
                onToggleSplit = { viewModel.toggleSplitView() },
                onShare = {
                    viewModel.shareImage { shareIntent ->
                        try {
                            context.startActivity(shareIntent)
                        } catch (_: Exception) {
                            Toast.makeText(context, AppStrings.statusShareFailed(lang, null), Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onSave = requestSaveAction
            )
        }

        // ---------------------------------------------
        // ZEN FOCUS MODE OVERLAY PILLS
        // ---------------------------------------------
        AnimatedVisibility(
            visible = uiState.isZenFocusMode,
            enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.92f),
            exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.92f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(DarkroomGlass)
                    .border(1.dp, AccentCyan.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                    .bounceClickable(pressedScale = 0.94f) { viewModel.setZenFocusMode(false) }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("zen_exit_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Visibility,
                    contentDescription = AppStrings.zenFocusExit(lang),
                    tint = AccentCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = AppStrings.zenFocusExit(lang),
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        AnimatedVisibility(
            visible = uiState.isZenFocusMode,
            enter = fadeIn(tween(220)) + slideInVertically { it / 2 },
            exit = fadeOut(tween(150)) + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(DarkroomGlass)
                    .border(1.dp, DarkroomPillBorder, RoundedCornerShape(18.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("zen_gesture_hint")
            ) {
                Text(
                    text = AppStrings.zenGestureHint(lang),
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // ---------------------------------------------
        // FLOATING BOTTOM TOOL DOCK (Portrait / Compact Stacked Mode)
        // ---------------------------------------------
        AnimatedVisibility(
            visible = !uiState.isZenFocusMode && !isLandscapeSideBySide,
            enter = fadeIn(tween(200)) + slideInVertically { it / 2 },
            exit = fadeOut(tween(150)) + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                color = StudioSurface.copy(alpha = 0.95f),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .border(
                        1.dp,
                        DarkroomPillBorder,
                        RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Draggable & clickable collapse handle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                var dragDelta = 0f
                                detectVerticalDragGestures(
                                    onDragStart = { dragDelta = 0f },
                                    onVerticalDrag = { _, dy -> dragDelta += dy },
                                    onDragEnd = {
                                        if (dragDelta > 28f) {
                                            viewModel.setToolDockCollapsed(true)
                                        } else if (dragDelta < -28f) {
                                            viewModel.setToolDockCollapsed(false)
                                        }
                                    }
                                )
                            }
                            .bounceClickable(pressedScale = 0.98f) {
                                viewModel.toggleToolDockCollapsed()
                            }
                            .padding(top = 6.dp, bottom = 4.dp)
                            .testTag("tool_dock_handle"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(34.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(TextSecondary.copy(alpha = 0.45f))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (uiState.isToolDockCollapsed) {
                                Icons.Default.KeyboardArrowUp
                            } else {
                                Icons.Default.KeyboardArrowDown
                            },
                            contentDescription = AppStrings.dockToggleHint(uiState.isToolDockCollapsed, lang),
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    val rawDrawerHeight = if (uiState.isToolDockCollapsed) {
                        0.dp
                    } else {
                        when (uiState.activeTab) {
                            EditorTab.COLOR_GRADE -> 336.dp
                            EditorTab.CURVES, EditorTab.CROP, EditorTab.STAMPS -> 324.dp
                            EditorTab.RETOUCH -> 304.dp
                            EditorTab.ADJUST -> if (
                                uiState.activeAdjustCategory == com.example.model.AdjustCategory.EFFECTS &&
                                (uiState.adjustments.backgroundBlur > 0f || uiState.adjustments.motionBlurIntensity > 0f)
                            ) 292.dp else 226.dp
                            EditorTab.HSL -> 215.dp
                            EditorTab.FILTERS -> when {
                                uiState.filterBrowserMode == com.example.model.FilterBrowserMode.FILTERS &&
                                    uiState.activePreset != com.example.model.FilterPresets.NONE -> 236.dp
                                uiState.filterBrowserMode == com.example.model.FilterBrowserMode.LUTS &&
                                    uiState.activeLut != null -> 228.dp
                                else -> 208.dp
                            }
                        }
                    }
                    val targetDrawerHeight = if (isCompactLandscape && !uiState.isToolDockCollapsed) {
                        minOf(rawDrawerHeight, maxLandscapeDrawerHeight)
                    } else {
                        rawDrawerHeight
                    }
                    val drawerHeight by animateDpAsState(
                        targetValue = targetDrawerHeight,
                        animationSpec = StudioMotion.PanelHeightSpring,
                        label = "tool_drawer_height"
                    )

                    if (drawerHeight > 2.dp) {
                        toolContentPane(
                            Modifier
                                .fillMaxWidth()
                                .height(drawerHeight)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(StudioBorder.copy(alpha = 0.6f))
                    )

                    // Main Category Tab Row + Pinned One-Tap Magic Enhance Action
                    val selectedTabIndex = orderedTabs.indexOf(uiState.activeTab).coerceAtLeast(0)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(StudioSurfaceVariant),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
                                .width(62.dp)
                                .height(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(magicBg)
                                .border(1.dp, magicBorder, RoundedCornerShape(14.dp))
                                .bounceClickable(
                                    enabled = !uiState.isProcessing && uiState.workingBitmap != null,
                                    pressedScale = 0.92f,
                                    onClick = { viewModel.magicEnhance() }
                                )
                                .testTag("magic_enhance_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoFixHigh,
                                contentDescription = AppStrings.magicEnhance(lang),
                                tint = if (uiState.isMagicEnhanced) Color.Black else AccentCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = AppStrings.magicEnhanceShort(lang),
                                color = if (uiState.isMagicEnhanced) Color.Black else AccentCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(34.dp)
                                .background(StudioBorder.copy(alpha = 0.7f))
                        )

                        ScrollableTabRow(
                            selectedTabIndex = selectedTabIndex,
                            containerColor = StudioSurfaceVariant,
                            contentColor = AccentCyan,
                            edgePadding = 4.dp,
                            modifier = Modifier.weight(1f),
                            indicator = { tabPositions ->
                                if (selectedTabIndex in tabPositions.indices) {
                                    TabRowDefaults.SecondaryIndicator(
                                        Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                                        color = AccentCyan,
                                        height = 3.dp
                                    )
                                }
                            },
                            divider = {}
                        ) {
                            orderedTabs.forEach { tab ->
                                val isSelected = uiState.activeTab == tab
                                val hasTabEdits = hasTabEditsFor(tab)
                                val tabInteraction = remember { MutableInteractionSource() }
                                val iconScale by animateFloatAsState(
                                    targetValue = if (isSelected) 1.14f else 1f,
                                    animationSpec = StudioMotion.PressSpring,
                                    label = "tab_icon_scale_${tab.name}"
                                )
                                val tabTint by animateColorAsState(
                                    targetValue = if (isSelected) AccentCyan else if (hasTabEdits) TextPrimary else TextSecondary,
                                    animationSpec = tween(180),
                                    label = "tab_tint_${tab.name}"
                                )
                                val icon = editorTabIcon(tab)
                                val tabLabel = editorTabLabel(tab, lang)

                                Tab(
                                    selected = isSelected,
                                    onClick = {
                                        viewModel.selectTab(tab)
                                        if (uiState.isToolDockCollapsed) {
                                            viewModel.setToolDockCollapsed(false)
                                        }
                                    },
                                    interactionSource = tabInteraction,
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = tabLabel,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected || hasTabEdits) FontWeight.Bold else FontWeight.Normal,
                                                color = tabTint,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                            if (hasTabEdits) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .background(AccentCyan, CircleShape)
                                                )
                                            }
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = tabLabel,
                                            tint = tabTint,
                                            modifier = Modifier
                                                .size(18.dp)
                                                .graphicsLayer {
                                                    scaleX = iconScale
                                                    scaleY = iconScale
                                                }
                                        )
                                    },
                                    modifier = Modifier
                                        .pressBounce(tabInteraction, pressedScale = 0.92f)
                                        .testTag("tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        }

        // Save Custom Preset Dialog
        if (showSavePresetDialog) {
            SavePresetDialog(
                lang = lang,
                onConfirm = { presetName ->
                    showSavePresetDialog = false
                    viewModel.saveCurrentAsCustomPreset(presetName)
                },
                onDismiss = { showSavePresetDialog = false }
            )
        }

        // In-Editor Reorder Tabs Modal
        if (showReorderTabsModal) {
            ReorderTabsModal(
                orderedTabs = orderedTabs,
                lang = lang,
                onMoveTab = { tab, delta -> viewModel.moveEditorTab(tab, delta) },
                onResetOrder = { viewModel.resetEditorTabOrder() },
                onDismiss = { showReorderTabsModal = false }
            )
        }

        // Photo Picker Modal
        if (uiState.showEditorPhotoPicker) {
            PhotoPickerModal(
                lang = lang,
                onDismiss = { viewModel.closeEditorPhotoPicker() },
                onOpenCamera = { viewModel.openCamera() },
                onSelectSamplePortrait = { viewModel.loadSamplePhoto(isPortrait = true) },
                onSelectSampleLandscape = { viewModel.loadSamplePhoto(isPortrait = false) },
                onImagePicked = { uri -> viewModel.loadFromUri(uri) }
            )
        }

        // What's New Modal
        if (showWhatsNew) {
            WhatsNewModal(
                lang = lang,
                upgradedFromVersion = uiState.upgradedFromVersion,
                onCheckUpdates = {
                    showWhatsNew = false
                    viewModel.checkForUpdates(openDialog = true)
                },
                onDismiss = { showWhatsNew = false }
            )
        }

        // Update Checker Modal
        if (uiState.showUpdateDialog) {
            UpdateCheckerModal(
                updateStatus = uiState.updateStatus,
                lastCheckedMillis = uiState.lastUpdateCheckMillis,
                lang = lang,
                apkDownloadState = uiState.apkDownloadState,
                onCheckAgain = { viewModel.checkForUpdates(openDialog = true) },
                onOpenWhatsNew = { showWhatsNew = true },
                onDownloadAndInstall = { onReady -> viewModel.downloadAndInstallUpdate(onReady) },
                onCancelDownload = { viewModel.cancelApkDownload() },
                onDismiss = { viewModel.dismissUpdateDialog() }
            )
        }

        // Save to Gallery Options Modal
        if (uiState.showSaveModal && uiState.displayBitmap != null) {
            SaveOptionsModal(
                displayBitmap = uiState.displayBitmap!!,
                initialFormat = uiState.settings.exportFormat,
                initialQuality = uiState.settings.jpegQuality,
                hasStamp = uiState.stamp.hasVisibleEffect,
                activeFrame = uiState.activeFrame,
                lang = lang,
                onSave = { filename, format, quality, resolution ->
                    viewModel.saveToGallery(
                        customFilename = filename,
                        format = format,
                        quality = quality,
                        targetMaxDimension = resolution
                    )
                },
                onDismiss = { viewModel.closeSaveModal() }
            )
        }

        // Smart Enhance Sheet (Offline Scene & Subject Tools)
        if (showSmartEnhanceSheet) {
            SmartEnhanceSheet(
                smartEnhance = uiState.smartEnhance,
                lang = lang,
                hapticFeedback = uiState.settings.hapticFeedback,
                onSelectMode = { viewModel.applySmartEnhanceMode(it) },
                onSubjectPopChanged = { viewModel.setSubjectPop(it) },
                onSubjectSmoothChanged = { viewModel.setSubjectSmooth(it) },
                onEditFinished = { viewModel.finishContinuousEdit() },
                onDismiss = { showSmartEnhanceSheet = false }
            )
        }

        // Save Editable Project Dialog
        if (showSaveProjectDialog) {
            val defaultProjectName = uiState.currentProjectTitle.ifBlank {
                "${AppStrings.sessionSourceLabel(uiState.sessionSource, lang)} Project"
            }
            SaveProjectDialog(
                dialogTitle = AppStrings.saveProjectDialogTitle(lang),
                initialTitle = defaultProjectName,
                confirmLabel = AppStrings.save(lang),
                lang = lang,
                onConfirm = { title ->
                    showSaveProjectDialog = false
                    viewModel.saveCurrentProject(title)
                },
                onDismiss = { showSaveProjectDialog = false }
            )
        }

        // Batch Filter & Watermark Export Modal
        if (uiState.showBatchExportModal) {
            BatchExportModal(
                batchState = uiState.batchExport,
                customPresets = uiState.customPresets,
                availableLuts = uiState.availableLuts,
                lang = lang,
                onPickPhotos = { viewModel.setBatchUris(it) },
                onUpdateConfig = { viewModel.updateBatchConfig(it) },
                onStartExport = { viewModel.startBatchExport() },
                onCancelExport = { viewModel.cancelBatchExport() },
                onDismiss = { viewModel.closeBatchExportModal() }
            )
        }

        // Save Success Modal
        if (uiState.showSaveSuccessModal && uiState.savedImageInfo != null) {
            SaveSuccessModal(
                savedInfo = uiState.savedImageInfo!!,
                lang = lang,
                onShare = {
                    viewModel.shareImage { shareIntent ->
                        try {
                            context.startActivity(shareIntent)
                        } catch (_: Exception) {
                            Toast.makeText(context, AppStrings.statusShareFailed(lang, null), Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onDismiss = { viewModel.closeSaveSuccessModal() }
            )
        }
        }
    }
}

@Composable
private fun TopEditorBar(
    canUndo: Boolean,
    canRedo: Boolean,
    isSplitView: Boolean,
    hasAnyEdits: Boolean,
    lang: com.example.model.AppLanguage,
    onNavigateHome: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPicker: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenSmartEnhance: () -> Unit,
    onSaveProject: () -> Unit,
    onOpenBatchExport: () -> Unit,
    onToggleFocusMode: () -> Unit,
    onOpenReorderTabs: () -> Unit,
    onResetAllEdits: () -> Unit,
    onOpenWhatsNew: () -> Unit,
    onCheckUpdates: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onToggleSplit: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(DarkroomGlass)
            .border(1.dp, DarkroomPillBorder, RoundedCornerShape(26.dp))
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Actions: Navigation, Edit History & Split View
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            val backInteraction = remember { MutableInteractionSource() }
            IconButton(
                onClick = onNavigateHome,
                interactionSource = backInteraction,
                modifier = Modifier
                    .width(36.dp)
                    .height(48.dp)
                    .pressBounce(backInteraction, pressedScale = 0.88f)
                    .testTag("editor_back_to_home")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = AppStrings.backToHome(lang),
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            val undoInteraction = remember { MutableInteractionSource() }
            val undoTint by animateColorAsState(
                targetValue = if (canUndo) TextPrimary else TextDisabled,
                animationSpec = tween(160),
                label = "undo_tint"
            )
            IconButton(
                onClick = onUndo,
                enabled = canUndo,
                interactionSource = undoInteraction,
                modifier = Modifier
                    .width(34.dp)
                    .height(48.dp)
                    .pressBounce(undoInteraction, pressedScale = 0.88f, enabled = canUndo)
                    .testTag("undo_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Undo,
                    contentDescription = AppStrings.undo(lang),
                    tint = undoTint,
                    modifier = Modifier.size(18.dp)
                )
            }

            val redoInteraction = remember { MutableInteractionSource() }
            val redoTint by animateColorAsState(
                targetValue = if (canRedo) TextPrimary else TextDisabled,
                animationSpec = tween(160),
                label = "redo_tint"
            )
            IconButton(
                onClick = onRedo,
                enabled = canRedo,
                interactionSource = redoInteraction,
                modifier = Modifier
                    .width(34.dp)
                    .height(48.dp)
                    .pressBounce(redoInteraction, pressedScale = 0.88f, enabled = canRedo)
                    .testTag("redo_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Redo,
                    contentDescription = AppStrings.redo(lang),
                    tint = redoTint,
                    modifier = Modifier.size(18.dp)
                )
            }

            val splitInteraction = remember { MutableInteractionSource() }
            val splitTint by animateColorAsState(
                targetValue = if (isSplitView) AccentCyan else TextSecondary,
                animationSpec = tween(180),
                label = "split_tint"
            )
            val splitBg by animateColorAsState(
                targetValue = if (isSplitView) AccentCyan.copy(alpha = 0.16f) else Color.Transparent,
                animationSpec = tween(180),
                label = "split_bg"
            )
            IconButton(
                onClick = onToggleSplit,
                interactionSource = splitInteraction,
                modifier = Modifier
                    .width(36.dp)
                    .height(48.dp)
                    .pressBounce(splitInteraction, pressedScale = 0.88f)
                    .testTag("toggle_split_view_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(splitBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.VerticalSplit,
                        contentDescription = AppStrings.splitView(lang),
                        tint = splitTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            val focusInteraction = remember { MutableInteractionSource() }
            IconButton(
                onClick = onToggleFocusMode,
                interactionSource = focusInteraction,
                modifier = Modifier
                    .width(34.dp)
                    .height(48.dp)
                    .pressBounce(focusInteraction, pressedScale = 0.88f)
                    .testTag("zen_focus_toggle_button")
            ) {
                Icon(
                    imageVector = Icons.Default.CenterFocusWeak,
                    contentDescription = AppStrings.zenFocusEnter(lang),
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Right Actions: Share, More Overflow Menu, and HERO SAVE BUTTON
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val shareInteraction = remember { MutableInteractionSource() }
            IconButton(
                onClick = onShare,
                interactionSource = shareInteraction,
                modifier = Modifier
                    .width(34.dp)
                    .height(48.dp)
                    .pressBounce(shareInteraction, pressedScale = 0.88f)
                    .testTag("share_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = AppStrings.share(lang),
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            // More Menu Dropdown
            Box {
                val moreInteraction = remember { MutableInteractionSource() }
                IconButton(
                    onClick = { showMenu = true },
                    interactionSource = moreInteraction,
                    modifier = Modifier
                        .width(34.dp)
                        .height(48.dp)
                        .pressBounce(moreInteraction, pressedScale = 0.88f)
                        .testTag("editor_more_options_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = AppStrings.moreOptions(lang),
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier
                        .background(StudioCard)
                        .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                ) {
                    DropdownMenuItem(
                        text = { Text(AppStrings.saveProjectBtn(lang), color = TextPrimary, fontSize = 13.sp) },
                        onClick = {
                            showMenu = false
                            onSaveProject()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.BookmarkAdd,
                                contentDescription = null,
                                tint = AccentCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier.testTag("editor_save_project_menu_item")
                    )
                    DropdownMenuItem(
                        text = { Text(AppStrings.smartEnhanceTitle(lang), color = TextPrimary, fontSize = 13.sp) },
                        onClick = {
                            showMenu = false
                            onOpenSmartEnhance()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = AccentAmber,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier.testTag("editor_smart_enhance_menu_item")
                    )
                    DropdownMenuItem(
                        text = { Text(AppStrings.batchExportCardTitle(lang), color = TextPrimary, fontSize = 13.sp) },
                        onClick = {
                            showMenu = false
                            onOpenBatchExport()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Collections,
                                contentDescription = null,
                                tint = AccentPurple,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier.testTag("editor_batch_export_menu_item")
                    )
                    DropdownMenuItem(
                        text = { Text(AppStrings.importPhoto(lang), color = TextPrimary, fontSize = 13.sp) },
                        onClick = {
                            showMenu = false
                            onOpenPicker()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                tint = AccentCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(AppStrings.cameraCapture(lang), color = TextPrimary, fontSize = 13.sp) },
                        onClick = {
                            showMenu = false
                            onOpenCamera()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = null,
                                tint = AccentCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(AppStrings.reorderTabsTitle(lang), color = TextPrimary, fontSize = 13.sp) },
                        onClick = {
                            showMenu = false
                            onOpenReorderTabs()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.SwapVert,
                                contentDescription = null,
                                tint = AccentCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier.testTag("editor_reorder_tabs_menu_item")
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = AppStrings.resetAllEditsLabel(lang),
                                color = if (hasAnyEdits) AccentAmber else TextDisabled,
                                fontSize = 13.sp
                            )
                        },
                        enabled = hasAnyEdits,
                        onClick = {
                            showMenu = false
                            onResetAllEdits()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = null,
                                tint = if (hasAnyEdits) AccentAmber else TextDisabled,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier.testTag("editor_reset_all_edits_menu_item")
                    )
                    DropdownMenuItem(
                        text = { Text(AppStrings.tabSettings(lang), color = TextPrimary, fontSize = 13.sp) },
                        onClick = {
                            showMenu = false
                            onOpenSettings()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("${AppStrings.whatsNew(lang)} (v${BuildConfig.VERSION_NAME})", color = TextPrimary, fontSize = 13.sp) },
                        onClick = {
                            showMenu = false
                            onOpenWhatsNew()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = AccentCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(AppStrings.checkForUpdates(lang), color = TextPrimary, fontSize = 13.sp) },
                        onClick = {
                            showMenu = false
                            onCheckUpdates()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = null,
                                tint = AccentCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier.testTag("editor_check_updates_menu_item")
                    )
                }
            }

            // PRIMARY HERO SAVE BUTTON
            val saveInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = onSave,
                interactionSource = saveInteraction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyan,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(36.dp)
                    .padding(end = 4.dp)
                    .pressBounce(saveInteraction, pressedScale = 0.93f)
                    .testTag("save_photo_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = AppStrings.save(lang),
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
