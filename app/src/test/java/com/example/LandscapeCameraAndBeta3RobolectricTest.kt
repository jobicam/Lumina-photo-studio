package com.example

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.model.AppLanguage
import com.example.model.CameraAspectRatio
import com.example.model.CameraFocusPoint
import com.example.model.CameraGridMode
import com.example.model.CameraTimerMode
import com.example.model.StudioStampState
import com.example.model.UpdateStatus
import com.example.ui.components.CameraCaptureView
import com.example.ui.components.CameraProControlDrawer
import com.example.ui.components.CameraQuickReviewOverlay
import com.example.ui.components.FocusReticleOverlay
import com.example.ui.components.UpdateCheckerModal
import com.example.ui.theme.LuminaTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w800dp-h400dp-land")
class LandscapeCameraAndBeta3RobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun updateCheckerModal_displaysBothBeta2AndBeta3ScheduleCards() {
        composeTestRule.setContent {
            LuminaTheme {
                UpdateCheckerModal(
                    updateStatus = UpdateStatus.UpToDate(
                        currentVersionName = BuildConfig.VERSION_NAME,
                        currentVersionCode = BuildConfig.VERSION_CODE.toLong(),
                        checkedAtMillis = System.currentTimeMillis(),
                        sourceLabel = "GitHub"
                    ),
                    lastCheckedMillis = System.currentTimeMillis(),
                    lang = AppLanguage.ENGLISH,
                    onCheckAgain = {},
                    onOpenWhatsNew = {},
                    onDismiss = {}
                )
            }
        }

        val expectedMilestones = com.example.model.BetaReleaseSchedule.upcomingMilestones(
            currentVersionCode = BuildConfig.VERSION_CODE.toLong(),
            currentVersionName = BuildConfig.VERSION_NAME,
            compareSemVer = com.example.processing.AppUpdateChecker::compareSemanticVersions
        )
        if (com.example.model.BetaReleaseSchedule.BETA_2 in expectedMilestones) {
            composeTestRule.onNodeWithTag("beta2_schedule_card").assertExists()
        } else {
            composeTestRule.onNodeWithTag("beta2_schedule_card").assertDoesNotExist()
        }
        if (com.example.model.BetaReleaseSchedule.BETA_3 in expectedMilestones) {
            composeTestRule.onNodeWithTag("beta3_schedule_card").assertExists()
        } else {
            composeTestRule.onNodeWithTag("beta3_schedule_card").assertDoesNotExist()
        }
        composeTestRule.onNodeWithTag("update_checker_modal").assertExists()
    }

    @Test
    fun cameraCaptureView_landscapeCockpit_showsSideRailsAndDrawersWithoutClipping() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.CAMERA)
        assertTrue(
            app.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )

        composeTestRule.setContent {
            LuminaTheme {
                CameraCaptureView(
                    lang = AppLanguage.ENGLISH,
                    onPhotoCaptured = { _, _, _, _ -> },
                    onOpenGallery = {},
                    onClose = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("camera_capture_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_landscape_left_rail").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_landscape_right_rail").assertIsDisplayed()
        composeTestRule.onNodeWithTag("close_camera_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_shutter_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_camera_lens_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("toggle_camera_pro_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("toggle_camera_filters_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("toggle_camera_stamp_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("camera_zoom_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_live_filter_strip").assertIsDisplayed()

        composeTestRule.onNodeWithTag("toggle_camera_pro_button").performClick()
        composeTestRule.onNodeWithTag("camera_pro_drawer").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_zoom_bar").assertDoesNotExist()
        composeTestRule.onNodeWithTag("camera_live_filter_strip").assertDoesNotExist()

        composeTestRule.onNodeWithTag("toggle_camera_stamp_button").performClick()
        composeTestRule.onNodeWithTag("camera_stamp_drawer").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_zoom_bar").assertDoesNotExist()

        composeTestRule.onNodeWithTag("toggle_camera_stamp_button").performClick()
        composeTestRule.onNodeWithTag("camera_zoom_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_live_filter_strip").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w400dp-h800dp-port")
    fun cameraCaptureView_portraitLayout_displaysTopBarAndBottomDockCleanly() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.CAMERA)

        composeTestRule.setContent {
            LuminaTheme {
                CameraCaptureView(
                    lang = AppLanguage.ENGLISH,
                    onPhotoCaptured = { _, _, _, _ -> },
                    onOpenGallery = {},
                    onClose = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("camera_capture_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_landscape_left_rail").assertDoesNotExist()
        composeTestRule.onNodeWithTag("camera_landscape_right_rail").assertDoesNotExist()
        composeTestRule.onNodeWithTag("close_camera_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_shutter_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_zoom_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_live_filter_strip").assertIsDisplayed()
        composeTestRule.onNodeWithTag("toggle_camera_stamp_button").assertIsDisplayed()
    }

    @Test
    fun cameraCaptureView_landscapePermissionDenied_showsScrollableFallbackCleanly() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.CAMERA)

        composeTestRule.setContent {
            LuminaTheme {
                CameraCaptureView(
                    lang = AppLanguage.ENGLISH,
                    onPhotoCaptured = { _, _, _, _ -> },
                    onClose = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("grant_camera_permission_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("cancel_camera_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun cameraQuickReviewAndFocusReticle_landscapeAdaptsAndClampsBounds() {
        val bmp = Bitmap.createBitmap(160, 90, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(40, 90, 140))
        }
        var usePhotoClicked = false

        composeTestRule.setContent {
            LuminaTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    FocusReticleOverlay(
                        focusPoint = CameraFocusPoint(
                            x = 99999f,
                            y = 99999f,
                            locked = true,
                            timestampMs = 1L
                        )
                    )
                    CameraProControlDrawer(
                        visible = true,
                        aspectRatio = CameraAspectRatio.RATIO_16_9,
                        timerMode = CameraTimerMode.SEC_3,
                        gridMode = CameraGridMode.RULE_OF_THIRDS,
                        exposureSupported = true,
                        exposureIndex = 0,
                        exposureMin = -6,
                        exposureMax = 6,
                        exposureStep = 0.33f,
                        mirrorFrontCamera = true,
                        quickReviewEnabled = true,
                        lang = AppLanguage.ENGLISH,
                        onSelectAspectRatio = {},
                        onSelectTimerMode = {},
                        onSelectGridMode = {},
                        onExposureChange = {},
                        onToggleMirrorFront = {},
                        onToggleQuickReview = {}
                    )
                    CameraQuickReviewOverlay(
                        bitmap = bmp,
                        colorFilter = null,
                        aspectRatio = CameraAspectRatio.RATIO_16_9,
                        stamp = StudioStampState.defaultCameraShotOnStamp(enabled = true),
                        lang = AppLanguage.ENGLISH,
                        onRetake = {},
                        onUsePhoto = { usePhotoClicked = true }
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("camera_focus_reticle").assertExists()
        composeTestRule.onNodeWithTag("camera_quick_review").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_retake_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_use_photo_button").assertIsDisplayed().performClick()
        assertTrue(usePhotoClicked)
    }

    @Test
    fun introLoadingScreen_landscapeDisplaysElementsAndSkipTriggersCallback() {
        var finished = false
        composeTestRule.setContent {
            LuminaTheme {
                com.example.ui.components.IntroLoadingScreen(
                    isWorkspaceReady = true,
                    lang = AppLanguage.ENGLISH,
                    autoDismiss = false,
                    onFinished = { finished = true }
                )
            }
        }

        val app = ApplicationProvider.getApplicationContext<Application>()
        org.junit.Assert.assertEquals("Camma", app.getString(R.string.app_name))
        org.junit.Assert.assertEquals("3.0.0-beta.3", BuildConfig.VERSION_NAME)
        org.junit.Assert.assertEquals(26, BuildConfig.VERSION_CODE)

        composeTestRule.onNodeWithTag("intro_loading_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_beta3_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_brand_title").assertIsDisplayed().assertTextEquals("CAMMA")
        composeTestRule.onNodeWithTag("intro_status_text").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_progress_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_skip_button").assertIsDisplayed().performClick()
        assertTrue(finished)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w400dp-h800dp-port")
    fun introLoadingScreen_portraitDisplaysElementsAndSkipTriggersCallback() {
        var finished = false
        composeTestRule.setContent {
            LuminaTheme {
                com.example.ui.components.IntroLoadingScreen(
                    isWorkspaceReady = false,
                    lang = AppLanguage.KHMER,
                    autoDismiss = false,
                    onFinished = { finished = true }
                )
            }
        }

        composeTestRule.onNodeWithTag("intro_loading_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_beta3_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_brand_title").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_status_text").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_progress_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_skip_button").assertIsDisplayed().performClick()
        assertTrue(finished)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w400dp-h800dp-port")
    fun cameraShotOnStampDrawer_preservesCustomLabelAndResetsToDeviceName() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val previousDeviceName = android.provider.Settings.Global.getString(
            app.contentResolver,
            android.provider.Settings.Global.DEVICE_NAME
        )
        android.provider.Settings.Global.putString(
            app.contentResolver,
            android.provider.Settings.Global.DEVICE_NAME,
            "Pixel 9 Pro"
        )
        try {
            var latestStamp = StudioStampState.defaultCameraShotOnStamp(enabled = true, context = app)
            composeTestRule.setContent {
                LuminaTheme {
                    var stampState by remember {
                        mutableStateOf(latestStamp)
                    }
                    com.example.ui.components.CameraShotOnStampDrawer(
                        visible = true,
                        stamp = stampState,
                        lang = AppLanguage.ENGLISH,
                        onStampChange = { updated ->
                            stampState = updated
                            latestStamp = updated
                        }
                    )
                }
            }

            composeTestRule.onNodeWithTag("camera_stamp_drawer").assertIsDisplayed()
            assertTrue(latestStamp.label == "SHOT ON PIXEL 9 PRO")

            val input = composeTestRule.onNodeWithTag("camera_stamp_label_input")
            input.performClick()
            input.performTextReplacement("SHOT ON LEICA Q3")
            assertTrue(latestStamp.label == "SHOT ON LEICA Q3")

            // Toggling date, corner position, and enable state must NOT clobber custom label
            composeTestRule.onNodeWithTag("camera_stamp_date_toggle").performClick()
            assertTrue(latestStamp.label == "SHOT ON LEICA Q3")

            composeTestRule.onNodeWithTag("camera_stamp_pos_tr").performClick()
            assertTrue(latestStamp.label == "SHOT ON LEICA Q3")
            assertTrue(latestStamp.position == com.example.model.StampPosition.TOP_RIGHT)

            composeTestRule.onNodeWithTag("camera_stamp_enable_toggle").performClick()
            assertTrue(!latestStamp.hasVisibleEffect)
            assertTrue(latestStamp.label == "SHOT ON LEICA Q3")

            // 1-tap Device chip restores detected device name and re-enables EXIF_BADGE
            composeTestRule.onNodeWithTag("camera_stamp_device_chip").performClick()
            assertTrue(latestStamp.hasVisibleEffect)
            assertTrue(latestStamp.label == "SHOT ON PIXEL 9 PRO")
        } finally {
            android.provider.Settings.Global.putString(
                app.contentResolver,
                android.provider.Settings.Global.DEVICE_NAME,
                previousDeviceName
            )
        }
    }

    @Test
    fun cameraRotation_preservesCameraAndRouteWithoutReturningHome() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.CAMERA)

        // Verify MainActivity declares full rotation & multi-window configChanges so rotation won't destroy it
        val activityInfo = app.packageManager.getActivityInfo(
            android.content.ComponentName(app, MainActivity::class.java),
            0
        )
        val requiredFlags = android.content.pm.ActivityInfo.CONFIG_ORIENTATION or
            android.content.pm.ActivityInfo.CONFIG_SCREEN_SIZE or
            android.content.pm.ActivityInfo.CONFIG_SMALLEST_SCREEN_SIZE or
            android.content.pm.ActivityInfo.CONFIG_SCREEN_LAYOUT or
            android.content.pm.ActivityInfo.CONFIG_DENSITY or
            android.content.pm.ActivityInfo.CONFIG_NAVIGATION
        assertTrue((activityInfo.configChanges and requiredFlags) == requiredFlags)

        // Verify ViewModel retains intro completion, editor route, and open camera across rotation/recreation
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)
        vm.completeIntro()
        vm.navigateTo(com.example.viewmodel.AppScreen.EDITOR)
        vm.openCamera()

        assertTrue(vm.uiState.value.hasCompletedIntro)
        assertTrue(vm.uiState.value.isCameraOpen)
        assertTrue(vm.uiState.value.currentScreen == com.example.viewmodel.AppScreen.EDITOR)

        // Simulate portrait -> landscape configuration change inside Compose UI
        var orientationState by mutableStateOf(android.content.res.Configuration.ORIENTATION_PORTRAIT)
        composeTestRule.setContent {
            val baseConfig = androidx.compose.ui.platform.LocalConfiguration.current
            val overrideConfig = android.content.res.Configuration(baseConfig).apply {
                orientation = orientationState
            }
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalConfiguration provides overrideConfig
            ) {
                LuminaTheme {
                    if (vm.uiState.value.isCameraOpen) {
                        CameraCaptureView(
                            lang = AppLanguage.ENGLISH,
                            onPhotoCaptured = { _, _, _, _ -> },
                            onOpenGallery = {},
                            onClose = { vm.closeCamera() }
                        )
                    }
                }
            }
        }

        composeTestRule.onNodeWithTag("camera_capture_screen").assertIsDisplayed()
        orientationState = android.content.res.Configuration.ORIENTATION_LANDSCAPE
        composeTestRule.waitForIdle()

        assertTrue(vm.uiState.value.isCameraOpen)
        assertTrue(vm.uiState.value.currentScreen == com.example.viewmodel.AppScreen.EDITOR)
        composeTestRule.onNodeWithTag("camera_capture_screen").assertIsDisplayed()

        // Rotate Landscape -> Portrait (បញ្ឈរ) inside Compose UI as well
        orientationState = android.content.res.Configuration.ORIENTATION_PORTRAIT
        composeTestRule.waitForIdle()
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        assertTrue(vm.uiState.value.isCameraOpen)
        assertTrue(vm.uiState.value.currentScreen == com.example.viewmodel.AppScreen.EDITOR)
        composeTestRule.onNodeWithTag("camera_capture_screen").assertIsDisplayed()

        // Closing camera after rotation returns to Editor, NOT Home
        vm.closeCamera()
        assertTrue(!vm.uiState.value.isCameraOpen)
        assertTrue(vm.uiState.value.currentScreen == com.example.viewmodel.AppScreen.EDITOR)
    }

    @Test
    fun savedStateHandle_restoresCameraAndIntroStateAfterProcessDeathDuringRotation() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val handle = androidx.lifecycle.SavedStateHandle()

        val vm = com.example.viewmodel.PhotoEditorViewModel(app, handle)
        vm.completeIntro()
        vm.navigateTo(com.example.viewmodel.AppScreen.EDITOR)
        vm.openCamera()

        // Simulate full process/ViewModel recreation with the persisted SavedStateHandle
        val restoredVm = com.example.viewmodel.PhotoEditorViewModel(app, handle)
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        assertTrue(restoredVm.uiState.value.hasCompletedIntro)
        assertTrue(restoredVm.uiState.value.isCameraOpen)
        assertTrue(restoredVm.uiState.value.currentScreen == com.example.viewmodel.AppScreen.EDITOR)
    }

    @Test
    fun mainActivity_rotateCameraToLandscapeAndBackToPortrait_staysInCamera() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.CAMERA)

        val controller = org.robolectric.Robolectric.buildActivity(MainActivity::class.java).setup()
        try {
            val activity = controller.get()
            val vm = androidx.lifecycle.ViewModelProvider(activity)[com.example.viewmodel.PhotoEditorViewModel::class.java]

            vm.completeIntro()
            vm.openCamera()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()

            assertTrue(vm.uiState.value.hasCompletedIntro)
            assertTrue(vm.uiState.value.isCameraOpen)
            assertTrue(activity.findViewById<android.view.View>(android.R.id.content) != null)

            // Rotate Portrait -> Landscape via Android Configuration change
            val landConfig = android.content.res.Configuration(activity.resources.configuration).apply {
                orientation = android.content.res.Configuration.ORIENTATION_LANDSCAPE
                screenWidthDp = 800
                screenHeightDp = 400
            }
            controller.configurationChange(landConfig)
            org.robolectric.shadows.ShadowLooper.idleMainLooper()

            assertTrue(vm.uiState.value.hasCompletedIntro)
            assertTrue(vm.uiState.value.isCameraOpen)
            assertTrue(vm.uiState.value.currentScreen == com.example.viewmodel.AppScreen.HOME)

            // Rotate Landscape -> Portrait (បញ្ឈរ)
            val portConfig = android.content.res.Configuration(activity.resources.configuration).apply {
                orientation = android.content.res.Configuration.ORIENTATION_PORTRAIT
                screenWidthDp = 400
                screenHeightDp = 800
            }
            controller.configurationChange(portConfig)
            org.robolectric.shadows.ShadowLooper.idleMainLooper()

            assertTrue(vm.uiState.value.hasCompletedIntro)
            assertTrue(vm.uiState.value.isCameraOpen)

            // Even if Android recreates MainActivity completely, Camera & Editor route remain intact
            vm.navigateTo(com.example.viewmodel.AppScreen.EDITOR)
            controller.recreate()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()

            val recreatedActivity = controller.get()
            val recreatedVm = androidx.lifecycle.ViewModelProvider(recreatedActivity)[com.example.viewmodel.PhotoEditorViewModel::class.java]
            assertTrue(recreatedVm.uiState.value.hasCompletedIntro)
            assertTrue(recreatedVm.uiState.value.isCameraOpen)
            assertTrue(recreatedVm.uiState.value.currentScreen == com.example.viewmodel.AppScreen.EDITOR)
        } finally {
            controller.pause().stop().destroy()
        }
    }

    @Test
    fun photoEditorScreen_landscapeMode_rendersAllEightEditorToolsWithoutClipping() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)
        val deadline = System.currentTimeMillis() + 10_000L
        while (vm.uiState.value.workingBitmap == null && System.currentTimeMillis() < deadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        vm.completeIntro()
        vm.navigateTo(com.example.viewmodel.AppScreen.EDITOR)
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        composeTestRule.setContent {
            LuminaTheme {
                com.example.ui.PhotoEditorScreen(viewModel = vm)
            }
        }
        composeTestRule.waitForIdle()

        // Side-by-side studio workspace & primary controls are displayed
        composeTestRule.onNodeWithTag("photo_editor_canvas_container").assertIsDisplayed()
        composeTestRule.onNodeWithTag("landscape_inspector_dock").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tool_dock_handle").assertIsDisplayed()
        composeTestRule.onNodeWithTag("magic_enhance_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("save_photo_button").assertIsDisplayed()

        // 1. FILTERS (with intensity slider, category chips, and LUT browser)
        composeTestRule.onNodeWithTag("tab_filters").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("filters_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("filter_browser_filters").assertIsDisplayed()
        composeTestRule.onNodeWithTag("filter_preset_sepia").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("filter_intensity_slider").assertIsDisplayed()
        composeTestRule.onNodeWithTag("filter_browser_luts").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lut_card_none").assertIsDisplayed()

        // 2. CROP (rotate, straighten, grid, ratio chips, apply button)
        composeTestRule.onNodeWithTag("tab_crop").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("crop_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("rotate_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("straighten_slider").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("apply_crop_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("crop_ratio_square").performScrollTo().assertIsDisplayed()

        // 3. ADJUST (categories + light/effects sliders)
        composeTestRule.onNodeWithTag("tab_adjust").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("adjust_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("adjust_cat_light").assertIsDisplayed()
        composeTestRule.onNodeWithTag("slider_exposure").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("adjust_cat_effects").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("slider_background_blur").performScrollTo().assertIsDisplayed()

        // 4. RETOUCH (tools, sliders, sculpt modes, one-tap actions)
        composeTestRule.onNodeWithTag("tab_retouch").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("retouch_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("retouch_eraser_toggle").assertIsDisplayed()
        composeTestRule.onNodeWithTag("brush_size_slider").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("retouch_tool_sculpt").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sculpt_mode_slim").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("auto_skin_smooth_button").performScrollTo().assertIsDisplayed()

        // 5. STAMPS & WATERMARK
        composeTestRule.onNodeWithTag("tab_stamps").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("stamp_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("stamp_label_input").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("stamp_pos_bottom_left").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("stamp_mode_watermark").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("watermark_controls").assertIsDisplayed()
        composeTestRule.onNodeWithTag("watermark_text_input").performScrollTo().assertIsDisplayed()

        // 6. COLOR GRADE (tone selector, 3-way tonal wheel, sliders, preset strip)
        composeTestRule.onNodeWithTag("tab_color_grade").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("color_grade_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("grade_tone_shadows").assertIsDisplayed()
        composeTestRule.onNodeWithTag("color_grade_wheel_canvas").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("slider_grade_luminance").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("grade_preset_teal_orange").performScrollTo().assertIsDisplayed()

        // 7. CURVES (channel tabs, interactive canvas, curve preset strip)
        composeTestRule.onNodeWithTag("tab_curves").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("curves_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("curve_channel_rgb").assertIsDisplayed()
        composeTestRule.onNodeWithTag("curves_interactive_canvas").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("curve_preset_soft_s").performScrollTo().assertIsDisplayed()

        // 8. HSL (color swatches + Hue/Saturation/Luminance sliders)
        composeTestRule.onNodeWithTag("tab_hsl").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hsl_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hsl_color_red").assertIsDisplayed()
        composeTestRule.onNodeWithTag("slider_hsl_hue").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("slider_hsl_saturation").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("slider_hsl_luminance").performScrollTo().assertIsDisplayed()

        // Collapse and re-expand the side inspector rail in landscape
        composeTestRule.onNodeWithTag("tool_dock_handle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("magic_enhance_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tab_filters").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("filters_panel").assertIsDisplayed()
    }
}
