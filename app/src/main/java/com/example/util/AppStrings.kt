package com.example.util

import com.example.model.AppLanguage
import java.util.Locale

object AppStrings {

    fun isKhmer(language: AppLanguage): Boolean {
        return when (language) {
            AppLanguage.KHMER -> true
            AppLanguage.ENGLISH -> false
            AppLanguage.SYSTEM -> Locale.getDefault().language.equals("km", ignoreCase = true)
        }
    }

    // --- Header & Navigation ---
    fun appName(lang: AppLanguage) = "Lumina Photo"
    fun appSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "ស្ទូឌីយោកែរូប & តម្រងពណ៌កម្រិតខ្ពស់" else "Pro Retouching & Filter Studio"
    fun tabStudio(lang: AppLanguage) = if (isKhmer(lang)) "ស្ទូឌីយោ" else "Studio"
    fun tabEditor(lang: AppLanguage) = if (isKhmer(lang)) "កែសម្រួល" else "Editor"
    fun tabSettings(lang: AppLanguage) = if (isKhmer(lang)) "ការកំណត់" else "Settings"
    fun preferences(lang: AppLanguage) = if (isKhmer(lang)) "ចំណូលចិត្ត ការរក្សាទុក & ស្ទូឌីយោ" else "Preferences, Export & Studio"

    // --- Home Screen ---
    fun activeSession(lang: AppLanguage) = if (isKhmer(lang)) "បន្តការកែសម្រួល" else "RESUME SESSION"
    fun studioWorkspace(lang: AppLanguage) = if (isKhmer(lang)) "កន្លែងការងារស្ទូឌីយោ" else "STUDIO WORKSPACE"
    fun continueEditing(lang: AppLanguage) = if (isKhmer(lang)) "បន្តការកែសម្រួល" else "Continue Editing"
    fun startEditing(lang: AppLanguage) = if (isKhmer(lang)) "ចាប់ផ្ដើមកែសម្រួល" else "Start Editing"
    fun continueCta(lang: AppLanguage) = if (isKhmer(lang)) "បន្តកែ" else "Continue"
    fun openStudioCta(lang: AppLanguage) = if (isKhmer(lang)) "បើកស្ទូឌីយោ" else "Open Studio"
    fun sessionReadySubtitle(lang: AppLanguage) = if (isKhmer(lang)) "ចុចដើម្បីកែតម្រង មុខ និងត្រា" else "Ready for filters, retouch & stamps"
    fun resetEditsShort(lang: AppLanguage) = if (isKhmer(lang)) "សម្អាតការកែ" else "Reset"
    fun originalPreviewBadge(lang: AppLanguage) = if (isKhmer(lang)) "រូបដើម" else "ORIGINAL"
    fun editedPreviewBadge(lang: AppLanguage) = if (isKhmer(lang)) "បានកែ" else "EDITED"
    fun sessionSourceLabel(source: com.example.viewmodel.PhotoSessionSource, lang: AppLanguage): String = when (source) {
        com.example.viewmodel.PhotoSessionSource.CAMERA -> if (isKhmer(lang)) "កាមេរ៉ា" else "Camera"
        com.example.viewmodel.PhotoSessionSource.GALLERY -> if (isKhmer(lang)) "វិចិត្រសាល" else "Gallery"
        com.example.viewmodel.PhotoSessionSource.SAMPLE_PORTRAIT -> if (isKhmer(lang)) "រូបបញ្ឈរ" else "Portrait"
        com.example.viewmodel.PhotoSessionSource.SAMPLE_LANDSCAPE -> if (isKhmer(lang)) "ថ្ងៃលិច" else "Sunset"
    }
    fun lastEditedInTab(tab: com.example.viewmodel.EditorTab, lang: AppLanguage): String {
        val tabName = when (tab) {
            com.example.viewmodel.EditorTab.FILTERS -> tabFiltersLabel(lang)
            com.example.viewmodel.EditorTab.RETOUCH -> tabRetouchLabel(lang)
            com.example.viewmodel.EditorTab.ADJUST -> tabAdjustLabel(lang)
            com.example.viewmodel.EditorTab.COLOR_GRADE -> if (isKhmer(lang)) "ពណ៌ Grade" else "Grade"
            com.example.viewmodel.EditorTab.CURVES -> tabCurvesLabel(lang)
            com.example.viewmodel.EditorTab.HSL -> tabHslLabel(lang)
            com.example.viewmodel.EditorTab.CROP -> tabCropLabel(lang)
            com.example.viewmodel.EditorTab.STAMPS -> tabStampsLabel(lang)
        }
        return if (isKhmer(lang)) "ចុងក្រោយ៖ $tabName" else "Last in $tabName"
    }
    fun formatRelativeSessionTime(editedAtMillis: Long, nowMillis: Long, lang: AppLanguage): String {
        if (editedAtMillis <= 0L) return ""
        val diffMs = (nowMillis - editedAtMillis).coerceAtLeast(0L)
        val mins = (diffMs / 60_000L).toInt()
        val hours = mins / 60
        return when {
            mins < 1 -> if (isKhmer(lang)) "ឥឡូវនេះ" else "Just now"
            hours < 1 -> if (isKhmer(lang)) "$mins នាទីមុន" else "${mins}m ago"
            hours < 24 -> if (isKhmer(lang)) "$hours ម៉ោងមុន" else "${hours}h ago"
            else -> if (isKhmer(lang)) "ថ្ងៃនេះ" else "Earlier"
        }
    }
    fun createAndEdit(lang: AppLanguage) = if (isKhmer(lang)) "បង្កើត & កែសម្រួល" else "CREATE & EDIT"
    fun cameraCapture(lang: AppLanguage) = if (isKhmer(lang)) "ថតរូបថ្មី" else "Camera Capture"
    fun cameraSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "ថតរូប & កែភ្លាមៗ" else "Snap & Edit"
    fun importPhoto(lang: AppLanguage) = if (isKhmer(lang)) "បញ្ចូលរូបភាព" else "Import Photo"
    fun importSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "ពីវិចិត្រសាល" else "From Gallery"
    fun faceRetouch(lang: AppLanguage) = if (isKhmer(lang)) "កែសម្រួលផ្ទៃមុខ" else "Face Retouch"
    fun faceRetouchSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "ស្បែក កែទម្រង់ & ធ្មេញស" else "Skin, Sculpt & Teeth"
    fun curvesAndFilters(lang: AppLanguage) = if (isKhmer(lang)) "ខ្សែកោង & តម្រង" else "Curves & Filters"
    fun curvesSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "HSL & ម៉ូដពណ៌ ១៥+" else "HSL & 15+ Looks"
    fun trySamplePhotos(lang: AppLanguage) = if (isKhmer(lang)) "សាកល្បងរូបភាពគំរូ" else "TRY SAMPLE PHOTOS"
    fun naturalPortrait(lang: AppLanguage) = if (isKhmer(lang)) "រូបថតបញ្ឈរធម្មជាតិ" else "Natural Portrait"
    fun portraitBadge(lang: AppLanguage) = if (isKhmer(lang)) "មុខ & ស្បែក" else "Face & Skin"
    fun mountainSunset(lang: AppLanguage) = if (isKhmer(lang)) "ថ្ងៃលិចលើភ្នំ" else "Mountain Sunset"
    fun sunsetBadge(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ & តម្រង" else "Color & Filter"
    fun studioCapabilities(lang: AppLanguage) = if (isKhmer(lang)) "សមត្ថភាពស្ទូឌីយោ v${com.example.BuildConfig.VERSION_NAME}" else "STUDIO CAPABILITIES v${com.example.BuildConfig.VERSION_NAME}"

    // Feature Banners
    fun skinSmoothBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "រលោងស្បែក Gaussian & រក្សាភាពលម្អិត" else "Gaussian Mask Skin Smoothing"
    fun skinSmoothBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "របាំង Gaussian ផ្តោតលើពណ៌ស្បែក ដោយរក្សារន្ធញើស និងគែមមុខឱ្យច្បាស់ធម្មជាតិ។" else "Localized Gaussian blur masks soften skin tones while preserving micro-texture and sharp edges."
    fun updateBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "ពិនិត្យរកកំណែថ្មី" else "Smart Update Checker"
    fun updateBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "ពិនិត្យកំណែថ្មី ប្រវត្តិអាប់ដេត និងការផ្ទៀងផ្ទាត់កំណែពី GitHub ដោយផ្ទាល់។" else "Instant version verification, release highlights & built-in GitHub release checks."
    fun cropBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "កាត់តម្រឹមរូបភាព & សមាមាត្រ" else "Interactive Crop & Aspect Presets"
    fun cropBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "អូសជ្រុងកាត់តម្រឹមដោយផ្ទាល់ជាមួយសមាមាត្រ 1:1 4:5 16:9 និងក្រឡា 1/3។" else "Drag corners and pan freely on canvas with locked 1:1, 4:5, 16:9 & rule-of-thirds guides."
    fun cameraFilterBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "កាមេរ៉ាស្ទូឌីយោ Pro & តម្រងផ្ទាល់" else "Pro Camera Studio & Live Filters"
    fun cameraFilterBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "ចុចផ្ដោតលើអេក្រង់ ពង្រីក លៃតម្រូវ EV កម្មវិធីកំណត់ម៉ោង សមាមាត្រ ក្រឡា និងតម្រងផ្ទាល់ ២០+។" else "Tap-to-focus, pinch zoom, EV slider, 3s/10s timer, aspect ratios, grid guides & 20+ live filters."
    fun autoEnhanceBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "កែពន្លឺស្វ័យប្រវត្តិ (Auto Enhance)" else "1-Tap Smart Auto Enhance"
    fun autoEnhanceBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "វិភាគក្រាហ្វពន្លឺដើម្បីលៃតម្រូវ Exposure Contrast Shadows និងពណ៌ភ្លាមៗ។" else "Analyzes histogram percentiles to balance exposure, shadows, and vibrance in one tap."
    fun studioFramesBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "ស៊ុមរូបថតស្ទូឌីយោ & Polaroid" else "Studio & Cinema Frames"
    fun studioFramesBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "បន្ថែមស៊ុមស វិចិត្រសាល Polaroid ភាពយន្ត 21:9 និងស៊ុមមាស Obsidian។" else "Museum white, Polaroid, 21:9 Cinema bars, and Obsidian gold frames ready for export."
    fun retouchStudioTitle(lang: AppLanguage) = if (isKhmer(lang)) "ស្ទូឌីយោ Retouch & Restore Brush" else "Retouch Studio & Restore Brush"
    fun retouchStudioDesc(lang: AppLanguage) = if (isKhmer(lang)) "ធ្វើឱ្យស្បែករលោង ធ្មេញស ភ្នែកភ្លឺ កែទម្រង់មុខ និងជក់ស្ដារផ្ទៃរូបភាពដើម។" else "Skin smoothing, teeth whiten, eye pop, directional sculpt warp, and original restore brush."
    fun curvesTitle(lang: AppLanguage) = if (isKhmer(lang)) "ខ្សែកោង & ពណ៌ HSL" else "Tone Curves & HSL"
    fun curvesDesc(lang: AppLanguage) = if (isKhmer(lang)) "ខ្សែកោង RGB កម្រិតវិជ្ជាជីវៈ និងការលៃតម្រូវបណ្តាញពណ៌ចំនួន ៨។" else "Professional RGB curve nodes and 8 selective color channels."
    fun filtersTitle(lang: AppLanguage) = if (isKhmer(lang)) "តម្រងហ្វីល & ពណ៌ចម្រុះ" else "Pro Tonal & Film Looks"
    fun filtersDesc(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺខ្ពស់ ស្រមោល Clarity Soft Glow និងម៉ូដពណ៌ភាពយន្ត ២០+។" else "Highlights, Shadows, Soft Glow, Sharpness & 20+ cinematic presets."

    // --- Editor Top Bar ---
    fun backToHome(lang: AppLanguage) = if (isKhmer(lang)) "ត្រឡប់ទៅទំព័រដើម" else "Back to Home"
    fun undo(lang: AppLanguage) = if (isKhmer(lang)) "មិនធ្វើវិញ" else "Undo"
    fun redo(lang: AppLanguage) = if (isKhmer(lang)) "ធ្វើឡើងវិញ" else "Redo"
    fun splitView(lang: AppLanguage) = if (isKhmer(lang)) "ទិដ្ឋភាពប្រៀបធៀប" else "Split View"
    fun holdOriginal(lang: AppLanguage) = if (isKhmer(lang)) "សង្កត់៖ រូបដើម" else "Hold: Original"
    fun share(lang: AppLanguage) = if (isKhmer(lang)) "ចែករំលែក" else "Share"
    fun save(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុក" else "Save"
    fun moreOptions(lang: AppLanguage) = if (isKhmer(lang)) "ជម្រើសបន្ថែម" else "More options"
    fun zoomIn(lang: AppLanguage) = if (isKhmer(lang)) "ពង្រីករូប" else "Zoom In"
    fun zoomOut(lang: AppLanguage) = if (isKhmer(lang)) "បង្រួមរូប" else "Zoom Out"
    fun resetZoom(lang: AppLanguage) = if (isKhmer(lang)) "កំណត់ទំហំដើម 1.0x" else "Reset Zoom (1.0x)"
    fun activeEditsCount(count: Int, lang: AppLanguage): String =
        if (isKhmer(lang)) "កែសម្រួល $count" else if (count == 1) "1 edit" else "$count edits"

    // --- Editor Tabs ---
    fun tabFiltersLabel(lang: AppLanguage) = if (isKhmer(lang)) "តម្រងពណ៌" else "Filters"
    fun tabRetouchLabel(lang: AppLanguage) = if (isKhmer(lang)) "កែសម្រួល" else "Retouch"
    fun tabAdjustLabel(lang: AppLanguage) = if (isKhmer(lang)) "លៃតម្រូវ" else "Adjust"
    fun tabCurvesLabel(lang: AppLanguage) = if (isKhmer(lang)) "ខ្សែកោង" else "Curves"
    fun tabHslLabel(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ HSL" else "HSL"
    fun tabCropLabel(lang: AppLanguage) = if (isKhmer(lang)) "កាត់តម្រឹម" else "Crop"
    fun tabStampsLabel(lang: AppLanguage) = if (isKhmer(lang)) "ត្រាស្ទូឌីយោ" else "Stamps"
    fun autoSmoothSkin(lang: AppLanguage) = if (isKhmer(lang)) "រលោងស្បែកស្វ័យប្រវត្តិ" else "Auto Smooth"
    fun autoSmoothSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "រកឃើញផ្ទៃស្បែក & ធ្វើឱ្យរលោងភ្លាមៗ" else "Auto-detect skin tones & smooth portrait"
    fun restoreBrushLabel(lang: AppLanguage) = if (isKhmer(lang)) "ស្ដារដើម" else "Restore"
    fun restoreBrushSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "អូសដើម្បីបង្ហាញផ្ទៃរូបភាពដើមឡើងវិញ" else "Brush to restore original unretouched pixels"
    fun retouchRestoreModeBadge(lang: AppLanguage) = if (isKhmer(lang)) "ទម្រង់ស្ដារដើម • អូសដើម្បីស្ដាររូបដើម" else "RESTORE BRUSH • PAINT TO REVEAL ORIGINAL"
    fun sculptDragHint(lang: AppLanguage) = if (isKhmer(lang)) "អូសស្រាលៗតាមគែមមុខដើម្បីរុញកែទម្រង់" else "Drag gently along contours to nudge & shape"
    fun sculptModeLabel(mode: com.example.model.SculptMode, lang: AppLanguage): String = when (mode) {
        com.example.model.SculptMode.PUSH -> if (isKhmer(lang)) "រុញ" else "Nudge"
        com.example.model.SculptMode.SLIM -> if (isKhmer(lang)) "បង្រួម" else "Slim"
        com.example.model.SculptMode.PLUMP -> if (isKhmer(lang)) "ពង្រីក" else "Plump"
    }
    fun sculptModeHint(mode: com.example.model.SculptMode, lang: AppLanguage): String = when (mode) {
        com.example.model.SculptMode.PUSH -> if (isKhmer(lang)) "អូសដើម្បីរុញទម្រង់" else "Drag to push contours"
        com.example.model.SculptMode.SLIM -> if (isKhmer(lang)) "ចុច ឬអូសដើម្បីបង្រួម" else "Tap or drag to slim"
        com.example.model.SculptMode.PLUMP -> if (isKhmer(lang)) "ចុច ឬអូសដើម្បីបន្ថែមទំហំ" else "Tap or drag to plump"
    }
    fun hardnessLabel(lang: AppLanguage) = if (isKhmer(lang)) "គែមជក់" else "Edge"
    fun resetRetouchLabel(lang: AppLanguage) = if (isKhmer(lang)) "សម្អាត Retouch" else "Reset"
    fun statusRetouchReset(lang: AppLanguage) = if (isKhmer(lang)) "បានសម្អាតការកែ Retouch ទាំងអស់" else "All retouch strokes cleared"
    fun retouchProTip(tool: com.example.model.RetouchType, lang: AppLanguage): String = when (tool) {
        com.example.model.RetouchType.SKIN_SMOOTH -> if (isKhmer(lang)) "រក្សាភាពលម្អិត" else "Detail"
        com.example.model.RetouchType.TEETH_WHITEN -> if (isKhmer(lang)) "ការពារពណ៌បបូរមាត់ • សម្អាតពណ៌លឿង" else "Lip-safe enamel neutralizer active"
        com.example.model.RetouchType.EYE_POP -> if (isKhmer(lang)) "ការពារប្រស្រីខ្មៅ • បង្កើនពន្លឺភ្នែក" else "Pupil-safe iris clarity & catchlight"
        com.example.model.RetouchType.DETAIL_SHARPEN -> if (isKhmer(lang)) "បង្កើនភាពច្បាស់ពន្លឺគ្មានគ្រាប់រំខាន" else "Luminance edge-safe micro crispness"
        com.example.model.RetouchType.GLOW -> if (isKhmer(lang)) "ពន្លឺគុជខ្យងរលោងទន់ភ្លន់" else "Soft pearlescent highlight bloom"
        com.example.model.RetouchType.SCULPT -> sculptDragHint(lang)
    }

    // --- Tool Panels ---
    fun strength(lang: AppLanguage) = if (isKhmer(lang)) "កម្រិត" else "Strength"
    fun sizeLabel(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំ" else "Size"
    fun intensityLabel(lang: AppLanguage) = if (isKhmer(lang)) "កម្រិត" else "Intensity"
    fun texturePreserveLabel(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាភាពលម្អិត" else "Detail"
    fun catLight(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺ" else "Light"
    fun catColor(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌" else "Color"
    fun catDetail(lang: AppLanguage) = if (isKhmer(lang)) "ភាពច្បាស់" else "Detail"
    fun catEffects(lang: AppLanguage) = if (isKhmer(lang)) "បែបផែន" else "Effects"
    fun curvesHint(lang: AppLanguage) = if (isKhmer(lang)) "អូសចំណុច • ចុចបន្ទាត់ដើម្បីបន្ថែម • ចុចចំណុចដើម្បីលុប" else "Drag node to bend • Tap line to add • Tap node to remove"
    fun curvesResetAllLabel(lang: AppLanguage) = if (isKhmer(lang)) "សម្អាតទាំងអស់" else "Reset All"
    fun curvePresetLabel(preset: com.example.model.CurvePreset, lang: AppLanguage): String = when (preset) {
        com.example.model.CurvePreset.LINEAR -> if (isKhmer(lang)) "ដើម" else "Linear"
        com.example.model.CurvePreset.SOFT_S -> if (isKhmer(lang)) "S ស្រទន់" else "Soft S"
        com.example.model.CurvePreset.CRISP_S -> if (isKhmer(lang)) "S ច្បាស់" else "Crisp S"
        com.example.model.CurvePreset.MATTE_FADE -> if (isKhmer(lang)) "ម៉ាត់" else "Fade"
        com.example.model.CurvePreset.HIGH_KEY -> if (isKhmer(lang)) "ភ្លឺ" else "Bright"
        com.example.model.CurvePreset.MOODY_DARK -> if (isKhmer(lang)) "ងងឹតស្ងប់" else "Moody"
    }
    fun statusCurvePresetApplied(preset: com.example.model.CurvePreset, lang: AppLanguage): String =
        if (isKhmer(lang)) "បានអនុវត្តខ្សែកោង៖ ${curvePresetLabel(preset, lang)}"
        else "Curve preset: ${curvePresetLabel(preset, lang)}"
    fun statusAllCurvesReset(lang: AppLanguage) =
        if (isKhmer(lang)) "បានសម្អាតខ្សែកោងគ្រប់បណ្តាញ" else "All curve channels reset"
    fun autoEnhance(lang: AppLanguage) = if (isKhmer(lang)) "ស្វ័យប្រវត្តិ" else "Auto"
    fun magicEnhance(lang: AppLanguage) = if (isKhmer(lang)) "Magic Enhance" else "Magic Enhance"
    fun magicEnhanceShort(lang: AppLanguage) = if (isKhmer(lang)) "កែវេទមន្ត" else "Magic"
    fun rotateLeft90(lang: AppLanguage) = if (isKhmer(lang)) "បង្វិល -90°" else "-90°"
    fun rotateRight90(lang: AppLanguage) = if (isKhmer(lang)) "បង្វិល +90°" else "+90°"
    fun rotate90(lang: AppLanguage) = if (isKhmer(lang)) "បង្វិល 90°" else "Rotate 90°"
    fun flipH(lang: AppLanguage) = if (isKhmer(lang)) "ត្រឡប់ដេក" else "Flip H"
    fun flipV(lang: AppLanguage) = if (isKhmer(lang)) "ត្រឡប់ឈរ" else "Flip V"
    fun straightenLabel(lang: AppLanguage) = if (isKhmer(lang)) "តម្រង់មុំ" else "Straighten"
    fun swapOrientationLabel(lang: AppLanguage) = if (isKhmer(lang)) "ប្ដូរបញ្ឈរ/ផ្ដេក" else "Swap"
    fun cropGridLabel(lang: AppLanguage) = if (isKhmer(lang)) "ក្រឡា" else "Grid"
    fun cropGridStyleLabel(style: com.example.model.CropGridStyle, lang: AppLanguage): String = when (style) {
        com.example.model.CropGridStyle.RULE_OF_THIRDS -> if (isKhmer(lang)) "ក្រឡា 1/3" else "3×3"
        com.example.model.CropGridStyle.GOLDEN_RATIO -> if (isKhmer(lang)) "សមាមាត្រមាស" else "Golden"
        com.example.model.CropGridStyle.SQUARE_GRID -> if (isKhmer(lang)) "ក្រឡា 4×4" else "4×4"
        com.example.model.CropGridStyle.NONE -> if (isKhmer(lang)) "បិទ" else "Off"
    }
    fun aspectRatio(lang: AppLanguage) = if (isKhmer(lang)) "សមាមាត្រ" else "Aspect Ratio"
    fun applyCrop(lang: AppLanguage) = if (isKhmer(lang)) "អនុវត្តការកាត់" else "Apply"
    fun resetCrop(lang: AppLanguage) = if (isKhmer(lang)) "កំណត់ឡើងវិញ" else "Reset"
    fun cropHint(lang: AppLanguage) = if (isKhmer(lang)) "អូសជ្រុងដើម្បីប្តូរទំហំ • អូសខាងក្នុងដើម្បីផ្លាស់ទី" else "Drag handles to resize • Drag inside to move"
    fun studioFrames(lang: AppLanguage) = if (isKhmer(lang)) "ស៊ុមស្ទូឌីយោ" else "Studio Frames"

    // --- Photo Picker Modal ---
    fun choosePhotoToEdit(lang: AppLanguage) = if (isKhmer(lang)) "ជ្រើសរើសរូបភាពដើម្បីកែសម្រួល" else "Choose Photo to Edit"
    fun takePhotoWithCamera(lang: AppLanguage) = if (isKhmer(lang)) "ថតរូបដោយប្រើកាមេរ៉ា" else "Take Photo with Camera"
    fun openPhotoFromGallery(lang: AppLanguage) = if (isKhmer(lang)) "បើករូបភាពពីវិចិត្រសាល" else "Open Photo from Gallery"
    fun orTrySamplePhotos(lang: AppLanguage) = if (isKhmer(lang)) "ឬសាកល្បងរូបភាពគំរូកម្រិតច្បាស់" else "OR TRY HIGH-RES SAMPLE PHOTOS"

    // --- Camera Capture View ---
    fun cameraPermTitle(lang: AppLanguage) = if (isKhmer(lang)) "ត្រូវការសិទ្ធិប្រើកាមេរ៉ា" else "Camera Permission Required"
    fun cameraPermDesc(lang: AppLanguage) = if (isKhmer(lang)) "សូមអនុញ្ញាតឱ្យប្រើកាមេរ៉ា ដើម្បីថតរូប និងកែសម្រួលផ្ទាល់ក្នុង Lumina Photo។" else "Please allow camera access to snap photos and edit them directly in Lumina Photo."
    fun grantPermission(lang: AppLanguage) = if (isKhmer(lang)) "ផ្តល់សិទ្ធិ" else "Grant Permission"
    fun liveFilters(lang: AppLanguage) = if (isKhmer(lang)) "តម្រងផ្ទាល់" else "Live Filters"
    fun cameraProToolsLabel(lang: AppLanguage) = if (isKhmer(lang)) "ឧបករណ៍ Pro" else "Pro"
    fun cameraTimerTitle(lang: AppLanguage) = if (isKhmer(lang)) "កំណត់ម៉ោង" else "Timer"
    fun cameraTimerLabel(mode: com.example.model.CameraTimerMode, lang: AppLanguage): String = when (mode) {
        com.example.model.CameraTimerMode.OFF -> if (isKhmer(lang)) "បិទ" else "Off"
        com.example.model.CameraTimerMode.SEC_3 -> if (isKhmer(lang)) "3 វិ" else "3s"
        com.example.model.CameraTimerMode.SEC_10 -> if (isKhmer(lang)) "10 វិ" else "10s"
    }
    fun cameraRatioTitle(lang: AppLanguage) = if (isKhmer(lang)) "សមាមាត្រ" else "Ratio"
    fun cameraRatioLabel(ratio: com.example.model.CameraAspectRatio, lang: AppLanguage): String = when (ratio) {
        com.example.model.CameraAspectRatio.FULL -> if (isKhmer(lang)) "ពេញ" else "Full"
        else -> ratio.label
    }
    fun cameraGridTitle(lang: AppLanguage) = if (isKhmer(lang)) "ក្រឡាជំនួយ" else "Grid"
    fun cameraGridLabel(mode: com.example.model.CameraGridMode, lang: AppLanguage): String = when (mode) {
        com.example.model.CameraGridMode.OFF -> if (isKhmer(lang)) "បិទ" else "Off"
        com.example.model.CameraGridMode.RULE_OF_THIRDS -> "3×3"
        com.example.model.CameraGridMode.GOLDEN_RATIO -> if (isKhmer(lang)) "មាស" else "Golden"
        com.example.model.CameraGridMode.CROSSHAIR -> if (isKhmer(lang)) "កណ្តាល" else "Level"
    }
    fun cameraFlashLabel(mode: com.example.model.CameraFlashMode, lang: AppLanguage): String = when (mode) {
        com.example.model.CameraFlashMode.OFF -> if (isKhmer(lang)) "បិទភ្លើង" else "Off"
        com.example.model.CameraFlashMode.AUTO -> if (isKhmer(lang)) "ស្វ័យប្រវត្តិ" else "Auto"
        com.example.model.CameraFlashMode.ON -> if (isKhmer(lang)) "បើកភ្លើង" else "On"
        com.example.model.CameraFlashMode.TORCH -> if (isKhmer(lang)) "ភ្លើងជាប់" else "Torch"
    }
    fun cameraExposureLabel(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺ EV" else "Exposure"
    fun cameraFilterStrengthLabel(lang: AppLanguage) = if (isKhmer(lang)) "កម្រិតតម្រង" else "Strength"
    fun cameraTimerCancelHint(lang: AppLanguage) = if (isKhmer(lang)) "ចុចដើម្បីបោះបង់" else "Tap to cancel"
    fun cameraMirrorSelfieLabel(lang: AppLanguage) = if (isKhmer(lang)) "ឆ្លុះកាមេរ៉ាមុខ" else "Mirror Selfie"
    fun cameraQuickReviewLabel(lang: AppLanguage) = if (isKhmer(lang)) "ពិនិត្យមុនកែ" else "Review"
    fun cameraReviewRetake(lang: AppLanguage) = if (isKhmer(lang)) "ថតម្ដងទៀត" else "Retake"
    fun cameraReviewUsePhoto(lang: AppLanguage) = if (isKhmer(lang)) "កែរូបថតនេះ" else "Edit Photo"
    fun cameraGalleryShortcut(lang: AppLanguage) = if (isKhmer(lang)) "វិចិត្រសាល" else "Gallery"
    fun cameraFocusHint(lang: AppLanguage) = if (isKhmer(lang)) "ចុចផ្ដោត • ពង្រីកដោយម្រាមពីរ" else "Tap to focus • Pinch to zoom"
    fun cameraShotOnTitle(lang: AppLanguage) = if (isKhmer(lang)) "ត្រា Shot On កាមេរ៉ា" else "Shot On Stamp"
    fun cameraShotOnBadge(lang: AppLanguage) = if (isKhmer(lang)) "ត្រា Shot On" else "Shot On"
    fun cameraShotOnHint(lang: AppLanguage) = if (isKhmer(lang)) "វាយអក្សរ Shot On (ឧ. SHOT ON LUMINA)" else "Custom Shot On text (e.g. SHOT ON LUMINA)"
    fun cameraShotOnPositionTitle(lang: AppLanguage) = if (isKhmer(lang)) "ទីតាំង & ពណ៌ទឹកថ្នាំ" else "Position & Ink"
    fun cameraShotOnStateLabel(enabled: Boolean, lang: AppLanguage) =
        if (enabled) (if (isKhmer(lang)) "បើក" else "On") else (if (isKhmer(lang)) "បិទ" else "Off")

    // --- Save Modal ---
    fun saveToDeviceGallery(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកក្នុងវិចិត្រសាលទូរសព្ទ" else "Save to Device Gallery"
    fun galleryAlbumHeader(lang: AppLanguage) = if (isKhmer(lang)) "អាល់ប៊ុម Pictures/Lumina" else "Pictures/Lumina Album"
    fun galleryAlbumLocation(lang: AppLanguage) = if (isKhmer(lang)) "អាល់ប៊ុមវិចិត្រសាល៖ Pictures/Lumina" else "Gallery Album: Pictures/Lumina"
    fun visibleInGallery(lang: AppLanguage) = if (isKhmer(lang)) "បង្ហាញក្នុង Google Photos & វិចិត្រសាលទូរសព្ទ" else "Visible in Google Photos & Device Gallery"
    fun fileNameHeader(lang: AppLanguage) = if (isKhmer(lang)) "ឈ្មោះឯកសារ" else "FILE NAME"
    fun enterPhotoName(lang: AppLanguage) = if (isKhmer(lang)) "បញ្ចូលឈ្មោះរូបថត" else "Enter photo name"
    fun formatHeader(lang: AppLanguage) = if (isKhmer(lang)) "ទម្រង់" else "FORMAT"
    fun compactWeb(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំតូច / Web" else "Compact / Web"
    fun losslessPrint(lang: AppLanguage) = if (isKhmer(lang)) "ច្បាស់ល្អ / Print" else "Lossless / Print"
    fun qualityHeader(lang: AppLanguage) = if (isKhmer(lang)) "គុណភាព JPEG" else "JPEG QUALITY"
    fun resolutionHeader(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំរូបភាព" else "RESOLUTION"
    fun cancel(lang: AppLanguage) = if (isKhmer(lang)) "បោះបង់" else "Cancel"
    fun saveToGalleryBtn(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកក្នុងវិចិត្រសាល" else "Save to Gallery"

    // --- Save Success ---
    fun savedSuccessTitle(lang: AppLanguage) = if (isKhmer(lang)) "បានរក្សាទុកក្នុងវិចិត្រសាល!" else "Saved to Device Gallery!"
    fun savedSuccessSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "បានបន្ថែមទៅអាល់ប៊ុម Pictures/Lumina" else "Added to Pictures/Lumina album"
    fun openInGallery(lang: AppLanguage) = if (isKhmer(lang)) "បើកមើលក្នុងកម្មវិធីវិចិត្រសាល" else "Open in Gallery App"
    fun done(lang: AppLanguage) = if (isKhmer(lang)) "រួចរាល់" else "Done"

    // --- Settings Screen ---
    fun languageSection(lang: AppLanguage) = if (isKhmer(lang)) "ភាសា / LANGUAGE" else "LANGUAGE / ភាសា"
    fun appDisplayLanguage(lang: AppLanguage) = if (isKhmer(lang)) "ភាសាបង្ហាញកម្មវិធី" else "App Display Language"
    fun exportAndFormat(lang: AppLanguage) = if (isKhmer(lang)) "ការរក្សាទុក & ទម្រង់" else "EXPORT & FORMAT"
    fun saveFormat(lang: AppLanguage) = if (isKhmer(lang)) "ទម្រង់រក្សាទុក" else "Save Format"
    fun maxResolution(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំកែសម្រួលអតិបរមា" else "Max Processing Resolution"
    fun cameraAndWorkspace(lang: AppLanguage) = if (isKhmer(lang)) "កាមេរ៉ា & កន្លែងធ្វើការ" else "CAMERA & WORKSPACE"
    fun defaultFrontCam(lang: AppLanguage) = if (isKhmer(lang)) "បើកកាមេរ៉ាមុខជាមុន" else "Default to Front Camera"
    fun defaultFrontCamSub(lang: AppLanguage) = if (isKhmer(lang)) "បើកកាមេរ៉ាក្នុងទម្រង់សែលហ្វី" else "Open camera in selfie mode"
    fun mirrorFrontCam(lang: AppLanguage) = if (isKhmer(lang)) "ឆ្លុះរូបកាមេរ៉ាមុខ" else "Mirror Front Camera"
    fun mirrorFrontCamSub(lang: AppLanguage) = if (isKhmer(lang)) "រក្សារូបភាពសែលហ្វីដូចកញ្ចក់" else "Save selfies as mirrored preview"
    fun cameraShotOnSetting(lang: AppLanguage) = if (isKhmer(lang)) "ត្រា Shot On ពេលថតរូប" else "Camera Shot-On Stamp"
    fun cameraShotOnSettingSub(stamp: com.example.model.StudioStampState, lang: AppLanguage): String =
        if (stamp.hasVisibleEffect) {
            if (isKhmer(lang)) "កំពុងបើក៖ ${stamp.resolvedStampLabel()}"
            else "Active: ${stamp.resolvedStampLabel()}"
        } else {
            if (isKhmer(lang)) "បោះត្រា Shot On ឈ្មោះឧបករណ៍ និងកាលបរិច្ឆេទពេលថត"
            else "Add Shot On device name & date stamp during capture"
        }
    fun gridLines(lang: AppLanguage) = if (isKhmer(lang)) "បន្ទាត់ក្រឡាច្បាប់ 1/3" else "Composition Grid Lines"
    fun gridLinesSub(lang: AppLanguage) = if (isKhmer(lang)) "បន្ទាត់ណែនាំលើផ្ទាំងរូបភាព" else "Rule-of-thirds guide on photo canvas"
    fun hapticFeedback(lang: AppLanguage) = if (isKhmer(lang)) "រំញ័រពេលអូសរបារ" else "Slider Haptic Feedback"
    fun hapticFeedbackSub(lang: AppLanguage) = if (isKhmer(lang)) "រំញ័រស្រាលៗពេលកែសម្រួល" else "Vibration ticks when adjusting sliders"
    fun defaultCropGridSetting(lang: AppLanguage) = if (isKhmer(lang)) "ក្រឡាកាត់តម្រឹមលំនាំដើម" else "Default Crop Guide"
    fun defaultCropGridSettingSub(lang: AppLanguage) = if (isKhmer(lang)) "រចនាបថបន្ទាត់ពេលកាត់តម្រឹមរូបភាព" else "Guide overlay used inside Crop Studio"
    fun autoSaveDraftsLabel(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកការកែដោយស្វ័យប្រវត្តិ" else "Preserve Active Session"
    fun autoSaveDraftsSub(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកស្ថានភាពកែសម្រួលពេលប្ដូរអេក្រង់" else "Keep workspace edits intact across navigation"
    fun editorToolbarSection(lang: AppLanguage) = if (isKhmer(lang)) "លំដាប់ផ្ទាំងឧបករណ៍កែសម្រួល" else "EDITOR TAB ORDER"
    fun reorderTabsTitle(lang: AppLanguage) = if (isKhmer(lang)) "រៀបចំលំដាប់ផ្ទាំងឧបករណ៍" else "Reorder Editor Tabs"
    fun reorderTabsSub(lang: AppLanguage) = if (isKhmer(lang)) "ផ្លាស់ប្តូរទីតាំងផ្ទាំងនៅរបារខាងក្រោមតាមចំណូលចិត្ត" else "Arrange bottom editor tabs to match your workflow"
    fun resetOrderLabel(lang: AppLanguage) = if (isKhmer(lang)) "លំនាំដើម" else "Reset Order"
    fun resetSettingsLabel(lang: AppLanguage) = if (isKhmer(lang)) "ស្ដារការកំណត់ដើម" else "Reset All Preferences"
    fun resetSettingsSub(lang: AppLanguage) = if (isKhmer(lang)) "កំណត់ភាសា គុណភាព រចនាបថក្រឡា និងលំដាប់ផ្ទាំងឡើងវិញ" else "Restore language, export quality, crop guides & tab order"
    fun resetConfirmTitle(lang: AppLanguage) = if (isKhmer(lang)) "ស្ដារការកំណត់ទាំងអស់?" else "Reset All Preferences?"
    fun resetConfirmBody(lang: AppLanguage) = if (isKhmer(lang)) "សកម្មភាពនេះនឹងកំណត់ភាសា គុណភាពរក្សាទុក ក្រឡាកាត់ និងលំដាប់ផ្ទាំងឧបករណ៍ត្រឡប់ទៅលំនាំដើមវិញ។" else "This will restore display language, export format & quality, crop grid style, and editor tab order back to their defaults."
    fun settingsCategoryAll(lang: AppLanguage) = if (isKhmer(lang)) "ទាំងអស់" else "All"
    fun settingsCategoryExport(lang: AppLanguage) = if (isKhmer(lang)) "ការរក្សាទុក" else "Export"
    fun settingsCategoryStudio(lang: AppLanguage) = if (isKhmer(lang)) "ស្ទូឌីយោ" else "Studio"
    fun settingsCategorySystem(lang: AppLanguage) = if (isKhmer(lang)) "ប្រព័ន្ធ" else "System"
    fun studioProfileTitle(lang: AppLanguage) = if (isKhmer(lang)) "ព័ត៌មានស្ទូឌីយោសកម្ម" else "Active Studio Profile"
    fun onDevicePrivacyBadge(lang: AppLanguage) = if (isKhmer(lang)) "លើទូរសព្ទ ១០០%" else "100% On-Device"
    fun customTabOrderBadge(lang: AppLanguage) = if (isKhmer(lang)) "លំដាប់ផ្ទាល់ខ្លួន" else "Custom Tabs"
    fun defaultTabOrderBadge(lang: AppLanguage) = if (isKhmer(lang)) "លំដាប់លំនាំដើម" else "Default Tabs"
    fun qualityTierLabel(quality: Int, lang: AppLanguage): String = when {
        quality >= 95 -> if (isKhmer(lang)) "គុណភាពខ្ពស់បំផុត" else "Archival Max"
        quality >= 85 -> if (isKhmer(lang)) "គុណភាពខ្ពស់" else "High Quality"
        else -> if (isKhmer(lang)) "សន្សំទំហំ" else "Balanced"
    }
    fun resSubFast(lang: AppLanguage) = if (isKhmer(lang)) "ចែករំលែករហ័ស" else "Fast Share"
    fun resSubBalanced(lang: AppLanguage) = if (isKhmer(lang)) "ច្បាស់ល្អ" else "Balanced HD"
    fun resSubUltra(lang: AppLanguage) = if (isKhmer(lang)) "បោះពុម្ព 4K" else "Print 4K"
    fun tapToExpandOrder(lang: AppLanguage, expanded: Boolean) =
        if (expanded) (if (isKhmer(lang)) "បង្រួម" else "Collapse")
        else (if (isKhmer(lang)) "កែលំដាប់" else "Customize")
    fun statusTabOrderReset(lang: AppLanguage) = if (isKhmer(lang)) "បានកំណត់លំដាប់ផ្ទាំងឧបករណ៍ឡើងវិញ" else "Editor tab order reset"
    fun statusSettingsReset(lang: AppLanguage) = if (isKhmer(lang)) "បានស្ដារការកំណត់ទាំងអស់ទៅលំនាំដើម" else "Preferences restored to defaults"
    fun resetAllEditsLabel(lang: AppLanguage) = if (isKhmer(lang)) "សម្អាតការកែទាំងអស់" else "Reset All Edits"
    fun statusAllEditsReset(lang: AppLanguage) = if (isKhmer(lang)) "បានសម្អាតការកែទាំងអស់ហើយ" else "All photo edits reset"
    fun stampsSectionLabel(lang: AppLanguage) = if (isKhmer(lang)) "ត្រារូបភាព" else "Photo Stamp"
    fun stampsSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "បន្ថែមត្រា Shot On ម៉ូដែល និងកាលបរិច្ឆេទ" else "Clean Shot On tags, dates & studio stamps"
    fun stampActiveBadge(lang: AppLanguage) = if (isKhmer(lang)) "មានត្រា" else "Stamp"
    fun stampTextHint(lang: AppLanguage) = if (isKhmer(lang)) "អក្សរលើត្រា (ឧ. SHOT ON LUMINA)..." else "Stamp text (e.g. SHOT ON LUMINA)..."
    fun stampDateLabel(lang: AppLanguage) = if (isKhmer(lang)) "+ កាលបរិច្ឆេទ" else "+ Date"
    fun stampDeviceChip(lang: AppLanguage) = if (isKhmer(lang)) "ទូរសព្ទ" else "Device"
    fun stampFineTuneLabel(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំ & ភាពថ្លា" else "Size & Opacity"
    fun stampOpacityLabel(lang: AppLanguage) = if (isKhmer(lang)) "ភាពថ្លា" else "Opacity"
    fun stampSizeLabel(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំ" else "Size"
    fun stampTiltLabel(lang: AppLanguage) = if (isKhmer(lang)) "ទ្រេត" else "Tilt"
    fun stampPositionLabel(lang: AppLanguage) = if (isKhmer(lang)) "ទីតាំង" else "Placement"
    fun stampInkLabel(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ទឹក" else "Ink"
    fun stampStyleLabel(style: com.example.model.StudioStampStyle, lang: AppLanguage): String = when (style) {
        com.example.model.StudioStampStyle.NONE -> if (isKhmer(lang)) "បិទ" else "Off"
        com.example.model.StudioStampStyle.CIRCULAR_SEAL -> if (isKhmer(lang)) "ត្រាមូល" else "Studio Seal"
        com.example.model.StudioStampStyle.EXIF_BADGE -> if (isKhmer(lang)) "ផ្លាកកាមេរ៉ា" else "Camera Tag"
        com.example.model.StudioStampStyle.FILM_BORDER_MARK -> if (isKhmer(lang)) "កូដ 35mm" else "35mm Code"
        com.example.model.StudioStampStyle.EDITION_BLOCK -> if (isKhmer(lang)) "ប្រអប់ Edition" else "Edition Box"
        com.example.model.StudioStampStyle.VERIFIED_TICK -> if (isKhmer(lang)) "ត្រាបញ្ជាក់" else "Verified"
    }
    fun stampPresetsTitle(lang: AppLanguage) = if (isKhmer(lang)) "ម៉ូដរហ័ស" else "Quick Looks"
    fun stampPresetLabel(preset: com.example.model.StampPreset, lang: AppLanguage): String = when (preset) {
        com.example.model.StampPreset.GALLERY_EDITION -> if (isKhmer(lang)) "វិចិត្រសាល" else "Gallery"
        com.example.model.StampPreset.ANALOG_35MM -> if (isKhmer(lang)) "ហ្វីល 35mm" else "35mm Film"
        com.example.model.StampPreset.STUDIO_SEAL -> if (isKhmer(lang)) "ត្រាស្ទូឌីយោ" else "Proof Seal"
        com.example.model.StampPreset.CAMERA_TAG -> if (isKhmer(lang)) "កាមេរ៉ា EXIF" else "Camera Tag"
    }
    fun frameMarginCaptionLabel(lang: AppLanguage) = if (isKhmer(lang)) "ក្នុងស៊ុម" else "In Frame"
    fun addFrameStampHint(lang: AppLanguage) = if (isKhmer(lang)) "បន្ថែមត្រា →" else "Add Stamp →"
    fun statusStampReset(lang: AppLanguage) = if (isKhmer(lang)) "បានលុបត្រាស្ទូឌីយោ" else "Studio stamp removed"
    fun statusStampPresetApplied(preset: com.example.model.StampPreset, lang: AppLanguage): String =
        if (isKhmer(lang)) "បានអនុវត្តម៉ូដត្រា៖ ${stampPresetLabel(preset, lang)}" else "${stampPresetLabel(preset, lang)} stamp applied"
    fun storageAndMemory(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំផ្ទុក & ឃ្លាំងសម្ងាត់" else "STORAGE & MEMORY"
    fun tempCache(lang: AppLanguage) = if (isKhmer(lang)) "ឃ្លាំងសម្ងាត់រូបភាពបណ្តោះអាសន្ន" else "Temporary Image Cache"
    fun cacheSizePrefix(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំឃ្លាំងសម្ងាត់៖" else "Cache Size:"
    fun clear(lang: AppLanguage) = if (isKhmer(lang)) "សម្អាត" else "Clear"
    fun aboutAndPrivacy(lang: AppLanguage) = if (isKhmer(lang)) "អំពីកម្មវិធី & ភាពឯកជន" else "ABOUT & PRIVACY"
    fun whatsNew(lang: AppLanguage) = if (isKhmer(lang)) "អ្វីដែលថ្មី" else "What's New"
    fun latestRelease(lang: AppLanguage) = if (isKhmer(lang)) "កំណែចុងក្រោយបំផុត" else "Latest Release"
    fun gotItLetsEdit(lang: AppLanguage) = if (isKhmer(lang)) "យល់ព្រម តោះកែរូបថត!" else "Got It, Let's Edit!"
    fun previousUpdates(lang: AppLanguage) = if (isKhmer(lang)) "កំណែមុនៗ" else "Previous Updates"
    fun checkForUpdates(lang: AppLanguage) = if (isKhmer(lang)) "ពិនិត្យរកកំណែថ្មី" else "Check for Updates"
    fun checkingForUpdates(lang: AppLanguage) = if (isKhmer(lang)) "កំពុងពិនិត្យរកកំណែថ្មី..." else "Checking for updates..."
    fun upToDateTitle(lang: AppLanguage) = if (isKhmer(lang)) "អ្នកកំពុងប្រើកំណែចុងក្រោយបំផុត" else "You're Up to Date"
    fun updateAvailableTitle(lang: AppLanguage) = if (isKhmer(lang)) "មានកំណែថ្មីរួចរាល់!" else "New Update Available!"
    fun updateCheckFailedTitle(lang: AppLanguage) = if (isKhmer(lang)) "ការពិនិត្យរកកំណែថ្មីបរាជ័យ" else "Update Check Failed"
    fun installedVersionLabel(lang: AppLanguage) = if (isKhmer(lang)) "កំណែបច្ចុប្បន្ន" else "Installed Version"
    fun latestVersionLabel(lang: AppLanguage) = if (isKhmer(lang)) "កំណែថ្មី" else "Latest Version"
    fun lastCheckedLabel(lang: AppLanguage) = if (isKhmer(lang)) "ពិនិត្យចុងក្រោយ" else "Last checked"
    fun neverChecked(lang: AppLanguage) = if (isKhmer(lang)) "មិនទាន់បានពិនិត្យ" else "Not checked yet"
    fun checkAgain(lang: AppLanguage) = if (isKhmer(lang)) "ពិនិត្យម្តងទៀត" else "Check Again"
    fun downloadUpdate(lang: AppLanguage) = if (isKhmer(lang)) "បើកទាញយកកំណែថ្មី" else "Get Update"
    fun downloadApkUpdate(lang: AppLanguage) = if (isKhmer(lang)) "ទាញយក & ដំឡើងក្នុងកម្មវិធី" else "Download & Install"
    fun installApkNow(lang: AppLanguage) = if (isKhmer(lang)) "ដំឡើងកំណែថ្មីឥឡូវនេះ" else "Install Update Now"
    fun downloadingApkLabel(lang: AppLanguage) = if (isKhmer(lang)) "កំពុងទាញយកកំណែថ្មី APK..." else "Downloading update APK..."
    fun apkReadyToInstallLabel(lang: AppLanguage) = if (isKhmer(lang)) "បានទាញយក APK រួចរាល់" else "Update package ready to install"
    fun allowInstallPermissionHint(lang: AppLanguage) = if (isKhmer(lang)) "សូមអនុញ្ញាតឱ្យ Lumina Photo ដំឡើងកម្មវិធីក្នុងការកំណត់ បន្ទាប់មកការដំឡើងនឹងចាប់ផ្តើមដោយស្វ័យប្រវត្តិ។" else "Enable \"Allow from this source\" in Settings — installation will resume automatically when you return."
    fun openInBrowserLabel(lang: AppLanguage) = if (isKhmer(lang)) "បើកក្នុងកម្មវិធីរុករក" else "Open in browser"
    fun directUpdateHint(lang: AppLanguage) = if (isKhmer(lang)) "ទាញយក និងដំឡើង APK ដោយផ្ទាល់ក្នុងកម្មវិធី។ ប្រសិនបើ Android បដិសេធការអាប់ដេតដោយសារហត្ថលេខាខុសគ្នា សូមលុបកំណែចាស់ចេញម្តងសិនមុនដំឡើង។" else "Downloads & installs directly inside the app. If Android rejects the update due to a mismatched signing key, uninstall the previous build once before installing."
    fun linkCopiedToast(lang: AppLanguage) = if (isKhmer(lang)) "បានចម្លងតំណទាញយកហើយ" else "Download link copied"
    fun noDownloadLinkHint(lang: AppLanguage) = if (isKhmer(lang)) "រកឃើញកំណែថ្មី ប៉ុន្តែមិនទាន់មានតំណ APK ភ្ជាប់មកជាមួយទេ។" else "New version detected, but this release has no APK download link attached yet."
    fun autoCheckUpdates(lang: AppLanguage) = if (isKhmer(lang)) "ពិនិត្យកំណែថ្មីស្វ័យប្រវត្តិ" else "Auto-Check on Launch"
    fun autoCheckUpdatesSub(lang: AppLanguage) = if (isKhmer(lang)) "ពិនិត្យរកកំណែថ្មីពី GitHub ដោយស្វ័យប្រវត្តិពេលបើកកម្មវិធី" else "Check GitHub releases automatically when app starts"
    fun updateSourceLabel(lang: AppLanguage) = if (isKhmer(lang)) "ប្រភពអាប់ដេតផ្លូវការ" else "Update Source"
    fun customLinkDisabledNote(lang: AppLanguage) = if (isKhmer(lang)) "ប្រភពអាប់ដេត GitHub ផ្លូវការត្រូវបានចាក់សោ — តំណផ្ទាល់ខ្លួនត្រូវបានបិទក្នុង Beta 1។" else "Official GitHub release channel locked — custom links disabled in Beta 1."
    fun externalLinksDisabledInBeta1Note(lang: AppLanguage) = if (isKhmer(lang)) "តំណខាងក្រៅ និងតំណផ្ទាល់ខ្លួនត្រូវបានបិទក្នុង Beta 1។ សូមប្រើការដំឡើងក្នុងកម្មវិធី។" else "External & custom update links are disabled in Beta 1. Use in-app APK install when available."
    fun updatedFromLabel(fromVer: String, toVer: String, lang: AppLanguage) =
        if (isKhmer(lang)) "បានអាប់ដេតពី v$fromVer ទៅ v$toVer" else "Updated from v$fromVer → v$toVer"
    fun privacyNote(lang: AppLanguage) = if (isKhmer(lang)) "ដំណើរការលើទូរសព្ទ ១០០%។ គ្មានរូបភាព ឬទិន្នន័យផ្ទៃមុខត្រូវបានបញ្ជូនទៅម៉ាស៊ីនមេខាងក្រៅឡើយ។ រូបថតរបស់អ្នករក្សាការសម្ងាត់យ៉ាងតឹងរ៉ឹងនៅលើទូរសព្ទរបស់អ្នក។" else "100% On-Device Processing. No images or facial metrics are uploaded to external servers. Your photos stay strictly private on your phone."

    // --- Status Messages ---
    fun statusPhotoReady(lang: AppLanguage) = if (isKhmer(lang)) "រូបភាពរួចរាល់សម្រាប់កែសម្រួល" else "Photo ready to edit"
    fun statusSaving(lang: AppLanguage) = if (isKhmer(lang)) "កំពុងរក្សាទុកទៅ Pictures/Lumina..." else "Saving to Pictures/Lumina..."
    fun statusSaved(lang: AppLanguage) = if (isKhmer(lang)) "បានរក្សាទុករូបភាពទៅ Pictures/Lumina!" else "Photo saved to Pictures/Lumina!"
    fun statusAutoSmoothApplied(lang: AppLanguage) = if (isKhmer(lang)) "បានធ្វើឱ្យស្បែករលោងស្វ័យប្រវត្តិ" else "Auto Skin Smoothing applied"
    fun statusTransformApplied(lang: AppLanguage) = if (isKhmer(lang)) "បានអនុវត្តការកាត់តម្រឹម" else "Transform applied"
    fun statusCropApplied(lang: AppLanguage) = if (isKhmer(lang)) "បានកាត់តម្រឹមរូបភាពរួចរាល់" else "Crop applied"
    fun statusCacheCleared(lang: AppLanguage) = if (isKhmer(lang)) "បានសម្អាតឃ្លាំងសម្ងាត់រួចរាល់" else "App cache cleared"
    fun statusCacheClearFailed(lang: AppLanguage) = if (isKhmer(lang)) "មិនអាចសម្អាតឃ្លាំងសម្ងាត់បានទេ" else "Failed to clear cache"
    fun statusNoPhotoToSave(lang: AppLanguage) = if (isKhmer(lang)) "មិនមានរូបភាពសម្រាប់រក្សាទុកទេ" else "No photo loaded to save"
    fun statusPreparingShare(lang: AppLanguage) = if (isKhmer(lang)) "កំពុងរៀបចំរូបភាពសម្រាប់ចែករំលែក..." else "Preparing image..."
    fun statusSaveFailed(lang: AppLanguage, reason: String?) = if (isKhmer(lang)) "ការរក្សាទុកបរាជ័យ៖ ${reason.orEmpty()}" else "Save failed: ${reason.orEmpty()}"
    fun statusShareFailed(lang: AppLanguage, reason: String?) = if (isKhmer(lang)) "ការចែករំលែកបរាជ័យ៖ ${reason.orEmpty()}" else "Share failed: ${reason.orEmpty()}"
    fun statusLoadFailed(lang: AppLanguage) = if (isKhmer(lang)) "មិនអាចផ្ទុករូបភាពបានទេ" else "Could not load image"
    fun statusRetouchApplied(tool: com.example.model.RetouchType, lang: AppLanguage): String =
        if (isKhmer(lang)) "បានអនុវត្ត ${retouchTitle(tool, lang)}" else "${tool.title} applied"
    fun statusRetouchRestored(lang: AppLanguage) =
        if (isKhmer(lang)) "បានស្ដារផ្ទៃរូបភាពដើម" else "Restored original pixels"
    fun cameraPermToast(lang: AppLanguage) = if (isKhmer(lang)) "ត្រូវការសិទ្ធិប្រើកាមេរ៉ា ដើម្បីថតរូប" else "Camera permission is required to capture photos"
    fun cameraCaptureFailed(lang: AppLanguage, reason: String?) = if (isKhmer(lang)) "ថតរូបបរាជ័យ៖ ${reason.orEmpty()}" else "Capture failed: ${reason.orEmpty()}"
    fun storagePermDeniedToast(lang: AppLanguage) = if (isKhmer(lang)) "ត្រូវការសិទ្ធិរក្សាទុកឯកសារ ដើម្បីរក្សាទុកក្នុងវិចិត្រសាល" else "Storage permission is required to save to gallery"
    fun statusAutoEnhanceApplied(lang: AppLanguage) = if (isKhmer(lang)) "បានកែលម្អពន្លឺ និងពណ៌ស្វ័យប្រវត្តិ" else "Smart Auto Enhance applied"
    fun statusMagicEnhanceApplied(lang: AppLanguage) = if (isKhmer(lang)) "Magic Enhance៖ បានលៃតម្រូវពន្លឺ កម្រិតពណ៌ និងភាពច្បាស់" else "Magic Enhance applied (brightness, contrast & saturation)"
    fun statusMagicEnhanceRemoved(lang: AppLanguage) = if (isKhmer(lang)) "បានដក Magic Enhance" else "Magic Enhance removed"
    fun statusFrameApplied(frame: com.example.model.FrameStyle, lang: AppLanguage): String =
        if (isKhmer(lang)) "បានជ្រើសរើសស៊ុម៖ ${frameLabel(frame, lang)}" else "Frame: ${frameLabel(frame, lang)}"

    // --- Filter Categories ---
    fun filterCategory(cat: com.example.model.FilterCategory, lang: AppLanguage): String = when (cat) {
        com.example.model.FilterCategory.ALL -> if (isKhmer(lang)) "ទាំងអស់" else "All"
        com.example.model.FilterCategory.PORTRAIT -> if (isKhmer(lang)) "រូបមនុស្ស" else "Portrait"
        com.example.model.FilterCategory.CINEMATIC -> if (isKhmer(lang)) "ភាពយន្ត" else "Cinematic"
        com.example.model.FilterCategory.VINTAGE -> if (isKhmer(lang)) "បុរាណ" else "Vintage"
        com.example.model.FilterCategory.BLACK_WHITE -> if (isKhmer(lang)) "ស-ខ្មៅ" else "B&W"
        com.example.model.FilterCategory.AESTHETIC -> if (isKhmer(lang)) "សោភ័ណ" else "Aesthetic"
        com.example.model.FilterCategory.LANDSCAPE -> if (isKhmer(lang)) "ធម្មជាតិ" else "Nature"
    }

    // --- Retouch Tools ---
    fun retouchTitle(tool: com.example.model.RetouchType, lang: AppLanguage): String = when (tool) {
        com.example.model.RetouchType.SKIN_SMOOTH -> if (isKhmer(lang)) "ស្បែករលោង" else "Skin Smooth"
        com.example.model.RetouchType.TEETH_WHITEN -> if (isKhmer(lang)) "ធ្មេញស" else "Teeth Whiten"
        com.example.model.RetouchType.EYE_POP -> if (isKhmer(lang)) "ភ្នែកភ្លឺថ្លា" else "Eye Pop"
        com.example.model.RetouchType.SCULPT -> if (isKhmer(lang)) "កែទម្រង់មុខ" else "Sculpt & Warp"
        com.example.model.RetouchType.DETAIL_SHARPEN -> if (isKhmer(lang)) "បង្កើនភាពច្បាស់" else "Detail Brush"
        com.example.model.RetouchType.GLOW -> if (isKhmer(lang)) "ពន្លឺភ្លឺរលោង" else "Highlighter"
    }

    fun retouchSubtitle(tool: com.example.model.RetouchType, lang: AppLanguage): String = when (tool) {
        com.example.model.RetouchType.SKIN_SMOOTH -> if (isKhmer(lang)) "ធ្វើឱ្យស្បែករលោង និងបន្ថយរន្ធញើស" else "Softens skin texture & evens pores"
        com.example.model.RetouchType.TEETH_WHITEN -> if (isKhmer(lang)) "កាត់បន្ថយពណ៌លឿង និងធ្វើឱ្យធ្មេញស" else "Removes yellow tint & brightens teeth"
        com.example.model.RetouchType.EYE_POP -> if (isKhmer(lang)) "បង្កើនពន្លឺប្រស្រីភ្នែកឱ្យភ្លឺថ្លា" else "Enhances iris sparkle & eye clarity"
        com.example.model.RetouchType.SCULPT -> if (isKhmer(lang)) "រុញ និងកែសម្រួលទម្រង់មុខយ៉ាងរលូន" else "Nudge & refine contours smoothly"
        com.example.model.RetouchType.DETAIL_SHARPEN -> if (isKhmer(lang)) "បង្កើនភាពច្បាស់ភ្នែក ចិញ្ចើម និងបបូរមាត់" else "Sharpen eyes, brows, lips & hair"
        com.example.model.RetouchType.GLOW -> if (isKhmer(lang)) "បន្ថែមពន្លឺភ្លឺរលោងលើផ្ទៃមុខ" else "Adds a subtle radiant beauty glow"
    }

    // --- Adjust Sliders ---
    fun sliderExposure(lang: AppLanguage) = if (isKhmer(lang)) "កម្រិតពន្លឺ" else "Exposure"
    fun sliderContrast(lang: AppLanguage) = if (isKhmer(lang)) "កម្រិតខុសគ្នា" else "Contrast"
    fun sliderHighlights(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺខ្ពស់" else "Highlights"
    fun sliderShadows(lang: AppLanguage) = if (isKhmer(lang)) "ស្រមោល" else "Shadows"
    fun sliderWhites(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ស" else "Whites"
    fun sliderBlacks(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ខ្មៅ" else "Blacks"
    fun sliderWarmth(lang: AppLanguage) = if (isKhmer(lang)) "ភាពកក់ក្តៅ" else "Warmth"
    fun sliderTint(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌បៃតង/ស្វាយ" else "Tint"
    fun sliderSaturation(lang: AppLanguage) = if (isKhmer(lang)) "ដង់ស៊ីតេពណ៌" else "Saturation"
    fun sliderVibrance(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ស្រស់ថ្លា" else "Vibrance"
    fun sliderClarity(lang: AppLanguage) = if (isKhmer(lang)) "ភាពច្បាស់ល្អិត" else "Clarity"
    fun sliderSharpness(lang: AppLanguage) = if (isKhmer(lang)) "ភាពមុតស្រួច" else "Sharpness"
    fun sliderBackgroundBlur(lang: AppLanguage) = if (isKhmer(lang)) "ព្រាលផ្ទៃក្រោយ (Depth)" else "Depth Blur"
    fun sliderBokehBloom(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺ Bokeh" else "Bokeh Bloom"
    fun sliderFocusSize(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំផ្ដោត" else "Focus Size"
    fun protectSubjectLabel(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាប្រធានបទច្បាស់" else "Protect Subject"
    fun blurFocusHint(lang: AppLanguage) = if (isKhmer(lang)) "ចុចលើរូបដើម្បីប្ដូរចំណុចផ្ដោត" else "Tap photo to move focus"
    fun quickBlurBg(lang: AppLanguage) = if (isKhmer(lang)) "ព្រាលផ្ទៃក្រោយ" else "Blur BG"
    fun statusBackgroundBlurEnabled(lang: AppLanguage) = if (isKhmer(lang)) "បានបើកភាពព្រាលផ្ទៃខាងក្រោយ — ចុចលើរូបដើម្បីកំណត់ចំណុចផ្ដោត" else "Depth lens blur active — tap photo to set focus point"
    fun depthLensBlurSection(lang: AppLanguage) = if (isKhmer(lang)) "ភាពព្រាលកែវលែន (Depth Bokeh)" else "Depth Lens Blur"
    fun motionBlurSection(lang: AppLanguage) = if (isKhmer(lang)) "ភាពព្រាលចលនា (Motion Blur)" else "Motion Blur"
    fun motionTargetLabel(target: com.example.model.MotionBlurTarget, lang: AppLanguage): String = when (target) {
        com.example.model.MotionBlurTarget.SCENE -> if (isKhmer(lang)) "ទាំងមូល" else "Scene"
        com.example.model.MotionBlurTarget.BACKGROUND -> if (isKhmer(lang)) "ផ្ទៃក្រោយ" else "Background"
        com.example.model.MotionBlurTarget.SUBJECT -> if (isKhmer(lang)) "ប្រធានបទ" else "Subject"
    }
    fun sliderMotionTrail(lang: AppLanguage) = if (isKhmer(lang)) "កម្លាំងចលនា" else "Motion Trail"
    fun sliderMotionAngle(lang: AppLanguage) = if (isKhmer(lang)) "ទិសដៅចលនា" else "Direction"
    fun sliderSoftGlow(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺភ្លឺស្រទន់" else "Soft Glow"
    fun sliderVignette(lang: AppLanguage) = if (isKhmer(lang)) "ស្រមោលគែម" else "Vignette"
    fun sliderGrain(lang: AppLanguage) = if (isKhmer(lang)) "គ្រាប់ហ្វីល" else "Film Grain"
    fun sliderFade(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ស្លេកហ្វីល" else "Film Fade"
    fun sliderHue(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ Hue" else "Hue"
    fun sliderLuminance(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺ" else "Luminance"

    // --- Colour Grade (3-Way Tonal Wheels) ---
    fun tabColorGradeLabel(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ភាពយន្ត" else "Grade"
    fun colorGradeToneLabel(tone: com.example.model.ColorGradeTone, lang: AppLanguage): String = when (tone) {
        com.example.model.ColorGradeTone.SHADOWS -> if (isKhmer(lang)) "ស្រមោល" else "Shadows"
        com.example.model.ColorGradeTone.MIDTONES -> if (isKhmer(lang)) "ពាក់កណ្ដាល" else "Midtones"
        com.example.model.ColorGradeTone.HIGHLIGHTS -> if (isKhmer(lang)) "ពន្លឺខ្ពស់" else "Highlights"
    }
    fun colorGradeBalance(lang: AppLanguage) = if (isKhmer(lang)) "តុល្យភាព" else "Balance"
    fun colorGradeIntensity(lang: AppLanguage) = if (isKhmer(lang)) "កម្រិតលាយ" else "Mix"
    fun colorGradeWheelHint(lang: AppLanguage) = if (isKhmer(lang)) "អូសកង់ពណ៌ • ចុចពីរដងដើម្បីកំណត់កណ្ដាល" else "Drag wheel • Double-tap to center • Tap value to reset"
    fun resetWheelLabel(lang: AppLanguage) = if (isKhmer(lang)) "សម្អាត" else "Reset"
    fun resetAllGradeLabel(lang: AppLanguage) = if (isKhmer(lang)) "សម្អាតទាំងអស់" else "Reset All"
    fun colorGradePresetLabel(preset: com.example.model.ColorGradePreset, lang: AppLanguage): String = when (preset) {
        com.example.model.ColorGradePreset.NEUTRAL -> if (isKhmer(lang)) "ដើម" else "Neutral"
        com.example.model.ColorGradePreset.TEAL_ORANGE -> if (isKhmer(lang)) "Teal & ទឹកក្រូច" else "Teal & Amber"
        com.example.model.ColorGradePreset.GOLDEN_HOUR -> if (isKhmer(lang)) "ពន្លឺថ្ងៃមាស" else "Golden Hour"
        com.example.model.ColorGradePreset.NORDIC_COOL -> if (isKhmer(lang)) "ត្រជាក់ Nordic" else "Nordic Cool"
        com.example.model.ColorGradePreset.FUJI_WARM -> if (isKhmer(lang)) "បុរាណកក់ក្តៅ" else "Warm Film"
        com.example.model.ColorGradePreset.NOIR_SPLIT -> if (isKhmer(lang)) "ងងឹតភាពយន្ត" else "Noir Split"
    }
    fun statusColorGradePresetApplied(preset: com.example.model.ColorGradePreset, lang: AppLanguage): String =
        if (isKhmer(lang)) "បានប្រើម៉ូដពណ៌៖ ${colorGradePresetLabel(preset, lang)}" else "Grade look: ${colorGradePresetLabel(preset, lang)}"
    fun statusColorGradeResetAll(lang: AppLanguage): String =
        if (isKhmer(lang)) "បានសម្អាតពណ៌ភាពយន្តទាំងអស់" else "All color grading reset"

    // --- Presets & 3D LUTs ---
    fun filterBrowserLabel(mode: com.example.model.FilterBrowserMode, lang: AppLanguage): String = when (mode) {
        com.example.model.FilterBrowserMode.FILTERS -> if (isKhmer(lang)) "តម្រង" else "Filters"
        com.example.model.FilterBrowserMode.PRESETS -> if (isKhmer(lang)) "Presets របស់ខ្ញុំ" else "My Presets"
        com.example.model.FilterBrowserMode.LUTS -> if (isKhmer(lang)) "3D LUTs" else "3D LUTs"
    }
    fun savePresetBtn(lang: AppLanguage) = if (isKhmer(lang)) "+ រក្សាទុក" else "+ Save"
    fun importPresetLutBtn(lang: AppLanguage) = if (isKhmer(lang)) "នាំចូល .cube/.json" else "Import"
    fun savePresetDialogTitle(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកជា Preset ផ្ទាល់ខ្លួន" else "Save Custom Preset"
    fun presetNamePlaceholder(lang: AppLanguage) = if (isKhmer(lang)) "ឈ្មោះ Preset (ឧ. Golden Film)" else "Preset name (e.g. Golden Film)"
    fun noneLutLabel(lang: AppLanguage) = if (isKhmer(lang)) "គ្មាន LUT" else "None"
    fun emptyPresetsHint(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកការកែសម្រួលបច្ចុប្បន្ន ឬនាំចូល .json" else "Save your current look or import a shared .json preset"
    fun shareItemLabel(lang: AppLanguage) = if (isKhmer(lang)) "ចែករំលែក" else "Share"
    fun deleteItemLabel(lang: AppLanguage) = if (isKhmer(lang)) "លុប" else "Delete"
    fun statusPresetSaved(name: String, lang: AppLanguage) = if (isKhmer(lang)) "បានរក្សាទុក Preset៖ $name" else "Saved preset: $name"
    fun statusPresetApplied(name: String, lang: AppLanguage) = if (isKhmer(lang)) "បានអនុវត្ត Preset៖ $name" else "Applied preset: $name"
    fun statusPresetDeleted(lang: AppLanguage) = if (isKhmer(lang)) "បានលុប Preset" else "Preset deleted"
    fun statusLutApplied(name: String, lang: AppLanguage) = if (isKhmer(lang)) "បានប្រើ 3D LUT៖ $name" else "3D LUT active: $name"
    fun statusLutImported(name: String, lang: AppLanguage) = if (isKhmer(lang)) "បាននាំចូល 3D LUT៖ $name" else "Imported 3D LUT: $name"
    fun statusPresetImported(name: String, lang: AppLanguage) = if (isKhmer(lang)) "បាននាំចូល Preset៖ $name" else "Imported preset: $name"
    fun statusLutDeleted(lang: AppLanguage) = if (isKhmer(lang)) "បានលុប 3D LUT" else "3D LUT deleted"
    fun statusImportFailed(reason: String, lang: AppLanguage) = if (isKhmer(lang)) "នាំចូលបរាជ័យ៖ $reason" else "Import failed: $reason"

    // --- HSL Channels ---
    fun hslChannel(ch: com.example.model.HslColorChannel, lang: AppLanguage): String = when (ch) {
        com.example.model.HslColorChannel.RED -> if (isKhmer(lang)) "ក្រហម" else "Red"
        com.example.model.HslColorChannel.ORANGE -> if (isKhmer(lang)) "ទឹកក្រូច" else "Orange"
        com.example.model.HslColorChannel.YELLOW -> if (isKhmer(lang)) "លឿង" else "Yellow"
        com.example.model.HslColorChannel.GREEN -> if (isKhmer(lang)) "បៃតង" else "Green"
        com.example.model.HslColorChannel.CYAN -> if (isKhmer(lang)) "ខៀវស្រាល" else "Cyan"
        com.example.model.HslColorChannel.BLUE -> if (isKhmer(lang)) "ខៀវ" else "Blue"
        com.example.model.HslColorChannel.PURPLE -> if (isKhmer(lang)) "ស្វាយ" else "Purple"
        com.example.model.HslColorChannel.MAGENTA -> if (isKhmer(lang)) "ផ្កាឈូក" else "Magenta"
    }

    // --- Crop Ratios & Studio Frames ---
    fun cropRatioLabel(r: com.example.model.CropAspectRatio, lang: AppLanguage): String = when (r) {
        com.example.model.CropAspectRatio.FREE -> if (isKhmer(lang)) "សេរី" else "Free"
        com.example.model.CropAspectRatio.ORIGINAL -> if (isKhmer(lang)) "ដើម" else "Original"
        else -> r.label
    }

    fun frameLabel(frame: com.example.model.FrameStyle, lang: AppLanguage): String = when (frame) {
        com.example.model.FrameStyle.NONE -> if (isKhmer(lang)) "គ្មាន" else "None"
        com.example.model.FrameStyle.CLASSIC_WHITE -> if (isKhmer(lang)) "ស៊ុមស" else "White"
        com.example.model.FrameStyle.POLAROID -> if (isKhmer(lang)) "Polaroid" else "Polaroid"
        com.example.model.FrameStyle.CINEMA -> if (isKhmer(lang)) "ភាពយន្ត" else "Cinema"
        com.example.model.FrameStyle.OBSIDIAN -> if (isKhmer(lang)) "ខ្មៅមាស" else "Obsidian"
    }

    // --- Offline Smart Enhance & Subject Retouching (v3.0.0-beta.1) ---
    fun smartEnhanceTitle(lang: AppLanguage) = if (isKhmer(lang)) "Smart Enhance (លើទូរសព្ទ)" else "Smart Enhance Studio"
    fun smartEnhanceSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "វិភាគឈុតឆាកលើឧបករណ៍ ១០០% • គ្មានអ៊ីនធឺណិត" else "100% On-Device Scene & Subject Engine"
    fun smartSceneLabel(scene: com.example.model.SmartSceneType, lang: AppLanguage): String = when (scene) {
        com.example.model.SmartSceneType.BALANCED -> if (isKhmer(lang)) "សមតុល្យ" else "Balanced"
        com.example.model.SmartSceneType.PORTRAIT -> if (isKhmer(lang)) "រូបបញ្ឈរ" else "Portrait"
        com.example.model.SmartSceneType.LANDSCAPE -> if (isKhmer(lang)) "ទេសភាព" else "Landscape"
        com.example.model.SmartSceneType.LOW_LIGHT -> if (isKhmer(lang)) "ពន្លឺតិច" else "Low Light"
    }
    fun detectedSceneBadge(scene: com.example.model.SmartSceneType, lang: AppLanguage): String =
        if (isKhmer(lang)) "ឈុតឆាក៖ ${smartSceneLabel(scene, lang)}" else "Scene: ${smartSceneLabel(scene, lang)}"
    fun smartModeLabel(mode: com.example.model.SmartEnhanceMode, lang: AppLanguage): String = when (mode) {
        com.example.model.SmartEnhanceMode.OFF -> if (isKhmer(lang)) "បិទ" else "Off"
        com.example.model.SmartEnhanceMode.AUTO_SCENE -> if (isKhmer(lang)) "ស្វ័យប្រវត្តិ" else "Auto Scene"
        com.example.model.SmartEnhanceMode.PORTRAIT_GLOW -> if (isKhmer(lang)) "ពន្លឺបញ្ឈរ" else "Portrait Glow"
        com.example.model.SmartEnhanceMode.VIVID_LANDSCAPE -> if (isKhmer(lang)) "ទេសភាពស្រស់" else "Vivid Nature"
        com.example.model.SmartEnhanceMode.LOW_LIGHT_RECOVERY -> if (isKhmer(lang)) "ស្ដារពន្លឺតិច" else "Night Lift"
    }
    fun subjectPopLabel(lang: AppLanguage) = if (isKhmer(lang)) "បញ្ជាក់ប្រធានបទ (Subject Pop)" else "Subject Pop"
    fun subjectSmoothLabel(lang: AppLanguage) = if (isKhmer(lang)) "រលោងស្បែកប្រធានបទ" else "Subject Skin Polish"
    fun statusSmartSceneApplied(scene: com.example.model.SmartSceneType, lang: AppLanguage): String =
        if (isKhmer(lang)) "Smart Enhance៖ ${smartSceneLabel(scene, lang)}" else "Smart Enhance: ${smartSceneLabel(scene, lang)} scene tuned"
    fun statusSmartEnhanceModeApplied(mode: com.example.model.SmartEnhanceMode, lang: AppLanguage): String =
        if (isKhmer(lang)) "បានប្រើ Smart Look៖ ${smartModeLabel(mode, lang)}" else "Smart Look: ${smartModeLabel(mode, lang)}"

    // --- Custom Watermarks ---
    fun stampTabStamps(lang: AppLanguage) = if (isKhmer(lang)) "ត្រាស្ទូឌីយោ" else "Studio Stamps"
    fun stampTabWatermark(lang: AppLanguage) = if (isKhmer(lang)) "Watermark ផ្ទាល់ខ្លួន" else "Watermark"
    fun watermarkTitle(lang: AppLanguage) = if (isKhmer(lang)) "Watermark ការពាររូបភាព" else "Custom Watermark"
    fun watermarkTextHint(lang: AppLanguage) = if (isKhmer(lang)) "អក្សរ Watermark (ឧ. Lumina Studio)..." else "Watermark text (e.g. Lumina Studio)..."
    fun watermarkStyleLabel(style: com.example.model.WatermarkStyle, lang: AppLanguage): String = when (style) {
        com.example.model.WatermarkStyle.CORNER_TAG -> if (isKhmer(lang)) "ជ្រុង" else "Corner Tag"
        com.example.model.WatermarkStyle.CENTER_BADGE -> if (isKhmer(lang)) "កណ្ដាល" else "Center Badge"
        com.example.model.WatermarkStyle.DIAGONAL_TILE -> if (isKhmer(lang)) "លំនាំទ្រេត" else "Diagonal Tile"
        com.example.model.WatermarkStyle.SIGNATURE -> if (isKhmer(lang)) "ហត្ថលេខា" else "Signature"
    }
    fun watermarkScaleLabel(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំ" else "Scale"
    fun watermarkIncludeYear(lang: AppLanguage) = if (isKhmer(lang)) "© ឆ្នាំ" else "© Year"

    // --- Studio UI 3.0 Darkroom & Gestures ---
    fun zenFocusEnter(lang: AppLanguage) = if (isKhmer(lang)) "ទម្រង់ផ្តោត Zen" else "Focus Mode"
    fun zenFocusExit(lang: AppLanguage) = if (isKhmer(lang)) "បង្ហាញឧបករណ៍" else "Show Studio"
    fun zenGestureHint(lang: AppLanguage) = if (isKhmer(lang)) "ម្រាម ២៖ មិនធ្វើវិញ • ម្រាម ៣៖ ធ្វើវិញ • សង្កត់៖ ប្រៀបធៀប" else "2-tap Undo • 3-tap Redo • Hold Compare"
    fun dockToggleHint(collapsed: Boolean, lang: AppLanguage) =
        if (collapsed) (if (isKhmer(lang)) "បើកឧបករណ៍" else "Expand tools")
        else (if (isKhmer(lang)) "បង្រួមឧបករណ៍" else "Collapse tools")

    // --- Projects & Drafts Library (Room) ---
    fun projectsLibraryTitle(lang: AppLanguage) = if (isKhmer(lang)) "គម្រោង & សេចក្តីព្រាង" else "PROJECTS & DRAFTS"
    fun projectsLibrarySubtitle(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកការកែសម្រួលលើឧបករណ៍ដោយស្វ័យប្រវត្តិ" else "Editable local drafts saved on device"
    fun projectsEmptyTitle(lang: AppLanguage) = if (isKhmer(lang)) "មិនទាន់មានគម្រោងដែលបានរក្សាទុកទេ" else "No saved drafts yet"
    fun projectsEmptyDesc(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកគម្រោងពីរបារខាងលើ ដើម្បីបន្តកែសម្រួលពេលក្រោយដោយមិនបាត់បង់ការកែ។" else "Tap Save Project in the Darkroom bar to archive an editable draft anytime."
    fun saveProjectBtn(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកគម្រោង" else "Save Project"
    fun saveProjectDialogTitle(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកគម្រោងកែសម្រួល" else "Save Editable Project"
    fun saveProjectPlaceholder(lang: AppLanguage) = if (isKhmer(lang)) "ឈ្មោះគម្រោង (ឧ. Sunset Grade)" else "Project title (e.g. Sunset Grade)"
    fun renameProjectDialogTitle(lang: AppLanguage) = if (isKhmer(lang)) "ប្តូរឈ្មោះគម្រោង" else "Rename Project"
    fun autoDraftBadge(lang: AppLanguage) = if (isKhmer(lang)) "ព្រាងស្វ័យប្រវត្តិ" else "AUTO DRAFT"
    fun savedProjectBadge(lang: AppLanguage) = if (isKhmer(lang)) "គម្រោង" else "PROJECT"
    fun projectRenameLabel(lang: AppLanguage) = if (isKhmer(lang)) "ប្តូរឈ្មោះ" else "Rename"
    fun projectDuplicateLabel(lang: AppLanguage) = if (isKhmer(lang)) "ចម្លង" else "Duplicate"
    fun statusProjectSaved(title: String, lang: AppLanguage) = if (isKhmer(lang)) "បានរក្សាទុកគម្រោង៖ $title" else "Saved project: $title"
    fun statusProjectSaveFailed(lang: AppLanguage) = if (isKhmer(lang)) "ការរក្សាទុកគម្រោងបរាជ័យ" else "Could not save project"
    fun statusProjectLoaded(title: String, lang: AppLanguage) = if (isKhmer(lang)) "បានបើកគម្រោង៖ $title" else "Opened project: $title"
    fun statusProjectDuplicated(title: String, lang: AppLanguage) = if (isKhmer(lang)) "បានចម្លងគម្រោង៖ $title" else "Duplicated: $title"
    fun statusProjectDeleted(lang: AppLanguage) = if (isKhmer(lang)) "បានលុបគម្រោង" else "Project deleted"

    // --- Batch Filter Export ---
    fun batchExportCardTitle(lang: AppLanguage) = if (isKhmer(lang)) "នាំចេញរូបជាក្រុម" else "Batch Export"
    fun batchExportCardSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "តម្រង ពណ៌ & Watermark ព្រមគ្នា" else "Filters, LUTs & Watermark"
    fun batchExportModalTitle(lang: AppLanguage) = if (isKhmer(lang)) "នាំចេញរូបភាពជាក្រុម (Batch)" else "Batch Filter & Watermark Export"
    fun batchSelectPhotosBtn(lang: AppLanguage) = if (isKhmer(lang)) "ជ្រើសរើសរូបភាព (១–២០)" else "Pick Photos (1–20)"
    fun batchSelectedCount(count: Int, lang: AppLanguage) =
        if (isKhmer(lang)) "បានជ្រើស $count រូបភាព" else if (count == 1) "1 photo selected" else "$count photos selected"
    fun batchRecipeHeader(lang: AppLanguage) = if (isKhmer(lang)) "រូបមន្តកែពណ៌" else "COLOR RECIPE"
    fun batchRecipeLabel(source: com.example.model.BatchRecipeSource, lang: AppLanguage): String = when (source) {
        com.example.model.BatchRecipeSource.CURRENT_EDITS -> if (isKhmer(lang)) "ការកែបច្ចុប្បន្ន" else "Current Edits"
        com.example.model.BatchRecipeSource.CUSTOM_PRESET -> if (isKhmer(lang)) "Preset របស់ខ្ញុំ" else "Custom Preset"
        com.example.model.BatchRecipeSource.LUT_3D -> "3D LUT"
        com.example.model.BatchRecipeSource.WATERMARK_ONLY -> if (isKhmer(lang)) "Watermark តែប៉ុណ្ណោះ" else "Watermark Only"
    }
    fun batchWatermarkHeader(lang: AppLanguage) = if (isKhmer(lang)) "WATERMARK លើរូបភាពទាំងអស់" else "BATCH WATERMARK"
    fun batchStartExportBtn(count: Int, lang: AppLanguage) =
        if (isKhmer(lang)) "នាំចេញ $count រូបភាព" else "Export $count Photos"
    fun batchProgressLabel(completed: Int, total: Int, lang: AppLanguage) =
        if (isKhmer(lang)) "កំពុងដំណើរការ $completed / $total" else "Processing $completed of $total"
    fun batchNoPhotosHint(lang: AppLanguage) = if (isKhmer(lang)) "សូមជ្រើសរូបភាពយ៉ាងតិច ១ ពី Photo Picker ដើម្បីចាប់ផ្ដើម។" else "Select one or more photos from the Android Photo Picker to start."
    fun batchEmptyListHint(lang: AppLanguage) = if (isKhmer(lang)) "មិនទាន់មានធាតុរក្សាទុកទេ — នឹងប្រើការកែស្រាល" else "None saved yet — neutral fallback will be used"
    fun batchExportSummary(succeeded: Int, failed: Int, lang: AppLanguage): String =
        if (isKhmer(lang)) {
            if (failed == 0) "បាននាំចេញ $succeeded រូបភាពទៅ Pictures/Lumina!" else "ជោគជ័យ $succeeded • បរាជ័យ $failed"
        } else {
            if (failed == 0) "Batch exported $succeeded photos to Pictures/Lumina!" else "Exported $succeeded • $failed failed"
        }
    fun batchExportCancelled(lang: AppLanguage) = if (isKhmer(lang)) "បានបោះបង់ការនាំចេញជាក្រុម" else "Batch export cancelled"

    // --- v3.0 Feature Banners ---
    fun smartEnhanceBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "Smart Enhance & Subject Pop លើឧបករណ៍" else "Offline Smart Enhance & Subject Pop"
    fun smartEnhanceBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "ស្វែងរកឈុតឆាក រូបបញ្ឈរ និងពន្លឺតិច ១០០% លើទូរសព្ទ ដោយមិនប្រើ Cloud AI ឡើយ។" else "On-device scene analysis, Portrait Glow, Night Lift & Subject Pop — 100% offline."
    fun projectsBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "បណ្ណាល័យគម្រោង & សេចក្តីព្រាង Room" else "Room Projects & Auto-Drafts Library"
    fun projectsBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុក ប្តូរឈ្មោះ ចម្លង និងបន្តកែគម្រោងដែលមានទម្រង់កែពណ៌ពេញលេញ។" else "Save, rename, duplicate, and resume full non-destructive edit recipes locally."
    fun batchWatermarkBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "នាំចេញជាក្រុម & Watermark ផ្ទាល់ខ្លួន" else "Batch Export Queue & Watermarks"
    fun batchWatermarkBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "អនុវត្ត Preset/LUT និងត្រា Watermark ព្រមគ្នារហូតដល់ ២០ រូបភាពតាម Photo Picker។" else "Apply presets, 3D LUTs & corner or tiled watermarks across up to 20 photos at once."
    fun darkroomBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "Studio UI 3.0 Darkroom & កាយវិការ" else "Studio UI 3.0 Darkroom & Gestures"
    fun darkroomBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "របារអណ្តែតថ្លា ទម្រង់ផ្តោត Zen បង្រួមផ្ទាំងឧបករណ៍ និងចុចម្រាម ២/៣ ដើម្បី Undo/Redo។" else "Floating glass command bar, Zen focus canvas, collapsible dock & 2/3-finger Undo/Redo."

    // --- Scheduled Beta 2 (11/12/2026) & Beta 3 (26/12/2026) Releases ---
    fun beta2ScheduleTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែបន្ទាប់៖ v3.0.0-beta.2" else "Scheduled: v3.0.0-beta.2"

    fun beta2ReleaseDateLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "ថ្ងៃទី ១១ ធ្នូ ២០២៦ (11/12/2026)" else "Dec 11, 2026 (11/12/2026)"

    fun beta3ScheduleTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែគ្រោងទុក៖ v3.0.0-beta.3" else "Scheduled: v3.0.0-beta.3"

    fun beta3ReleaseDateLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "ថ្ងៃទី ២៦ ធ្នូ ២០២៦ (26/12/2026)" else "Dec 26, 2026 (26/12/2026)"

    fun beta2CountdownBadge(daysLeft: Long, lang: AppLanguage): String = when {
        daysLeft > 1L -> if (isKhmer(lang)) "ក្នុង $daysLeft ថ្ងៃ" else "In $daysLeft days"
        daysLeft == 1L -> if (isKhmer(lang)) "ថ្ងៃស្អែក" else "Tomorrow"
        daysLeft == 0L -> if (isKhmer(lang)) "ថ្ងៃអាប់ដេត" else "Release Day"
        else -> if (isKhmer(lang)) "ពិនិត្យឥឡូវ" else "Check Now"
    }

    fun beta2ScheduleSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "កំណែ Beta 2 គ្រោងអាប់ដេតនៅ 11/12/2026៖ គាំទ្រការពិនិត្យកំណែ Pre-release ស្វ័យប្រវត្តិ និងកែលម្អ Darkroom, Smart Enhance និង Batch Export។"
    } else {
        "Beta 2 rollout scheduled for 11/12/2026 — automated pre-release OTA detection, Darkroom & Batch Export polish, and Smart Enhance refinements."
    }

    fun beta3ScheduleSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "កំណែ Beta 3 (26/12/2026)៖ បន្ថែមអេក្រង់ Intro First Loading ពេលបើកកម្មវិធីដំបូង គាំទ្រ Android 17 កាមេរ៉ា Landscape និងប្រព័ន្ធចេញផ្សាយស្វ័យប្រវត្តិ។"
    } else {
        "Beta 3 milestone (Dec 26, 2026) — Intro First Loading Screen on launch, Android 17 adaptive upgrade, Landscape Camera Studio & automated release pipeline."
    }

    fun betaMilestoneTitle(milestone: com.example.model.BetaMilestone, lang: AppLanguage): String =
        if (milestone.id == "beta3") beta3ScheduleTitle(lang) else beta2ScheduleTitle(lang)

    fun betaMilestoneDateLabel(milestone: com.example.model.BetaMilestone, lang: AppLanguage): String =
        if (milestone.id == "beta3") beta3ReleaseDateLabel(lang) else beta2ReleaseDateLabel(lang)

    fun betaMilestoneSummary(milestone: com.example.model.BetaMilestone, lang: AppLanguage): String =
        if (milestone.id == "beta3") beta3ScheduleSummary(lang) else beta2ScheduleSummary(lang)

    // --- Beta 3 Intro First Loading Screen ---
    fun introBrandSubtitle(lang: AppLanguage) =
        if (isKhmer(lang)) "ស្ទូឌីយោកែរូបភាព និងកាមេរ៉ា Darkroom 3.0" else "Darkroom Photo & Camera Studio 3.0"

    fun introLoadingPresets(lang: AppLanguage) =
        if (isKhmer(lang)) "កំពុងផ្ទុក 3D LUTs និងតម្រងពណ៌..." else "Loading 3D LUTs & film presets..."

    fun introWarmingEngine(lang: AppLanguage) =
        if (isKhmer(lang)) "កំពុងរៀបចំម៉ាស៊ីន Darkroom..." else "Warming Darkroom GPU & bitmap engine..."

    fun introWorkspaceReady(lang: AppLanguage) =
        if (isKhmer(lang)) "រួចរាល់សម្រាប់ការបង្កើតស្នាដៃ" else "Studio workspace ready"

    fun introSkipButton(lang: AppLanguage) =
        if (isKhmer(lang)) "រំលង" else "Skip"

    fun introBeta3Badge(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែថ្មី Beta 3 • Intro" else "Beta 3 • Studio Intro"
}
