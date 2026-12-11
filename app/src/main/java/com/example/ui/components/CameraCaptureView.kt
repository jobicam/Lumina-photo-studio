package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Matrix
import android.hardware.display.DisplayManager
import android.os.SystemClock
import android.util.Size
import android.view.OrientationEventListener
import android.view.Surface
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashAuto
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.CancellationException
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.AppLanguage
import com.example.model.CameraAspectRatio
import com.example.model.CameraFlashMode
import com.example.model.CameraFocusPoint
import com.example.model.CameraGridMode
import com.example.model.CameraStudioUtils
import com.example.model.CameraTimerMode
import com.example.model.FilterCategory
import com.example.model.FilterPreset
import com.example.model.FilterPresets
import com.example.model.StudioStampState
import com.example.model.StudioStampStyle
import com.example.processing.BitmapProcessor
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

private data class PendingCameraShot(
    val bitmap: Bitmap,
    val preset: FilterPreset,
    val intensity: Float,
    val stamp: StudioStampState
)

private val StudioStampSaver = listSaver<StudioStampState, Any?>(
    save = {
        listOf(
            it.style.name,
            it.label,
            it.position.name,
            it.color.name,
            it.includeDate
        )
    },
    restore = { saved ->
        StudioStampState(
            style = StudioStampStyle.values().firstOrNull { it.name == saved.getOrNull(0) as? String }
                ?: StudioStampStyle.NONE,
            label = (saved.getOrNull(1) as? String) ?: StudioStampState.DEFAULT_STAMP_LABEL,
            position = com.example.model.StampPosition.values().firstOrNull { it.name == saved.getOrNull(2) as? String }
                ?: com.example.model.StampPosition.BOTTOM_LEFT,
            color = com.example.model.StampInkColor.values().firstOrNull { it.name == saved.getOrNull(3) as? String }
                ?: com.example.model.StampInkColor.WHITE,
            includeDate = (saved.getOrNull(4) as? Boolean) ?: true
        )
    }
)

private fun resolveDisplayRotation(
    context: Context,
    previewView: PreviewView,
    isLandscapeConfig: Boolean
): Int {
    previewView.display?.rotation?.let { return it }
    val defaultDisplayRotation = runCatching {
        ContextCompat.getDisplayOrDefault(context).rotation
    }.getOrNull()
    if (defaultDisplayRotation != null) return defaultDisplayRotation
    return if (isLandscapeConfig) Surface.ROTATION_90 else Surface.ROTATION_0
}

@Composable
fun CameraCaptureView(
    onPhotoCaptured: (Bitmap, FilterPreset, Float, StudioStampState) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    defaultFrontCamera: Boolean = false,
    defaultMirrorFrontCamera: Boolean = true,
    defaultCameraStamp: StudioStampState = StudioStampState(),
    onMirrorFrontCameraChanged: ((Boolean) -> Unit)? = null,
    onCameraStampChanged: ((StudioStampState) -> Unit)? = null,
    onOpenGallery: (() -> Unit)? = null,
    lang: AppLanguage = AppLanguage.SYSTEM
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (!isGranted) {
            Toast.makeText(context, AppStrings.cameraPermToast(lang), Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (!hasCameraPermission) {
        BackHandler { onClose() }
        // Permission Request Fallback Screen (adaptive & scrollable in landscape)
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(StudioBackground)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(StudioCard, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = null,
                        tint = AccentCyan,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = AppStrings.cameraPermTitle(lang),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = AppStrings.cameraPermDesc(lang),
                    fontSize = 14.sp,
                    color = TextSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("grant_camera_permission_button")
                ) {
                    Text(AppStrings.grantPermission(lang), color = Color.Black, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("cancel_camera_button")
                ) {
                    Text(AppStrings.cancel(lang), color = TextSecondary)
                }
            }
        }
        return
    }

    // Core CameraX State (preserved across Android 17 rotations & multi-window resizes)
    val configuration = LocalConfiguration.current
    val isLandscapeConfig = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val initialLens = if (defaultFrontCamera) CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK
    var lensFacing by rememberSaveable(defaultFrontCamera) { mutableIntStateOf(initialLens) }
    var flashMode by rememberSaveable { mutableStateOf(CameraFlashMode.OFF) }
    var previewUseCase by remember { mutableStateOf<Preview?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var imageAnalysisUseCase by remember { mutableStateOf<ImageAnalysis?>(null) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var isCapturing by remember { mutableStateOf(false) }
    var viewfinderSize by remember { mutableStateOf(IntSize.Zero) }

    // Pro Controls & Shot-On Stamp State
    var showProDrawer by rememberSaveable { mutableStateOf(false) }
    var showStampDrawer by rememberSaveable { mutableStateOf(false) }
    var cameraStamp by rememberSaveable(defaultCameraStamp, stateSaver = StudioStampSaver) {
        mutableStateOf(
            defaultCameraStamp.copy(
                label = StudioStampState.resolveCameraStampLabel(defaultCameraStamp.label, context)
            )
        )
    }
    var aspectRatio by rememberSaveable { mutableStateOf(CameraAspectRatio.FULL) }
    var timerMode by rememberSaveable { mutableStateOf(CameraTimerMode.OFF) }
    var gridMode by rememberSaveable { mutableStateOf(CameraGridMode.OFF) }
    var mirrorFrontCamera by rememberSaveable(defaultMirrorFrontCamera) { mutableStateOf(defaultMirrorFrontCamera) }
    var quickReviewEnabled by rememberSaveable { mutableStateOf(false) }

    // Optical Zoom & Hardware Exposure State
    var zoomRatio by rememberSaveable { mutableFloatStateOf(1.0f) }
    var minZoomRatio by remember { mutableFloatStateOf(1.0f) }
    var maxZoomRatio by remember { mutableFloatStateOf(4.0f) }
    var hasFlashUnit by remember { mutableStateOf(false) }
    var exposureSupported by remember { mutableStateOf(false) }
    var exposureIndex by rememberSaveable(lensFacing) { mutableIntStateOf(0) }
    var exposureMin by remember { mutableIntStateOf(0) }
    var exposureMax by remember { mutableIntStateOf(0) }
    var exposureStep by remember { mutableFloatStateOf(0.33f) }

    // Interactive Gesture & Capture Feedback State
    var focusPoint by remember { mutableStateOf<CameraFocusPoint?>(null) }
    var countdownSeconds by remember { mutableIntStateOf(0) }
    var showFrontScreenFlash by remember { mutableStateOf(false) }
    var showShutterBlink by remember { mutableStateOf(false) }
    var lensSwitchTurns by remember { mutableIntStateOf(0) }
    var pendingReviewShot by remember { mutableStateOf<PendingCameraShot?>(null) }

    // Live Filter Preview State (preserved across orientation changes)
    var selectedCategory by rememberSaveable { mutableStateOf(FilterCategory.ALL) }
    var selectedPresetId by rememberSaveable { mutableStateOf(FilterPresets.NONE.id) }
    val selectedPreset = remember(selectedPresetId) {
        FilterPresets.ALL_PRESETS.firstOrNull { it.id == selectedPresetId } ?: FilterPresets.NONE
    }
    var filterIntensity by rememberSaveable { mutableFloatStateOf(1.0f) }
    var showFilterStrip by rememberSaveable { mutableStateOf(true) }
    var livePreviewFrame by remember { mutableStateOf<Bitmap?>(null) }
    var isViewActive by remember { mutableStateOf(true) }

    BackHandler {
        when {
            pendingReviewShot != null -> {
                val bmp = pendingReviewShot?.bitmap
                pendingReviewShot = null
                if (bmp != null && !bmp.isRecycled) bmp.recycle()
            }
            countdownSeconds > 0 -> countdownSeconds = 0
            showStampDrawer -> showStampDrawer = false
            showProDrawer -> showProDrawer = false
            else -> onClose()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            isViewActive = false
            livePreviewFrame = null
            val pending = pendingReviewShot?.bitmap
            pendingReviewShot = null
            if (pending != null && !pending.isRecycled) pending.recycle()
        }
    }

    val hasActiveFilter by rememberUpdatedState(selectedPreset != FilterPresets.NONE && filterIntensity > 0.01f)
    val needThumbFrames by rememberUpdatedState(showFilterStrip)
    val activeLensFacing by rememberUpdatedState(lensFacing)
    val currentMirrorFront by rememberUpdatedState(mirrorFrontCamera)

    val captureExecutor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(captureExecutor) {
        onDispose {
            captureExecutor.shutdownNow()
        }
    }

    LaunchedEffect(showFilterStrip, selectedPreset, filterIntensity) {
        if (!showFilterStrip && (selectedPreset == FilterPresets.NONE || filterIntensity <= 0.01f)) {
            livePreviewFrame = null
        }
    }

    val thumbnailColorFilters = remember {
        FilterPresets.ALL_PRESETS.associate { preset ->
            val androidMatrix = BitmapProcessor.buildPresetColorMatrix(preset, 1.0f)
            preset.id to ColorFilter.colorMatrix(ColorMatrix(androidMatrix.array))
        }
    }

    val activeColorFilter = remember(selectedPreset, filterIntensity) {
        if (selectedPreset == FilterPresets.NONE || filterIntensity <= 0.01f) {
            null
        } else {
            val androidMatrix = BitmapProcessor.buildPresetColorMatrix(selectedPreset, filterIntensity)
            ColorFilter.colorMatrix(ColorMatrix(androidMatrix.array))
        }
    }

    val categoryPresets = remember(selectedCategory) {
        if (selectedCategory == FilterCategory.ALL) {
            FilterPresets.ALL_PRESETS
        } else {
            listOf(FilterPresets.NONE) + FilterPresets.ALL_PRESETS.filter { it.category == selectedCategory }
        }
    }

    val zoomPresets = remember(minZoomRatio, maxZoomRatio) {
        CameraStudioUtils.buildZoomPresets(minZoomRatio, maxZoomRatio)
    }

    val previewView = remember {
        PreviewView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    val applyZoomRatio: (Float) -> Unit = { target ->
        val clamped = target.coerceIn(minZoomRatio, maxZoomRatio)
        zoomRatio = clamped
        boundCamera?.cameraControl?.setZoomRatio(clamped)
    }

    val applyExposureIndex: (Int) -> Unit = { targetIndex ->
        val clamped = targetIndex.coerceIn(exposureMin, exposureMax)
        exposureIndex = clamped
        boundCamera?.cameraControl?.setExposureCompensationIndex(clamped)
    }

    // Auto-clear focus reticle after 2.8 seconds
    LaunchedEffect(focusPoint?.timestampMs) {
        val ts = focusPoint?.timestampMs ?: return@LaunchedEffect
        delay(2800L)
        if (focusPoint?.timestampMs == ts) {
            focusPoint = null
        }
    }

    // Sync Flash & Torch mode with bound CameraX session
    LaunchedEffect(flashMode, imageCapture, boundCamera, lensFacing, hasFlashUnit) {
        val isFront = lensFacing == CameraSelector.LENS_FACING_FRONT
        val captureFlash = when (flashMode) {
            CameraFlashMode.OFF -> ImageCapture.FLASH_MODE_OFF
            CameraFlashMode.AUTO -> ImageCapture.FLASH_MODE_AUTO
            CameraFlashMode.ON, CameraFlashMode.TORCH -> ImageCapture.FLASH_MODE_ON
        }
        imageCapture?.flashMode = captureFlash
        val enableTorch = !isFront && hasFlashUnit && flashMode == CameraFlashMode.TORCH
        runCatching { boundCamera?.cameraControl?.enableTorch(enableTorch) }
    }

    // Keep CameraX targetRotation synchronized on display, layout, attach & sensor changes (including 180° flips & multi-window)
    DisposableEffect(context, previewView, isLandscapeConfig) {
        val applyUseCaseRotation: (Int) -> Unit = { rotation ->
            runCatching {
                if (previewUseCase?.targetRotation != rotation) {
                    previewUseCase?.targetRotation = rotation
                }
                if (imageCapture?.targetRotation != rotation) {
                    imageCapture?.targetRotation = rotation
                }
                if (imageAnalysisUseCase?.targetRotation != rotation) {
                    imageAnalysisUseCase?.targetRotation = rotation
                }
            }
        }
        val syncUseCaseRotation = {
            val rotation = resolveDisplayRotation(context, previewView, isLandscapeConfig)
            applyUseCaseRotation(rotation)
        }

        val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val displayListener = object : DisplayManager.DisplayListener {
            override fun onDisplayAdded(displayId: Int) = Unit
            override fun onDisplayRemoved(displayId: Int) = Unit
            override fun onDisplayChanged(displayId: Int) {
                val viewDisplay = previewView.display
                    ?: runCatching { ContextCompat.getDisplayOrDefault(context) }.getOrNull()
                if (viewDisplay != null && viewDisplay.displayId == displayId) {
                    applyUseCaseRotation(viewDisplay.rotation)
                }
            }
        }
        runCatching { displayManager?.registerDisplayListener(displayListener, android.os.Handler(android.os.Looper.getMainLooper())) }

        val attachListener = object : android.view.View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: android.view.View) = syncUseCaseRotation()
            override fun onViewDetachedFromWindow(v: android.view.View) = Unit
        }
        val layoutListener = android.view.View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            syncUseCaseRotation()
        }
        previewView.addOnAttachStateChangeListener(attachListener)
        previewView.addOnLayoutChangeListener(layoutListener)

        val orientationListener = object : OrientationEventListener(context) {
            override fun onOrientationChanged(orientation: Int) {
                if (orientation == ORIENTATION_UNKNOWN) return
                val targetRot = when (orientation) {
                    in 45 until 135 -> Surface.ROTATION_270
                    in 135 until 225 -> Surface.ROTATION_180
                    in 225 until 315 -> Surface.ROTATION_90
                    else -> Surface.ROTATION_0
                }
                runCatching {
                    if (imageCapture?.targetRotation != targetRot) {
                        imageCapture?.targetRotation = targetRot
                    }
                    if (imageAnalysisUseCase?.targetRotation != targetRot) {
                        imageAnalysisUseCase?.targetRotation = targetRot
                    }
                }
            }
        }
        runCatching {
            if (orientationListener.canDetectOrientation()) {
                orientationListener.enable()
            }
        }

        syncUseCaseRotation()

        onDispose {
            runCatching { displayManager?.unregisterDisplayListener(displayListener) }
            previewView.removeOnAttachStateChangeListener(attachListener)
            previewView.removeOnLayoutChangeListener(layoutListener)
            runCatching { orientationListener.disable() }
        }
    }

    // Bind CameraX Use Cases (kept bound across rotations; targetRotation updates dynamically)
    DisposableEffect(lensFacing, lifecycleOwner) {
        var activeProvider: ProcessCameraProvider? = null
        var disposed = false
        val analysisExecutor = Executors.newSingleThreadExecutor()
        val mainExecutor = ContextCompat.getMainExecutor(context)
        var lastProcessedNs = 0L
        livePreviewFrame = null
        focusPoint = null
        if (lensFacing == CameraSelector.LENS_FACING_FRONT && flashMode == CameraFlashMode.TORCH) {
            flashMode = CameraFlashMode.OFF
        }

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            if (disposed) return@addListener
            try {
                val cameraProvider = cameraProviderFuture.get()
                activeProvider = cameraProvider
                val initialRotation = resolveDisplayRotation(context, previewView, isLandscapeConfig)

                val preview = Preview.Builder()
                    .setTargetRotation(initialRotation)
                    .build()
                    .also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                previewUseCase = preview

                val captureFlash = when (flashMode) {
                    CameraFlashMode.OFF -> ImageCapture.FLASH_MODE_OFF
                    CameraFlashMode.AUTO -> ImageCapture.FLASH_MODE_AUTO
                    CameraFlashMode.ON, CameraFlashMode.TORCH -> ImageCapture.FLASH_MODE_ON
                }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .setFlashMode(captureFlash)
                    .setTargetRotation(initialRotation)
                    .build()

                imageCapture = capture

                val preferredAnalysisSize = if (isLandscapeConfig) Size(960, 720) else Size(720, 960)
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                    .setTargetRotation(initialRotation)
                    .setResolutionSelector(
                        ResolutionSelector.Builder()
                            .setResolutionStrategy(
                                ResolutionStrategy(
                                    preferredAnalysisSize,
                                    ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER
                                )
                            )
                            .build()
                    )
                    .build()
                imageAnalysisUseCase = analysis

                analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                    try {
                        val activeFilter = hasActiveFilter
                        val thumbsNeeded = needThumbFrames
                        if (!disposed && (activeFilter || thumbsNeeded)) {
                            val minIntervalNs = if (activeFilter) 33_000_000L else 220_000_000L
                            val now = SystemClock.elapsedRealtimeNanos()
                            if (now - lastProcessedNs >= minIntervalNs) {
                                lastProcessedNs = now
                                val rotation = imageProxy.imageInfo.rotationDegrees
                                val raw = imageProxy.toBitmap()
                                val isFront = activeLensFacing == CameraSelector.LENS_FACING_FRONT
                                val shouldMirror = isFront && currentMirrorFront
                                val oriented = if (rotation != 0 || shouldMirror) {
                                    val matrix = Matrix()
                                    if (rotation != 0) {
                                        matrix.postRotate(rotation.toFloat())
                                    }
                                    if (shouldMirror) {
                                        matrix.postScale(-1f, 1f)
                                    }
                                    val transformed = Bitmap.createBitmap(
                                        raw, 0, 0, raw.width, raw.height, matrix, true
                                    )
                                    if (transformed !== raw) raw.recycle()
                                    transformed
                                } else {
                                    raw
                                }
                                val targetMaxDim = if (activeFilter) 480 else 180
                                val compact = BitmapProcessor.downscaleIfNeeded(oriented, targetMaxDim)
                                if (compact !== oriented) oriented.recycle()
                                if (!disposed) {
                                    mainExecutor.execute {
                                        if (!disposed) {
                                            livePreviewFrame = compact
                                        } else if (!compact.isRecycled) {
                                            compact.recycle()
                                        }
                                    }
                                } else if (!compact.isRecycled) {
                                    compact.recycle()
                                }
                            }
                        }
                    } catch (_: Exception) {
                    } finally {
                        imageProxy.close()
                    }
                }

                val cameraSelector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing)
                    .build()

                cameraProvider.unbindAll()
                val camera = try {
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        capture,
                        analysis
                    )
                } catch (_: Exception) {
                    // Fallback if a legacy device only supports 2 concurrent camera streams
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        capture
                    )
                }

                boundCamera = camera
                val zs = camera.cameraInfo.zoomState.value
                minZoomRatio = zs?.minZoomRatio ?: 1.0f
                maxZoomRatio = (zs?.maxZoomRatio ?: 4.0f).coerceAtLeast(minZoomRatio)
                val restoredZoom = zoomRatio.coerceIn(minZoomRatio, maxZoomRatio)
                zoomRatio = restoredZoom
                camera.cameraControl.setZoomRatio(restoredZoom)

                hasFlashUnit = camera.cameraInfo.hasFlashUnit()
                val exp = camera.cameraInfo.exposureState
                exposureSupported = exp.isExposureCompensationSupported
                exposureMin = exp.exposureCompensationRange.lower
                exposureMax = exp.exposureCompensationRange.upper
                exposureStep = exp.exposureCompensationStep.toFloat()
                val restoredExposure = exposureIndex.coerceIn(exposureMin, exposureMax)
                exposureIndex = restoredExposure
                if (exposureSupported && restoredExposure != 0) {
                    camera.cameraControl.setExposureCompensationIndex(restoredExposure)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, mainExecutor)

        onDispose {
            disposed = true
            boundCamera = null
            previewUseCase = null
            imageCapture = null
            imageAnalysisUseCase = null
            livePreviewFrame = null
            activeProvider?.unbindAll()
            analysisExecutor.shutdownNow()
        }
    }

    val executeCapture: () -> Unit = rememberUpdatedState {
        val capture = imageCapture
        if (capture != null && !isCapturing) {
            isCapturing = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            val appliedPreset = selectedPreset
            val appliedIntensity = filterIntensity
            val appliedAspect = aspectRatio
            val appliedStamp = cameraStamp
            val isFrontCapture = lensFacing == CameraSelector.LENS_FACING_FRONT
            val shouldMirrorSelfie = isFrontCapture && mirrorFrontCamera
            val needScreenFillFlash = isFrontCapture &&
                (flashMode == CameraFlashMode.ON || flashMode == CameraFlashMode.AUTO)

            coroutineScope.launch {
                try {
                    if (needScreenFillFlash) {
                        showFrontScreenFlash = true
                        delay(170L)
                    }
                    showShutterBlink = true
                    delay(75L)
                    showShutterBlink = false

                    val mainExec = ContextCompat.getMainExecutor(context)
                    capture.takePicture(
                        captureExecutor,
                        object : ImageCapture.OnImageCapturedCallback() {
                            override fun onCaptureSuccess(imageProxy: ImageProxy) {
                                val rotationDegrees = imageProxy.imageInfo.rotationDegrees
                                val rawBitmap = try {
                                    imageProxy.toBitmap()
                                } finally {
                                    imageProxy.close()
                                }

                                if (!isViewActive) {
                                    if (!rawBitmap.isRecycled) rawBitmap.recycle()
                                    mainExec.execute {
                                        showFrontScreenFlash = false
                                        isCapturing = false
                                    }
                                    return
                                }

                                val orientedBitmap = if (rotationDegrees != 0 || shouldMirrorSelfie) {
                                    val matrix = Matrix().apply {
                                        if (rotationDegrees != 0) {
                                            postRotate(rotationDegrees.toFloat())
                                        }
                                        if (shouldMirrorSelfie) {
                                            postScale(-1f, 1f)
                                        }
                                    }
                                    val transformed = Bitmap.createBitmap(
                                        rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true
                                    )
                                    if (transformed !== rawBitmap) rawBitmap.recycle()
                                    transformed
                                } else {
                                    rawBitmap
                                }

                                val finalBitmap = CameraStudioUtils.cropBitmapToAspectRatio(
                                    source = orientedBitmap,
                                    aspectRatio = appliedAspect
                                )
                                if (finalBitmap !== orientedBitmap && !orientedBitmap.isRecycled) {
                                    orientedBitmap.recycle()
                                }

                                mainExec.execute {
                                    showFrontScreenFlash = false
                                    isCapturing = false
                                    if (!isViewActive) {
                                        if (!finalBitmap.isRecycled) finalBitmap.recycle()
                                        return@execute
                                    }
                                    if (quickReviewEnabled) {
                                        val old = pendingReviewShot?.bitmap
                                        if (old != null && !old.isRecycled) old.recycle()
                                        pendingReviewShot = PendingCameraShot(
                                            bitmap = finalBitmap,
                                            preset = appliedPreset,
                                            intensity = appliedIntensity,
                                            stamp = appliedStamp
                                        )
                                    } else {
                                        onPhotoCaptured(finalBitmap, appliedPreset, appliedIntensity, appliedStamp)
                                    }
                                }
                            }

                            override fun onError(exception: ImageCaptureException) {
                                mainExec.execute {
                                    showFrontScreenFlash = false
                                    isCapturing = false
                                    if (!isViewActive) return@execute
                                    Toast.makeText(
                                        context,
                                        AppStrings.cameraCaptureFailed(lang, exception.localizedMessage),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    )
                } catch (t: Throwable) {
                    showFrontScreenFlash = false
                    showShutterBlink = false
                    isCapturing = false
                    if (t is CancellationException) throw t
                }
            }
        }
    }.value

    // Countdown Timer Driver
    LaunchedEffect(countdownSeconds) {
        if (countdownSeconds > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            delay(1000L)
            if (countdownSeconds > 1) {
                countdownSeconds -= 1
            } else if (countdownSeconds == 1) {
                countdownSeconds = 0
                executeCapture()
            }
        }
    }

    val currentApplyZoom by rememberUpdatedState(applyZoomRatio)
    val currentZoomRatio by rememberUpdatedState(zoomRatio)
    val currentBoundCamera by rememberUpdatedState(boundCamera)

    val livePreviewImageBitmap = remember(livePreviewFrame) {
        livePreviewFrame?.takeIf { !it.isRecycled }?.asImageBitmap()
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("camera_capture_screen")
    ) {
        val isLandscape = maxWidth > maxHeight
        val landscapeDrawerMaxH = (maxHeight - 62.dp).coerceAtLeast(160.dp)

        // 1. Hardware CameraX Preview + Live Filter Layer + Gesture Surface
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { newSize ->
                    if (newSize != viewfinderSize) {
                        viewfinderSize = newSize
                        focusPoint = null
                    }
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, zoomChange, _ ->
                        if (zoomChange != 1f) {
                            currentApplyZoom(currentZoomRatio * zoomChange)
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (showProDrawer || showStampDrawer) {
                            showProDrawer = false
                            showStampDrawer = false
                            return@detectTapGestures
                        }
                        val cam = currentBoundCamera
                        val factory = previewView.meteringPointFactory
                        val point = factory.createPoint(offset.x, offset.y)
                        val action = FocusMeteringAction.Builder(
                            point,
                            FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE or FocusMeteringAction.FLAG_AWB
                        )
                            .setAutoCancelDuration(3, TimeUnit.SECONDS)
                            .build()
                        val tapTimestamp = System.currentTimeMillis()
                        focusPoint = CameraFocusPoint(
                            x = offset.x,
                            y = offset.y,
                            locked = false,
                            timestampMs = tapTimestamp
                        )
                        val future = cam?.cameraControl?.startFocusAndMetering(action)
                        future?.addListener({
                            runCatching {
                                val res = future.get()
                                if (focusPoint?.timestampMs == tapTimestamp) {
                                    focusPoint = focusPoint?.copy(locked = res.isFocusSuccessful)
                                }
                            }
                        }, ContextCompat.getMainExecutor(context))
                    }
                }
        ) {
            AndroidView(
                factory = { previewView },
                update = { view ->
                    val rot = resolveDisplayRotation(context, view, isLandscapeConfig)
                    runCatching {
                        if (previewUseCase?.targetRotation != rot) previewUseCase?.targetRotation = rot
                        if (imageCapture?.targetRotation != rot) imageCapture?.targetRotation = rot
                        if (imageAnalysisUseCase?.targetRotation != rot) imageAnalysisUseCase?.targetRotation = rot
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Real-time GPU ColorMatrix-filtered Live Viewfinder overlay when a filter preset is active
            if (selectedPreset != FilterPresets.NONE && livePreviewImageBitmap != null) {
                Image(
                    bitmap = livePreviewImageBitmap,
                    contentDescription = selectedPreset.name,
                    contentScale = ContentScale.Crop,
                    colorFilter = activeColorFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("camera_filtered_viewfinder")
                )
            }

            // Aspect Ratio Letterbox Mask & Viewfinder Guides
            CameraAspectRatioMask(aspectRatio = aspectRatio)

            // Composition Grid Overlay
            CameraGridOverlay(gridMode = gridMode, aspectRatio = aspectRatio)

            // Live WYSIWYG Shot-On Stamp Overlay
            CameraShotOnStampOverlay(stamp = cameraStamp, aspectRatio = aspectRatio)

            // Animated Tap-to-Focus Reticle
            FocusReticleOverlay(focusPoint = focusPoint)
        }

        // Front Screen Fill-Flash Overlay
        AnimatedVisibility(
            visible = showFrontScreenFlash,
            enter = fadeIn(tween(80)),
            exit = fadeOut(tween(180))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xF5FFF8EA))
            )
        }

        // Brief Shutter Blink Feedback
        AnimatedVisibility(
            visible = showShutterBlink,
            enter = fadeIn(tween(40)),
            exit = fadeOut(tween(110))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.55f))
            )
        }

        val flashToggleAction = {
            val isRearWithFlash = lensFacing == CameraSelector.LENS_FACING_BACK && hasFlashUnit
            flashMode = when (flashMode) {
                CameraFlashMode.OFF -> CameraFlashMode.AUTO
                CameraFlashMode.AUTO -> CameraFlashMode.ON
                CameraFlashMode.ON -> if (isRearWithFlash) CameraFlashMode.TORCH else CameraFlashMode.OFF
                CameraFlashMode.TORCH -> CameraFlashMode.OFF
            }
        }
        val toggleProDrawerAction = {
            val next = !showProDrawer
            showProDrawer = next
            if (next) showStampDrawer = false
        }
        val toggleStampDrawerAction = {
            if (!cameraStamp.hasVisibleEffect) {
                val enabledStamp = cameraStamp.copy(
                    style = StudioStampStyle.EXIF_BADGE,
                    label = StudioStampState.resolveCameraStampLabel(cameraStamp.label, context)
                )
                cameraStamp = enabledStamp
                onCameraStampChanged?.invoke(enabledStamp)
                showStampDrawer = true
                showProDrawer = false
            } else {
                val next = !showStampDrawer
                showStampDrawer = next
                if (next) showProDrawer = false
            }
        }
        val shutterClickAction = {
            if (countdownSeconds > 0) {
                countdownSeconds = 0
            } else if (timerMode != CameraTimerMode.OFF) {
                countdownSeconds = timerMode.seconds
            } else {
                executeCapture()
            }
        }
        val switchLensAction = {
            lensSwitchTurns += 1
            lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                CameraSelector.LENS_FACING_FRONT
            } else {
                CameraSelector.LENS_FACING_BACK
            }
        }
        val proHighlighted = showProDrawer ||
            aspectRatio != CameraAspectRatio.FULL ||
            timerMode != CameraTimerMode.OFF ||
            gridMode != CameraGridMode.OFF ||
            exposureIndex != 0

        if (isLandscape) {
            // Landscape Left Utility Rail: Close, Flash, Pro Tools, Filters, Shot-On Stamp
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets.navigationBars)
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Start + WindowInsetsSides.Vertical)
                    )
                    .padding(start = 10.dp, top = 8.dp, bottom = 8.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.Black.copy(alpha = 0.44f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(28.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 6.dp, vertical = 8.dp)
                    .testTag("camera_landscape_left_rail"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CameraCloseButton(lang = lang, onClick = onClose)
                CameraFlashButton(flashMode = flashMode, lang = lang, onClick = flashToggleAction)
                CameraProToolsButton(
                    showProDrawer = showProDrawer,
                    proHighlighted = proHighlighted,
                    lang = lang,
                    onClick = toggleProDrawerAction
                )
                CameraFiltersToggleButton(
                    showFilterStrip = showFilterStrip,
                    lang = lang,
                    onClick = { showFilterStrip = !showFilterStrip }
                )
                val stampActive = cameraStamp.hasVisibleEffect
                IconButton(
                    onClick = toggleStampDrawerAction,
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            when {
                                showStampDrawer -> AccentCyan.copy(alpha = 0.90f)
                                stampActive -> AccentCyan.copy(alpha = 0.22f)
                                else -> Color.Black.copy(alpha = 0.55f)
                            },
                            CircleShape
                        )
                        .border(
                            width = 1.dp,
                            color = when {
                                showStampDrawer -> AccentCyan
                                stampActive -> AccentCyan.copy(alpha = 0.75f)
                                else -> Color.Transparent
                            },
                            shape = CircleShape
                        )
                        .testTag("toggle_camera_stamp_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = AppStrings.cameraShotOnTitle(lang),
                        tint = when {
                            showStampDrawer -> Color.Black
                            stampActive -> AccentCyan
                            else -> Color.White
                        }
                    )
                }
            }

            // Landscape Right Shutter Rail: Lens Switch, Primary Shutter, Gallery
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets.navigationBars)
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.End + WindowInsetsSides.Vertical)
                    )
                    .padding(end = 12.dp, top = 8.dp, bottom = 8.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.Black.copy(alpha = 0.44f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(32.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 10.dp)
                    .testTag("camera_landscape_right_rail"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CameraLensSwitchButton(
                    lensSwitchTurns = lensSwitchTurns,
                    onClick = switchLensAction
                )
                CameraShutterButton(
                    buttonSize = 72.dp,
                    countdownSeconds = countdownSeconds,
                    hasActiveFilter = selectedPreset != FilterPresets.NONE,
                    isCapturing = isCapturing,
                    timerMode = timerMode,
                    lang = lang,
                    onClick = shutterClickAction
                )
                if (onOpenGallery != null) {
                    CameraGalleryButton(lang = lang, onClick = onOpenGallery)
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }
            }

            val showBottomControls = !showProDrawer && !showStampDrawer

            // Landscape Top-Center Status Pills (clear of cutouts, nav bars, and side rails)
            CameraStatusPillsRow(
                selectedPreset = selectedPreset,
                aspectRatio = aspectRatio,
                timerMode = timerMode,
                lang = lang,
                onToggleFilterStrip = { showFilterStrip = !showFilterStrip },
                onToggleProDrawer = toggleProDrawerAction,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets.navigationBars)
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                    )
                    .padding(start = 76.dp, end = 98.dp, top = 8.dp)
            )

            // Landscape Floating Pro & Shot-On Drawers inside center safe zone
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(start = 76.dp, end = 98.dp, top = 46.dp, bottom = 10.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                CameraProControlDrawer(
                    visible = showProDrawer,
                    aspectRatio = aspectRatio,
                    timerMode = timerMode,
                    gridMode = gridMode,
                    exposureSupported = exposureSupported,
                    exposureIndex = exposureIndex,
                    exposureMin = exposureMin,
                    exposureMax = exposureMax,
                    exposureStep = exposureStep,
                    mirrorFrontCamera = mirrorFrontCamera,
                    quickReviewEnabled = quickReviewEnabled,
                    lang = lang,
                    onSelectAspectRatio = { aspectRatio = it },
                    onSelectTimerMode = { timerMode = it },
                    onSelectGridMode = { gridMode = it },
                    onExposureChange = { applyExposureIndex(it) },
                    onToggleMirrorFront = {
                        val updated = !mirrorFrontCamera
                        mirrorFrontCamera = updated
                        onMirrorFrontCameraChanged?.invoke(updated)
                    },
                    onToggleQuickReview = { quickReviewEnabled = !quickReviewEnabled },
                    modifier = Modifier.heightIn(max = landscapeDrawerMaxH)
                )

                CameraShotOnStampDrawer(
                    visible = showStampDrawer,
                    stamp = cameraStamp,
                    lang = lang,
                    onStampChange = { updated ->
                        cameraStamp = updated
                        onCameraStampChanged?.invoke(updated)
                    },
                    modifier = Modifier.heightIn(max = landscapeDrawerMaxH)
                )
            }

            // Landscape Center-Bottom Stack: Zoom Pills + Compact Filter Strip (yields to open drawers)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets.navigationBars)
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                    )
                    .padding(start = 76.dp, end = 98.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (showBottomControls) {
                    CameraZoomPillBar(
                        zoomRatio = zoomRatio,
                        presets = zoomPresets,
                        onSelectZoom = applyZoomRatio,
                        modifier = Modifier.padding(bottom = if (showFilterStrip) 6.dp else 4.dp)
                    )
                }

                CameraLiveFilterStrip(
                    visible = showFilterStrip && showBottomControls,
                    compact = true,
                    selectedPreset = selectedPreset,
                    filterIntensity = filterIntensity,
                    selectedCategory = selectedCategory,
                    categoryPresets = categoryPresets,
                    livePreviewImageBitmap = livePreviewImageBitmap,
                    activeColorFilter = activeColorFilter,
                    thumbnailColorFilters = thumbnailColorFilters,
                    lang = lang,
                    onIntensityChange = { filterIntensity = it },
                    onSelectCategory = { selectedCategory = it },
                    onSelectPreset = { selectedPresetId = it.id }
                )
            }
        } else {
            // 2. Portrait Top Studio Bar + Expandable Pro & Stamp Drawers
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CameraCloseButton(lang = lang, onClick = onClose)

                    CameraStatusPillsRow(
                        selectedPreset = selectedPreset,
                        aspectRatio = aspectRatio,
                        timerMode = timerMode,
                        lang = lang,
                        onToggleFilterStrip = { showFilterStrip = !showFilterStrip },
                        onToggleProDrawer = toggleProDrawerAction
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CameraProToolsButton(
                            showProDrawer = showProDrawer,
                            proHighlighted = proHighlighted,
                            lang = lang,
                            onClick = toggleProDrawerAction
                        )
                        CameraFiltersToggleButton(
                            showFilterStrip = showFilterStrip,
                            lang = lang,
                            onClick = { showFilterStrip = !showFilterStrip }
                        )
                        CameraFlashButton(
                            flashMode = flashMode,
                            lang = lang,
                            onClick = flashToggleAction
                        )
                    }
                }

                CameraProControlDrawer(
                    visible = showProDrawer,
                    aspectRatio = aspectRatio,
                    timerMode = timerMode,
                    gridMode = gridMode,
                    exposureSupported = exposureSupported,
                    exposureIndex = exposureIndex,
                    exposureMin = exposureMin,
                    exposureMax = exposureMax,
                    exposureStep = exposureStep,
                    mirrorFrontCamera = mirrorFrontCamera,
                    quickReviewEnabled = quickReviewEnabled,
                    lang = lang,
                    onSelectAspectRatio = { aspectRatio = it },
                    onSelectTimerMode = { timerMode = it },
                    onSelectGridMode = { gridMode = it },
                    onExposureChange = { applyExposureIndex(it) },
                    onToggleMirrorFront = {
                        val updated = !mirrorFrontCamera
                        mirrorFrontCamera = updated
                        onMirrorFrontCameraChanged?.invoke(updated)
                    },
                    onToggleQuickReview = { quickReviewEnabled = !quickReviewEnabled }
                )

                // Compact Sub-Row: Shot-On Camera Stamp Pill
                if (!showProDrawer) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val stampActive = cameraStamp.hasVisibleEffect
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    when {
                                        showStampDrawer -> AccentCyan.copy(alpha = 0.90f)
                                        stampActive -> Color(0xCC121722)
                                        else -> Color.Black.copy(alpha = 0.52f)
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = when {
                                        showStampDrawer -> AccentCyan
                                        stampActive -> AccentCyan.copy(alpha = 0.72f)
                                        else -> Color.White.copy(alpha = 0.20f)
                                    },
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable(onClick = toggleStampDrawerAction)
                                .padding(horizontal = 11.dp, vertical = 6.dp)
                                .semantics(mergeDescendants = true) {}
                                .testTag("toggle_camera_stamp_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = AppStrings.cameraShotOnTitle(lang),
                                tint = when {
                                    showStampDrawer -> Color.Black
                                    stampActive -> AccentCyan
                                    else -> Color.White.copy(alpha = 0.85f)
                                },
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (stampActive) {
                                    cameraStamp.resolvedStampLabel()
                                } else {
                                    AppStrings.cameraShotOnBadge(lang)
                                },
                                color = when {
                                    showStampDrawer -> Color.Black
                                    stampActive -> AccentCyan
                                    else -> Color.White
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                CameraShotOnStampDrawer(
                    visible = showStampDrawer,
                    stamp = cameraStamp,
                    lang = lang,
                    onStampChange = { updated ->
                        cameraStamp = updated
                        onCameraStampChanged?.invoke(updated)
                    }
                )
            }

            // 3. Portrait Bottom Stack: Zoom Bar + Live Filter Controls + Bottom Shutter Dock
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(
                        WindowInsets.navigationBars
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CameraZoomPillBar(
                    zoomRatio = zoomRatio,
                    presets = zoomPresets,
                    onSelectZoom = applyZoomRatio,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                CameraLiveFilterStrip(
                    visible = showFilterStrip,
                    compact = false,
                    selectedPreset = selectedPreset,
                    filterIntensity = filterIntensity,
                    selectedCategory = selectedCategory,
                    categoryPresets = categoryPresets,
                    livePreviewImageBitmap = livePreviewImageBitmap,
                    activeColorFilter = activeColorFilter,
                    thumbnailColorFilters = thumbnailColorFilters,
                    lang = lang,
                    onIntensityChange = { filterIntensity = it },
                    onSelectCategory = { selectedCategory = it },
                    onSelectPreset = { selectedPresetId = it.id },
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp, start = 28.dp, end = 28.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onOpenGallery != null) {
                        CameraGalleryButton(lang = lang, onClick = onOpenGallery)
                    } else {
                        Spacer(modifier = Modifier.size(48.dp))
                    }

                    CameraShutterButton(
                        buttonSize = 78.dp,
                        countdownSeconds = countdownSeconds,
                        hasActiveFilter = selectedPreset != FilterPresets.NONE,
                        isCapturing = isCapturing,
                        timerMode = timerMode,
                        lang = lang,
                        onClick = shutterClickAction
                    )

                    CameraLensSwitchButton(
                        lensSwitchTurns = lensSwitchTurns,
                        onClick = switchLensAction
                    )
                }
            }
        }

        // 4. Countdown Overlay
        if (countdownSeconds > 0) {
            CameraCountdownOverlay(
                secondsRemaining = countdownSeconds,
                lang = lang,
                onCancel = { countdownSeconds = 0 }
            )
        }

        // 5. Post-Capture Quick Review Overlay
        val reviewShot = pendingReviewShot
        if (reviewShot != null && !reviewShot.bitmap.isRecycled) {
            val reviewFilter = remember(reviewShot.preset, reviewShot.intensity) {
                if (reviewShot.preset == FilterPresets.NONE || reviewShot.intensity <= 0.01f) {
                    null
                } else {
                    val m = BitmapProcessor.buildPresetColorMatrix(reviewShot.preset, reviewShot.intensity)
                    ColorFilter.colorMatrix(ColorMatrix(m.array))
                }
            }
            CameraQuickReviewOverlay(
                bitmap = reviewShot.bitmap,
                colorFilter = reviewFilter,
                aspectRatio = aspectRatio,
                stamp = reviewShot.stamp,
                lang = lang,
                onRetake = {
                    val bmp = reviewShot.bitmap
                    pendingReviewShot = null
                    if (!bmp.isRecycled) bmp.recycle()
                },
                onUsePhoto = {
                    pendingReviewShot = null
                    onPhotoCaptured(
                        reviewShot.bitmap,
                        reviewShot.preset,
                        reviewShot.intensity,
                        reviewShot.stamp
                    )
                }
            )
        }
    }
}

@Composable
private fun CameraCloseButton(
    lang: AppLanguage,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
            .testTag("close_camera_button")
    ) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = AppStrings.cancel(lang),
            tint = Color.White
        )
    }
}

@Composable
private fun CameraFlashButton(
    flashMode: CameraFlashMode,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
            .testTag("toggle_flash_button")
    ) {
        val (flashIcon, flashColor) = when (flashMode) {
            CameraFlashMode.ON -> Icons.Default.FlashOn to AccentAmber
            CameraFlashMode.AUTO -> Icons.Default.FlashAuto to AccentCyan
            CameraFlashMode.TORCH -> Icons.Default.FlashlightOn to AccentAmber
            CameraFlashMode.OFF -> Icons.Default.FlashOff to Color.White
        }
        Icon(
            imageVector = flashIcon,
            contentDescription = AppStrings.cameraFlashLabel(flashMode, lang),
            tint = flashColor
        )
    }
}

@Composable
private fun CameraProToolsButton(
    showProDrawer: Boolean,
    proHighlighted: Boolean,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .background(
                if (showProDrawer) AccentPurple.copy(alpha = 0.34f)
                else if (proHighlighted) AccentPurple.copy(alpha = 0.18f)
                else Color.Black.copy(alpha = 0.55f),
                CircleShape
            )
            .border(
                width = 1.dp,
                color = if (proHighlighted) AccentPurple else Color.Transparent,
                shape = CircleShape
            )
            .testTag("toggle_camera_pro_button")
    ) {
        Icon(
            imageVector = Icons.Default.Tune,
            contentDescription = AppStrings.cameraProToolsLabel(lang),
            tint = if (proHighlighted) AccentPurple else Color.White
        )
    }
}

@Composable
private fun CameraFiltersToggleButton(
    showFilterStrip: Boolean,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .background(
                if (showFilterStrip) AccentCyan.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.55f),
                CircleShape
            )
            .border(
                width = 1.dp,
                color = if (showFilterStrip) AccentCyan else Color.Transparent,
                shape = CircleShape
            )
            .testTag("toggle_camera_filters_button")
    ) {
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = AppStrings.liveFilters(lang),
            tint = if (showFilterStrip) AccentCyan else Color.White
        )
    }
}

@Composable
private fun CameraGalleryButton(
    lang: AppLanguage,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
            .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
            .testTag("camera_gallery_button")
    ) {
        Icon(
            imageVector = Icons.Default.PhotoLibrary,
            contentDescription = AppStrings.cameraGalleryShortcut(lang),
            tint = Color.White
        )
    }
}

@Composable
private fun CameraLensSwitchButton(
    lensSwitchTurns: Int,
    onClick: () -> Unit
) {
    val switchRotation by animateFloatAsState(
        targetValue = lensSwitchTurns * 180f,
        animationSpec = spring(stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow),
        label = "camera_lens_switch_rot"
    )
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
            .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
            .testTag("switch_camera_lens_button")
    ) {
        Icon(
            imageVector = Icons.Default.Cameraswitch,
            contentDescription = "Switch Camera",
            tint = Color.White,
            modifier = Modifier.graphicsLayer { rotationZ = switchRotation }
        )
    }
}

@Composable
private fun CameraShutterButton(
    buttonSize: androidx.compose.ui.unit.Dp,
    countdownSeconds: Int,
    hasActiveFilter: Boolean,
    isCapturing: Boolean,
    timerMode: CameraTimerMode,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val shutterInteraction = remember { MutableInteractionSource() }
    val ringColor = when {
        countdownSeconds > 0 -> AccentAmber
        hasActiveFilter -> AccentCyan
        else -> Color.White.copy(alpha = 0.28f)
    }
    Box(
        modifier = Modifier
            .size(buttonSize)
            .pressBounce(shutterInteraction, pressedScale = 0.90f, enabled = !isCapturing)
            .clip(CircleShape)
            .background(ringColor.copy(alpha = 0.24f))
            .border(2.5.dp, ringColor, CircleShape)
            .padding(6.dp)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(
                interactionSource = shutterInteraction,
                indication = null,
                enabled = !isCapturing,
                onClick = onClick
            )
            .testTag("camera_shutter_button"),
        contentAlignment = Alignment.Center
    ) {
        when {
            isCapturing -> {
                CircularProgressIndicator(
                    color = Color.Black,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(30.dp)
                )
            }
            timerMode != CameraTimerMode.OFF -> {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = AppStrings.cameraTimerTitle(lang),
                    tint = Color.Black,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun CameraStatusPillsRow(
    selectedPreset: FilterPreset,
    aspectRatio: CameraAspectRatio,
    timerMode: CameraTimerMode,
    lang: AppLanguage,
    onToggleFilterStrip: () -> Unit,
    onToggleProDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(
                    if (selectedPreset != FilterPresets.NONE) AccentCyan.copy(alpha = 0.92f)
                    else Color.Black.copy(alpha = 0.55f)
                )
                .border(
                    width = 1.dp,
                    color = if (selectedPreset != FilterPresets.NONE) AccentCyan else Color.White.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(20.dp)
                )
                .clickable(onClick = onToggleFilterStrip)
                .padding(horizontal = 11.dp, vertical = 7.dp)
                .semantics(mergeDescendants = true) {}
                .testTag("camera_live_filter_badge")
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = AppStrings.liveFilters(lang),
                    tint = if (selectedPreset != FilterPresets.NONE) Color.Black else AccentCyan,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (selectedPreset == FilterPresets.NONE) AppStrings.liveFilters(lang) else selectedPreset.name,
                    color = if (selectedPreset != FilterPresets.NONE) Color.Black else Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        if (timerMode != CameraTimerMode.OFF || aspectRatio != CameraAspectRatio.FULL) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.62f))
                    .border(1.dp, AccentAmber.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                    .clickable(onClick = onToggleProDrawer)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (aspectRatio != CameraAspectRatio.FULL) {
                    Text(
                        text = aspectRatio.label,
                        color = AccentCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (timerMode != CameraTimerMode.OFF) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = AccentAmber,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = AppStrings.cameraTimerLabel(timerMode, lang),
                        color = AccentAmber,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraLiveFilterStrip(
    visible: Boolean,
    compact: Boolean,
    selectedPreset: FilterPreset,
    filterIntensity: Float,
    selectedCategory: FilterCategory,
    categoryPresets: List<FilterPreset>,
    livePreviewImageBitmap: ImageBitmap?,
    activeColorFilter: ColorFilter?,
    thumbnailColorFilters: Map<String, ColorFilter>,
    lang: AppLanguage,
    onIntensityChange: (Float) -> Unit,
    onSelectCategory: (FilterCategory) -> Unit,
    onSelectPreset: (FilterPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier
    ) {
        val trayShape = if (compact) RoundedCornerShape(18.dp) else RoundedCornerShape(0.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(trayShape)
                .background(Color.Black.copy(alpha = if (compact) 0.62f else 0.56f))
                .then(
                    if (compact) {
                        Modifier.border(1.dp, Color.White.copy(alpha = 0.14f), trayShape)
                    } else {
                        Modifier
                    }
                )
                .padding(vertical = if (compact) 6.dp else 8.dp)
                .testTag("camera_live_filter_strip"),
            verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 8.dp)
        ) {
            AnimatedVisibility(visible = selectedPreset != FilterPresets.NONE) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (compact) 12.dp else 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = AppStrings.cameraFilterStrengthLabel(lang),
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Slider(
                        value = filterIntensity,
                        onValueChange = { onIntensityChange(it.coerceIn(0.1f, 1.0f)) },
                        valueRange = 0.1f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = AccentCyan,
                            activeTrackColor = AccentCyan,
                            inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(if (compact) 24.dp else 28.dp)
                            .testTag("camera_filter_intensity_slider")
                    )
                    Text(
                        text = "${(filterIntensity * 100f).roundToInt()}%",
                        color = AccentCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = if (compact) 12.dp else 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterCategory.values().forEach { cat ->
                    val isCatSelected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isCatSelected) AccentCyan else Color.White.copy(alpha = 0.10f)
                            )
                            .clickable { onSelectCategory(cat) }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("camera_filter_cat_${cat.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = AppStrings.filterCategory(cat, lang),
                            color = if (isCatSelected) Color.Black else Color.White,
                            fontSize = 10.sp,
                            fontWeight = if (isCatSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = if (compact) 12.dp else 16.dp),
                horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
            ) {
                items(categoryPresets, key = { it.id }) { preset ->
                    val isSelected = selectedPreset.id == preset.id
                    val thumbFilter = if (isSelected && preset != FilterPresets.NONE) {
                        activeColorFilter
                    } else {
                        thumbnailColorFilters[preset.id]
                    }
                    CameraLiveFilterItem(
                        preset = preset,
                        liveFrame = livePreviewImageBitmap,
                        colorFilter = thumbFilter,
                        isSelected = isSelected,
                        compact = compact,
                        onClick = { onSelectPreset(preset) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraLiveFilterItem(
    preset: FilterPreset,
    liveFrame: ImageBitmap?,
    colorFilter: ColorFilter?,
    isSelected: Boolean,
    compact: Boolean = false,
    onClick: () -> Unit
) {
    val thumbSize = if (compact) 46.dp else 58.dp
    val itemWidth = if (compact) 56.dp else 66.dp
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(itemWidth)
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {}
            .testTag("camera_filter_${preset.id}")
    ) {
        Box(
            modifier = Modifier
                .size(thumbSize)
                .clip(RoundedCornerShape(if (compact) 10.dp else 12.dp))
                .background(
                    when {
                        preset.isSepia -> Color(0xFF704214)
                        preset.isGrayscale -> Color(0xFF424242)
                        preset.id == "high_contrast" -> Color(0xFF1A1A1A)
                        preset.category == FilterCategory.PORTRAIT -> Color(0xFFD49A89)
                        preset.category == FilterCategory.CINEMATIC -> Color(0xFF1E3A5F)
                        preset.category == FilterCategory.VINTAGE -> Color(0xFF8D6E63)
                        preset.category == FilterCategory.BLACK_WHITE -> Color(0xFF424242)
                        preset.category == FilterCategory.AESTHETIC -> Color(0xFF9575CD)
                        preset.category == FilterCategory.LANDSCAPE -> Color(0xFF2E7D32)
                        else -> Color(0xFF37474F)
                    }
                )
                .border(
                    width = if (isSelected) 2.5.dp else 1.dp,
                    color = if (isSelected) AccentCyan else StudioBorder,
                    shape = RoundedCornerShape(if (compact) 10.dp else 12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (liveFrame != null) {
                Image(
                    bitmap = liveFrame,
                    contentDescription = preset.name,
                    contentScale = ContentScale.Crop,
                    colorFilter = if (preset == FilterPresets.NONE) null else colorFilter,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = preset.name.take(3).uppercase(),
                    color = Color.White,
                    fontSize = if (compact) 11.sp else 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                        .size(if (compact) 14.dp else 16.dp)
                        .background(AccentCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(if (compact) 10.dp else 11.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(if (compact) 2.dp else 4.dp))

        Text(
            text = preset.name,
            color = if (isSelected) AccentCyan else Color.White,
            fontSize = if (compact) 9.sp else 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
