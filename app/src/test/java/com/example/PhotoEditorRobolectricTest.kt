package com.example

import android.graphics.Bitmap
import android.graphics.Color
import com.example.model.AdjustmentState
import com.example.model.RetouchStroke
import com.example.model.RetouchType
import com.example.model.StrokePoint
import com.example.processing.BitmapProcessor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PhotoEditorRobolectricTest {

    @org.junit.Before
    fun resetFileProviderCacheForIsolatedRobolectricTempDirs() {
        runCatching {
            val field = androidx.core.content.FileProvider::class.java.getDeclaredField("sCache")
            field.isAccessible = true
            (field.get(null) as? MutableMap<*, *>)?.clear()
        }
    }

    @Test
    fun testCalculateHistogram_tracksRgbAndLuminance() {
        val bmp = Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888)
        for (y in 0 until 20) {
            for (x in 0 until 20) {
                val color = if (x < 10) Color.rgb(220, 20, 20) else Color.rgb(20, 40, 210)
                bmp.setPixel(x, y, color)
            }
        }

        val hist = BitmapProcessor.calculateHistogram(bmp)
        assertEquals(256, hist.red.size)
        assertEquals(256, hist.green.size)
        assertEquals(256, hist.blue.size)
        assertEquals(256, hist.luminance.size)
        assertTrue(hist.maxCount >= 200)
        assertTrue("Red bin 220 should contain left half pixels", hist.red[220] == 200)
        assertTrue("Blue bin 210 should contain right half pixels", hist.blue[210] == 200)
    }

    @Test
    fun testRenderAdjustments_v2TonalControlsAndSharpness() {
        val bmp = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
        for (y in 0 until 32) {
            for (x in 0 until 32) {
                val v = ((x + y) * 4).coerceIn(20, 235)
                bmp.setPixel(x, y, Color.rgb(v, (v * 0.8f).toInt(), (v * 0.6f).toInt()))
            }
        }

        val adjusted = BitmapProcessor.renderAdjustments(
            source = bmp,
            adjustments = AdjustmentState(
                highlights = -40f,
                shadows = 45f,
                whites = 20f,
                blacks = -15f,
                vibrance = 35f,
                clarity = 30f,
                sharpness = 50f
            )
        )

        assertEquals(32, adjusted.width)
        assertEquals(32, adjusted.height)
        // Shadow pixel near (2,2) should be lifted noticeably vs source
        val origShadow = Color.red(bmp.getPixel(2, 2))
        val newShadow = Color.red(adjusted.getPixel(2, 2))
        assertTrue("Shadows slider should lift dark tones ($origShadow -> $newShadow)", newShadow > origShadow)
    }

    @Test
    fun testApplyPortraitSkinSmoothing_smoothsSkinAndPreservesNonSkin() {
        val bmp = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888)
        for (y in 0 until 24) {
            for (x in 0 until 24) {
                if (x < 12) {
                    // Alternating textured skin pixels
                    val delta = if ((x + y) % 2 == 0) 10 else -10
                    bmp.setPixel(x, y, Color.rgb(215 + delta, 165 + delta, 140 + delta))
                } else {
                    // Pure blue background
                    bmp.setPixel(x, y, Color.rgb(20, 80, 220))
                }
            }
        }

        val smoothed = BitmapProcessor.applyPortraitSkinSmoothing(bmp, intensity = 0.8f)

        // Blue non-skin pixel should remain unchanged
        assertEquals(Color.rgb(20, 80, 220), smoothed.getPixel(18, 12))

        // Skin pixel texture difference between adjacent pixels should reduce after smoothing
        val p1 = Color.red(smoothed.getPixel(5, 10))
        val p2 = Color.red(smoothed.getPixel(6, 10))
        assertTrue("Skin contrast should soften from 20 to smaller delta (was ${kotlin.math.abs(p1 - p2)})", kotlin.math.abs(p1 - p2) < 20)
    }

    @Test
    fun testApplyRetouchStroke_eyePopBrightensTargetRegion() {
        val bmp = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.rgb(70, 110, 150))

        val stroke = RetouchStroke(
            type = RetouchType.EYE_POP,
            points = listOf(StrokePoint(normX = 0.5f, normY = 0.5f)),
            radius = 30f,
            intensity = 1.0f
        )

        BitmapProcessor.applyRetouchStroke(bmp, stroke)
        val brightened = bmp.getPixel(20, 20)
        assertNotEquals("Eye Pop should enhance target pixel", Color.rgb(70, 110, 150), brightened)
        assertTrue("Eye Pop should lift target brightness", Color.blue(brightened) > 150)
    }

    @Test
    fun testComputeAutoEnhance_brightensUnderexposedPhoto() {
        val darkBmp = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888)
        darkBmp.eraseColor(Color.rgb(35, 30, 28))

        val enhanced = BitmapProcessor.computeAutoEnhance(darkBmp)
        assertTrue("Dark image should get positive exposure boost, was ${enhanced.exposure}", enhanced.exposure > 15f)
        assertTrue("Should boost vibrance", enhanced.vibrance > 0f)
    }

    @Test
    fun testStudioFramesAndSoftGlow_renderCorrectly() {
        val bmp = Bitmap.createBitmap(100, 80, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.rgb(90, 120, 150))

        val polaroid = BitmapProcessor.renderAdjustments(
            source = bmp,
            adjustments = AdjustmentState(softGlow = 60f),
            frameStyle = com.example.model.FrameStyle.POLAROID
        )
        assertTrue("Polaroid frame should add width padding", polaroid.width > bmp.width)
        assertTrue("Polaroid frame should add taller bottom margin", polaroid.height > bmp.height + (polaroid.width - bmp.width))

        val cinema = BitmapProcessor.applyStudioFrame(bmp, com.example.model.FrameStyle.CINEMA)
        assertEquals(bmp.width, cinema.width)
        assertEquals(bmp.height, cinema.height)
        assertEquals(Color.rgb(10, 10, 13), cinema.getPixel(50, 2))
    }

    @Test
    fun testBuildPresetColorMatrix_producesDistinctMatricesForLiveCameraPreview() {
        val identity = BitmapProcessor.buildPresetColorMatrix(com.example.model.FilterPresets.NONE)
        val grayscale = BitmapProcessor.buildPresetColorMatrix(com.example.model.FilterPresets.GRAYSCALE)
        val sepia = BitmapProcessor.buildPresetColorMatrix(com.example.model.FilterPresets.SEPIA)

        assertEquals(20, identity.array.size)
        assertEquals(1.0f, identity.array[0], 0.001f)
        assertTrue("Grayscale matrix should differ from identity", !identity.array.contentEquals(grayscale.array))
        assertTrue("Sepia matrix should differ from identity", !identity.array.contentEquals(sepia.array))
    }

    @Test
    fun testCropBitmap_aspectRatioPresetsAndCustomRegion() {
        val bmp = Bitmap.createBitmap(200, 100, Bitmap.Config.ARGB_8888)
        for (y in 0 until 100) {
            for (x in 0 until 200) {
                val color = if (x < 100) Color.rgb(200, 40, 40) else Color.rgb(40, 80, 220)
                bmp.setPixel(x, y, color)
            }
        }

        // 1:1 centered on 200x100 -> 100x100
        val squareRect = com.example.model.CropRect.fittedForAspectRatio(
            bmp.width, bmp.height, com.example.model.CropAspectRatio.SQUARE
        )
        val croppedSquare = BitmapProcessor.cropBitmap(bmp, squareRect)
        assertEquals(100, croppedSquare.width)
        assertEquals(100, croppedSquare.height)

        // 4:5 centered on 200x100 -> 80x100
        val rect45 = com.example.model.CropRect.fittedForAspectRatio(
            bmp.width, bmp.height, com.example.model.CropAspectRatio.PORTRAIT_4_5
        )
        val cropped45 = BitmapProcessor.cropBitmap(bmp, rect45)
        assertEquals(80, cropped45.width)
        assertEquals(100, cropped45.height)

        // 16:9 centered on 100x100 -> 100x56
        val rect169 = com.example.model.CropRect.fittedForAspectRatio(
            100, 100, com.example.model.CropAspectRatio.LANDSCAPE_16_9
        )
        val cropped169 = BitmapProcessor.cropBitmap(croppedSquare, rect169)
        assertEquals(100, cropped169.width)
        assertEquals(56, cropped169.height)

        // Custom right-half crop should preserve blue region pixels
        val rightHalf = BitmapProcessor.cropBitmap(
            bmp,
            com.example.model.CropRect(left = 0.55f, top = 0.1f, right = 0.95f, bottom = 0.9f)
        )
        assertEquals(80, rightHalf.width)
        assertEquals(80, rightHalf.height)
        assertEquals(Color.rgb(40, 80, 220), rightHalf.getPixel(10, 10))
    }

    @Test
    fun testAppUpdateChecker_verifiesInstalledPackageAndRejectsInvalidUrls() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val result = com.example.processing.AppUpdateChecker.checkForUpdate(context, "")
        assertTrue("Blank feed URL should verify installed build as UpToDate", result is com.example.model.UpdateStatus.UpToDate)
        val upToDate = result as com.example.model.UpdateStatus.UpToDate
        assertEquals(BuildConfig.VERSION_NAME, upToDate.currentVersionName)
        assertEquals(BuildConfig.VERSION_CODE.toLong(), upToDate.currentVersionCode)

        val invalidScheme = com.example.processing.AppUpdateChecker.checkForUpdate(context, "ftp://example.com/version.json")
        assertTrue("Non-HTTP(S) feed URL should return Error", invalidScheme is com.example.model.UpdateStatus.Error)

        val placeholderUrl = com.example.processing.AppUpdateChecker.checkForUpdate(
            context,
            "https://api.github.com/repos/<owner>/<repo>/releases/latest"
        )
        assertTrue("Placeholder URL should return Error", placeholderUrl is com.example.model.UpdateStatus.Error)
        if (!com.example.processing.AppUpdateChecker.isCustomLinkEnabled()) {
            val customFeedRejected = com.example.processing.AppUpdateChecker.checkForUpdate(
                context,
                "https://custom.example.com/version.json"
            )
            assertTrue("Custom feed URL should be disabled in Beta 1", customFeedRejected is com.example.model.UpdateStatus.Error)
        }
        assertFalse(com.example.processing.AppUpdateChecker.isCustomLinkEnabled("3.0.0-beta.1"))
        assertTrue(com.example.processing.AppUpdateChecker.isCustomLinkEnabled("3.0.0-beta.2"))
        assertTrue(com.example.processing.AppUpdateChecker.isCustomLinkEnabled("3.0.0-beta.3"))
        assertEquals(
            com.example.processing.AppUpdateChecker.DEFAULT_UPDATE_FEED_URL,
            com.example.processing.AppUpdateChecker.resolveEffectiveFeedUrl(
                "https://custom.example.com/version.json",
                "3.0.0-beta.1"
            )
        )
        assertEquals(
            "https://custom.example.com/version.json",
            com.example.processing.AppUpdateChecker.resolveEffectiveFeedUrl(
                "https://custom.example.com/version.json",
                "3.0.0-beta.3"
            )
        )

        assertEquals(
            "https://api.github.com/repos/jobicam/Lumina-photo-studio/releases/latest",
            com.example.processing.AppUpdateChecker.normalizeFeedUrl(
                com.example.processing.AppUpdateChecker.DEFAULT_UPDATE_FEED_URL
            )
        )
    }

    @Test
    fun testLocalizedGaussianSkinSmoothBrush_preservesTextureAndIsolation() {
        val base = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        for (y in 0 until 64) {
            for (x in 0 until 64) {
                if (x < 50) {
                    // Alternating high-frequency skin texture (delta = 24)
                    val delta = if ((x + y) % 2 == 0) 12 else -12
                    base.setPixel(x, y, Color.rgb(212 + delta, 162 + delta, 138 + delta))
                } else {
                    // Non-skin bright blue strip on right edge
                    base.setPixel(x, y, Color.rgb(20, 90, 230))
                }
            }
        }

        val noDetailBmp = base.copy(Bitmap.Config.ARGB_8888, true)
        val highDetailBmp = base.copy(Bitmap.Config.ARGB_8888, true)

        BitmapProcessor.applyRetouchStroke(
            noDetailBmp,
            RetouchStroke(
                type = RetouchType.SKIN_SMOOTH,
                points = listOf(StrokePoint(normX = 0.4f, normY = 0.5f)),
                radius = 50f,
                intensity = 0.9f,
                texturePreserve = 0.0f
            )
        )

        BitmapProcessor.applyRetouchStroke(
            highDetailBmp,
            RetouchStroke(
                type = RetouchType.SKIN_SMOOTH,
                points = listOf(StrokePoint(normX = 0.4f, normY = 0.5f)),
                radius = 50f,
                intensity = 0.9f,
                texturePreserve = 0.65f
            )
        )

        val cx = (0.4f * 64).toInt()
        val cy = (0.5f * 64).toInt()
        val noDetailDelta = kotlin.math.abs(
            Color.red(noDetailBmp.getPixel(cx, cy)) - Color.red(noDetailBmp.getPixel(cx + 1, cy))
        )
        val highDetailDelta = kotlin.math.abs(
            Color.red(highDetailBmp.getPixel(cx, cy)) - Color.red(highDetailBmp.getPixel(cx + 1, cy))
        )

        assertTrue("Skin smooth brush should soften checkerboard contrast below 24 (was $noDetailDelta)", noDetailDelta < 24)
        assertTrue(
            "Higher texturePreserve ($highDetailDelta) should keep more micro-texture than 0.0 ($noDetailDelta)",
            highDetailDelta > noDetailDelta
        )

        // Far corner skin pixel outside localized Gaussian brush radius should stay unchanged
        assertEquals(base.getPixel(2, 2), noDetailBmp.getPixel(2, 2))
        // Non-skin blue pixel inside/near right region should stay completely untouched
        assertEquals(Color.rgb(20, 90, 230), noDetailBmp.getPixel(55, 32))
    }

    @Test
    fun testUpgradeMigrationFromOldVersion_preservesSettingsAndRecordsPreviousVersion() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val settingsPrefs = app.getSharedPreferences("lumina_settings_prefs", android.content.Context.MODE_PRIVATE)
        val versionPrefs = app.getSharedPreferences("lumina_version_prefs", android.content.Context.MODE_PRIVATE)

        // Simulate a device upgrading from v2.4.0 (versionCode 10) with custom settings
        settingsPrefs.edit()
            .putString("app_language", "km")
            .putInt("jpeg_quality", 88)
            .putString("update_feed_url", "https://example.com/version.json")
            .putInt("last_migrated_version_code", 10)
            .commit()
        versionPrefs.edit()
            .putString("last_seen_version", "2.4.0+10")
            .remove("upgraded_from_version")
            .commit()

        val vm = com.example.viewmodel.PhotoEditorViewModel(app)
        val state = vm.uiState.value

        assertEquals(com.example.model.AppLanguage.KHMER, state.settings.appLanguage)
        assertEquals(88, state.settings.jpegQuality)
        if (!com.example.processing.AppUpdateChecker.isCustomLinkEnabled()) {
            assertEquals(com.example.processing.AppUpdateChecker.DEFAULT_UPDATE_FEED_URL, state.settings.updateFeedUrl)
            assertEquals(
                com.example.processing.AppUpdateChecker.DEFAULT_UPDATE_FEED_URL,
                settingsPrefs.getString("update_feed_url", null)
            )
            vm.updateSettings { it.copy(updateFeedUrl = "https://custom.example.com/feed.json") }
            assertEquals(
                com.example.processing.AppUpdateChecker.DEFAULT_UPDATE_FEED_URL,
                vm.uiState.value.settings.updateFeedUrl
            )
        } else {
            assertEquals("https://example.com/version.json", state.settings.updateFeedUrl)
            assertEquals(
                "https://example.com/version.json",
                settingsPrefs.getString("update_feed_url", null)
            )
            vm.updateSettings { it.copy(updateFeedUrl = "https://custom.example.com/feed.json") }
            assertEquals(
                "https://custom.example.com/feed.json",
                vm.uiState.value.settings.updateFeedUrl
            )
        }
        assertEquals("2.4.0", state.upgradedFromVersion)
        assertEquals(BuildConfig.VERSION_CODE, settingsPrefs.getInt("last_migrated_version_code", 0))
        assertTrue(BuildConfig.VERSION_NAME.startsWith("3.0.0"))
        assertTrue(BuildConfig.VERSION_CODE >= 24)
    }

    @Test
    fun testBackgroundBlur_blursOuterBackgroundWhileKeepingFocusSharp() {
        val bmp = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888)
        for (y in 0 until 120) {
            for (x in 0 until 120) {
                // High-contrast 4px checkerboard across entire frame (red/blue & bright/dark)
                val bright = (((x / 2) + (y / 2)) % 2) == 0
                val c = if (bright) Color.rgb(220, 225, 235) else Color.rgb(30, 50, 180)
                bmp.setPixel(x, y, c)
            }
        }

        val blurred = BitmapProcessor.renderAdjustments(
            source = bmp,
            adjustments = AdjustmentState(
                backgroundBlur = 90f,
                blurFocusX = 0.5f,
                blurFocusY = 0.5f,
                blurFocusRadius = 0.24f,
                blurProtectSubject = false
            )
        )

        fun patchContrast(b: Bitmap, startX: Int, startY: Int): Int {
            var maxL = 0
            var minL = 255
            for (dy in 0 until 8) {
                for (dx in 0 until 8) {
                    val p = b.getPixel(startX + dx, startY + dy)
                    val lum = (Color.red(p) + Color.green(p) + Color.blue(p)) / 3
                    if (lum > maxL) maxL = lum
                    if (lum < minL) minL = lum
                }
            }
            return maxL - minL
        }

        val centerContrast = patchContrast(blurred, 56, 56)
        val cornerContrast = patchContrast(blurred, 6, 6)

        assertTrue("Focus center should stay crisp (contrast=$centerContrast)", centerContrast > 120)
        assertTrue(
            "Background corner should be heavily blurred compared to focus center (corner=$cornerContrast, center=$centerContrast)",
            cornerContrast < centerContrast / 2
        )
    }

    @Test
    fun testBackgroundBlur_protectSubjectKeepsOffCenterSkinSharp() {
        val bmp = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888)
        for (y in 0 until 120) {
            for (x in 0 until 120) {
                if (x in 12..36 && y in 72..96) {
                    // Textured skin patch far from focal center (0.8, 0.2)
                    val delta = if (((x / 2) + (y / 2)) % 2 == 0) 24 else -24
                    bmp.setPixel(x, y, Color.rgb(212 + delta, 162 + delta, 138 + delta))
                } else {
                    val bright = (((x / 2) + (y / 2)) % 2) == 0
                    bmp.setPixel(x, y, if (bright) Color.rgb(210, 220, 235) else Color.rgb(25, 70, 195))
                }
            }
        }

        val unprotected = BitmapProcessor.applyBackgroundBlur(
            source = bmp,
            blurStrength = 90f,
            focusX = 0.80f,
            focusY = 0.20f,
            focusRadius = 0.20f,
            protectSubject = false
        )
        val protectedBmp = BitmapProcessor.applyBackgroundBlur(
            source = bmp,
            blurStrength = 90f,
            focusX = 0.80f,
            focusY = 0.20f,
            focusRadius = 0.20f,
            protectSubject = true
        )

        fun regionRange(b: Bitmap): Int {
            var maxR = 0
            var minR = 255
            for (y in 78..90) {
                for (x in 18..30) {
                    val r = Color.red(b.getPixel(x, y))
                    if (r > maxR) maxR = r
                    if (r < minR) minR = r
                }
            }
            return maxR - minR
        }

        val protectedRange = regionRange(protectedBmp)
        val unprotectedRange = regionRange(unprotected)
        assertTrue(
            "Protect Subject should preserve skin detail ($protectedRange) vs unprotected ($unprotectedRange)",
            protectedRange > unprotectedRange + 15
        )
    }

    @Test
    fun testViewModel_tabSelectionAndBackgroundBlurResetSplitViewAndPreserveInitialTab() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)

        // Wait briefly for init background sample load to settle cleanly
        val deadline = System.currentTimeMillis() + 5000L
        while (vm.uiState.value.workingBitmap == null && System.currentTimeMillis() < deadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        // Split view should auto-disable when switching to interactive Retouch or Crop tools
        vm.toggleSplitView()
        assertTrue(vm.uiState.value.isSplitView)
        vm.selectTab(com.example.viewmodel.EditorTab.RETOUCH)
        assertEquals(com.example.viewmodel.EditorTab.RETOUCH, vm.uiState.value.activeTab)
        assertTrue("Split view should turn off when entering Retouch", !vm.uiState.value.isSplitView)

        vm.toggleSplitView()
        assertTrue(vm.uiState.value.isSplitView)
        vm.selectTab(com.example.viewmodel.EditorTab.CROP)
        assertEquals(com.example.viewmodel.EditorTab.CROP, vm.uiState.value.activeTab)
        assertTrue("Split view should turn off when entering Crop", !vm.uiState.value.isSplitView)

        // Quick Background Blur shortcut should enable blur, switch to Effects, and disable split view
        vm.toggleSplitView()
        assertTrue(vm.uiState.value.isSplitView)
        vm.openBackgroundBlurTool()
        assertEquals(com.example.viewmodel.EditorTab.ADJUST, vm.uiState.value.activeTab)
        assertEquals(com.example.model.AdjustCategory.EFFECTS, vm.uiState.value.activeAdjustCategory)
        assertEquals(50f, vm.uiState.value.adjustments.backgroundBlur, 0.01f)
        assertTrue("Split view should turn off for tap-to-focus Background Blur", !vm.uiState.value.isSplitView)

        // Loading a sample photo with an explicit initialTab should keep that tab instead of reverting to FILTERS
        vm.loadSamplePhoto(
            isPortrait = false,
            autoNavigate = true,
            initialTab = com.example.viewmodel.EditorTab.CURVES
        )
        val navDeadline = System.currentTimeMillis() + 5000L
        while ((vm.uiState.value.currentScreen != com.example.viewmodel.AppScreen.EDITOR || vm.uiState.value.isProcessing) &&
            System.currentTimeMillis() < navDeadline
        ) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        assertEquals(com.example.viewmodel.AppScreen.EDITOR, vm.uiState.value.currentScreen)
        assertEquals(com.example.viewmodel.EditorTab.CURVES, vm.uiState.value.activeTab)
    }

    @Test
    fun testImageExporter_shareBitmapUsesContentUriAndPrunesStaleCacheFiles() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val cacheImages = java.io.File(app.cacheDir, "images").apply { mkdirs() }
        val staleFile = java.io.File(cacheImages, "lumina_share_stale.jpg").apply {
            writeBytes(byteArrayOf(1, 2, 3))
            setLastModified(System.currentTimeMillis() - 100_000_000L)
        }

        val bmp = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.CYAN)

        val result = kotlinx.coroutines.runBlocking {
            com.example.processing.ImageExporter.shareBitmap(app, bmp)
        }
        assertTrue("shareBitmap should succeed with FileProvider content URI", result.isSuccess)
        assertTrue("Expired share cache files (>24h) should be pruned", !staleFile.exists())

        val chooserIntent = result.getOrThrow()
        @Suppress("DEPRECATION")
        val targetIntent = chooserIntent.getParcelableExtra<android.content.Intent>(android.content.Intent.EXTRA_INTENT)
        @Suppress("DEPRECATION")
        val streamUri = targetIntent?.getParcelableExtra<android.net.Uri>(android.content.Intent.EXTRA_STREAM)
        assertEquals("content", streamUri?.scheme)
    }

    @Test
    fun testRetouchRestoreBrush_restoresOriginalPixelsAndSculptWarpsSmoothly() {
        val original = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        for (y in 0 until 64) {
            for (x in 0 until 64) {
                // Warm skin base with a vertical feature stripe at x == 32 for warp check
                val c = if (x == 32) Color.rgb(120, 70, 55) else Color.rgb(215, 165, 140)
                original.setPixel(x, y, c)
            }
        }

        // Paint glow over center, then restore center back toward original
        val working = original.copy(Bitmap.Config.ARGB_8888, true)
        BitmapProcessor.applyRetouchStroke(
            working,
            RetouchStroke(
                type = RetouchType.GLOW,
                points = listOf(StrokePoint(0.5f, 0.5f)),
                radius = 60f,
                intensity = 1.0f
            ),
            original
        )
        val glowCenter = working.getPixel(32, 32)
        assertNotEquals("Glow stroke should brighten center pixel", original.getPixel(32, 32), glowCenter)

        BitmapProcessor.applyRetouchStroke(
            working,
            RetouchStroke(
                type = RetouchType.GLOW,
                points = listOf(StrokePoint(0.5f, 0.5f)),
                radius = 60f,
                intensity = 1.0f,
                isEraser = true
            ),
            original
        )
        val restoredCenter = working.getPixel(32, 32)
        assertEquals("Restore brush at 100% center should match original pixel", original.getPixel(32, 32), restoredCenter)
        val adjacentDelta = kotlin.math.abs(Color.red(working.getPixel(31, 32)) - Color.red(original.getPixel(31, 32)))
        assertTrue("Near-center pixel should restore close to original (delta=$adjacentDelta)", adjacentDelta <= 3)

        // Directional Sculpt drag stroke across vertical stripe at (32, 32) -> rightwards
        val sculptBmp = original.copy(Bitmap.Config.ARGB_8888, true)
        BitmapProcessor.applyRetouchStroke(
            sculptBmp,
            RetouchStroke(
                type = RetouchType.SCULPT,
                points = listOf(
                    StrokePoint(0.45f, 0.50f),
                    StrokePoint(0.58f, 0.50f),
                    StrokePoint(0.70f, 0.50f)
                ),
                radius = 55f,
                intensity = 0.85f
            ),
            original
        )
        // Pixel slightly right of the original stripe at (34, 32) should shift darker toward the stripe
        assertTrue(
            "Directional sculpt drag should displace dark contour pixel rightward",
            Color.red(sculptBmp.getPixel(34, 32)) < Color.red(original.getPixel(34, 32))
        )
    }

    @Test
    fun testViewModel_retouchEraserToggleAndToolSelection() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)

        assertTrue(!vm.uiState.value.isEraser)
        vm.toggleEraser()
        assertTrue(vm.uiState.value.isEraser)
        vm.selectRetouchTool(RetouchType.EYE_POP)
        assertEquals(RetouchType.EYE_POP, vm.uiState.value.activeRetouchTool)
        assertTrue("Selecting a retouch brush should exit Restore/Eraser mode", !vm.uiState.value.isEraser)
    }

    @Test
    fun testCubeLut_trilinearApplicationShiftsColorsAccurately() {
        val swapCube = """
            TITLE "Red Blue Swap"
            LUT_3D_SIZE 2
            0.0 0.0 0.0
            0.0 0.0 1.0
            0.0 1.0 0.0
            0.0 1.0 1.0
            1.0 0.0 0.0
            1.0 0.0 1.0
            1.0 1.0 0.0
            1.0 1.0 1.0
        """.trimIndent()
        val lut = com.example.processing.CubeLutParser.parseCubeLut("swap", "Swap", swapCube)

        val bmp = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.rgb(255, 40, 0))

        val gradedFull = BitmapProcessor.renderAdjustments(
            source = bmp,
            adjustments = AdjustmentState(),
            lut = lut,
            lutIntensity = 1.0f
        )
        val pFull = gradedFull.getPixel(4, 4)
        assertTrue("Full swap LUT should shift pure red to blue (R=${Color.red(pFull)}, B=${Color.blue(pFull)})", Color.blue(pFull) > 240 && Color.red(pFull) < 15)

        val gradedHalf = BitmapProcessor.renderAdjustments(
            source = bmp,
            adjustments = AdjustmentState(),
            lut = lut,
            lutIntensity = 0.5f
        )
        val pHalf = gradedHalf.getPixel(4, 4)
        assertTrue("50% intensity should blend red and blue (~128 each)", Color.red(pHalf) in 115..140 && Color.blue(pHalf) in 115..140)
    }

    @Test
    fun testColorGrading_shiftsShadowsAndHighlightsIndependently() {
        val bmp = Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888)
        for (y in 0 until 20) {
            for (x in 0 until 20) {
                // Dark neutral on left, bright neutral on right
                val v = if (x < 10) 40 else 215
                bmp.setPixel(x, y, Color.rgb(v, v, v))
            }
        }

        val graded = BitmapProcessor.renderAdjustments(
            source = bmp,
            adjustments = AdjustmentState(),
            colorGrade = com.example.model.ColorGradeState(
                shadows = com.example.model.ColorWheelValue(hueDegrees = 230f, saturation = 0.85f),
                highlights = com.example.model.ColorWheelValue(hueDegrees = 32f, saturation = 0.85f)
            )
        )

        val shadowPixel = graded.getPixel(4, 10)
        val highlightPixel = graded.getPixel(16, 10)
        assertTrue("Blue shadow wheel should tint shadows blue (B=${Color.blue(shadowPixel)}, R=${Color.red(shadowPixel)})", Color.blue(shadowPixel) > Color.red(shadowPixel) + 15)
        assertTrue("Warm highlight wheel should tint highlights amber/red (R=${Color.red(highlightPixel)}, B=${Color.blue(highlightPixel)})", Color.red(highlightPixel) > Color.blue(highlightPixel) + 15)
    }

    @Test
    fun testMotionBlur_sceneBackgroundAndSubjectModes() {
        val bmp = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.rgb(20, 25, 35))
        // Crisp 2px bright vertical line near corner (background) and at center (subject)
        for (y in 5..25) {
            bmp.setPixel(10, y, Color.rgb(245, 245, 245))
            bmp.setPixel(11, y, Color.rgb(245, 245, 245))
        }
        for (y in 40..60) {
            bmp.setPixel(50, y, Color.rgb(245, 245, 245))
            bmp.setPixel(51, y, Color.rgb(245, 245, 245))
        }

        val sceneBlur = BitmapProcessor.renderAdjustments(
            source = bmp,
            adjustments = AdjustmentState(
                motionBlurTarget = com.example.model.MotionBlurTarget.SCENE,
                motionBlurIntensity = 85f,
                motionBlurAngle = 0f
            )
        )
        assertTrue("SCENE motion blur should soften background stripe peak", Color.red(sceneBlur.getPixel(10, 15)) < 180)
        assertTrue("SCENE motion blur should soften center stripe peak", Color.red(sceneBlur.getPixel(50, 50)) < 180)

        val bgBlur = BitmapProcessor.renderAdjustments(
            source = bmp,
            adjustments = AdjustmentState(
                motionBlurTarget = com.example.model.MotionBlurTarget.BACKGROUND,
                motionBlurIntensity = 85f,
                motionBlurAngle = 0f,
                blurFocusX = 0.5f,
                blurFocusY = 0.5f,
                blurFocusRadius = 0.22f
            )
        )
        assertTrue("BACKGROUND motion blur should trail background stripe", Color.red(bgBlur.getPixel(10, 15)) < 180)
        assertTrue("BACKGROUND motion blur should keep center subject sharp", Color.red(bgBlur.getPixel(50, 50)) > 235)

        val subjectBlur = BitmapProcessor.renderAdjustments(
            source = bmp,
            adjustments = AdjustmentState(
                motionBlurTarget = com.example.model.MotionBlurTarget.SUBJECT,
                motionBlurIntensity = 85f,
                motionBlurAngle = 0f,
                blurFocusX = 0.5f,
                blurFocusY = 0.5f,
                blurFocusRadius = 0.22f
            )
        )
        assertTrue("SUBJECT motion blur should keep outer background crisp", Color.red(subjectBlur.getPixel(10, 15)) > 235)
        assertTrue("SUBJECT motion blur should trail center subject stripe", Color.red(subjectBlur.getPixel(50, 50)) < 180)
    }

    @Test
    fun testPresetAndLutRepository_importShareAndViewModelUndoRedo() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()

        // 1. Test importing .cube text via repository
        val cubeText = com.example.processing.CubeLutParser.serializeCubeLut(com.example.processing.BuiltInLuts.TEAL_AMBER)
        val lutImport = com.example.processing.PresetLutRepository.importFromText(app, "cinema_teal.cube", cubeText)
        assertTrue(lutImport is com.example.processing.PresetLutImportResult.ImportedLut)
        val importedLut = (lutImport as com.example.processing.PresetLutImportResult.ImportedLut).lut

        // 2. Test building, exporting, sharing, and re-importing a custom preset JSON bundle
        val preset = com.example.processing.PresetLutRepository.buildPresetFromState(
            name = "Golden Cinema",
            adjustments = AdjustmentState(contrast = 18f, motionBlurIntensity = 25f),
            filterId = "original",
            filterIntensity = 1f,
            colorGrade = com.example.model.ColorGradeState(
                shadows = com.example.model.ColorWheelValue(210f, 0.45f)
            ),
            curves = com.example.model.CurvesState(),
            hsl = com.example.model.HslState(),
            lutId = importedLut.id,
            lutIntensity = 0.85f
        )
        val json = com.example.processing.PresetLutRepository.exportPresetToJson(preset, importedLut)
        val presetImport = com.example.processing.PresetLutRepository.importFromText(app, "golden.lumina.json", json)
        assertTrue(presetImport is com.example.processing.PresetLutImportResult.ImportedPreset)

        // 3. Share Intents use FileProvider content:// URIs
        val sharePresetChooser = com.example.processing.PresetLutRepository.createSharePresetIntent(
            app, preset, listOf(importedLut)
        )
        @Suppress("DEPRECATION")
        val presetStream = sharePresetChooser.getParcelableExtra<android.content.Intent>(android.content.Intent.EXTRA_INTENT)
            ?.getParcelableExtra<android.net.Uri>(android.content.Intent.EXTRA_STREAM)
        assertEquals("content", presetStream?.scheme)

        val shareLutChooser = com.example.processing.PresetLutRepository.createShareLutIntent(app, importedLut)
        @Suppress("DEPRECATION")
        val lutStream = shareLutChooser.getParcelableExtra<android.content.Intent>(android.content.Intent.EXTRA_INTENT)
            ?.getParcelableExtra<android.net.Uri>(android.content.Intent.EXTRA_STREAM)
        assertEquals("content", lutStream?.scheme)

        // 4. ViewModel undo/redo preserves colorGrade and activeLut
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)
        val deadline = System.currentTimeMillis() + 5000L
        while (vm.uiState.value.workingBitmap == null && System.currentTimeMillis() < deadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        vm.selectLut(com.example.processing.BuiltInLuts.KODACHROME_64)
        assertEquals(com.example.processing.BuiltInLuts.KODACHROME_64.id, vm.uiState.value.activeLut?.id)
        vm.undo()
        assertEquals(null, vm.uiState.value.activeLut)
        vm.redo()
        assertEquals(com.example.processing.BuiltInLuts.KODACHROME_64.id, vm.uiState.value.activeLut?.id)
    }

    @Test
    fun testRetouchUpgrade_lipSafeTeethContinuousPathAndSculptModes() {
        // 1. Lip-safe Teeth Whitening: yellow enamel whitens while red/pink lip hue stays protected
        val toothColor = Color.rgb(220, 210, 145)
        val lipColor = Color.rgb(195, 55, 70)
        val teethBmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        for (y in 0 until 64) {
            for (x in 0 until 64) {
                teethBmp.setPixel(x, y, if (x < 32) toothColor else lipColor)
            }
        }
        BitmapProcessor.applyRetouchStroke(
            teethBmp,
            RetouchStroke(
                type = RetouchType.TEETH_WHITEN,
                points = listOf(StrokePoint(0.5f, 0.5f)),
                radius = 70f,
                intensity = 0.9f,
                hardness = 0.8f
            )
        )
        val whitenedTooth = teethBmp.getPixel(28, 32)
        val protectedLip = teethBmp.getPixel(36, 32)
        assertTrue(
            "Yellow tooth blue channel should increase after whitening (was ${Color.blue(toothColor)}, now ${Color.blue(whitenedTooth)})",
            Color.blue(whitenedTooth) > Color.blue(toothColor) + 15
        )
        assertEquals("Lip pixel hue should remain shielded from teeth whitening", lipColor, protectedLip)

        // 2. Continuous stroke path interpolation across widely spaced drag points
        val trailBmp = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888)
        val baseDark = Color.rgb(90, 90, 90)
        trailBmp.eraseColor(baseDark)
        BitmapProcessor.applyRetouchStroke(
            trailBmp,
            RetouchStroke(
                type = RetouchType.GLOW,
                points = listOf(StrokePoint(0.15f, 0.5f), StrokePoint(0.85f, 0.5f)),
                radius = 22f,
                intensity = 0.9f
            )
        )
        val midPixel = trailBmp.getPixel(40, 40)
        assertTrue(
            "Midpoint along sparse drag stroke must be interpolated & brightened",
            Color.red(midPixel) > Color.red(baseDark) + 10
        )

        // 3. Sculpt SLIM and PLUMP radial modes warp in distinct radial directions
        val stripeBmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        for (y in 0 until 64) {
            for (x in 0 until 64) {
                // Bright ring band around center distance ~6px
                val dx = x - 32
                val dy = y - 32
                val d2 = dx * dx + dy * dy
                val c = if (d2 in 25..49) Color.rgb(240, 240, 240) else Color.rgb(60, 60, 60)
                stripeBmp.setPixel(x, y, c)
            }
        }
        val slimBmp = stripeBmp.copy(Bitmap.Config.ARGB_8888, true)
        val plumpBmp = stripeBmp.copy(Bitmap.Config.ARGB_8888, true)
        BitmapProcessor.applyRetouchStroke(
            slimBmp,
            RetouchStroke(
                type = RetouchType.SCULPT,
                points = listOf(StrokePoint(0.5f, 0.5f)),
                radius = 65f,
                intensity = 0.9f,
                sculptMode = com.example.model.SculptMode.SLIM
            )
        )
        BitmapProcessor.applyRetouchStroke(
            plumpBmp,
            RetouchStroke(
                type = RetouchType.SCULPT,
                points = listOf(StrokePoint(0.5f, 0.5f)),
                radius = 65f,
                intensity = 0.9f,
                sculptMode = com.example.model.SculptMode.PLUMP
            )
        )
        // At inner edge (36, 32) Slim pulls bright ring inward while Plump pushes dark center outward
        assertTrue(
            "Slim pinch should pull more bright ring energy inward than Plump expand",
            Color.red(slimBmp.getPixel(36, 32)) > Color.red(plumpBmp.getPixel(36, 32))
        )

        // 4. ViewModel remembered per-tool brush settings, sculpt mode & retouch layer reset
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)
        val deadline = System.currentTimeMillis() + 5000L
        while (vm.uiState.value.workingBitmap == null && System.currentTimeMillis() < deadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }

        vm.selectRetouchTool(RetouchType.EYE_POP)
        vm.setBrushRadius(22f)
        vm.setBrushIntensity(0.45f)
        vm.setBrushHardness(0.82f)
        vm.selectRetouchTool(RetouchType.GLOW)
        assertEquals(RetouchType.GLOW.defaultRadius, vm.uiState.value.brushRadius, 0.01f)
        vm.selectRetouchTool(RetouchType.EYE_POP)
        assertEquals(22f, vm.uiState.value.brushRadius, 0.01f)
        assertEquals(0.45f, vm.uiState.value.brushIntensity, 0.01f)
        assertEquals(0.82f, vm.uiState.value.brushHardness, 0.01f)

        vm.selectSculptMode(com.example.model.SculptMode.SLIM)
        assertEquals(com.example.model.SculptMode.SLIM, vm.uiState.value.sculptMode)

        vm.applyRetouchStroke(listOf(StrokePoint(0.5f, 0.5f)))
        val strokeWait = System.currentTimeMillis() + 3000L
        while (!vm.uiState.value.hasRetouchEdits && System.currentTimeMillis() < strokeWait) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        assertTrue(vm.uiState.value.hasRetouchEdits)

        vm.resetRetouchLayer()
        val resetWait = System.currentTimeMillis() + 3000L
        while (vm.uiState.value.hasRetouchEdits && System.currentTimeMillis() < resetWait) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        assertTrue(!vm.uiState.value.hasRetouchEdits)
        vm.undo()
        assertTrue(vm.uiState.value.hasRetouchEdits)
    }

    @Test
    fun testInAppApkUpdateHelpers_urlValidationApkSignatureAndFileProviderIntent() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()

        // 1. Direct APK URL detection
        assertTrue(
            com.example.processing.AppUpdateChecker.isDirectApkUrl(
                "https://github.com/jobicam/Lumina-photo-studio/releases/download/v2.10.1/app-release.apk"
            )
        )
        assertTrue(
            com.example.processing.AppUpdateChecker.isDirectApkUrl(
                "https://cdn.example.com/lumina.apk?dl=1#mirror"
            )
        )
        assertTrue(
            !com.example.processing.AppUpdateChecker.isDirectApkUrl(
                "https://github.com/jobicam/Lumina-photo-studio/releases/tag/v2.10.1"
            )
        )

        // 2. APK magic header validation (PK\x03\x04) vs invalid HTML/empty file
        val updatesDir = java.io.File(context.cacheDir, "updates").apply { mkdirs() }
        val validApk = java.io.File(updatesDir, "lumina-update-2.10.1.apk")
        validApk.writeBytes(byteArrayOf(0x50, 0x4B, 0x03, 0x04, 0x14, 0x00, 0x00, 0x00))
        assertTrue(com.example.processing.AppUpdateChecker.isValidApkFile(validApk))

        val htmlFile = java.io.File(updatesDir, "error.apk")
        htmlFile.writeText("<html><body>404 Not Found</body></html>")
        assertTrue(!com.example.processing.AppUpdateChecker.isValidApkFile(htmlFile))

        val partialFile = java.io.File(updatesDir, "lumina-update-2.10.1.apk.part")
        partialFile.writeBytes(byteArrayOf(0x50, 0x4B))
        com.example.processing.AppUpdateChecker.cleanupPartialApkDownloads(context)
        assertTrue(!partialFile.exists())

        // 3. FileProvider package-installer Intent
        val installIntent = com.example.processing.AppUpdateChecker.createInstallApkIntent(context, validApk)
        assertEquals(android.content.Intent.ACTION_VIEW, installIntent.action)
        assertEquals("application/vnd.android.package-archive", installIntent.type)
        assertTrue(
            (installIntent.flags and android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0
        )
        val uriString = installIntent.data?.toString().orEmpty()
        assertTrue(
            "Expected FileProvider URI under apk_updates path, got: $uriString",
            uriString.startsWith("content://${context.packageName}.fileprovider/apk_updates/")
        )

        // 4. Unknown sources permission settings Intent targets app package on API 26+
        val permissionIntent = com.example.processing.AppUpdateChecker.createManageUnknownSourcesIntent(context)
        assertEquals(
            android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            permissionIntent.action
        )
        assertEquals("package:${context.packageName}", permissionIntent.data?.toString())

        // 5. Invalid download URL fails safely
        val badResult = com.example.processing.AppUpdateChecker.downloadApkUpdate(
            context = context,
            downloadUrl = "ftp://example.com/bad.apk",
            versionName = "2.11.0"
        )
        assertTrue(badResult.isFailure)
    }

    @Test
    fun testCropStraightenBitmap_and_viewModelCropControls() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)

        val src = Bitmap.createBitmap(120, 80, Bitmap.Config.ARGB_8888)
        for (y in 0 until 80) {
            for (x in 0 until 120) {
                src.setPixel(x, y, Color.rgb(180, 120, 60))
            }
        }
        vm.loadCapturedBitmap(src)
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        // Cycle grid style and persist in preferences cleanly
        val initialGrid = vm.uiState.value.cropGridStyle
        vm.cycleCropGridStyle()
        assertTrue(vm.uiState.value.cropGridStyle != initialGrid)

        // Straighten angle clamps to [-45f, 45f]
        vm.setPendingStraighten(12.5f)
        assertEquals(12.5f, vm.uiState.value.pendingStraightenDegrees, 0.001f)
        vm.setPendingStraighten(99f)
        assertEquals(45f, vm.uiState.value.pendingStraightenDegrees, 0.001f)

        // Ratio orientation swap updates pending crop rect aspect ratio
        vm.selectCropRatio(com.example.model.CropAspectRatio.PORTRAIT_4_5)
        assertFalse(vm.uiState.value.isCropRatioInverted)
        val portraitRect = vm.uiState.value.pendingCropRect
        assertTrue(portraitRect.width * 120f < portraitRect.height * 80f || portraitRect.height == 1f)

        vm.swapCropRatioOrientation()
        assertTrue(vm.uiState.value.isCropRatioInverted)

        // BitmapProcessor.cropAndStraightenBitmap rotates cleanly without transparent corner leaks
        val straightened = BitmapProcessor.cropAndStraightenBitmap(
            source = src,
            cropRect = com.example.model.CropRect(0.1f, 0.1f, 0.9f, 0.9f),
            straightenDegrees = 10f
        )
        assertTrue(straightened.width in 90..100)
        assertTrue(straightened.height in 60..68)
        val cornerPixel = straightened.getPixel(0, 0)
        assertEquals(255, Color.alpha(cornerPixel))
    }

    @Test
    fun testTabReordering_and_resetAllSettingsToDefaults() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)

        vm.resetEditorTabOrder()
        val initialOrder = vm.uiState.value.settings.editorTabOrder
        assertEquals(com.example.viewmodel.EditorTab.FILTERS, initialOrder[0])
        assertEquals(com.example.viewmodel.EditorTab.CROP, initialOrder[1])

        // Move CROP up to index 0
        vm.moveEditorTab(com.example.viewmodel.EditorTab.CROP, -1)
        val reordered = vm.uiState.value.settings.editorTabOrder
        assertEquals(com.example.viewmodel.EditorTab.CROP, reordered[0])
        assertEquals(com.example.viewmodel.EditorTab.FILTERS, reordered[1])

        // Re-create ViewModel to confirm persistence via SharedPreferences
        val vmReloaded = com.example.viewmodel.PhotoEditorViewModel(app)
        assertEquals(com.example.viewmodel.EditorTab.CROP, vmReloaded.uiState.value.settings.editorTabOrder[0])

        // Change additional settings then reset everything
        vmReloaded.updateSettings {
            it.copy(
                jpegQuality = 72,
                defaultCropGridStyle = com.example.model.CropGridStyle.GOLDEN_RATIO,
                autoSaveDrafts = false
            )
        }
        assertEquals(72, vmReloaded.uiState.value.settings.jpegQuality)
        assertEquals(com.example.model.CropGridStyle.GOLDEN_RATIO, vmReloaded.uiState.value.settings.defaultCropGridStyle)
        assertFalse(vmReloaded.uiState.value.settings.autoSaveDrafts)

        vmReloaded.resetAllSettingsToDefaults()
        val resetState = vmReloaded.uiState.value
        assertEquals(95, resetState.settings.jpegQuality)
        assertEquals(com.example.model.CropGridStyle.RULE_OF_THIRDS, resetState.settings.defaultCropGridStyle)
        assertTrue(resetState.settings.autoSaveDrafts)
        assertEquals(com.example.model.UserSettings.DEFAULT_EDITOR_TAB_ORDER, resetState.settings.editorTabOrder)
    }

    @Test
    fun testStudioStamps_tiltFrameMarginPresetsAndPersistence() {
        val src = Bitmap.createBitmap(180, 140, Bitmap.Config.ARGB_8888)
        src.eraseColor(Color.rgb(180, 190, 200))

        // 1. NONE stamp returns source reference unchanged
        val untouched = com.example.processing.StampRenderer.applyStudioStamp(
            source = src,
            stamp = com.example.model.StudioStampState(style = com.example.model.StudioStampStyle.NONE)
        )
        assertTrue("NONE studio stamp should bypass copying", untouched === src)

        // 2. Every visible StudioStampStyle renders with optional tilt onto a fresh bitmap copy of equal dimensions
        com.example.model.StudioStampStyle.values()
            .filter { it != com.example.model.StudioStampStyle.NONE }
            .forEach { style ->
                val stamped = com.example.processing.StampRenderer.applyStudioStamp(
                    source = src,
                    stamp = com.example.model.StudioStampState(
                        style = style,
                        label = "STUDIO TEST",
                        rotationDegrees = -8.5f,
                        includeDate = true
                    ),
                    dateOverride = "2025.03.10"
                )
                assertTrue("Stamp style $style should allocate fresh bitmap", stamped !== src)
                assertEquals(src.width, stamped.width)
                assertEquals(src.height, stamped.height)
            }

        // 3. Verify proportional anchor box placement across all 7 anchor positions
        val tl = com.example.processing.StampRenderer.anchorBoxOrigin(1000, 800, 800f, 120f, 36f, com.example.model.StampPosition.TOP_LEFT)
        val tc = com.example.processing.StampRenderer.anchorBoxOrigin(1000, 800, 800f, 120f, 36f, com.example.model.StampPosition.TOP_CENTER)
        val tr = com.example.processing.StampRenderer.anchorBoxOrigin(1000, 800, 800f, 120f, 36f, com.example.model.StampPosition.TOP_RIGHT)
        val ctr = com.example.processing.StampRenderer.anchorBoxOrigin(1000, 800, 800f, 120f, 36f, com.example.model.StampPosition.CENTER)
        val bl = com.example.processing.StampRenderer.anchorBoxOrigin(1000, 800, 800f, 120f, 36f, com.example.model.StampPosition.BOTTOM_LEFT)
        val bc = com.example.processing.StampRenderer.anchorBoxOrigin(1000, 800, 800f, 120f, 36f, com.example.model.StampPosition.BOTTOM_CENTER)
        val br = com.example.processing.StampRenderer.anchorBoxOrigin(1000, 800, 800f, 120f, 36f, com.example.model.StampPosition.BOTTOM_RIGHT)
        assertTrue(tl.first < tc.first && tc.first < tr.first)
        assertTrue(bl.first < bc.first && bc.first < br.first)
        assertTrue(tl.second < ctr.second && ctr.second < bl.second)
        assertEquals(440f, ctr.first, 0.1f)
        assertEquals(382f, ctr.second, 0.1f)

        // 4. Frame Margin stamp rendering across all non-NONE FrameStyles & alignments
        val positions = listOf(
            com.example.model.StampPosition.BOTTOM_LEFT,
            com.example.model.StampPosition.BOTTOM_CENTER,
            com.example.model.StampPosition.BOTTOM_RIGHT
        )
        com.example.model.FrameStyle.values()
            .filter { it != com.example.model.FrameStyle.NONE }
            .forEachIndexed { idx, frame ->
                val framed = BitmapProcessor.renderAdjustments(
                    source = src,
                    adjustments = AdjustmentState(),
                    frameStyle = frame,
                    stamp = com.example.model.StudioStampState(
                        style = com.example.model.StudioStampStyle.EDITION_BLOCK,
                        label = "EDITION 01",
                        position = positions[idx % positions.size],
                        placeInFrameMargin = true
                    )
                )
                assertTrue("Framed bitmap with margin stamp must keep or grow dimensions for $frame", framed.width >= src.width && framed.height >= src.height)
            }

        // 5. ViewModel presets, openStampsTab, tilt clamping/snap, frame-margin toggle, persistence, undo/redo, and reset
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)
        vm.loadCapturedBitmap(src)
        val loadDeadline = System.currentTimeMillis() + 5000L
        while ((vm.uiState.value.workingBitmap?.width != 180 || vm.uiState.value.isProcessing) &&
            System.currentTimeMillis() < loadDeadline
        ) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        vm.openStampsTab()
        assertEquals(com.example.viewmodel.EditorTab.STAMPS, vm.uiState.value.activeTab)

        // Apply 1-tap StampPreset Quick Look
        vm.applyStampPreset(com.example.model.StampPreset.ANALOG_35MM)
        assertEquals(com.example.model.StudioStampStyle.FILM_BORDER_MARK, vm.uiState.value.stamp.style)
        assertEquals("35MM FILM", vm.uiState.value.stamp.label)
        assertEquals(com.example.model.StampInkColor.FILM_AMBER, vm.uiState.value.stamp.color)
        assertTrue(vm.uiState.value.stamp.includeDate)

        // Tilt rotation clamping and zero-snap
        vm.setStampRotation(-25f)
        assertEquals(-15f, vm.uiState.value.stamp.rotationDegrees, 0.001f)
        vm.setStampRotation(0.4f)
        assertEquals(0f, vm.uiState.value.stamp.rotationDegrees, 0.001f)
        vm.setStampRotation(6.5f)
        assertEquals(6.5f, vm.uiState.value.stamp.rotationDegrees, 0.001f)
        vm.finishContinuousEdit()

        // Custom stamp label persists to SharedPreferences for next ViewModel instance
        vm.setStampLabel("LEICA M6")
        vm.finishContinuousEdit()
        vm.selectStampPosition(com.example.model.StampPosition.TOP_LEFT)
        vm.toggleStampFrameMargin()
        assertTrue(vm.uiState.value.stamp.placeInFrameMargin)
        assertEquals(com.example.model.StampPosition.TOP_LEFT, vm.uiState.value.stamp.position)

        val vmReloaded = com.example.viewmodel.PhotoEditorViewModel(app)
        assertEquals("LEICA M6", vmReloaded.uiState.value.stamp.label)

        // Undo/Redo frame margin toggle
        vm.undo()
        assertFalse(vm.uiState.value.stamp.placeInFrameMargin)
        vm.redo()
        assertTrue(vm.uiState.value.stamp.placeInFrameMargin)

        // resetStamp clears stamp style back to NONE while keeping saved label intact
        vm.resetStamp()
        assertEquals(com.example.model.StudioStampStyle.NONE, vm.uiState.value.stamp.style)
        assertEquals("LEICA M6", vm.uiState.value.stamp.label)

        // Undo restores active stamp, then resetAllEdits clears adjustments + frame + stamp (undoable)
        vm.undo()
        assertEquals(com.example.model.StudioStampStyle.FILM_BORDER_MARK, vm.uiState.value.stamp.style)
        vm.updateAdjustments { it.copy(contrast = 35f) }
        vm.finishContinuousEdit()
        vm.selectFrame(com.example.model.FrameStyle.POLAROID)
        vm.resetAllEdits()
        assertTrue(vm.uiState.value.adjustments.isDefault)
        assertEquals(com.example.model.FrameStyle.NONE, vm.uiState.value.activeFrame)
        assertEquals(com.example.model.StudioStampStyle.NONE, vm.uiState.value.stamp.style)
        assertEquals("LEICA M6", vm.uiState.value.stamp.label)

        vm.undo()
        assertEquals(com.example.model.FrameStyle.POLAROID, vm.uiState.value.activeFrame)
        assertEquals(com.example.model.StudioStampStyle.FILM_BORDER_MARK, vm.uiState.value.stamp.style)
    }

    @Test
    fun testCameraCaptureSettingsPersistence_and_filterIntensityHandoff() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)

        // Default mirrorFrontCamera is true
        assertTrue(vm.uiState.value.settings.mirrorFrontCamera)
        vm.updateSettings { it.copy(mirrorFrontCamera = false) }
        assertFalse(vm.uiState.value.settings.mirrorFrontCamera)

        val vmReloaded = com.example.viewmodel.PhotoEditorViewModel(app)
        assertFalse(vmReloaded.uiState.value.settings.mirrorFrontCamera)

        vmReloaded.resetAllSettingsToDefaults()
        assertTrue(vmReloaded.uiState.value.settings.mirrorFrontCamera)

        // Aspect ratio crop on portrait & landscape bitmaps
        val portrait = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
        val cropped43 = com.example.model.CameraStudioUtils.cropBitmapToAspectRatio(
            portrait,
            com.example.model.CameraAspectRatio.RATIO_4_3
        )
        assertEquals(1080, cropped43.width)
        assertEquals(1440, cropped43.height)

        val croppedSquare = com.example.model.CameraStudioUtils.cropBitmapToAspectRatio(
            portrait,
            com.example.model.CameraAspectRatio.RATIO_1_1
        )
        assertEquals(1080, croppedSquare.width)
        assertEquals(1080, croppedSquare.height)

        // Captured bitmap handoff preserves selected filter preset and live intensity
        val chosenPreset = com.example.model.FilterPresets.ALL_PRESETS.first {
            it != com.example.model.FilterPresets.NONE
        }
        val captureThumb = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888)
        vmReloaded.loadCapturedBitmap(
            bitmap = captureThumb,
            initialPreset = chosenPreset,
            initialFilterIntensity = 0.65f
        )
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        val deadline = System.currentTimeMillis() + 15_000L
        while (
            (vmReloaded.uiState.value.workingBitmap == null ||
                vmReloaded.uiState.value.isProcessing ||
                vmReloaded.uiState.value.activePreset.id != chosenPreset.id) &&
            System.currentTimeMillis() < deadline
        ) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        assertEquals(chosenPreset.id, vmReloaded.uiState.value.activePreset.id)
        assertEquals(0.65f, vmReloaded.uiState.value.filterIntensity, 0.001f)
    }

    @Test
    fun testCameraShotOnStamp_persistenceOverlayAndEditorHandoff() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)

        // 1. Default cameraStamp is disabled, preconfigured with device name + date enabled
        assertFalse(vm.uiState.value.settings.cameraStamp.hasVisibleEffect)
        assertTrue(vm.uiState.value.settings.cameraStamp.includeDate)
        assertEquals(
            com.example.model.StudioStampState.deviceShotOnLabel(),
            vm.uiState.value.settings.cameraStamp.label
        )

        // 2. Transparent overlay bitmap bypasses NONE and renders visible alpha pixels when enabled
        assertEquals(
            null,
            com.example.processing.StampRenderer.createStampOverlayBitmap(
                width = 320,
                height = 240,
                stamp = com.example.model.StudioStampState()
            )
        )

        val customStamp = com.example.model.StudioStampState(
            style = com.example.model.StudioStampStyle.EXIF_BADGE,
            label = "SHOT ON PIXEL",
            position = com.example.model.StampPosition.BOTTOM_RIGHT,
            color = com.example.model.StampInkColor.GOLD,
            includeDate = true
        )
        val overlay = com.example.processing.StampRenderer.createStampOverlayBitmap(
            width = 360,
            height = 270,
            stamp = customStamp,
            dateOverride = "2025.06.01"
        )
        assertTrue(overlay != null)
        assertEquals(360, overlay!!.width)
        assertEquals(270, overlay.height)
        assertEquals(Bitmap.Config.ARGB_8888, overlay.config)
        assertTrue(overlay.hasAlpha())
        assertEquals("SHOT ON PIXEL · 2025.06.01", customStamp.resolvedStampLabel("2025.06.01"))
        assertEquals(
            null,
            com.example.processing.StampRenderer.createStampOverlayBitmap(
                width = 0,
                height = 270,
                stamp = customStamp
            )
        )

        // 3. Persist cameraStamp settings across ViewModel instances and reset cleanly
        vm.updateSettings { it.copy(cameraStamp = customStamp) }
        val vmReloaded = com.example.viewmodel.PhotoEditorViewModel(app)
        assertEquals(customStamp, vmReloaded.uiState.value.settings.cameraStamp)

        // 4. Captured bitmap handoff passes active Shot-On stamp non-destructively into Photo Editor
        val shot = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888)
        shot.eraseColor(Color.rgb(24, 32, 48))
        vmReloaded.loadCapturedBitmap(
            bitmap = shot,
            initialPreset = com.example.model.FilterPresets.NONE,
            initialFilterIntensity = 1.0f,
            initialStamp = customStamp
        )
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        val deadline = System.currentTimeMillis() + 15_000L
        while (
            (vmReloaded.uiState.value.workingBitmap == null ||
                vmReloaded.uiState.value.isProcessing ||
                vmReloaded.uiState.value.stamp.style != com.example.model.StudioStampStyle.EXIF_BADGE) &&
            System.currentTimeMillis() < deadline
        ) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        assertEquals(customStamp, vmReloaded.uiState.value.stamp)
        assertTrue(vmReloaded.uiState.value.displayBitmap != null)
        assertEquals(com.example.viewmodel.PhotoSessionSource.CAMERA, vmReloaded.uiState.value.sessionSource)
        assertTrue(vmReloaded.uiState.value.hasEnteredEditor)
        assertTrue(vmReloaded.uiState.value.lastEditedAtMillis > 0L)

        vmReloaded.resetAllSettingsToDefaults()
        assertFalse(vmReloaded.uiState.value.settings.cameraStamp.hasVisibleEffect)
    }

    @Test
    fun testContinueEditingSessionTracking_sourceEnteredAndReset() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)

        // Wait for initial preload
        val deadline = System.currentTimeMillis() + 15_000L
        while (vm.uiState.value.workingBitmap == null && System.currentTimeMillis() < deadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        // Cold preload should stay as STUDIO WORKSPACE (not yet actively entered)
        assertFalse(vm.uiState.value.hasEnteredEditor)
        assertEquals(0L, vm.uiState.value.lastEditedAtMillis)

        // Navigating to Editor marks session as entered and timestamps it
        vm.navigateTo(com.example.viewmodel.AppScreen.EDITOR)
        assertTrue(vm.uiState.value.hasEnteredEditor)
        assertTrue(vm.uiState.value.lastEditedAtMillis > 0L)

        // Applying rotate transform marks hasGeometryEdits = true, resetAllEdits clears it
        vm.rotateClockwise()
        val rotDeadline = System.currentTimeMillis() + 10_000L
        while ((!vm.uiState.value.hasGeometryEdits || vm.uiState.value.isProcessing) &&
            System.currentTimeMillis() < rotDeadline
        ) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        assertTrue(vm.uiState.value.hasGeometryEdits)

        vm.resetAllEdits()
        assertFalse(vm.uiState.value.hasGeometryEdits)
        vm.undo()
        assertTrue(vm.uiState.value.hasGeometryEdits)
    }

    @Test
    fun testMagicEnhance_adjustsBrightnessContrastSaturationAndTogglesCleanly() {
        val dullDarkBmp = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888)
        dullDarkBmp.eraseColor(Color.rgb(42, 40, 38))

        val computed = BitmapProcessor.computeMagicEnhance(dullDarkBmp)
        assertTrue("Dark dull image should get brightness boost, was ${computed.exposure}", computed.exposure > 15f)
        assertTrue("Low-spread image should get contrast boost, was ${computed.contrast}", computed.contrast > 10f)
        assertTrue("Desaturated image should get saturation boost, was ${computed.saturation}", computed.saturation >= 20f)

        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)
        val initDeadline = System.currentTimeMillis() + 15_000L
        while (vm.uiState.value.workingBitmap == null && System.currentTimeMillis() < initDeadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        assertFalse(vm.uiState.value.isMagicEnhanced)
        vm.magicEnhance()

        val enhanceDeadline = System.currentTimeMillis() + 10_000L
        while ((!vm.uiState.value.isMagicEnhanced || vm.uiState.value.isProcessing) &&
            System.currentTimeMillis() < enhanceDeadline
        ) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        assertTrue(vm.uiState.value.isMagicEnhanced)
        assertTrue(vm.uiState.value.adjustments.contrast > 0f)
        assertTrue(vm.uiState.value.adjustments.saturation > 0f)

        // Tapping Magic Enhance again toggles it off cleanly
        vm.magicEnhance()
        assertFalse(vm.uiState.value.isMagicEnhanced)
        assertEquals(0f, vm.uiState.value.adjustments.contrast, 0.01f)
        assertEquals(0f, vm.uiState.value.adjustments.saturation, 0.01f)

        // Undo restores Magic Enhance state
        vm.undo()
        assertTrue(vm.uiState.value.isMagicEnhanced)
        assertTrue(vm.uiState.value.adjustments.saturation > 0f)
    }

    @Test
    fun testV2121_customPresetClearsMagicEnhanceAndContinuousFinishRendersFinal() {
        val src = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
        src.eraseColor(Color.rgb(90, 120, 150))

        // 1. Neutral renderAdjustments fast-path preserves exact pixel output & avoids mutating source
        val neutralCopy = BitmapProcessor.renderAdjustments(
            source = src,
            adjustments = AdjustmentState()
        )
        assertEquals(Color.rgb(90, 120, 150), neutralCopy.getPixel(16, 16))
        assertTrue(neutralCopy !== src)

        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)
        val initDeadline = System.currentTimeMillis() + 15_000L
        while (vm.uiState.value.workingBitmap == null && System.currentTimeMillis() < initDeadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        // 2. Activate Magic Enhance, then apply CustomPreset -> isMagicEnhanced should clear
        vm.magicEnhance()
        val enhanceDeadline = System.currentTimeMillis() + 10_000L
        while ((!vm.uiState.value.isMagicEnhanced || vm.uiState.value.isProcessing) &&
            System.currentTimeMillis() < enhanceDeadline
        ) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        assertTrue(vm.uiState.value.isMagicEnhanced)

        val customPreset = com.example.model.CustomPreset(
            id = "test_preset_v2121",
            name = "Clean Crisp",
            createdAtMillis = System.currentTimeMillis(),
            adjustments = AdjustmentState(contrast = 18f, vibrance = 12f),
            filterId = com.example.model.FilterPresets.NONE.id,
            filterIntensity = 1.0f
        )
        vm.applyCustomPreset(customPreset)
        assertFalse(vm.uiState.value.isMagicEnhanced)
        assertEquals(18f, vm.uiState.value.adjustments.contrast, 0.01f)

        // Undo brings back Magic Enhance flag
        vm.undo()
        assertTrue(vm.uiState.value.isMagicEnhanced)

        // 3. Rapid continuous slider scrubbing coalesces cleanly & finishContinuousEdit triggers immediate final render
        val beforeDisplay = vm.uiState.value.displayBitmap
        vm.updateAdjustments { it.copy(exposure = 10f) }
        vm.updateAdjustments { it.copy(exposure = 22f) }
        vm.updateAdjustments { it.copy(exposure = 35f) }
        vm.finishContinuousEdit()

        val renderDeadline = System.currentTimeMillis() + 10_000L
        while (vm.uiState.value.displayBitmap === beforeDisplay &&
            System.currentTimeMillis() < renderDeadline
        ) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        assertEquals(35f, vm.uiState.value.adjustments.exposure, 0.01f)
        assertTrue(vm.uiState.value.displayBitmap !== beforeDisplay)
    }

    @Test
    fun testV2122_curvesHistogramPresetsAndResetAll() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)
        val initDeadline = System.currentTimeMillis() + 15_000L
        while (vm.uiState.value.workingBitmap == null && System.currentTimeMillis() < initDeadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        // Selecting CURVES tab triggers background histogram calculation
        vm.selectTab(com.example.viewmodel.EditorTab.CURVES)
        val histDeadline = System.currentTimeMillis() + 10_000L
        while (vm.uiState.value.curvesHistogram == null && System.currentTimeMillis() < histDeadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        assertTrue(vm.uiState.value.curvesHistogram != null)
        assertTrue(vm.uiState.value.curvesHistogram!!.luminance.sum() > 0)

        // Apply a CurvePreset to RGB and another to RED
        vm.selectCurveChannel(com.example.model.CurveChannel.RGB)
        vm.applyCurvePreset(com.example.model.CurvePreset.CRISP_S)
        assertTrue(com.example.model.CurvePreset.CRISP_S.matches(vm.uiState.value.curves.rgb))

        vm.selectCurveChannel(com.example.model.CurveChannel.RED)
        vm.applyCurvePreset(com.example.model.CurvePreset.MATTE_FADE)
        assertEquals(2, vm.uiState.value.curves.editedChannelCount())

        // Reset all channels clears both RGB and RED, and undo restores both
        vm.resetAllCurves()
        assertTrue(vm.uiState.value.curves.isDefault)
        assertEquals(0, vm.uiState.value.curves.editedChannelCount())

        vm.undo()
        assertEquals(2, vm.uiState.value.curves.editedChannelCount())
        assertTrue(com.example.model.CurvePreset.CRISP_S.matches(vm.uiState.value.curves.rgb))
    }

    @Test
    fun testV2123_colorGradePresetsMixBalanceAndUndoRedo() {
        // 1. Verify Mix (intensity = 0f) produces exact neutral pixels and Mix = 1f tints shadows/highlights
        val src = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888)
        for (y in 0 until 24) {
            for (x in 0 until 24) {
                val v = if (x < 12) 48 else 208
                src.setPixel(x, y, Color.rgb(v, v, v))
            }
        }

        val zeroMixGrade = com.example.model.ColorGradePreset.TEAL_ORANGE
            .toColorGradeState()
            .copy(intensity = 0f)
        val zeroMixBmp = BitmapProcessor.renderAdjustments(
            source = src,
            adjustments = AdjustmentState(),
            colorGrade = zeroMixGrade
        )
        assertEquals(Color.rgb(48, 48, 48), zeroMixBmp.getPixel(4, 12))
        assertEquals(Color.rgb(208, 208, 208), zeroMixBmp.getPixel(18, 12))

        // Mid-grey sample tests Balance crossover shift (negative balance shifts midtone toward shadow wheel; positive toward highlight wheel)
        val midBmp = Bitmap.createBitmap(12, 12, Bitmap.Config.ARGB_8888)
        midBmp.eraseColor(Color.rgb(128, 128, 128))
        val negBal = BitmapProcessor.renderAdjustments(
            source = midBmp,
            adjustments = AdjustmentState(),
            colorGrade = com.example.model.ColorGradeState(
                shadows = com.example.model.ColorWheelValue(220f, 0.85f),
                highlights = com.example.model.ColorWheelValue(30f, 0.85f),
                balance = -80f
            )
        )
        val posBal = BitmapProcessor.renderAdjustments(
            source = midBmp,
            adjustments = AdjustmentState(),
            colorGrade = com.example.model.ColorGradeState(
                shadows = com.example.model.ColorWheelValue(220f, 0.85f),
                highlights = com.example.model.ColorWheelValue(30f, 0.85f),
                balance = 80f
            )
        )
        assertTrue(
            "Positive balance should shift midtones warmer (more highlight red) than negative balance",
            Color.red(posBal.getPixel(6, 6)) > Color.red(negBal.getPixel(6, 6))
        )
        assertTrue(
            "Negative balance should shift midtones cooler (more shadow blue) than positive balance",
            Color.blue(negBal.getPixel(6, 6)) > Color.blue(posBal.getPixel(6, 6))
        )

        // 2. ViewModel preset apply, Mix slider update, Reset All, and Undo/Redo
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)
        val initDeadline = System.currentTimeMillis() + 15_000L
        while (vm.uiState.value.workingBitmap == null && System.currentTimeMillis() < initDeadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        vm.selectTab(com.example.viewmodel.EditorTab.COLOR_GRADE)
        vm.applyColorGradePreset(com.example.model.ColorGradePreset.TEAL_ORANGE)
        assertTrue(com.example.model.ColorGradePreset.TEAL_ORANGE.matches(vm.uiState.value.colorGrade))
        assertEquals(3, vm.uiState.value.colorGrade.editedToneCount())

        vm.updateColorGradeIntensity(0.42f)
        vm.finishContinuousEdit()
        assertEquals(0.42f, vm.uiState.value.colorGrade.intensity, 0.005f)

        vm.resetAllColorGrade()
        assertTrue(vm.uiState.value.colorGrade.isDefault)
        assertEquals(0, vm.uiState.value.colorGrade.editedToneCount())

        vm.undo()
        assertEquals(0.42f, vm.uiState.value.colorGrade.intensity, 0.005f)
        assertEquals(3, vm.uiState.value.colorGrade.editedToneCount())

        vm.undo()
        assertTrue(com.example.model.ColorGradePreset.TEAL_ORANGE.matches(vm.uiState.value.colorGrade))

        vm.redo()
        assertEquals(0.42f, vm.uiState.value.colorGrade.intensity, 0.005f)
    }

    @Test
    fun testV2124_performancePipelinesAndPreviewProxy() {
        // 1. Preview proxy downscales >1080px images and preserves <=1080px images
        val largeSrc = Bitmap.createBitmap(1600, 1200, Bitmap.Config.ARGB_8888)
        largeSrc.eraseColor(Color.rgb(90, 120, 160))
        val proxy = BitmapProcessor.createPreviewProxy(largeSrc, maxDimension = 1080)
        assertEquals(1080, proxy.width)
        assertEquals(810, proxy.height)

        val smallSrc = Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888)
        assertTrue(BitmapProcessor.createPreviewProxy(smallSrc, maxDimension = 1080) === smallSrc)

        // 2. Row-strided histogram & magic enhance on >250,000 pixel bitmap (600x500 = 300,000px)
        val hugeBmp = Bitmap.createBitmap(600, 500, Bitmap.Config.ARGB_8888)
        hugeBmp.eraseColor(Color.rgb(65, 85, 110))
        val hist = BitmapProcessor.calculateHistogram(hugeBmp)
        assertEquals(256, hist.luminance.size)
        assertTrue("Strided histogram should populate non-zero bins", hist.luminance.sum() > 0)
        val autoAdj = BitmapProcessor.computeMagicEnhance(hugeBmp)
        assertTrue("Magic Enhance should lift underexposed 600x500 frame", autoAdj.exposure > 0f || autoAdj.shadows > 0f)

        // 3. Fast inline Kotlin HSV + 1024-entry Color Grade LUT rendering
        val hslTestBmp = Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888)
        hslTestBmp.eraseColor(Color.rgb(220, 40, 40)) // vivid red
        val hslShifted = BitmapProcessor.renderAdjustments(
            source = hslTestBmp,
            adjustments = AdjustmentState(),
            hsl = com.example.model.HslState(
                activeChannel = com.example.model.HslColorChannel.RED
            ).updateActiveAdjustment(
                com.example.model.HslChannelAdjustment(hue = 100f, saturation = 10f)
            )
        )
        val shiftedPx = hslShifted.getPixel(10, 10)
        assertTrue(
            "Positive Red hue shift should increase green channel toward orange/yellow",
            Color.green(shiftedPx) > Color.green(hslTestBmp.getPixel(10, 10)) + 25
        )

        // 4. Retouch fast HSV Teeth Whiten & Eye Pop + Portrait Skin Smoothing
        val teethBmp = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888)
        for (y in 0 until 48) {
            for (x in 0 until 48) {
                // Left half warm yellow enamel, right half red lip shield
                val px = if (x < 24) Color.rgb(225, 210, 150) else Color.rgb(200, 50, 65)
                teethBmp.setPixel(x, y, px)
            }
        }
        BitmapProcessor.applyRetouchStroke(
            teethBmp,
            RetouchStroke(
                type = RetouchType.TEETH_WHITEN,
                points = listOf(StrokePoint(0.5f, 0.5f)),
                radius = 70f,
                intensity = 0.9f
            )
        )
        val whitenedTooth = teethBmp.getPixel(21, 24)
        assertTrue("Teeth whiten should lift blue channel on warm enamel (was ${Color.blue(whitenedTooth)})", Color.blue(whitenedTooth) > 155)
        assertEquals("Lip hue shield should protect red/pink pixels", Color.rgb(200, 50, 65), teethBmp.getPixel(26, 24))

        val eyeBmp = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888)
        for (y in 0 until 48) {
            for (x in 0 until 48) {
                // Dark pupil at (21..23, 22..26) inside brush radius, bright iris/sclera nearby
                val px = if (x in 21..23 && y in 22..26) Color.rgb(12, 12, 14) else Color.rgb(175, 195, 225)
                eyeBmp.setPixel(x, y, px)
            }
        }
        BitmapProcessor.applyRetouchStroke(
            eyeBmp,
            RetouchStroke(
                type = RetouchType.EYE_POP,
                points = listOf(StrokePoint(0.5f, 0.5f)),
                radius = 70f,
                intensity = 0.85f
            )
        )
        assertEquals("Eye Pop should preserve deep pupil blacks", Color.rgb(12, 12, 14), eyeBmp.getPixel(22, 24))
        assertTrue("Eye Pop should brighten sclera/iris tones", Color.blue(eyeBmp.getPixel(26, 24)) >= 225)

        val smoothedPortrait = BitmapProcessor.applyPortraitSkinSmoothing(
            source = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.rgb(215, 165, 140))
            }
        )
        assertEquals(32, smoothedPortrait.width)
        assertEquals(32, smoothedPortrait.height)

        // 5. ViewModel proxy drag -> finishContinuousEdit -> ensureFullResolutionRendered promotion
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)
        val loadDeadline = System.currentTimeMillis() + 15_000L
        while (vm.uiState.value.workingBitmap == null && System.currentTimeMillis() < loadDeadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        // Inject a >1080p bitmap via loadCapturedBitmap to exercise 1080p interactive proxy + full-res promotion
        val hiRes = Bitmap.createBitmap(1600, 1200, Bitmap.Config.ARGB_8888)
        hiRes.eraseColor(Color.rgb(100, 130, 170))
        vm.loadCapturedBitmap(hiRes)
        val capDeadline = System.currentTimeMillis() + 10_000L
        while ((vm.uiState.value.workingBitmap?.width != 1600 || vm.uiState.value.isProcessing) &&
            System.currentTimeMillis() < capDeadline
        ) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        assertEquals(1600, vm.uiState.value.workingBitmap?.width)

        // Continuous slider edit renders onto 1080p proxy first
        vm.updateAdjustments { it.copy(contrast = 25f) }
        val proxyDeadline = System.currentTimeMillis() + 5_000L
        while (!vm.uiState.value.isDisplayProxy && System.currentTimeMillis() < proxyDeadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper(25, java.util.concurrent.TimeUnit.MILLISECONDS)
            Thread.sleep(10)
        }
        assertTrue("Continuous drag on 1600px image should use 1080p proxy", vm.uiState.value.isDisplayProxy)
        assertEquals(1080, vm.uiState.value.displayBitmap?.width)

        // Releasing slider or requesting full-res export promotes back to 1600x1200 full resolution
        val promoted = kotlinx.coroutines.runBlocking { vm.ensureFullResolutionRendered() }
        assertTrue(promoted != null)
        assertEquals(1600, promoted!!.width)
        assertEquals(1200, promoted.height)
        assertFalse("Export promotion must mark displayBitmap as full resolution", vm.uiState.value.isDisplayProxy)

        // 6. Buffered ImageExporter saveToGallery on Android Q+ MediaStore
        val saveRes = kotlinx.coroutines.runBlocking {
            com.example.processing.ImageExporter.saveToGallery(
                context = app,
                bitmap = promoted,
                customFilename = "lumina_v2124_test"
            )
        }
        assertTrue("Buffered MediaStore saveToGallery should succeed: ${saveRes.exceptionOrNull()}", saveRes.isSuccess)
        val savedInfo = saveRes.getOrThrow()
        assertEquals("lumina_v2124_test.jpg", savedInfo.filename)
        assertEquals(1600, savedInfo.width)
        assertEquals(1200, savedInfo.height)
    }

    @Test
    fun testV30_smartSceneAnalyzerAndSubjectEnhancement() {
        // 1. Skin-toned center portrait detects PORTRAIT & recommends PORTRAIT_GLOW
        val portraitBmp = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888)
        for (y in 0 until 80) {
            for (x in 0 until 80) {
                val px = if (x in 20..60 && y in 16..64) Color.rgb(225, 175, 145) else Color.rgb(45, 55, 65)
                portraitBmp.setPixel(x, y, px)
            }
        }
        val portraitRes = com.example.processing.SmartSceneAnalyzer.analyzeScene(portraitBmp)
        assertEquals(com.example.model.SmartSceneType.PORTRAIT, portraitRes.detectedScene)
        assertEquals(com.example.model.SmartEnhanceMode.PORTRAIT_GLOW, portraitRes.recommendedMode)
        assertTrue(portraitRes.skinCoverageRatio >= 0.07f)

        // 2. Dark night scene detects LOW_LIGHT & recommends LOW_LIGHT_RECOVERY
        val darkBmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        darkBmp.eraseColor(Color.rgb(28, 32, 42))
        val darkRes = com.example.processing.SmartSceneAnalyzer.analyzeScene(darkBmp)
        assertEquals(com.example.model.SmartSceneType.LOW_LIGHT, darkRes.detectedScene)
        assertEquals(com.example.model.SmartEnhanceMode.LOW_LIGHT_RECOVERY, darkRes.recommendedMode)
        assertTrue(darkRes.recommendedAdjustments.shadows > 25f)

        // 3. Bright sky/foliage scene detects LANDSCAPE & recommends VIVID_LANDSCAPE
        val landscapeBmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        for (y in 0 until 64) {
            for (x in 0 until 64) {
                val px = if (y < 32) Color.rgb(70, 145, 235) else Color.rgb(45, 165, 60)
                landscapeBmp.setPixel(x, y, px)
            }
        }
        val landscapeRes = com.example.processing.SmartSceneAnalyzer.analyzeScene(landscapeBmp)
        assertEquals(com.example.model.SmartSceneType.LANDSCAPE, landscapeRes.detectedScene)
        assertEquals(com.example.model.SmartEnhanceMode.VIVID_LANDSCAPE, landscapeRes.recommendedMode)

        // 4. Subject Pop + Skin Polish updates pixels cleanly offline without crashing
        val workCopy = portraitBmp.copy(Bitmap.Config.ARGB_8888, true)
        com.example.processing.SmartSceneAnalyzer.applySubjectEnhancementInPlace(
            bitmap = workCopy,
            smartEnhance = com.example.model.SmartEnhanceState(
                mode = com.example.model.SmartEnhanceMode.PORTRAIT_GLOW,
                detectedScene = com.example.model.SmartSceneType.PORTRAIT,
                subjectPop = 0.65f,
                subjectSmooth = 0.50f
            )
        )
        assertNotEquals(
            "Background pixel should darken slightly while subject pops",
            portraitBmp.getPixel(5, 5),
            workCopy.getPixel(5, 5)
        )
    }

    @Test
    fun testV30_watermarkRendererStylesAndBitmapOutput() {
        val src = Bitmap.createBitmap(240, 180, Bitmap.Config.ARGB_8888)
        src.eraseColor(Color.rgb(30, 42, 60))

        // Disabled watermark bypasses copy
        val untouched = com.example.processing.WatermarkRenderer.applyWatermark(
            source = src,
            watermark = com.example.model.WatermarkState(enabled = false)
        )
        assertTrue(untouched === src)

        // Every WatermarkStyle renders onto a fresh bitmap copy with visible difference
        com.example.model.WatermarkStyle.values().forEach { style ->
            val marked = com.example.processing.WatermarkRenderer.applyWatermark(
                source = src,
                watermark = com.example.model.WatermarkState(
                    enabled = true,
                    text = "Lumina Studio",
                    style = style,
                    position = com.example.model.WatermarkPosition.BOTTOM_RIGHT,
                    opacity = 0.90f,
                    scale = 1.2f,
                    includeYear = true
                ),
                yearOverride = "2026"
            )
            assertTrue("Style $style should allocate fresh bitmap", marked !== src)
            assertEquals(src.width, marked.width)
            assertEquals(src.height, marked.height)
            assertEquals(Bitmap.Config.ARGB_8888, marked.config)
            assertFalse(marked.isRecycled)
        }

        // Full BitmapProcessor pipeline with watermark enabled completes cleanly
        val processed = BitmapProcessor.renderAdjustments(
            source = src,
            adjustments = AdjustmentState(contrast = 12f),
            watermark = com.example.model.WatermarkState(
                enabled = true,
                text = "Lumina Studio",
                style = com.example.model.WatermarkStyle.SIGNATURE,
                opacity = 0.85f
            )
        )
        assertTrue(processed !== src)
        assertEquals(src.width, processed.width)
        assertEquals(src.height, processed.height)
    }

    @Test
    fun testV30_roomProjectRepositoryCrudAndJsonRecipeRoundTrip() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(app, com.example.data.StudioDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = com.example.data.ProjectRepository(app, db.projectDao())
            val orig = Bitmap.createBitmap(100, 80, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.rgb(60, 90, 120))
            }
            val work = Bitmap.createBitmap(100, 80, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.rgb(65, 95, 125))
            }
            val recipe = com.example.model.ProjectRecipe(
                adjustments = AdjustmentState(exposure = 14f, contrast = 22f, clarity = 10f),
                filterId = "cinematic_warm",
                filterIntensity = 0.72f,
                colorGrade = com.example.model.ColorGradePreset.TEAL_ORANGE.toColorGradeState(),
                watermark = com.example.model.WatermarkState(enabled = true, text = "Studio 3.0"),
                smartEnhance = com.example.model.SmartEnhanceState(
                    mode = com.example.model.SmartEnhanceMode.PORTRAIT_GLOW,
                    detectedScene = com.example.model.SmartSceneType.PORTRAIT,
                    subjectPop = 0.45f,
                    subjectSmooth = 0.40f
                ),
                hasRetouchEdits = true
            )

            val saved = kotlinx.coroutines.runBlocking {
                repo.saveProject(
                    title = "Sunset Session",
                    sourceName = "GALLERY",
                    originalBitmap = orig,
                    workingBitmap = work,
                    thumbnailBitmap = work,
                    activeLookLabel = "Warm Amber",
                    isAutoDraft = false,
                    recipe = recipe
                )
            }
            assertEquals("Sunset Session", saved.title)
            assertFalse(saved.isAutoDraft)
            assertEquals(14f, saved.recipe.adjustments.exposure, 0.001f)
            assertEquals("Studio 3.0", saved.recipe.watermark.text)
            assertEquals(com.example.model.SmartEnhanceMode.PORTRAIT_GLOW, saved.recipe.smartEnhance.mode)

            val loadedBitmaps = kotlinx.coroutines.runBlocking { repo.loadProjectBitmaps(saved) }
            assertTrue(loadedBitmaps != null)
            assertEquals(100, loadedBitmaps!!.first.width)
            assertEquals(80, loadedBitmaps.second.height)

            kotlinx.coroutines.runBlocking { repo.renameProject(saved.id, "Golden Sunset") }
            val renamed = kotlinx.coroutines.runBlocking { repo.getProjectById(saved.id) }
            assertEquals("Golden Sunset", renamed?.title)

            val duplicated = kotlinx.coroutines.runBlocking { repo.duplicateProject(saved.id) }
            assertTrue(duplicated != null)
            assertTrue(duplicated!!.id != saved.id)
            assertTrue(duplicated.title.contains("Golden Sunset"))

            // Auto-draft overwrites single AUTO_DRAFT_ID slot cleanly
            val draft = kotlinx.coroutines.runBlocking {
                repo.saveProject(
                    title = "Auto Draft",
                    sourceName = "CAMERA",
                    originalBitmap = orig,
                    workingBitmap = work,
                    thumbnailBitmap = work,
                    activeLookLabel = "Original",
                    isAutoDraft = true,
                    recipe = com.example.model.ProjectRecipe()
                )
            }
            assertEquals(com.example.data.ProjectRepository.AUTO_DRAFT_ID, draft.id)
            assertTrue(draft.isAutoDraft)

            kotlinx.coroutines.runBlocking {
                repo.deleteProject(saved.id)
                repo.deleteProject(duplicated.id)
                repo.deleteProject(draft.id)
            }
            assertEquals(null, kotlinx.coroutines.runBlocking { repo.getProjectById(saved.id) })
        } finally {
            db.close()
        }
    }

    @Test
    fun testV30_viewModelSmartEnhanceWatermarkDarkroomAndBatchConfig() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.PhotoEditorViewModel(app)
        val initDeadline = System.currentTimeMillis() + 15_000L
        while (vm.uiState.value.workingBitmap == null && System.currentTimeMillis() < initDeadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        // 1. Offline Smart Enhance mode + Subject sliders + Undo
        vm.applySmartEnhanceMode(com.example.model.SmartEnhanceMode.PORTRAIT_GLOW)
        val seDeadline = System.currentTimeMillis() + 10_000L
        while (vm.uiState.value.smartEnhance.mode != com.example.model.SmartEnhanceMode.PORTRAIT_GLOW &&
            System.currentTimeMillis() < seDeadline
        ) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        assertEquals(com.example.model.SmartEnhanceMode.PORTRAIT_GLOW, vm.uiState.value.smartEnhance.mode)
        assertEquals(0.45f, vm.uiState.value.smartEnhance.subjectPop, 0.01f)
        assertEquals(0.40f, vm.uiState.value.smartEnhance.subjectSmooth, 0.01f)

        vm.setSubjectPop(0.80f)
        vm.setSubjectSmooth(0.65f)
        vm.finishContinuousEdit()
        assertEquals(0.80f, vm.uiState.value.smartEnhance.subjectPop, 0.01f)
        assertEquals(0.65f, vm.uiState.value.smartEnhance.subjectSmooth, 0.01f)

        // 2. Custom Watermark controls & undo/redo
        vm.toggleWatermark(true)
        assertTrue(vm.uiState.value.watermark.enabled)
        vm.updateWatermark {
            it.copy(text = "Lumina Pro", style = com.example.model.WatermarkStyle.SIGNATURE)
        }
        assertEquals("Lumina Pro", vm.uiState.value.watermark.text)
        assertEquals(com.example.model.WatermarkStyle.SIGNATURE, vm.uiState.value.watermark.style)
        vm.undo()
        assertEquals(com.example.model.WatermarkStyle.CORNER_TAG, vm.uiState.value.watermark.style)
        vm.redo()
        assertEquals(com.example.model.WatermarkStyle.SIGNATURE, vm.uiState.value.watermark.style)

        // 3. Studio UI 3.0 Darkroom Zen Focus & Collapsible Tool Dock toggles
        assertFalse(vm.uiState.value.isZenFocusMode)
        vm.toggleZenFocusMode()
        assertTrue(vm.uiState.value.isZenFocusMode)
        vm.setZenFocusMode(false)
        assertFalse(vm.uiState.value.isZenFocusMode)

        assertFalse(vm.uiState.value.isToolDockCollapsed)
        vm.toggleToolDockCollapsed()
        assertTrue(vm.uiState.value.isToolDockCollapsed)
        vm.setToolDockCollapsed(false)
        assertFalse(vm.uiState.value.isToolDockCollapsed)

        // 4. Batch Export Modal state & multi-photo queue limit (max 20)
        vm.openBatchExportModal()
        assertTrue(vm.uiState.value.showBatchExportModal)
        assertTrue("Active watermark should carry into batch export default", vm.uiState.value.batchExport.watermark.enabled)
        val twentyFiveUris = (1..25).map { android.net.Uri.parse("content://media/external/images/media/$it") }
        vm.setBatchUris(twentyFiveUris)
        assertEquals(20, vm.uiState.value.batchExport.selectedUris.size)
        vm.updateBatchConfig {
            it.copy(recipeSource = com.example.model.BatchRecipeSource.WATERMARK_ONLY)
        }
        assertEquals(com.example.model.BatchRecipeSource.WATERMARK_ONLY, vm.uiState.value.batchExport.recipeSource)
        vm.closeBatchExportModal()
        assertFalse(vm.uiState.value.showBatchExportModal)
    }

    @Test
    fun testShotOnDeviceName_settingsGlobalResolutionAndNarrowCanvasRendering() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val prefs = app.getSharedPreferences("lumina_settings_prefs", android.content.Context.MODE_PRIVATE)
        val previousDeviceName = android.provider.Settings.Global.getString(
            app.contentResolver,
            android.provider.Settings.Global.DEVICE_NAME
        )
        try {
            android.provider.Settings.Global.putString(
                app.contentResolver,
                android.provider.Settings.Global.DEVICE_NAME,
                "Galaxy S24 Ultra"
            )
            assertEquals("SHOT ON GALAXY S24 ULTRA", com.example.model.StudioStampState.deviceShotOnLabel(app))

            // 1. Legacy stored model-only label upgrades automatically to friendly DEVICE_NAME
            prefs.edit()
                .putString("camera_stamp_label", com.example.model.StudioStampState.legacyModelOnlyShotOnLabel())
                .commit()
            val upgradedVm = com.example.viewmodel.PhotoEditorViewModel(app)
            assertEquals("SHOT ON GALAXY S24 ULTRA", upgradedVm.uiState.value.settings.cameraStamp.label)

            // 2. Explicit custom label is never clobbered on reload
            prefs.edit()
                .putString("camera_stamp_label", "SHOT ON MY LEICA M11")
                .commit()
            val customVm = com.example.viewmodel.PhotoEditorViewModel(app)
            assertEquals("SHOT ON MY LEICA M11", customVm.uiState.value.settings.cameraStamp.label)

            // 3. Reset to defaults restores friendly DEVICE_NAME
            customVm.resetAllSettingsToDefaults()
            assertEquals("SHOT ON GALAXY S24 ULTRA", customVm.uiState.value.settings.cameraStamp.label)

            // 4. All stamp styles render cleanly on a narrow portrait canvas with a 28-char label + date
            val narrowBase = Bitmap.createBitmap(360, 640, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.rgb(20, 24, 34))
            }
            com.example.model.StudioStampStyle.values()
                .filter { it != com.example.model.StudioStampStyle.NONE }
                .forEach { style ->
                    val longStamp = com.example.model.StudioStampState(
                        style = style,
                        label = "SHOT ON SAMSUNG GALAXY S24 U",
                        position = com.example.model.StampPosition.BOTTOM_LEFT,
                        color = com.example.model.StampInkColor.WHITE,
                        includeDate = true
                    )
                    val overlay = com.example.processing.StampRenderer.createStampOverlayBitmap(
                        width = 360,
                        height = 640,
                        stamp = longStamp,
                        dateOverride = "2026.12.26"
                    )
                    assertTrue("Overlay for $style should render", overlay != null)
                    assertEquals(360, overlay!!.width)
                    assertEquals(640, overlay.height)
                    overlay.recycle()

                    val rendered = com.example.processing.StampRenderer.applyStudioStamp(
                        source = narrowBase,
                        stamp = longStamp
                    )
                    assertEquals(360, rendered.width)
                    assertEquals(640, rendered.height)
                    if (rendered !== narrowBase) rendered.recycle()
                }
            narrowBase.recycle()
        } finally {
            android.provider.Settings.Global.putString(
                app.contentResolver,
                android.provider.Settings.Global.DEVICE_NAME,
                previousDeviceName
            )
            prefs.edit().remove("camera_stamp_label").commit()
        }
    }
}
