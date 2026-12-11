package com.example

import com.example.model.AdjustmentState
import com.example.model.CurvePoint
import com.example.model.CurvesState
import com.example.model.FilterPresets
import com.example.model.HslColorChannel
import com.example.model.HslState
import com.example.model.SingleCurve
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoEditorUnitTest {

    @Test
    fun testAdjustmentState_defaults() {
        val state = AdjustmentState()
        assertTrue(state.isDefault)

        val modified = state.copy(exposure = 20f)
        assertFalse(modified.isDefault)
    }

    @Test
    fun testCurves_linearInterpolation() {
        val curve = SingleCurve()
        assertTrue(curve.isLinear())

        // Linear midpoint
        assertEquals(0.5f, curve.evaluate(0.5f), 0.01f)

        // LUT size should be 256
        val lut = curve.buildLut()
        assertEquals(256, lut.size)
        assertEquals(0, lut[0])
        assertEquals(255, lut[255])
    }

    @Test
    fun testCurves_customPoints() {
        // Curve with high midpoint (brightened midtones)
        val curve = SingleCurve(
            listOf(CurvePoint(0f, 0f), CurvePoint(0.5f, 0.8f), CurvePoint(1f, 1f))
        )
        assertFalse(curve.isLinear())
        val midVal = curve.evaluate(0.5f)
        assertTrue("Midpoint value should be greater than 0.7f", midVal >= 0.7f)
    }

    @Test
    fun testHslState_defaults() {
        val hsl = HslState()
        assertTrue(hsl.isDefault)
        assertEquals(HslColorChannel.ORANGE, hsl.activeChannel)
    }

    @Test
    fun testFilterPresets_available() {
        assertTrue(FilterPresets.ALL_PRESETS.isNotEmpty())
        val original = FilterPresets.NONE
        assertEquals("original", original.id)
        val tealOrange = FilterPresets.ALL_PRESETS.firstOrNull { it.id == "teal_orange" }
        assertTrue(tealOrange != null)

        // Verify Grayscale, Sepia, and High Contrast presets
        val grayscale = FilterPresets.GRAYSCALE
        assertEquals("grayscale", grayscale.id)
        assertTrue(grayscale.isGrayscale)

        val sepia = FilterPresets.SEPIA
        assertEquals("sepia", sepia.id)
        assertTrue(sepia.isSepia)

        val highContrast = FilterPresets.HIGH_CONTRAST
        assertEquals("high_contrast", highContrast.id)
        assertTrue(highContrast.contrast > 50f)
    }

    @Test
    fun testExportFormat_and_fileSizeFormatting() {
        assertEquals("jpg", com.example.model.ExportFormat.JPEG.extension)
        assertEquals("png", com.example.model.ExportFormat.PNG.extension)

        val formattedMB = com.example.model.SavedImageInfo.formatFileSize(2097152L)
        assertTrue("Formatted size should contain MB, was: $formattedMB", formattedMB.contains("MB"))

        val formattedKB = com.example.model.SavedImageInfo.formatFileSize(500 * 1024L)
        assertTrue("Formatted size should contain KB, was: $formattedKB", formattedKB.contains("KB"))
    }

    @Test
    fun testSkinToneDetection_portraitTones() {
        // Fair warm skin tone (R=225, G=175, B=150)
        assertTrue(com.example.processing.BitmapProcessor.isSkinTone(225, 175, 150))

        // Olive / Tan skin tone (R=185, G=135, B=100)
        assertTrue(com.example.processing.BitmapProcessor.isSkinTone(185, 135, 100))

        // Non-skin colors (pure green, pure blue, pure gray)
        assertFalse("Pure green should not be detected as skin", com.example.processing.BitmapProcessor.isSkinTone(30, 200, 30))
        assertFalse("Pure blue sky should not be detected as skin", com.example.processing.BitmapProcessor.isSkinTone(40, 100, 220))
        assertFalse("Neutral gray should not be detected as skin", com.example.processing.BitmapProcessor.isSkinTone(128, 128, 128))
    }

    @Test
    fun testAdjustmentState_v2TonalFields_affectIsDefault() {
        val base = AdjustmentState()
        assertFalse(base.copy(highlights = -25f).isDefault)
        assertFalse(base.copy(shadows = 30f).isDefault)
        assertFalse(base.copy(whites = 15f).isDefault)
        assertFalse(base.copy(blacks = -10f).isDefault)
        assertFalse(base.copy(clarity = 20f).isDefault)
        assertFalse(base.copy(sharpness = 40f).isDefault)
        assertFalse(base.copy(vibrance = 15f).isDefault)
        assertFalse(base.copy(tint = -12f).isDefault)
        assertFalse(base.copy(softGlow = 25f).isDefault)
    }

    @Test
    fun testCurvesState_channelUpdateAndReset() {
        val state = CurvesState()
        val redCurve = SingleCurve(listOf(CurvePoint(0f, 0f), CurvePoint(0.5f, 0.7f), CurvePoint(1f, 1f)))
        val updated = state.copy(activeChannel = com.example.model.CurveChannel.RED).updateActiveCurve(redCurve)
        assertFalse(updated.getActiveCurve().isLinear())
        val reset = updated.resetActiveCurve()
        assertTrue(reset.getActiveCurve().isLinear())
    }

    @Test
    fun testAppStrings_englishAndKhmerCoverage() {
        val en = com.example.model.AppLanguage.ENGLISH
        val km = com.example.model.AppLanguage.KHMER

        assertEquals("Save", com.example.util.AppStrings.save(en))
        assertEquals("រក្សាទុក", com.example.util.AppStrings.save(km))
        assertTrue(com.example.util.AppStrings.autoEnhance(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.sliderSoftGlow(km).isNotBlank())
        assertEquals("Live Filters", com.example.util.AppStrings.liveFilters(en))
        assertTrue(com.example.util.AppStrings.liveFilters(km).isNotBlank())

        com.example.model.RetouchType.values().forEach { tool ->
            assertTrue(com.example.util.AppStrings.retouchTitle(tool, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.retouchTitle(tool, km).isNotBlank())
            assertTrue(com.example.util.AppStrings.retouchSubtitle(tool, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.retouchSubtitle(tool, km).isNotBlank())
        }
        com.example.model.FilterCategory.values().forEach { cat ->
            assertTrue(com.example.util.AppStrings.filterCategory(cat, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.filterCategory(cat, km).isNotBlank())
        }
        com.example.model.FrameStyle.values().forEach { frame ->
            assertTrue(com.example.util.AppStrings.frameLabel(frame, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.frameLabel(frame, km).isNotBlank())
        }
        assertTrue(FilterPresets.ALL_PRESETS.any { it.id == "portra_400" })
        assertTrue(FilterPresets.ALL_PRESETS.any { it.id == "obsidian_gold" })
        assertTrue(FilterPresets.ALL_PRESETS.any { it.id == "dream_halation" })
        assertTrue(FilterPresets.ALL_PRESETS.any { it.id == "alpine_crisp" })
        assertEquals("Apply", com.example.util.AppStrings.applyCrop(en))
        assertTrue(com.example.util.AppStrings.applyCrop(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.resetCrop(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.statusCropApplied(km).isNotBlank())
    }

    @Test
    fun testCropRect_fittedForAspectRatios() {
        // 1600x800 (2:1) -> 1:1 should center-crop width to 0.5 (left=0.25, right=0.75)
        val sq = com.example.model.CropRect.fittedForAspectRatio(
            1600, 800, com.example.model.CropAspectRatio.SQUARE
        )
        assertEquals(0.25f, sq.left, 0.01f)
        assertEquals(0.75f, sq.right, 0.01f)
        assertEquals(0f, sq.top, 0.01f)
        assertEquals(1f, sq.bottom, 0.01f)
        assertFalse(sq.isFull)

        // 1000x1000 (1:1) -> 4:5 (0.8) should center-crop width to 0.8 (left=0.1, right=0.9)
        val portrait45 = com.example.model.CropRect.fittedForAspectRatio(
            1000, 1000, com.example.model.CropAspectRatio.PORTRAIT_4_5
        )
        assertEquals(0.1f, portrait45.left, 0.01f)
        assertEquals(0.9f, portrait45.right, 0.01f)
        assertEquals(0f, portrait45.top, 0.01f)
        assertEquals(1f, portrait45.bottom, 0.01f)

        // 1000x1000 (1:1) -> 16:9 should center-crop height to 9/16 = 0.5625
        val wide169 = com.example.model.CropRect.fittedForAspectRatio(
            1000, 1000, com.example.model.CropAspectRatio.LANDSCAPE_16_9
        )
        assertEquals(0f, wide169.left, 0.01f)
        assertEquals(1f, wide169.right, 0.01f)
        assertEquals(0.5625f, wide169.height, 0.01f)

        // FREE & ORIGINAL on any photo should start full
        val freeRect = com.example.model.CropRect.fittedForAspectRatio(
            1200, 800, com.example.model.CropAspectRatio.FREE
        )
        assertTrue(freeRect.isFull)
        val origRect = com.example.model.CropRect.fittedForAspectRatio(
            1200, 800, com.example.model.CropAspectRatio.ORIGINAL
        )
        assertTrue(origRect.isFull)
    }

    @Test
    fun testAppUpdateChecker_manifestParsingAndVersionComparison() {
        val en = com.example.model.AppLanguage.ENGLISH
        val km = com.example.model.AppLanguage.KHMER
        assertEquals("Check for Updates", com.example.util.AppStrings.checkForUpdates(en))
        assertTrue(com.example.util.AppStrings.checkForUpdates(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.upToDateTitle(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.updateAvailableTitle(km).isNotBlank())

        // Semantic version comparison
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions("2.5.0", "2.4.0") > 0)
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions("2.10.0", "2.4.0") > 0)
        assertEquals(0, com.example.processing.AppUpdateChecker.compareSemanticVersions("v2.4.0", "2.4.0"))
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions("2.3.0", "2.4.0") < 0)

        // Custom version.json parsing
        val customJson = """
            {
              "versionCode": 12,
              "versionName": "2.6.0",
              "releaseNotes": "Added HDR Tone Mapping",
              "downloadUrl": "https://example.com/lumina-v2.6.0.apk",
              "mandatory": true
            }
        """.trimIndent()
        val parsedCustom = com.example.processing.AppUpdateChecker.parseManifestJson(customJson)
        assertTrue(parsedCustom != null)
        assertEquals(12L, parsedCustom!!.versionCode)
        assertEquals("2.6.0", parsedCustom.versionName)
        assertEquals("Added HDR Tone Mapping", parsedCustom.releaseNotes)
        assertEquals("https://example.com/lumina-v2.6.0.apk", parsedCustom.downloadUrl)
        assertTrue(parsedCustom.isMandatory)
        assertTrue(com.example.processing.AppUpdateChecker.isUpdateAvailable(10L, "2.4.0", parsedCustom))

        // GitHub Releases API JSON parsing
        val githubJson = """
            {
              "tag_name": "v2.4.0",
              "body": "Latest stable release",
              "html_url": "https://github.com/example/lumina/releases/tag/v2.4.0"
            }
        """.trimIndent()
        val parsedGh = com.example.processing.AppUpdateChecker.parseManifestJson(githubJson)
        assertTrue(parsedGh != null)
        assertEquals("2.4.0", parsedGh!!.versionName)
        assertFalse(com.example.processing.AppUpdateChecker.isUpdateAvailable(10L, "2.4.0", parsedGh))

        // Invalid JSON returns null
        assertEquals(null, com.example.processing.AppUpdateChecker.parseManifestJson("{not valid json"))
    }

    @Test
    fun testComputeSkinProbability_and_v25Strings() {
        val warmSkinProb = com.example.processing.BitmapProcessor.computeSkinProbability(225, 175, 150)
        assertTrue("Warm skin tone should have strong probability (> 0.45f), was $warmSkinProb", warmSkinProb >= 0.45f)

        val nonSkinProb = com.example.processing.BitmapProcessor.computeSkinProbability(30, 100, 220)
        assertEquals(0f, nonSkinProb, 0.001f)

        val en = com.example.model.AppLanguage.ENGLISH
        val km = com.example.model.AppLanguage.KHMER
        assertEquals("Detail", com.example.util.AppStrings.texturePreserveLabel(en))
        assertTrue(com.example.util.AppStrings.texturePreserveLabel(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.skinSmoothBannerTitle(en).contains("Gaussian"))
        assertTrue(com.example.util.AppStrings.skinSmoothBannerTitle(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.skinSmoothBannerDesc(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.skinSmoothBannerDesc(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.studioCapabilities(en).contains(com.example.BuildConfig.VERSION_NAME))
        assertTrue(com.example.util.AppStrings.zoomIn(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.zoomIn(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.zoomOut(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.resetZoom(en).contains("1.0x"))
    }

    @Test
    fun testCanvasZoomHelpers_stepProgressionAndOffsetClamping() {
        var z = com.example.ui.components.MIN_CANVAS_ZOOM
        z = com.example.ui.components.nextZoomInStep(z)
        assertEquals(1.5f, z, 0.001f)
        z = com.example.ui.components.nextZoomInStep(z)
        assertEquals(2.0f, z, 0.001f)
        z = com.example.ui.components.nextZoomInStep(z)
        assertEquals(3.0f, z, 0.001f)
        z = com.example.ui.components.nextZoomInStep(z)
        assertEquals(4.5f, z, 0.001f)
        z = com.example.ui.components.nextZoomInStep(z)
        assertEquals(6.0f, z, 0.001f)

        val (zoomedScale, zoomedOffset) = com.example.ui.components.computeZoomedState(
            currentScale = 2.0f,
            currentOffset = androidx.compose.ui.geometry.Offset(5000f, -5000f),
            targetScale = 4.0f,
            renderW = 800f,
            renderH = 600f,
            containerW = 1000f,
            containerH = 1000f
        )
        assertEquals(4.0f, zoomedScale, 0.001f)
        assertTrue("Offset should clamp within scaled bounds", kotlin.math.abs(zoomedOffset.x) <= 1200.1f)
        assertTrue("Offset should clamp within scaled bounds", kotlin.math.abs(zoomedOffset.y) <= 900.1f)

        val (resetScale, resetOffset) = com.example.ui.components.computeZoomedState(
            currentScale = 3.0f,
            currentOffset = androidx.compose.ui.geometry.Offset(120f, -80f),
            targetScale = com.example.ui.components.nextZoomOutStep(1.4f),
            renderW = 800f,
            renderH = 600f,
            containerW = 1000f,
            containerH = 1000f
        )
        assertEquals(1.0f, resetScale, 0.001f)
        assertEquals(androidx.compose.ui.geometry.Offset.Zero, resetOffset)
    }

    @Test
    fun testUpgradeFromOlderVersion_manifestAndGithubAssets() {
        // GitHub release with .apk asset should extract the direct .apk browser_download_url
        val githubWithAsset = """
            {
              "tag_name": "v2.5.0",
              "body": "Localized Gaussian smoothing & detail slider",
              "html_url": "https://github.com/example/lumina/releases/tag/v2.5.0",
              "assets": [
                {
                  "name": "LuminaPhoto.apk",
                  "browser_download_url": "https://github.com/example/lumina/releases/download/v2.5.0/LuminaPhoto.apk"
                }
              ]
            }
        """.trimIndent()
        val parsed = com.example.processing.AppUpdateChecker.parseManifestJson(githubWithAsset)
        assertTrue(parsed != null)
        assertEquals("2.5.0", parsed!!.versionName)
        assertEquals(
            "https://github.com/example/lumina/releases/download/v2.5.0/LuminaPhoto.apk",
            parsed.downloadUrl
        )
        // Older installs (v2.3.0 Build 9 & v2.4.0 Build 10) must detect v2.5.0 as available
        assertTrue(com.example.processing.AppUpdateChecker.isUpdateAvailable(9L, "2.3.0", parsed))
        assertTrue(com.example.processing.AppUpdateChecker.isUpdateAvailable(10L, "2.4.0", parsed))

        // Manifest builder round-trip
        val json = com.example.processing.AppUpdateChecker.buildVersionManifestJson(
            versionCode = 11L,
            versionName = "2.5.0",
            releaseNotes = "Gaussian skin smooth",
            downloadUrl = "https://example.com/LuminaPhoto.apk"
        )
        val reparsed = com.example.processing.AppUpdateChecker.parseManifestJson(json)
        assertTrue(reparsed != null)
        assertEquals(11L, reparsed!!.versionCode)
        assertEquals("2.5.0", reparsed.versionName)
        assertTrue(com.example.processing.AppUpdateChecker.isUpdateAvailable(10L, "2.4.0", reparsed))

        val en = com.example.model.AppLanguage.ENGLISH
        val km = com.example.model.AppLanguage.KHMER
        assertEquals("Updated from v2.4.0 → v2.5.0", com.example.util.AppStrings.updatedFromLabel("2.4.0", "2.5.0", en))
        assertTrue(com.example.util.AppStrings.updatedFromLabel("2.4.0", "2.5.0", km).isNotBlank())
        assertTrue(com.example.util.AppStrings.updateSourceLabel(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.updateSourceLabel(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.customLinkDisabledNote(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.customLinkDisabledNote(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.externalLinksDisabledInBeta1Note(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.externalLinksDisabledInBeta1Note(km).isNotBlank())
        assertFalse(com.example.processing.AppUpdateChecker.isCustomLinkEnabled("3.0.0-beta.1"))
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
        assertTrue(
            com.example.processing.AppUpdateChecker.isOfficialUpdateFeedUrl(
                com.example.processing.AppUpdateChecker.DEFAULT_UPDATE_FEED_URL
            )
        )
        assertFalse(
            com.example.processing.AppUpdateChecker.isOfficialUpdateFeedUrl(
                "https://custom.example.com/version.json"
            )
        )
        assertEquals(
            "https://github.com/jobicam/Lumina-photo-studio",
            com.example.processing.AppUpdateChecker.DEFAULT_UPDATE_FEED_URL
        )
        assertEquals(
            com.example.processing.AppUpdateChecker.DEFAULT_UPDATE_FEED_URL,
            com.example.model.UserSettings().updateFeedUrl
        )

        // GitHub web URL normalization -> API latest endpoint
        assertEquals(
            "https://api.github.com/repos/alice/lumina/releases/latest",
            com.example.processing.AppUpdateChecker.normalizeFeedUrl("https://github.com/alice/lumina")
        )
        assertEquals(
            "https://api.github.com/repos/alice/lumina/releases/latest",
            com.example.processing.AppUpdateChecker.normalizeFeedUrl("https://github.com/alice/lumina/releases")
        )
        assertTrue(
            com.example.processing.AppUpdateChecker.containsTemplatePlaceholder(
                "https://api.github.com/repos/<owner>/<repo>/releases/latest"
            )
        )
        assertFalse(
            com.example.processing.AppUpdateChecker.containsTemplatePlaceholder(
                "https://api.github.com/repos/alice/lumina/releases/latest"
            )
        )

        // JSON array response (e.g. /releases?per_page=1 or /tags?per_page=1)
        val tagsArrayJson = """[ { "name": "v2.5.0" } ]"""
        val parsedTag = com.example.processing.AppUpdateChecker.parseManifestJson(
            tagsArrayJson,
            fallbackReleaseUrl = "https://github.com/alice/lumina/releases"
        )
        assertTrue(parsedTag != null)
        assertEquals("2.5.0", parsedTag!!.versionName)
        assertEquals("https://github.com/alice/lumina/releases", parsedTag.downloadUrl)
    }

    @Test
    fun testAppUpdateChecker_prefixedTagsQueryParamsAndEmptyDownloadFallback() {
        // Prefixed and suffixed tag names should parse numeric semver cleanly
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions("lumina-v2.6.0-rc1", "2.5.0") > 0)
        assertEquals(0, com.example.processing.AppUpdateChecker.compareSemanticVersions("android-2.5.0+11", "2.5.0"))

        // Asset URL with query parameters should still match as .apk
        val queryAssetJson = """
            {
              "tag_name": "lumina-v2.6.0",
              "html_url": "https://github.com/alice/lumina/releases/tag/v2.6.0",
              "assets": [
                {
                  "name": "LuminaPhoto",
                  "browser_download_url": "https://cdn.example.com/LuminaPhoto.apk?download=1"
                }
              ]
            }
        """.trimIndent()
        val parsedQuery = com.example.processing.AppUpdateChecker.parseManifestJson(queryAssetJson)
        assertTrue(parsedQuery != null)
        assertEquals("https://cdn.example.com/LuminaPhoto.apk?download=1", parsedQuery!!.downloadUrl)
        assertTrue(com.example.processing.AppUpdateChecker.isUpdateAvailable(11L, "2.5.0", parsedQuery))

        // Empty downloadUrl should fall back to fallbackReleaseUrl
        val emptyUrlJson = """
            {
              "versionCode": 12,
              "versionName": "2.6.0",
              "downloadUrl": ""
            }
        """.trimIndent()
        val parsedEmpty = com.example.processing.AppUpdateChecker.parseManifestJson(
            emptyUrlJson,
            fallbackReleaseUrl = "https://github.com/alice/lumina/releases"
        )
        assertTrue(parsedEmpty != null)
        assertEquals("https://github.com/alice/lumina/releases", parsedEmpty!!.downloadUrl)

        // GitHub /blob/ file URL normalization & friendly 404 diagnostics
        assertEquals(
            "https://raw.githubusercontent.com/jobicam/Lumina-photo-studio/main/version.json",
            com.example.processing.AppUpdateChecker.normalizeFeedUrl(
                "https://github.com/jobicam/Lumina-photo-studio/blob/main/version.json"
            )
        )
        assertEquals(
            "https://api.github.com/repos/jobicam/Lumina-photo-studio/releases/latest",
            com.example.processing.AppUpdateChecker.normalizeFeedUrl(
                "https://github.com/jobicam/Lumina-photo-studio"
            )
        )
        val msgNoRelease = com.example.processing.AppUpdateChecker.buildFriendly404Message(
            "https://api.github.com/repos/jobicam/Lumina-photo-studio/releases/latest",
            repoAccessible = true
        )
        assertTrue(msgNoRelease.contains("public") && msgNoRelease.contains("Release"))
        val msgPrivate = com.example.processing.AppUpdateChecker.buildFriendly404Message(
            "https://api.github.com/repos/jobicam/Lumina-photo-studio/releases/latest",
            repoAccessible = false
        )
        assertTrue(msgPrivate.contains("Private"))
    }

    @Test
    fun testBackgroundBlur_stateDefaultsAndBilingualStrings() {
        val base = AdjustmentState()
        assertTrue(base.isDefault)
        // Moving focus center while blur is 0 should still count as default (no visible blur applied)
        assertTrue(base.copy(blurFocusX = 0.25f, blurFocusY = 0.75f, blurFocusRadius = 0.45f).isDefault)
        // Enabling background blur marks adjustments non-default
        assertFalse(base.copy(backgroundBlur = 50f).isDefault)

        val en = com.example.model.AppLanguage.ENGLISH
        val km = com.example.model.AppLanguage.KHMER
        assertTrue(com.example.util.AppStrings.sliderBackgroundBlur(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.sliderBackgroundBlur(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.sliderFocusSize(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.sliderFocusSize(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.protectSubjectLabel(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.protectSubjectLabel(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.blurFocusHint(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.blurFocusHint(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.statusCacheClearFailed(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.statusCacheClearFailed(km).isNotBlank())

        val manifestJson = com.example.processing.AppUpdateChecker.buildVersionManifestJson(
            versionCode = 17L,
            versionName = "2.10.1"
        )
        assertTrue(manifestJson.contains("Motion Blur"))
        assertTrue(manifestJson.contains("LUT"))
    }

    @Test
    fun testRetouchStudio_categoriesAndBilingualStrings() {
        val en = com.example.model.AppLanguage.ENGLISH
        val km = com.example.model.AppLanguage.KHMER

        assertTrue(com.example.util.AppStrings.retouchStudioTitle(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.retouchStudioTitle(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.retouchStudioDesc(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.retouchStudioDesc(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.restoreBrushLabel(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.restoreBrushLabel(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.restoreBrushSubtitle(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.restoreBrushSubtitle(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.retouchRestoreModeBadge(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.retouchRestoreModeBadge(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.sculptDragHint(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.sculptDragHint(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.statusRetouchRestored(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.statusRetouchRestored(km).isNotBlank())

        assertEquals(6, com.example.model.RetouchType.values().size)
        assertFalse(com.example.model.RetouchType.values().any { it.name == "BLEMISH" })
        val categories = com.example.model.RetouchType.values().map { it.category }.toSet()
        assertEquals(com.example.model.RetouchCategory.values().toSet(), categories)
    }

    @Test
    fun testCubeLutParser_parseSerializeAndBuiltInLuts() {
        val sampleCube = """
            # Test 2x2x2 Swap R & B LUT
            TITLE "Swap Red Blue"
            LUT_3D_SIZE 2
            DOMAIN_MIN 0.0 0.0 0.0
            DOMAIN_MAX 1.0 1.0 1.0
            0.0 0.0 0.0
            0.0 0.0 1.0
            0.0 1.0 0.0
            0.0 1.0 1.0
            1.0 0.0 0.0
            1.0 0.0 1.0
            1.0 1.0 0.0
            1.0 1.0 1.0
        """.trimIndent()

        val parsed = com.example.processing.CubeLutParser.parseCubeLut(
            id = "test_swap",
            fallbackName = "Fallback",
            content = sampleCube
        )
        assertEquals("Swap Red Blue", parsed.name)
        assertEquals(2, parsed.size)
        assertEquals(2 * 2 * 2 * 3, parsed.table.size)

        val serialized = com.example.processing.CubeLutParser.serializeCubeLut(parsed)
        val reparsed = com.example.processing.CubeLutParser.parseCubeLut(
            id = "test_swap_2",
            fallbackName = "Fallback",
            content = serialized
        )
        assertEquals(parsed.name, reparsed.name)
        assertEquals(parsed.size, reparsed.size)
        for (i in parsed.table.indices) {
            assertEquals(parsed.table[i], reparsed.table[i], 0.001f)
        }

        // Built-in cinema 3D LUTs
        assertEquals(4, com.example.processing.BuiltInLuts.ALL.size)
        com.example.processing.BuiltInLuts.ALL.forEach { lut ->
            assertEquals(17, lut.size)
            assertEquals(17 * 17 * 17 * 3, lut.table.size)
            assertTrue(lut.isBuiltIn)
        }
    }

    @Test
    fun testColorGradeMotionBlurAndBilingualStrings() {
        val baseAdj = AdjustmentState()
        // Changing motion blur target/angle while intensity == 0 keeps isDefault == true
        assertTrue(
            baseAdj.copy(
                motionBlurTarget = com.example.model.MotionBlurTarget.SUBJECT,
                motionBlurAngle = 135f
            ).isDefault
        )
        assertFalse(baseAdj.copy(motionBlurIntensity = 35f).isDefault)

        var grade = com.example.model.ColorGradeState()
        assertTrue(grade.isDefault)
        assertFalse(grade.hasVisibleEffect)

        grade = grade.updateActiveWheel(
            com.example.model.ColorWheelValue(hueDegrees = 210f, saturation = 0.65f, luminance = -10f)
        )
        assertTrue(grade.hasVisibleEffect)
        assertFalse(grade.isDefault)
        val resetOne = grade.resetActiveWheel()
        assertFalse(resetOne.hasVisibleEffect)

        val en = com.example.model.AppLanguage.ENGLISH
        val km = com.example.model.AppLanguage.KHMER
        com.example.model.MotionBlurTarget.values().forEach { target ->
            assertTrue(com.example.util.AppStrings.motionTargetLabel(target, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.motionTargetLabel(target, km).isNotBlank())
        }
        com.example.model.ColorGradeTone.values().forEach { tone ->
            assertTrue(com.example.util.AppStrings.colorGradeToneLabel(tone, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.colorGradeToneLabel(tone, km).isNotBlank())
        }
        com.example.model.FilterBrowserMode.values().forEach { mode ->
            assertTrue(com.example.util.AppStrings.filterBrowserLabel(mode, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.filterBrowserLabel(mode, km).isNotBlank())
        }
        assertTrue(com.example.util.AppStrings.sliderBokehBloom(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.sliderMotionTrail(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.sliderMotionAngle(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.tabColorGradeLabel(km).isNotBlank())
    }

    @Test
    fun testRetouchUpgrade_sculptModesHardnessAndBilingualStrings() {
        val en = com.example.model.AppLanguage.ENGLISH
        val km = com.example.model.AppLanguage.KHMER

        assertTrue(com.example.util.AppStrings.hardnessLabel(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.hardnessLabel(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.resetRetouchLabel(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.resetRetouchLabel(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.statusRetouchReset(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.statusRetouchReset(km).isNotBlank())

        com.example.model.SculptMode.values().forEach { mode ->
            assertTrue(com.example.util.AppStrings.sculptModeLabel(mode, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.sculptModeLabel(mode, km).isNotBlank())
            assertTrue(com.example.util.AppStrings.sculptModeHint(mode, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.sculptModeHint(mode, km).isNotBlank())
        }

        com.example.model.RetouchType.values().forEach { tool ->
            assertTrue(tool.defaultHardness in 0.1f..1.0f)
            val defaults = com.example.model.RetouchToolSettings.defaultFor(tool)
            assertEquals(tool.defaultRadius, defaults.radius, 0.001f)
            assertEquals(tool.defaultIntensity, defaults.intensity, 0.001f)
            assertEquals(tool.defaultHardness, defaults.hardness, 0.001f)
            assertTrue(com.example.util.AppStrings.retouchProTip(tool, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.retouchProTip(tool, km).isNotBlank())
        }
    }

    @Test
    fun testTabReorder_cropStraightenAndV211BilingualStrings() {
        // Default tab order prioritizes CROP early
        val defaultOrder = com.example.model.UserSettings.DEFAULT_EDITOR_TAB_ORDER
        assertEquals(com.example.viewmodel.EditorTab.values().size, defaultOrder.size)
        assertEquals(com.example.viewmodel.EditorTab.FILTERS, defaultOrder[0])
        assertEquals(com.example.viewmodel.EditorTab.CROP, defaultOrder[1])

        // Parsing handles duplicates, partial lists, and unknown names safely
        val parsed = com.example.model.UserSettings.parseTabOrder("HSL,CROP,HSL,UNKNOWN_TAB,FILTERS")
        assertEquals(com.example.viewmodel.EditorTab.values().size, parsed.size)
        assertEquals(com.example.viewmodel.EditorTab.HSL, parsed[0])
        assertEquals(com.example.viewmodel.EditorTab.CROP, parsed[1])
        assertEquals(com.example.viewmodel.EditorTab.FILTERS, parsed[2])
        assertEquals(parsed.toSet(), com.example.viewmodel.EditorTab.values().toSet())

        val serialized = com.example.model.UserSettings.serializeTabOrder(parsed)
        assertEquals(parsed, com.example.model.UserSettings.parseTabOrder(serialized))

        // Crop ratio inversion swaps portrait/landscape ratio cleanly
        val ratio45 = com.example.model.CropAspectRatio.PORTRAIT_4_5
        assertEquals(0.8f, com.example.model.CropRect.effectiveRatio(1000, 1000, ratio45, invertOrientation = false)!!, 0.001f)
        assertEquals(1.25f, com.example.model.CropRect.effectiveRatio(1000, 1000, ratio45, invertOrientation = true)!!, 0.001f)
        assertEquals(null, com.example.model.CropRect.effectiveRatio(1000, 1000, com.example.model.CropAspectRatio.FREE, invertOrientation = true))

        // Straighten auto-scale ensures corners stay filled and scales up as angle grows
        assertEquals(1f, com.example.model.CropRect.straightenAutoScale(0f, 1000, 800), 0.001f)
        val scale15 = com.example.model.CropRect.straightenAutoScale(15f, 1000, 800)
        val scale30 = com.example.model.CropRect.straightenAutoScale(30f, 1000, 800)
        assertTrue("15deg auto-scale should exceed 1.0f, was $scale15", scale15 > 1.15f)
        assertTrue("30deg auto-scale should exceed 15deg, was $scale30 vs $scale15", scale30 > scale15)

        // Bilingual EN & KM strings for v2.11 crop/settings/reorder
        val en = com.example.model.AppLanguage.ENGLISH
        val km = com.example.model.AppLanguage.KHMER
        listOf(
            com.example.util.AppStrings.rotateLeft90(en) to com.example.util.AppStrings.rotateLeft90(km),
            com.example.util.AppStrings.rotateRight90(en) to com.example.util.AppStrings.rotateRight90(km),
            com.example.util.AppStrings.straightenLabel(en) to com.example.util.AppStrings.straightenLabel(km),
            com.example.util.AppStrings.swapOrientationLabel(en) to com.example.util.AppStrings.swapOrientationLabel(km),
            com.example.util.AppStrings.cropGridLabel(en) to com.example.util.AppStrings.cropGridLabel(km),
            com.example.util.AppStrings.editorToolbarSection(en) to com.example.util.AppStrings.editorToolbarSection(km),
            com.example.util.AppStrings.reorderTabsTitle(en) to com.example.util.AppStrings.reorderTabsTitle(km),
            com.example.util.AppStrings.resetSettingsLabel(en) to com.example.util.AppStrings.resetSettingsLabel(km),
            com.example.util.AppStrings.autoSaveDraftsLabel(en) to com.example.util.AppStrings.autoSaveDraftsLabel(km),
            com.example.util.AppStrings.settingsCategoryAll(en) to com.example.util.AppStrings.settingsCategoryAll(km),
            com.example.util.AppStrings.settingsCategoryExport(en) to com.example.util.AppStrings.settingsCategoryExport(km),
            com.example.util.AppStrings.settingsCategoryStudio(en) to com.example.util.AppStrings.settingsCategoryStudio(km),
            com.example.util.AppStrings.settingsCategorySystem(en) to com.example.util.AppStrings.settingsCategorySystem(km),
            com.example.util.AppStrings.studioProfileTitle(en) to com.example.util.AppStrings.studioProfileTitle(km),
            com.example.util.AppStrings.resetConfirmTitle(en) to com.example.util.AppStrings.resetConfirmTitle(km),
            com.example.util.AppStrings.resetConfirmBody(en) to com.example.util.AppStrings.resetConfirmBody(km),
            com.example.util.AppStrings.qualityTierLabel(95, en) to com.example.util.AppStrings.qualityTierLabel(95, km)
        ).forEach { (enStr, kmStr) ->
            assertTrue(enStr.isNotBlank())
            assertTrue(kmStr.isNotBlank())
        }
        com.example.model.CropGridStyle.values().forEach { style ->
            assertTrue(com.example.util.AppStrings.cropGridStyleLabel(style, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.cropGridStyleLabel(style, km).isNotBlank())
        }
    }

    @Test
    fun testStudioStampState_presetsTiltTabOrderAndBilingualStrings() {
        val base = com.example.model.StudioStampState()
        assertTrue(base.isDefault)
        assertFalse(base.hasVisibleEffect)
        assertEquals(com.example.model.StudioStampStyle.NONE, base.style)
        assertEquals(com.example.model.StampPosition.BOTTOM_LEFT, base.position)
        assertEquals(0f, base.rotationDegrees, 0.001f)
        assertEquals(com.example.model.StudioStampState.DEFAULT_STAMP_LABEL, base.label)
        assertEquals("SHOT ON LUMINA", base.resolvedStampLabel("2025.03.10"))

        val active = base.copy(
            style = com.example.model.StudioStampStyle.CIRCULAR_SEAL,
            label = "gallery proof",
            rotationDegrees = -7.5f,
            includeDate = true
        )
        assertFalse(active.isDefault)
        assertTrue(active.hasVisibleEffect)
        assertEquals("GALLERY PROOF · 2025.03.10", active.resolvedStampLabel("2025.03.10"))

        val blankFallsBack = active.copy(label = "   ", includeDate = false)
        assertEquals("SHOT ON LUMINA", blankFallsBack.resolvedStampLabel())

        // Verify all 6 quick labels are non-empty uppercase tags
        assertEquals(6, com.example.model.StudioStampState.QUICK_LABELS.size)
        com.example.model.StudioStampState.QUICK_LABELS.forEach { tag ->
            assertTrue(tag.isNotBlank())
            assertEquals(tag.uppercase(java.util.Locale.US), tag)
        }

        // Verify all 4 StampPreset quick looks configure valid non-NONE stamps
        assertEquals(4, com.example.model.StampPreset.values().size)
        com.example.model.StampPreset.values().forEach { preset ->
            assertTrue(preset.style != com.example.model.StudioStampStyle.NONE)
            assertTrue(preset.label.isNotBlank())
            assertTrue(preset.rotationDegrees in -15f..15f)
        }

        // EditorTab.STAMPS is included in default order and migrates legacy WATERMARK preferences
        assertTrue(com.example.viewmodel.EditorTab.STAMPS in com.example.model.UserSettings.DEFAULT_EDITOR_TAB_ORDER)
        val migratedOrder = com.example.model.UserSettings.parseTabOrder("FILTERS,WATERMARK,CROP")
        assertEquals(com.example.viewmodel.EditorTab.STAMPS, migratedOrder[1])
        val missingOrder = com.example.model.UserSettings.parseTabOrder("FILTERS,CROP,ADJUST,RETOUCH,COLOR_GRADE,CURVES,HSL")
        assertTrue(com.example.viewmodel.EditorTab.STAMPS in missingOrder)

        // Bilingual EN & KM strings for Studio Stamps, Presets, Tilt, and Frame Margin
        val en = com.example.model.AppLanguage.ENGLISH
        val km = com.example.model.AppLanguage.KHMER
        com.example.model.StudioStampStyle.values().forEach { style ->
            assertTrue(com.example.util.AppStrings.stampStyleLabel(style, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.stampStyleLabel(style, km).isNotBlank())
        }
        com.example.model.StampPreset.values().forEach { preset ->
            assertTrue(com.example.util.AppStrings.stampPresetLabel(preset, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.stampPresetLabel(preset, km).isNotBlank())
        }
        listOf(
            com.example.util.AppStrings.tabStampsLabel(en) to com.example.util.AppStrings.tabStampsLabel(km),
            com.example.util.AppStrings.stampsSectionLabel(en) to com.example.util.AppStrings.stampsSectionLabel(km),
            com.example.util.AppStrings.stampsSubtitle(en) to com.example.util.AppStrings.stampsSubtitle(km),
            com.example.util.AppStrings.stampActiveBadge(en) to com.example.util.AppStrings.stampActiveBadge(km),
            com.example.util.AppStrings.stampTextHint(en) to com.example.util.AppStrings.stampTextHint(km),
            com.example.util.AppStrings.stampDateLabel(en) to com.example.util.AppStrings.stampDateLabel(km),
            com.example.util.AppStrings.stampDeviceChip(en) to com.example.util.AppStrings.stampDeviceChip(km),
            com.example.util.AppStrings.stampFineTuneLabel(en) to com.example.util.AppStrings.stampFineTuneLabel(km),
            com.example.util.AppStrings.stampOpacityLabel(en) to com.example.util.AppStrings.stampOpacityLabel(km),
            com.example.util.AppStrings.stampSizeLabel(en) to com.example.util.AppStrings.stampSizeLabel(km),
            com.example.util.AppStrings.stampTiltLabel(en) to com.example.util.AppStrings.stampTiltLabel(km),
            com.example.util.AppStrings.stampPositionLabel(en) to com.example.util.AppStrings.stampPositionLabel(km),
            com.example.util.AppStrings.stampInkLabel(en) to com.example.util.AppStrings.stampInkLabel(km),
            com.example.util.AppStrings.stampPresetsTitle(en) to com.example.util.AppStrings.stampPresetsTitle(km),
            com.example.util.AppStrings.frameMarginCaptionLabel(en) to com.example.util.AppStrings.frameMarginCaptionLabel(km),
            com.example.util.AppStrings.addFrameStampHint(en) to com.example.util.AppStrings.addFrameStampHint(km),
            com.example.util.AppStrings.statusStampReset(en) to com.example.util.AppStrings.statusStampReset(km),
            com.example.util.AppStrings.resetAllEditsLabel(en) to com.example.util.AppStrings.resetAllEditsLabel(km),
            com.example.util.AppStrings.statusAllEditsReset(en) to com.example.util.AppStrings.statusAllEditsReset(km),
            com.example.util.AppStrings.statusStampPresetApplied(com.example.model.StampPreset.GALLERY_EDITION, en) to
                com.example.util.AppStrings.statusStampPresetApplied(com.example.model.StampPreset.GALLERY_EDITION, km)
        ).forEach { (enStr, kmStr) ->
            assertTrue(enStr.isNotBlank())
            assertTrue(kmStr.isNotBlank())
        }
    }

    @Test
    fun testCameraStudioModels_aspectRatioZoomEvAndBilingualStrings() {
        // Orientation-aware aspect ratio targets
        assertEquals(null, com.example.model.CameraAspectRatio.FULL.targetWidthToHeight(1080, 1920))
        assertEquals(0.75f, com.example.model.CameraAspectRatio.RATIO_4_3.targetWidthToHeight(1080, 1920)!!, 0.001f)
        assertEquals(4f / 3f, com.example.model.CameraAspectRatio.RATIO_4_3.targetWidthToHeight(1920, 1080)!!, 0.001f)
        assertEquals(1f, com.example.model.CameraAspectRatio.RATIO_1_1.targetWidthToHeight(1920, 1080)!!, 0.001f)

        // Zoom preset clamping and formatting
        val ultraWidePresets = com.example.model.CameraStudioUtils.buildZoomPresets(0.6f, 8.0f)
        assertEquals(listOf(0.6f, 1.0f, 2.0f, 3.0f, 5.0f), ultraWidePresets)
        assertEquals("0.6x", com.example.model.CameraStudioUtils.formatZoomLabel(0.6f))
        assertEquals("1x", com.example.model.CameraStudioUtils.formatZoomLabel(1.0f))
        assertEquals("2.4x", com.example.model.CameraStudioUtils.formatZoomLabel(2.4f))

        // EV compensation formatting
        assertEquals("0.0 EV", com.example.model.CameraStudioUtils.formatExposureEv(0, 0.33f))
        assertEquals("+1.0 EV", com.example.model.CameraStudioUtils.formatExposureEv(3, 0.333f))
        assertEquals("-0.7 EV", com.example.model.CameraStudioUtils.formatExposureEv(-2, 0.333f))

        // Bilingual EN & KM camera strings
        val en = com.example.model.AppLanguage.ENGLISH
        val km = com.example.model.AppLanguage.KHMER
        com.example.model.CameraTimerMode.values().forEach { mode ->
            assertTrue(com.example.util.AppStrings.cameraTimerLabel(mode, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.cameraTimerLabel(mode, km).isNotBlank())
        }
        com.example.model.CameraAspectRatio.values().forEach { ratio ->
            assertTrue(com.example.util.AppStrings.cameraRatioLabel(ratio, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.cameraRatioLabel(ratio, km).isNotBlank())
        }
        com.example.model.CameraGridMode.values().forEach { grid ->
            assertTrue(com.example.util.AppStrings.cameraGridLabel(grid, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.cameraGridLabel(grid, km).isNotBlank())
        }
        com.example.model.CameraFlashMode.values().forEach { flash ->
            assertTrue(com.example.util.AppStrings.cameraFlashLabel(flash, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.cameraFlashLabel(flash, km).isNotBlank())
        }
        listOf(
            com.example.util.AppStrings.cameraProToolsLabel(en) to com.example.util.AppStrings.cameraProToolsLabel(km),
            com.example.util.AppStrings.cameraTimerTitle(en) to com.example.util.AppStrings.cameraTimerTitle(km),
            com.example.util.AppStrings.cameraRatioTitle(en) to com.example.util.AppStrings.cameraRatioTitle(km),
            com.example.util.AppStrings.cameraGridTitle(en) to com.example.util.AppStrings.cameraGridTitle(km),
            com.example.util.AppStrings.cameraExposureLabel(en) to com.example.util.AppStrings.cameraExposureLabel(km),
            com.example.util.AppStrings.cameraFilterStrengthLabel(en) to com.example.util.AppStrings.cameraFilterStrengthLabel(km),
            com.example.util.AppStrings.cameraTimerCancelHint(en) to com.example.util.AppStrings.cameraTimerCancelHint(km),
            com.example.util.AppStrings.cameraMirrorSelfieLabel(en) to com.example.util.AppStrings.cameraMirrorSelfieLabel(km),
            com.example.util.AppStrings.cameraQuickReviewLabel(en) to com.example.util.AppStrings.cameraQuickReviewLabel(km),
            com.example.util.AppStrings.cameraReviewRetake(en) to com.example.util.AppStrings.cameraReviewRetake(km),
            com.example.util.AppStrings.cameraReviewUsePhoto(en) to com.example.util.AppStrings.cameraReviewUsePhoto(km),
            com.example.util.AppStrings.cameraGalleryShortcut(en) to com.example.util.AppStrings.cameraGalleryShortcut(km),
            com.example.util.AppStrings.mirrorFrontCam(en) to com.example.util.AppStrings.mirrorFrontCam(km),
            com.example.util.AppStrings.mirrorFrontCamSub(en) to com.example.util.AppStrings.mirrorFrontCamSub(km),
            com.example.util.AppStrings.cameraShotOnTitle(en) to com.example.util.AppStrings.cameraShotOnTitle(km),
            com.example.util.AppStrings.cameraShotOnBadge(en) to com.example.util.AppStrings.cameraShotOnBadge(km),
            com.example.util.AppStrings.cameraShotOnHint(en) to com.example.util.AppStrings.cameraShotOnHint(km),
            com.example.util.AppStrings.cameraShotOnPositionTitle(en) to com.example.util.AppStrings.cameraShotOnPositionTitle(km),
            com.example.util.AppStrings.cameraShotOnStateLabel(true, en) to com.example.util.AppStrings.cameraShotOnStateLabel(true, km),
            com.example.util.AppStrings.cameraShotOnStateLabel(false, en) to com.example.util.AppStrings.cameraShotOnStateLabel(false, km),
            com.example.util.AppStrings.cameraShotOnSetting(en) to com.example.util.AppStrings.cameraShotOnSetting(km),
            com.example.util.AppStrings.cameraShotOnSettingSub(com.example.model.StudioStampState(), en) to
                com.example.util.AppStrings.cameraShotOnSettingSub(com.example.model.StudioStampState(), km),
            com.example.util.AppStrings.cameraShotOnSettingSub(
                com.example.model.StudioStampState(style = com.example.model.StudioStampStyle.EXIF_BADGE),
                en
            ) to com.example.util.AppStrings.cameraShotOnSettingSub(
                com.example.model.StudioStampState(style = com.example.model.StudioStampStyle.EXIF_BADGE),
                km
            )
        ).forEach { (enStr, kmStr) ->
            assertTrue(enStr.isNotBlank())
            assertTrue(kmStr.isNotBlank())
        }

        val deviceTag = com.example.model.StudioStampState.deviceShotOnLabel()
        assertTrue(deviceTag.startsWith("SHOT ON "))
        assertTrue(deviceTag.length <= 28)
        assertEquals(deviceTag.uppercase(java.util.Locale.US), deviceTag)

        val defaultOff = com.example.model.StudioStampState.defaultCameraShotOnStamp(enabled = false)
        assertFalse(defaultOff.hasVisibleEffect)
        assertTrue(defaultOff.includeDate)
        assertEquals(deviceTag, defaultOff.label)

        val defaultOn = com.example.model.StudioStampState.defaultCameraShotOnStamp(enabled = true)
        assertTrue(defaultOn.hasVisibleEffect)
        assertEquals(com.example.model.StudioStampStyle.EXIF_BADGE, defaultOn.style)
        assertTrue(defaultOn.resolvedStampLabel("2026.11.29").contains("2026.11.29"))
        assertTrue(defaultOn.resolvedStampLabel("2026.11.29").startsWith(deviceTag))
    }

    @Test
    fun testContinueEditingSessionStrings_bilingualAndRelativeTime() {
        val en = com.example.model.AppLanguage.ENGLISH
        val km = com.example.model.AppLanguage.KHMER

        com.example.viewmodel.PhotoSessionSource.values().forEach { src ->
            assertTrue(com.example.util.AppStrings.sessionSourceLabel(src, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.sessionSourceLabel(src, km).isNotBlank())
        }
        com.example.viewmodel.EditorTab.values().forEach { tab ->
            assertTrue(com.example.util.AppStrings.lastEditedInTab(tab, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.lastEditedInTab(tab, km).isNotBlank())
        }

        listOf(
            com.example.util.AppStrings.studioWorkspace(en) to com.example.util.AppStrings.studioWorkspace(km),
            com.example.util.AppStrings.startEditing(en) to com.example.util.AppStrings.startEditing(km),
            com.example.util.AppStrings.continueCta(en) to com.example.util.AppStrings.continueCta(km),
            com.example.util.AppStrings.openStudioCta(en) to com.example.util.AppStrings.openStudioCta(km),
            com.example.util.AppStrings.sessionReadySubtitle(en) to com.example.util.AppStrings.sessionReadySubtitle(km),
            com.example.util.AppStrings.resetEditsShort(en) to com.example.util.AppStrings.resetEditsShort(km),
            com.example.util.AppStrings.originalPreviewBadge(en) to com.example.util.AppStrings.originalPreviewBadge(km),
            com.example.util.AppStrings.editedPreviewBadge(en) to com.example.util.AppStrings.editedPreviewBadge(km)
        ).forEach { (enStr, kmStr) ->
            assertTrue(enStr.isNotBlank())
            assertTrue(kmStr.isNotBlank())
        }

        val now = 1_700_000_000_000L
        assertEquals("", com.example.util.AppStrings.formatRelativeSessionTime(0L, now, en))
        assertEquals("Just now", com.example.util.AppStrings.formatRelativeSessionTime(now - 10_000L, now, en))
        assertEquals("5m ago", com.example.util.AppStrings.formatRelativeSessionTime(now - 5 * 60_000L, now, en))
        assertEquals("2h ago", com.example.util.AppStrings.formatRelativeSessionTime(now - 2 * 3_600_000L, now, en))

        listOf(
            com.example.util.AppStrings.magicEnhance(en) to com.example.util.AppStrings.magicEnhance(km),
            com.example.util.AppStrings.magicEnhanceShort(en) to com.example.util.AppStrings.magicEnhanceShort(km),
            com.example.util.AppStrings.statusMagicEnhanceApplied(en) to com.example.util.AppStrings.statusMagicEnhanceApplied(km),
            com.example.util.AppStrings.statusMagicEnhanceRemoved(en) to com.example.util.AppStrings.statusMagicEnhanceRemoved(km)
        ).forEach { (enStr, kmStr) ->
            assertTrue(enStr.isNotBlank())
            assertTrue(kmStr.isNotBlank())
        }
    }

    @Test
    fun testCurvesUpgrade_splinePresetsAndBilingualStrings() {
        // 1. Default 2-point curve and 3-point collinear curve evaluate exact diagonal y == x
        val twoPt = SingleCurve()
        assertEquals(0.25f, twoPt.evaluate(0.25f), 0.001f)
        assertEquals(0.75f, twoPt.evaluate(0.75f), 0.001f)

        val threePtDiagonal = SingleCurve(
            listOf(CurvePoint(0f, 0f), CurvePoint(0.5f, 0.5f), CurvePoint(1f, 1f))
        )
        assertTrue(threePtDiagonal.isLinear())
        assertEquals(0.25f, threePtDiagonal.evaluate(0.25f), 0.005f)
        assertEquals(0.75f, threePtDiagonal.evaluate(0.75f), 0.005f)

        // 2. Crisp S-curve deepens shadows (< x) and boosts highlights (> x) monotonically without overshoot
        val crispS = com.example.model.CurvePreset.CRISP_S.toSingleCurve()
        assertFalse(crispS.isLinear())
        assertTrue(com.example.model.CurvePreset.CRISP_S.matches(crispS))
        assertTrue(crispS.evaluate(0.22f) < 0.22f)
        assertEquals(0.50f, crispS.evaluate(0.50f), 0.01f)
        assertTrue(crispS.evaluate(0.78f) > 0.78f)

        val sampled = crispS.sampleNormalized(65)
        assertEquals(65, sampled.size)
        for (i in 1 until sampled.size) {
            assertTrue(
                "Monotonic S-curve should be non-decreasing at index $i",
                sampled[i] >= sampled[i - 1] - 0.001f
            )
        }

        // 3. Matte Fade lifts blacks (y(0) > 0) and softens whites (y(1) < 1)
        val fade = com.example.model.CurvePreset.MATTE_FADE.toSingleCurve()
        val fadeLut = fade.buildLut()
        assertTrue(fadeLut[0] > 15)
        assertTrue(fadeLut[255] < 248)

        // 4. CurvesState per-channel tracking and resetAll preserving activeChannel
        val multi = CurvesState()
            .copy(activeChannel = com.example.model.CurveChannel.RED)
            .updateActiveCurve(com.example.model.CurvePreset.SOFT_S.toSingleCurve())
            .copy(activeChannel = com.example.model.CurveChannel.BLUE)
            .updateActiveCurve(com.example.model.CurvePreset.HIGH_KEY.toSingleCurve())
        assertEquals(2, multi.editedChannelCount())
        val cleared = multi.resetAll()
        assertTrue(cleared.isDefault)
        assertEquals(0, cleared.editedChannelCount())
        assertEquals(com.example.model.CurveChannel.BLUE, cleared.activeChannel)

        // 5. Bilingual EN & KM strings for all CurvePresets and controls
        val en = com.example.model.AppLanguage.ENGLISH
        val km = com.example.model.AppLanguage.KHMER
        com.example.model.CurvePreset.values().forEach { preset ->
            assertTrue(com.example.util.AppStrings.curvePresetLabel(preset, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.curvePresetLabel(preset, km).isNotBlank())
            assertTrue(com.example.util.AppStrings.statusCurvePresetApplied(preset, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.statusCurvePresetApplied(preset, km).isNotBlank())
        }
        assertTrue(com.example.util.AppStrings.curvesResetAllLabel(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.curvesResetAllLabel(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.statusAllCurvesReset(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.statusAllCurvesReset(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.studioCapabilities(en).contains(com.example.BuildConfig.VERSION_NAME))
    }

    @Test
    fun testColorGradeUpgrade_presetsAndBilingualStrings() {
        // 1. All ColorGradePresets produce matching state and preserve activeTone
        com.example.model.ColorGradePreset.values().forEach { preset ->
            val state = preset.toColorGradeState(com.example.model.ColorGradeTone.MIDTONES)
            assertEquals(com.example.model.ColorGradeTone.MIDTONES, state.activeTone)
            assertTrue("Preset ${preset.name} should match its own output", preset.matches(state))
            if (preset == com.example.model.ColorGradePreset.NEUTRAL) {
                assertTrue(state.isDefault)
                assertFalse(state.hasVisibleEffect)
                assertEquals(0, state.editedToneCount())
            } else {
                assertFalse(state.isDefault)
                assertTrue(state.hasVisibleEffect)
                assertTrue(state.editedToneCount() >= 2)
            }
        }

        // 2. Luminance-only edit counts as modified & visible effect
        val lumOnly = com.example.model.ColorGradeState(
            shadows = com.example.model.ColorWheelValue(hueDegrees = 0f, saturation = 0f, luminance = 25f)
        )
        assertFalse(lumOnly.isDefault)
        assertTrue(lumOnly.hasVisibleEffect)
        assertEquals(1, lumOnly.editedToneCount())

        // 3. ResetAll preserves activeTone and resets wheels, balance, and intensity
        val modified = com.example.model.ColorGradePreset.TEAL_ORANGE
            .toColorGradeState(com.example.model.ColorGradeTone.HIGHLIGHTS)
            .copy(balance = 42f, intensity = 0.55f)
        val reset = modified.resetAll()
        assertTrue(reset.isDefault)
        assertEquals(0f, reset.balance, 0.001f)
        assertEquals(1.0f, reset.intensity, 0.001f)
        assertEquals(com.example.model.ColorGradeTone.HIGHLIGHTS, reset.activeTone)

        // 4. Bilingual EN & KM strings for Grade presets, Mix, and status messages
        val en = com.example.model.AppLanguage.ENGLISH
        val km = com.example.model.AppLanguage.KHMER
        com.example.model.ColorGradePreset.values().forEach { preset ->
            assertTrue(com.example.util.AppStrings.colorGradePresetLabel(preset, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.colorGradePresetLabel(preset, km).isNotBlank())
            assertTrue(com.example.util.AppStrings.statusColorGradePresetApplied(preset, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.statusColorGradePresetApplied(preset, km).isNotBlank())
        }
        assertTrue(com.example.util.AppStrings.colorGradeIntensity(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.colorGradeIntensity(km).isNotBlank())
        assertTrue(com.example.util.AppStrings.statusColorGradeResetAll(en).isNotBlank())
        assertTrue(com.example.util.AppStrings.statusColorGradeResetAll(km).isNotBlank())
    }

    @Test
    fun testV2124_computeSampleSize_powerOfTwoSubsampling() {
        // Smaller than or equal to target maxDimension -> sampleSize = 1
        assertEquals(1, com.example.processing.BitmapProcessor.computeSampleSize(800, 600, 1800))
        assertEquals(1, com.example.processing.BitmapProcessor.computeSampleSize(1800, 1200, 1800))

        // 4000px image targeting 1800px -> sampleSize = 2 (4000 / 2 = 2000 >= 1800, /4 = 1000 < 1800)
        assertEquals(2, com.example.processing.BitmapProcessor.computeSampleSize(4000, 3000, 1800))

        // 8000px image targeting 1800px -> sampleSize = 4 (8000 / 4 = 2000 >= 1800)
        assertEquals(4, com.example.processing.BitmapProcessor.computeSampleSize(8000, 6000, 1800))

        // Defensive edge inputs should safely return 1
        assertEquals(1, com.example.processing.BitmapProcessor.computeSampleSize(0, 1000, 1800))
        assertEquals(1, com.example.processing.BitmapProcessor.computeSampleSize(1000, 1000, 0))
    }

    @Test
    fun testV30_smartEnhanceModelsAndModeTuning() {
        val defaultSmart = com.example.model.SmartEnhanceState()
        assertTrue(defaultSmart.isDefault)
        assertFalse(defaultSmart.hasVisibleEffect)

        val popOnly = defaultSmart.copy(subjectPop = 0.45f)
        assertFalse(popOnly.isDefault)
        assertTrue(popOnly.hasVisibleEffect)

        val baseAnalysis = com.example.model.SmartSceneAnalysisResult(
            detectedScene = com.example.model.SmartSceneType.LOW_LIGHT,
            averageLuminance = 58f,
            dynamicRangeSpread = 95f,
            averageSaturation = 0.19f,
            skinCoverageRatio = 0.02f,
            recommendedAdjustments = AdjustmentState(),
            recommendedMode = com.example.model.SmartEnhanceMode.LOW_LIGHT_RECOVERY,
            recommendedSubjectPop = 0.28f
        )

        val nightAdj = com.example.processing.SmartSceneAnalyzer.buildAdjustmentsForMode(
            analysis = baseAnalysis,
            mode = com.example.model.SmartEnhanceMode.LOW_LIGHT_RECOVERY
        )
        assertTrue(nightAdj.exposure > 0f)
        assertTrue(nightAdj.shadows >= 30f)

        val offAdj = com.example.processing.SmartSceneAnalyzer.buildAdjustmentsForMode(
            analysis = baseAnalysis,
            mode = com.example.model.SmartEnhanceMode.OFF,
            baseAdjustments = nightAdj
        )
        assertEquals(0f, offAdj.exposure, 0.001f)
        assertEquals(0f, offAdj.shadows, 0.001f)
    }

    @Test
    fun testV30_watermarkStateResolvedTextAndEffects() {
        val off = com.example.model.WatermarkState()
        assertFalse(off.hasVisibleEffect)

        val blankEnabled = off.copy(enabled = true, text = "   ")
        assertFalse(blankEnabled.hasVisibleEffect)
        assertEquals("© 2026 Lumina Studio", blankEnabled.resolvedText(yearOverride = "2026"))

        val withYear = off.copy(enabled = true, text = "Chanthou Photo", includeYear = true)
        assertTrue(withYear.hasVisibleEffect)
        assertEquals("© 2026 Chanthou Photo", withYear.resolvedText(yearOverride = "2026"))

        val withoutYear = withYear.copy(includeYear = false)
        assertEquals("Chanthou Photo", withoutYear.resolvedText(yearOverride = "2026"))

        val alreadyHasYear = withYear.copy(text = "© 2026 Lumina")
        assertEquals("© 2026 Lumina", alreadyHasYear.resolvedText(yearOverride = "2026"))
    }

    @Test
    fun testV30_batchRecipeResolutionAndBilingualStrings() {
        val current = com.example.model.ProjectRecipe(
            adjustments = AdjustmentState(contrast = 24f),
            filterId = "cinematic_warm",
            filterIntensity = 0.8f
        )
        val preset = com.example.model.CustomPreset(
            id = "p_custom_1",
            name = "Teal Look",
            createdAtMillis = 1_000L,
            adjustments = AdjustmentState(vibrance = 18f),
            filterId = "teal_orange",
            filterIntensity = 0.7f,
            lutId = "lut_film_amber",
            lutIntensity = 0.9f
        )

        val resolvedCurrent = com.example.processing.BatchExportProcessor.resolveRecipeForBatch(
            batchState = com.example.model.BatchExportState(
                recipeSource = com.example.model.BatchRecipeSource.CURRENT_EDITS
            ),
            currentRecipe = current,
            allPresets = listOf(preset)
        )
        assertEquals(24f, resolvedCurrent.adjustments.contrast, 0.001f)
        assertEquals("cinematic_warm", resolvedCurrent.filterId)

        val resolvedPreset = com.example.processing.BatchExportProcessor.resolveRecipeForBatch(
            batchState = com.example.model.BatchExportState(
                recipeSource = com.example.model.BatchRecipeSource.CUSTOM_PRESET,
                selectedPresetId = "p_custom_1"
            ),
            currentRecipe = current,
            allPresets = listOf(preset)
        )
        assertEquals(18f, resolvedPreset.adjustments.vibrance, 0.001f)
        assertEquals("lut_film_amber", resolvedPreset.lutId)

        val resolvedWatermarkOnly = com.example.processing.BatchExportProcessor.resolveRecipeForBatch(
            batchState = com.example.model.BatchExportState(
                recipeSource = com.example.model.BatchRecipeSource.WATERMARK_ONLY
            ),
            currentRecipe = current,
            allPresets = listOf(preset)
        )
        assertTrue(resolvedWatermarkOnly.adjustments.isDefault)
        assertEquals(FilterPresets.NONE.id, resolvedWatermarkOnly.filterId)

        val en = com.example.model.AppLanguage.ENGLISH
        val km = com.example.model.AppLanguage.KHMER
        com.example.model.SmartSceneType.values().forEach { scene ->
            assertTrue(com.example.util.AppStrings.smartSceneLabel(scene, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.smartSceneLabel(scene, km).isNotBlank())
        }
        com.example.model.SmartEnhanceMode.values().forEach { mode ->
            assertTrue(com.example.util.AppStrings.smartModeLabel(mode, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.smartModeLabel(mode, km).isNotBlank())
        }
        com.example.model.WatermarkStyle.values().forEach { style ->
            assertTrue(com.example.util.AppStrings.watermarkStyleLabel(style, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.watermarkStyleLabel(style, km).isNotBlank())
        }
        com.example.model.BatchRecipeSource.values().forEach { src ->
            assertTrue(com.example.util.AppStrings.batchRecipeLabel(src, en).isNotBlank())
            assertTrue(com.example.util.AppStrings.batchRecipeLabel(src, km).isNotBlank())
        }
        listOf(
            com.example.util.AppStrings.smartEnhanceTitle(en) to com.example.util.AppStrings.smartEnhanceTitle(km),
            com.example.util.AppStrings.projectsLibraryTitle(en) to com.example.util.AppStrings.projectsLibraryTitle(km),
            com.example.util.AppStrings.batchExportModalTitle(en) to com.example.util.AppStrings.batchExportModalTitle(km),
            com.example.util.AppStrings.zenFocusEnter(en) to com.example.util.AppStrings.zenFocusEnter(km),
            com.example.util.AppStrings.zenFocusExit(en) to com.example.util.AppStrings.zenFocusExit(km),
            com.example.util.AppStrings.zenGestureHint(en) to com.example.util.AppStrings.zenGestureHint(km),
            com.example.util.AppStrings.saveProjectBtn(en) to com.example.util.AppStrings.saveProjectBtn(km)
        ).forEach { (enStr, kmStr) ->
            assertTrue(enStr.isNotBlank())
            assertTrue(kmStr.isNotBlank())
        }
    }

    @Test
    fun testBeta2_preReleaseSemVerComparisonAndScheduleCountdown() {
        // 1. Pre-release SemVer ordering (-alpha < -beta.1 < -beta.2 < -rc.1 < stable)
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions("3.0.0-beta.2", "3.0.0-beta.1") > 0)
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions("3.0.0-beta.1", "3.0.0-beta.2") < 0)
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions("3.0.0-beta.1", "3.0.0-alpha.9") > 0)
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions("3.0.0-rc.1", "3.0.0-beta.2") > 0)
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions("3.0.0", "3.0.0-beta.2") > 0)
        assertEquals(0, com.example.processing.AppUpdateChecker.compareSemanticVersions("v3.0.0-beta.2", "3.0.0-beta.2"))

        // 2. GitHub Release tag without versionCode triggers OTA update from beta.1 -> beta.2
        assertTrue(
            com.example.processing.AppUpdateChecker.isUpdateAvailable(
                currentVersionCode = 24L,
                currentVersionName = "3.0.0-beta.1",
                manifest = com.example.model.UpdateManifest(
                    versionCode = 0L,
                    versionName = "3.0.0-beta.2"
                )
            )
        )
        assertFalse(
            com.example.processing.AppUpdateChecker.isUpdateAvailable(
                currentVersionCode = 24L,
                currentVersionName = "3.0.0-beta.1",
                manifest = com.example.model.UpdateManifest(
                    versionCode = 23L,
                    versionName = "2.12.4"
                )
            )
        )

        // 3. Schedule visibility and Dec 11, 2026 countdown math
        assertTrue(
            com.example.model.BetaReleaseSchedule.isScheduledAheadOf(
                24L,
                "3.0.0-beta.1",
                com.example.processing.AppUpdateChecker::compareSemanticVersions
            )
        )
        assertFalse(
            com.example.model.BetaReleaseSchedule.isScheduledAheadOf(
                25L,
                "3.0.0-beta.2",
                com.example.processing.AppUpdateChecker::compareSemanticVersions
            )
        )
        assertFalse(
            com.example.model.BetaReleaseSchedule.isScheduledAheadOf(
                26L,
                "3.0.0",
                com.example.processing.AppUpdateChecker::compareSemanticVersions
            )
        )

        fun dayMillis(dayOfMonth: Int): Long {
            val cal = java.util.Calendar.getInstance()
            cal.set(2026, 11, dayOfMonth, 14, 30, 0) // December is 11 (0-based)
            cal.set(java.util.Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }
        assertEquals(6L, com.example.model.BetaReleaseSchedule.daysUntilTarget(dayMillis(5)))
        assertEquals(1L, com.example.model.BetaReleaseSchedule.daysUntilTarget(dayMillis(10)))
        assertEquals(0L, com.example.model.BetaReleaseSchedule.daysUntilTarget(dayMillis(11)))
        assertEquals(-1L, com.example.model.BetaReleaseSchedule.daysUntilTarget(dayMillis(12)))

        // 4. Bilingual EN/KH schedule strings
        val en = com.example.model.AppLanguage.ENGLISH
        val km = com.example.model.AppLanguage.KHMER
        listOf(
            com.example.util.AppStrings.beta2ScheduleTitle(en) to com.example.util.AppStrings.beta2ScheduleTitle(km),
            com.example.util.AppStrings.beta2ReleaseDateLabel(en) to com.example.util.AppStrings.beta2ReleaseDateLabel(km),
            com.example.util.AppStrings.beta2ScheduleSummary(en) to com.example.util.AppStrings.beta2ScheduleSummary(km),
            com.example.util.AppStrings.beta2CountdownBadge(6L, en) to com.example.util.AppStrings.beta2CountdownBadge(6L, km),
            com.example.util.AppStrings.beta2CountdownBadge(1L, en) to com.example.util.AppStrings.beta2CountdownBadge(1L, km),
            com.example.util.AppStrings.beta2CountdownBadge(0L, en) to com.example.util.AppStrings.beta2CountdownBadge(0L, km),
            com.example.util.AppStrings.beta2CountdownBadge(-1L, en) to com.example.util.AppStrings.beta2CountdownBadge(-1L, km)
        ).forEach { (enStr, kmStr) ->
            assertTrue(enStr.isNotBlank())
            assertTrue(kmStr.isNotBlank())
        }
        assertTrue(com.example.util.AppStrings.beta2CountdownBadge(6L, en).contains("6"))
    }

    @Test
    fun testBeta3_december26ScheduleDualMilestonesAndSemVer() {
        // 1. Beta 3 SemVer ordering vs Beta 1, Beta 2, RC, and Stable
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions("3.0.0-beta.3", "3.0.0-beta.2") > 0)
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions("3.0.0-beta.3", "3.0.0-beta.1") > 0)
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions("3.0.0-rc.1", "3.0.0-beta.3") > 0)
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions("3.0.0", "3.0.0-beta.3") > 0)

        // 2. BetaReleaseSchedule keeps BOTH Beta 2 (Dec 11) and Beta 3 (Dec 26) milestones
        val beta2 = com.example.model.BetaReleaseSchedule.BETA_2
        val beta3 = com.example.model.BetaReleaseSchedule.BETA_3
        assertEquals("beta2", beta2.id)
        assertEquals("3.0.0-beta.2", beta2.versionName)
        assertEquals(25L, beta2.versionCode)
        assertEquals("2026-12-11", beta2.targetDateIso)

        assertEquals("beta3", beta3.id)
        assertEquals("3.0.0-beta.3", beta3.versionName)
        assertEquals(26L, beta3.versionCode)
        assertEquals("2026-12-26", beta3.targetDateIso)
        assertEquals(listOf(beta2, beta3), com.example.model.BetaReleaseSchedule.MILESTONES)

        // 3. upcomingMilestones filters accurately based on installed SemVer
        val upcomingFromBeta1 = com.example.model.BetaReleaseSchedule.upcomingMilestones(
            24L,
            "3.0.0-beta.1",
            com.example.processing.AppUpdateChecker::compareSemanticVersions
        )
        assertEquals(listOf(beta2, beta3), upcomingFromBeta1)

        val upcomingFromBeta2 = com.example.model.BetaReleaseSchedule.upcomingMilestones(
            25L,
            "3.0.0-beta.2",
            com.example.processing.AppUpdateChecker::compareSemanticVersions
        )
        assertEquals(listOf(beta3), upcomingFromBeta2)

        val upcomingFromBeta3 = com.example.model.BetaReleaseSchedule.upcomingMilestones(
            26L,
            "3.0.0-beta.3",
            com.example.processing.AppUpdateChecker::compareSemanticVersions
        )
        assertTrue(upcomingFromBeta3.isEmpty())

        // 4. Countdown days calculation for Beta 3 (Dec 26, 2026)
        fun decDayMillis(dayOfMonth: Int): Long {
            val cal = java.util.Calendar.getInstance()
            cal.set(2026, 11, dayOfMonth, 9, 15, 0)
            cal.set(java.util.Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }
        assertEquals(15L, com.example.model.BetaReleaseSchedule.daysUntil(beta3, decDayMillis(11)))
        assertEquals(1L, com.example.model.BetaReleaseSchedule.daysUntil(beta3, decDayMillis(25)))
        assertEquals(0L, com.example.model.BetaReleaseSchedule.daysUntil(beta3, decDayMillis(26)))
        assertEquals(-1L, com.example.model.BetaReleaseSchedule.daysUntil(beta3, decDayMillis(27)))

        // 5. Bilingual EN/KH Beta 3 strings and dispatch helpers
        val en = com.example.model.AppLanguage.ENGLISH
        val km = com.example.model.AppLanguage.KHMER
        listOf(
            com.example.util.AppStrings.beta3ScheduleTitle(en) to com.example.util.AppStrings.beta3ScheduleTitle(km),
            com.example.util.AppStrings.beta3ReleaseDateLabel(en) to com.example.util.AppStrings.beta3ReleaseDateLabel(km),
            com.example.util.AppStrings.beta3ScheduleSummary(en) to com.example.util.AppStrings.beta3ScheduleSummary(km),
            com.example.util.AppStrings.betaMilestoneTitle(beta3, en) to com.example.util.AppStrings.betaMilestoneTitle(beta3, km),
            com.example.util.AppStrings.betaMilestoneDateLabel(beta3, en) to com.example.util.AppStrings.betaMilestoneDateLabel(beta3, km),
            com.example.util.AppStrings.betaMilestoneSummary(beta3, en) to com.example.util.AppStrings.betaMilestoneSummary(beta3, km)
        ).forEach { (enStr, kmStr) ->
            assertTrue(enStr.isNotBlank())
            assertTrue(kmStr.isNotBlank())
        }
        assertTrue(com.example.util.AppStrings.beta3ScheduleTitle(en).contains("3.0.0-beta.3"))
        assertTrue(com.example.util.AppStrings.beta3ReleaseDateLabel(en).contains("26"))
        assertTrue(com.example.util.AppStrings.beta3ScheduleSummary(en).contains("Intro"))

        // 6. Bilingual EN/KH Beta 3 Intro First Loading Screen strings
        listOf(
            com.example.util.AppStrings.introBrandSubtitle(en) to com.example.util.AppStrings.introBrandSubtitle(km),
            com.example.util.AppStrings.introLoadingPresets(en) to com.example.util.AppStrings.introLoadingPresets(km),
            com.example.util.AppStrings.introWarmingEngine(en) to com.example.util.AppStrings.introWarmingEngine(km),
            com.example.util.AppStrings.introWorkspaceReady(en) to com.example.util.AppStrings.introWorkspaceReady(km),
            com.example.util.AppStrings.introSkipButton(en) to com.example.util.AppStrings.introSkipButton(km),
            com.example.util.AppStrings.introBeta3Badge(en) to com.example.util.AppStrings.introBeta3Badge(km)
        ).forEach { (enStr, kmStr) ->
            assertTrue(enStr.isNotBlank())
            assertTrue(kmStr.isNotBlank())
        }
    }

    @Test
    fun testShotOnDeviceNameFormatting_smartBrandModelAndEmulatorFiltering() {
        // 1. User-facing DEVICE_NAME preferred when friendly
        assertEquals(
            "SHOT ON GALAXY S24 ULTRA",
            com.example.model.StudioStampState.formatDeviceShotOnLabel(
                deviceName = "Galaxy S24 Ultra",
                brand = "samsung",
                manufacturer = "samsung",
                model = "SM-S928B"
            )
        )

        // 2. Opaque DEVICE_NAME falls back to brand + model
        assertEquals(
            "SHOT ON SAMSUNG SM-S928B",
            com.example.model.StudioStampState.formatDeviceShotOnLabel(
                deviceName = "SM-S928B",
                brand = "samsung",
                manufacturer = "samsung",
                model = "SM-S928B"
            )
        )

        // 3. Distinct sub-brand (Redmi over Xiaomi) combined with opaque hardware code
        assertEquals(
            "SHOT ON REDMI 23117RA68G",
            com.example.model.StudioStampState.formatDeviceShotOnLabel(
                deviceName = null,
                brand = "Redmi",
                manufacturer = "Xiaomi",
                model = "23117RA68G"
            )
        )

        // 4. Avoids duplicate maker prefix on Pixel / Xiaomi self-branded names
        assertEquals(
            "SHOT ON PIXEL 8 PRO",
            com.example.model.StudioStampState.formatDeviceShotOnLabel(
                deviceName = null,
                brand = "google",
                manufacturer = "Google",
                model = "Pixel 8 Pro"
            )
        )
        assertEquals(
            "SHOT ON XIAOMI 14 ULTRA",
            com.example.model.StudioStampState.formatDeviceShotOnLabel(
                deviceName = null,
                brand = "Xiaomi",
                manufacturer = "Xiaomi",
                model = "Xiaomi 14 Ultra"
            )
        )

        // 5. Emulator / generic hardware tokens safely fall back to DEFAULT_STAMP_LABEL
        assertEquals(
            com.example.model.StudioStampState.DEFAULT_STAMP_LABEL,
            com.example.model.StudioStampState.formatDeviceShotOnLabel(
                deviceName = "Android SDK built for arm64",
                brand = "generic",
                manufacturer = "unknown",
                model = "sdk_gphone64_arm64"
            )
        )

        // 6. Length is cleanly capped at 28 chars ("SHOT ON " + 20 chars max)
        val longName = com.example.model.StudioStampState.formatDeviceShotOnLabel(
            deviceName = "My Extremely Long Photography Phone Edition",
            brand = "Brand",
            manufacturer = "Brand",
            model = "Model"
        )
        assertTrue(longName.startsWith("SHOT ON "))
        assertTrue(longName.length <= 28)

        // 7. resolveCameraStampLabel upgrades legacy/default label while keeping custom text intact
        val detected = com.example.model.StudioStampState.deviceShotOnLabel()
        val legacy = com.example.model.StudioStampState.legacyModelOnlyShotOnLabel()
        assertEquals(detected, com.example.model.StudioStampState.resolveCameraStampLabel(null))
        assertEquals(detected, com.example.model.StudioStampState.resolveCameraStampLabel(com.example.model.StudioStampState.DEFAULT_STAMP_LABEL))
        assertEquals(detected, com.example.model.StudioStampState.resolveCameraStampLabel(legacy))
        assertEquals("SHOT ON LEICA Q3", com.example.model.StudioStampState.resolveCameraStampLabel("SHOT ON LEICA Q3"))
    }
}
