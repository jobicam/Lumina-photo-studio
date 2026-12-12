package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Filter
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LensBlur
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MotionPhotosOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.model.AppLanguage
import com.example.model.BetaReleaseSchedule
import com.example.processing.AppUpdateChecker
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsNewModal(
    lang: AppLanguage = AppLanguage.SYSTEM,
    upgradedFromVersion: String? = null,
    onCheckUpdates: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val versionName = BuildConfig.VERSION_NAME
    val versionCode = BuildConfig.VERSION_CODE
    val isKhmer = AppStrings.isKhmer(lang)
    var showPreviousVersions by remember { mutableStateOf(false) }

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
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
                .testTag("whats_new_modal")
        ) {
            // Header: Title & Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(StudioSurfaceVariant, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = AppStrings.whatsNew(lang),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AccentCyan.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "v$versionName (Build $versionCode)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentCyan
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.latestRelease(lang),
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }

                val closeWhatsNewInteraction = remember { MutableInteractionSource() }
                IconButton(
                    onClick = onDismiss,
                    interactionSource = closeWhatsNewInteraction,
                    modifier = Modifier
                        .pressBounce(closeWhatsNewInteraction, pressedScale = 0.90f)
                        .testTag("close_whats_new_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            AnimatedVisibility(
                visible = !upgradedFromVersion.isNullOrBlank(),
                enter = fadeIn(tween(200)) + expandVertically(tween(220)),
                exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
            ) {
                upgradedFromVersion?.takeIf { it.isNotBlank() }?.let { prevVer ->
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1B4332).copy(alpha = 0.65f))
                                .border(1.dp, Color(0xFF52B788).copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("upgraded_from_banner"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = null,
                                tint = Color(0xFF74C69D),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AppStrings.updatedFromLabel(prevVer, versionName, lang),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD8F3DC)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }

            // Section 1: CURRENT VERSION HIGHLIGHT
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(AccentCyan.copy(alpha = 0.10f))
                    .border(1.dp, AccentCyan.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = AccentCyan,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isKhmer) {
                        if (versionName.contains("beta.3", ignoreCase = true)) {
                            "កំណែថ្មី v$versionName (Build $versionCode) — កំណែសាកល្បង Beta 3"
                        } else {
                            "កំណែថ្មី v$versionName (Build $versionCode) — Major Updates 3.0 Preview"
                        }
                    } else {
                        if (versionName.contains("beta.3", ignoreCase = true)) {
                            "What's New in v$versionName — Beta 3 Preview"
                        } else {
                            "What's New in v$versionName — Studio UI 3.0 Preview"
                        }
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentCyan
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                WhatsNewItem(
                    icon = Icons.Default.AutoAwesome,
                    iconTint = AccentCyan,
                    title = if (isKhmer) "ម៉ាកសញ្ញាថ្មី Camma Studio (Beta 3)" else "Camma Brand Identity & Polish (Beta 3)",
                    description = if (isKhmer)
                        "ឈ្មោះកម្មវិធីថ្មី Camma រូបតំណាងកញ្ចក់កាមេរ៉ា Adaptive ថ្មី និងអេក្រង់ចាប់ផ្តើម CAMMA ជំនាន់ v$versionName។"
                    else
                        "Rebranded studio experience to Camma with refreshed adaptive icon, CAMMA intro branding, and landscape 8-tool darkroom layout."
                )

                WhatsNewItem(
                    icon = Icons.Default.AutoAwesome,
                    iconTint = AccentCyan,
                    title = if (isKhmer) "អេក្រង់ចាប់ផ្តើម Intro First Loading (Beta 3)" else "Intro First Loading Screen (Beta 3)",
                    description = if (isKhmer)
                        "អេក្រង់ស្វាគមន៍មានចលនាកញ្ចក់កាមេរ៉ា វឌ្ឍនភាពផ្ទុកស្ទូឌីយោពីរភាសា (ខ្មែរ/អង់គ្លេស) គាំទ្រទាំងទម្រង់បញ្ឈរ និងផ្តេក ព្រមទាំងប៊ូតុងរំលងរហ័ស។"
                    else
                        "Animated orbital lens emblem with bilingual engine warm-up progress, adaptive portrait & landscape layouts, and instant Skip control."
                )

                WhatsNewItem(
                    icon = Icons.Default.PhotoCamera,
                    iconTint = AccentPurple,
                    title = if (isKhmer) "កាមេរ៉ាទម្រង់ផ្តេក Cockpit & កែបញ្ហាបង្វិល CameraX" else "3-Zone Landscape Camera Cockpit & Rotation Fixes",
                    description = if (isKhmer)
                        "របារបញ្ជាឆ្វេង-ស្តាំសម្រាប់ទម្រង់ផ្តេក Viewfinder ១៦:៩ ពេញអេក្រង់ និងការកំណត់ទិសដៅរូបថត CameraX ត្រឹមត្រូវ។"
                    else
                        "Ergonomic left/right landscape rails, unobstructed viewfinder, live filter strip, and CameraX display rotation sync fixes."
                )

                WhatsNewItem(
                    icon = Icons.Default.Verified,
                    iconTint = AccentAmber,
                    title = if (isKhmer) "គាំទ្រ Android 17 Adaptive Multi-Window & តំណអាប់ដេត" else "Android 17 Adaptive Support & Update Channels",
                    description = if (isKhmer)
                        "រចនាសម្ព័ន្ធសម្របខ្លួនតាមទំហំអេក្រង់ ចែកអេក្រង់ Multi-Window Edge-to-Edge និងបើកតំណអាប់ដេតឡើងវិញក្នុង Beta 3។"
                    else
                        "Full multi-window resizability compliance, edge-to-edge WindowInsets polish, and re-enabled custom update feed links."
                )

                WhatsNewItem(
                    icon = Icons.Default.AutoFixHigh,
                    iconTint = AccentCyan,
                    title = if (isKhmer) "Smart Enhance & Subject Pop (លើទូរសព្ទ ១០០%)" else "Offline Smart Enhance & Subject Retouching",
                    description = if (isKhmer)
                        "វិភាគឈុតឆាកដោយស្វ័យប្រវត្តិ (Portrait / Landscape / Low-Light), Portrait Glow, Night Lift, Subject Pop និង Subject Skin Polish ដោយមិនប្រើ Cloud AI ឡើយ។"
                    else
                        "100% on-device scene detection (Portrait / Landscape / Low-Light), 1-tap Smart Looks, Subject Pop foreground separation, and Subject Skin Polish."
                )

                WhatsNewItem(
                    icon = Icons.Default.BookmarkAdd,
                    iconTint = AccentAmber,
                    title = if (isKhmer) "បណ្ណាល័យគម្រោង & សេចក្តីព្រាង Room" else "Editable Projects & Auto-Drafts Library",
                    description = if (isKhmer)
                        "រក្សាទុកស្វ័យប្រវត្តិ បង្កើតគម្រោង ប្តូរឈ្មោះ ចម្លង និងបើកកែសម្រួលបន្តជាមួយរូបមន្តកែពណ៌ពេញលេញលើទូរសព្ទ។"
                    else
                        "Room-persisted projects with auto-drafting, rename, duplicate, delete, and instant re-opening of your full non-destructive edit recipe."
                )

                WhatsNewItem(
                    icon = Icons.Default.Collections,
                    iconTint = AccentPurple,
                    title = if (isKhmer) "នាំចេញជាក្រុម & Watermark ផ្ទាល់ខ្លួន" else "Batch Filter Export & Custom Watermarks",
                    description = if (isKhmer)
                        "ជ្រើសរូបភាពរហូតដល់ ២០ តាម Photo Picker ដើម្បីអនុវត្ត Preset/LUT និង Watermark ជ្រុង កណ្ដាល ឬលំនាំទ្រេតព្រមគ្នា។"
                    else
                        "Pick up to 20 photos via Android Photo Picker to batch apply presets, 3D LUTs, and corner, badge, signature, or diagonal tiled watermarks."
                )

                WhatsNewItem(
                    icon = Icons.Default.TouchApp,
                    iconTint = AccentPink,
                    title = if (isKhmer) "Studio UI 3.0 Darkroom, Zen Focus & កាយវិការ" else "Studio UI 3.0 Darkroom & Multi-Touch Gestures",
                    description = if (isKhmer)
                        "របារបញ្ជាអណ្តែតថ្លា ទម្រង់ផ្តោត Zen បង្រួមផ្ទាំងឧបករណ៍ ចុចម្រាម ២ Undo ចុចម្រាម ៣ Redo និងសង្កត់លើរូបដើម្បីប្រៀបធៀប។"
                    else
                        "Translucent floating Darkroom bar, collapsible tool dock, Zen Focus mode, 2-finger Undo, 3-finger Redo, and hold-on-canvas compare."
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            val upcomingMilestones = remember(versionCode, versionName) {
                BetaReleaseSchedule.upcomingMilestones(
                    currentVersionCode = versionCode.toLong(),
                    currentVersionName = versionName,
                    compareSemVer = AppUpdateChecker::compareSemanticVersions
                )
            }
            if (upcomingMilestones.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    upcomingMilestones.forEach { milestone ->
                        BetaMilestoneCard(
                            milestone = milestone,
                            lang = lang,
                            onClick = onCheckUpdates
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Expandable: PREVIOUS UPDATES
            val chevronRotation by animateFloatAsState(
                targetValue = if (showPreviousVersions) 180f else 0f,
                animationSpec = tween(220),
                label = "previous_updates_chevron"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(StudioCard)
                    .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                    .bounceClickable(pressedScale = 0.98f) { showPreviousVersions = !showPreviousVersions }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppStrings.previousUpdates(lang),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = chevronRotation }
                )
            }

            AnimatedVisibility(
                visible = showPreviousVersions,
                enter = fadeIn(tween(200)) + expandVertically(tween(220)),
                exit = fadeOut(tween(150)) + shrinkVertically(tween(180))
            ) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        WhatsNewItem(
                            icon = Icons.Default.Speed,
                            iconTint = AccentCyan,
                            title = "v2.12.4: Speed, Memory & Android 10–16 Polish",
                            description = "1080p interactive proxy scrubbing with instant full-res save promotion, zero-JNI HSV & 1024-LUT pipelines, subsampled import, Android 10+ Scoped Storage fixes, cutouts & predictive back while preserving Android 7+ support."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.Palette,
                            iconTint = AccentCyan,
                            title = "v2.12.3: Pro Color Grade & Grading Fixes",
                            description = "Fixed mid-drag wheel gesture drops, added double-tap-to-center, ghost harmony dots, live Hue°/Sat% badges, partition-of-unity tonal weights, global Mix slider, and 1-tap Grade looks."
                        )

                        WhatsNewItem(
                            icon = Icons.AutoMirrored.Filled.ShowChart,
                            iconTint = AccentCyan,
                            title = "v2.12.2: Pro Tone Curves & Live Histogram",
                            description = "Fritsch-Carlson monotonic cubic spline engine, 64-bin per-channel histogram backdrop, ghost channel overlays, 1-tap Curve Presets, live In → Out coordinates, and Reset All Channels."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.Speed,
                            iconTint = AccentCyan,
                            title = "v2.12.1: Stability & 60fps Smoothness",
                            description = "Frame-paced 60fps slider coalescing, neutral fast-path rendering, memoized ImageBitmaps across Canvas/Home/Camera, Magic Enhance race fix, and Reset All Edits geometry tracking."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.PhotoCamera,
                            iconTint = AccentCyan,
                            title = "v2.12.0: Pro Camera Studio & Live Filters",
                            description = "Tap-to-focus AF/AE reticle, pinch & preset zoom pills, live EV exposure slider, aspect framing (Full/4:3/16:9/1:1), 3s/10s timer, 3x3/Golden/Level grids, rear Torch & selfie screen flash, live filter categories & Shot-On stamp."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.Verified,
                            iconTint = AccentPurple,
                            title = "v2.11.0: Studio Stamps, Upgraded Crop & Custom Tab Order",
                            description = "5 vector Studio Stamps with Quick Looks, 7-point placement & tilt, -45°..+45° Straighten Crop Studio, reorderable editor tabs, and direct in-app APK install."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.AutoFixHigh,
                            iconTint = AccentPink,
                            title = "v2.10.1: Retouch Upgrade & Refined Studio UI/UX",
                            description = "Brush edge hardness, Nudge/Slim/Plump sculpt modes, per-tool memory, frosted banners, tonal gradient swatches, and active edit dots."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.Palette,
                            iconTint = AccentCyan,
                            title = "v2.10.0: Motion Blur, Depth Lens Bokeh, Colour Grade & LUTs",
                            description = "Directional Motion Blur (Scene/Background/Subject), optical circular bokeh, 3-way tonal wheels, and custom Presets & 3D .cube LUTs."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.TouchApp,
                            iconTint = AccentCyan,
                            title = "v2.9.0: Smooth Layout Transitions & Press Physics",
                            description = "Directional screen slides, animated editor drawers, spring button feedback, and built-in GitHub release checks."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.AutoFixHigh,
                            iconTint = AccentPink,
                            title = "v2.8.0: Redesigned Retouch Studio & Restore Brush",
                            description = "Accent-coded brush dock, live nib preview with S/M/L presets, directional Sculpt & Warp, and Restore Brush."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.ZoomIn,
                            iconTint = AccentCyan,
                            title = "v2.7.0: Background Blur (Bokeh) & Photo Zoom (1.0x–6.0x)",
                            description = "Optical portrait background blur with tap-to-focus, Subject Protection, and pinch/zoom controls."
                        )

                    WhatsNewItem(
                        icon = Icons.Default.Face,
                        iconTint = AccentPink,
                        title = "v2.5.0: Gaussian Mask Skin Smoothing & Detail Slider",
                        description = "Feathered YCbCr/HSV Gaussian skin smoothing with 0%-75% micro-texture preservation and streamlined update checks."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.SystemUpdate,
                        iconTint = AccentCyan,
                        title = "v2.4.0: Built-In Update Checker & Release Feed Support",
                        description = "Version & build verifier, custom JSON / GitHub Releases API checker, auto-check toggle, and last-checked timestamps."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.Crop,
                        iconTint = AccentCyan,
                        title = "v2.3.0: Interactive Canvas Cropping & Aspect Ratios",
                        description = "Draggable crop handles, Rule-of-Thirds grid, 1:1 / 4:5 / 16:9 presets, live pixel badge, and Undo/Redo support."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.PhotoCamera,
                        iconTint = AccentCyan,
                        title = "v2.2.0: Live Camera Filter Preview",
                        description = "Real-time viewfinder filter preview across 20+ presets with live thumbnail strip and automatic editor handoff."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.AutoAwesome,
                        iconTint = AccentCyan,
                        title = "v2.1.0: 1-Tap Auto Enhance, Studio Frames & Soft Glow",
                        description = "Histogram-based Smart Auto Enhance, White/Polaroid/Cinema/Obsidian frames, Soft Dream Glow, and 4 new film presets."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.TouchApp,
                        iconTint = AccentCyan,
                        title = "v2.0.1: Full-App Bug Fix & Stability Polish",
                        description = "Fixed CameraX lifecycle rebinding, enlarged Curves hit targets, array-buffered retouch speedups, and complete Khmer localization."
                    )

                    WhatsNewItem(
                        icon = Icons.AutoMirrored.Filled.ShowChart,
                        iconTint = AccentCyan,
                        title = "v2.0.0: Pro Tonal Engine & Live RGB Histogram HUD",
                        description = "Live RGB + Luminance histogram HUD, Curves histogram underlay, Highlights/Shadows/Whites/Blacks/Clarity/Sharpness, and Rule-of-Thirds grid."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.Face,
                        iconTint = AccentPink,
                        title = "v1.3.0: Portrait Skin Smoothing & Tone Detection",
                        description = "YCbCr + HSV skin segmentation, edge-preserving bilateral blur, and 1-tap Auto Smooth."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.Language,
                        iconTint = AccentCyan,
                        title = "v1.2.0: Khmer Language & Performance Boost",
                        description = "Bundled Kantumruy Pro font, full Khmer UI translation, 30x faster curve processing LUT, and canvas gesture fix."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.SaveAlt,
                        iconTint = Color(0xFF40C4FF),
                        title = "v1.1.0: Gallery Album Export & Save Options",
                        description = "Direct export to Pictures/Camma with custom filename, JPEG quality, resolution presets, and direct Gallery opening."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.PhotoCamera,
                        iconTint = AccentCyan,
                        title = "v1.0.5: CameraX In-App Viewfinder Capture",
                        description = "Integrated full-screen CameraX live preview with flash toggles and front/back lens switching."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.Filter,
                        iconTint = AccentAmber,
                        title = "v1.0.0: Pro Retouching & 15+ Cinematic Filters",
                        description = "Bilateral skin smoothing, teeth whitening, eye pop, RGB tone curves, 8-channel HSL, and split-screen comparison."
                    )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (onCheckUpdates != null) {
                val whatsNewUpdateInteraction = remember { MutableInteractionSource() }
                OutlinedButton(
                    onClick = onCheckUpdates,
                    interactionSource = whatsNewUpdateInteraction,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .pressBounce(whatsNewUpdateInteraction, pressedScale = 0.96f)
                        .testTag("whats_new_check_updates_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SystemUpdate,
                        contentDescription = AppStrings.checkForUpdates(lang),
                        tint = AccentCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppStrings.checkForUpdates(lang),
                        color = AccentCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Got It Button
            val dismissInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = onDismiss,
                interactionSource = dismissInteraction,
                colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .pressBounce(dismissInteraction, pressedScale = 0.96f)
                    .testTag("dismiss_whats_new_button")
            ) {
                Text(
                    text = AppStrings.gotItLetsEdit(lang),
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun WhatsNewItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(StudioCard)
            .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                fontSize = 11.sp,
                color = TextSecondary,
                lineHeight = 15.sp
            )
        }
    }
}
