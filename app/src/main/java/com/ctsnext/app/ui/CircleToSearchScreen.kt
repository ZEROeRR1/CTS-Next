/*
 *
 *  * Copyright (C) 2025 CTS Next (original author)
 *  *
 *  * This program is free software: you can redistribute it and/or modify
 *  * it under the terms of the GNU General Public License as published by
 *  * the Free Software Foundation, either version 3 of the License, or
 *  * (at your option) any later version.
 *  *
 *  * This program is distributed in the hope that it will be useful,
 *  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  * GNU General Public License for more details.
 *  *
 *  * You should have received a copy of the GNU General Public License
 *  * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.ctsnext.app.ui

import android.graphics.Bitmap
import android.graphics.Rect
import com.ctsnext.app.AssistSessionService
import com.ctsnext.app.CircleToSearchAccessibilityService
import android.util.Base64
import android.view.Display
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.automirrored.filled.FormatTextdirectionRToL
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import android.view.WindowManager
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.ctsnext.app.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.webkit.WebSettingsCompat
import com.ctsnext.app.data.SearchEngine
import com.ctsnext.app.ui.components.FriendlyMessageBubble
import com.ctsnext.app.ui.components.searchWithGoogleLens
import com.ctsnext.app.utils.FriendlyMessageManager
import com.ctsnext.app.utils.ImageSearchUploader
import com.ctsnext.app.utils.ImageUtils
import com.ctsnext.app.utils.InstantOcrScanner
import com.ctsnext.app.utils.InstantOcrStore
import com.ctsnext.app.utils.OcrLanguagePreferences
import com.ctsnext.app.utils.VisualSearchMode
import com.ctsnext.app.utils.QrResult
import com.ctsnext.app.utils.QrResultWithBounds
import dev.davidv.translator.languageNameComparator
import dev.davidv.translator.localizedName
import com.ctsnext.app.utils.QrScanner
import com.ctsnext.app.utils.SmartImageDetector
import com.ctsnext.app.ui.qrResultShortLabel
import com.ctsnext.app.utils.UIPreferences
import com.ctsnext.app.ui.components.MoreAppsBottomSheet
import com.ctsnext.app.ui.components.DonateBottomSheet
import dev.davidv.translator.TranslatorApplication
import dev.davidv.translator.ui.components.ImageWordSelection
import dev.davidv.translator.ui.components.WordSelectionOverlay
import android.net.Uri
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import androidx.webkit.WebViewFeature
import androidx.webkit.UserAgentMetadata
import com.ctsnext.app.data.isDirectUpload
import kotlin.math.max
import kotlin.math.min
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import android.os.Build
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Surface

/** Lets the Circle to Search UI finish closing before the translator overlay draws. */
private const val TRANSLATE_TRIGGER_DELAY_MS = 400L

/** Lets the Circle to Search chrome hide before the translator overlay draws. */
private const val TRANSLATE_HIDE_DELAY_MS = 150L

/** Pixel / Google Circle to Search light-blue selection accent colors. */
private val PixelSelectionBlue = Color(0xFF4285F4)
private val PixelSelectionBlueLight = Color(0xFF8AB4F8)

/**
 * Fit (contain) mapping for a bitmap centered in a view — the app-side mirror of the
 * module's internal fitTransform, which the word/scan overlays use. Unit-agnostic: pass
 * view/image sizes in px (crop path) or dp (chip path) consistently for both.
 */
private class FitMapping(val scale: Float, val offsetX: Float, val offsetY: Float) {
    fun unmapX(x: Float) = (x - offsetX) / scale
    fun unmapY(y: Float) = (y - offsetY) / scale
}

private fun fitMapping(viewW: Float, viewH: Float, imageW: Float, imageH: Float): FitMapping {
    val scale = min(viewW / imageW, viewH / imageH)
    return FitMapping(scale, (viewW - imageW * scale) / 2f, (viewH - imageH * scale) / 2f)
}

/**
 * Maps a screen-space rect into bitmap space for the ContentScale.Fit display, clamping to
 * the bitmap. For screen captures (bitmap size == view size) this is the identity.
 */
private fun fitCrop(
    rect: android.graphics.Rect,
    t: FitMapping,
    imageW: Int,
    imageH: Int,
): android.graphics.Rect =
    android.graphics.Rect(
        t.unmapX(rect.left.toFloat()).toInt().coerceIn(0, imageW),
        t.unmapY(rect.top.toFloat()).toInt().coerceIn(0, imageH),
        t.unmapX(rect.right.toFloat()).toInt().coerceIn(0, imageW),
        t.unmapY(rect.bottom.toFloat()).toInt().coerceIn(0, imageH),
    )

/**
 * The device's physical screen corner radii in px: upper-left, upper-right,
 * lower-right, lower-left. `Display.getRoundedCorner` (Android 12+) reports the
 * real bezel radius per corner and returns null where the screen is rectangular;
 * older OEM builds usually expose the physical radius as an `android` framework
 * dimen. Every unresolved path yields 0, so the overlay border follows the true
 * screen shape on any device.
 */
private fun deviceCornerRadiiPx(context: android.content.Context): FloatArray {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val display = context.display
            ?: (context as? android.app.Activity)?.windowManager?.let {
                @Suppress("DEPRECATION")
                it.defaultDisplay
            }
        if (display != null) {
            fun radiusAt(position: Int): Float =
                display.getRoundedCorner(position)?.radius?.toFloat() ?: 0f
            return floatArrayOf(
                radiusAt(android.view.RoundedCorner.POSITION_TOP_LEFT),
                radiusAt(android.view.RoundedCorner.POSITION_TOP_RIGHT),
                radiusAt(android.view.RoundedCorner.POSITION_BOTTOM_RIGHT),
                radiusAt(android.view.RoundedCorner.POSITION_BOTTOM_LEFT),
            )
        }
    }
    val id = context.resources.getIdentifier("rounded_corner_radius", "dimen", "android")
    val r = if (id != 0) context.resources.getDimension(id) else 0f
    return floatArrayOf(r, r, r, r)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun CircleToSearchScreen(
    capturedScreenshot: Bitmap?,
    onClose: () -> Unit,
    searchModeOverride: Boolean? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Border shape follows the physical screen corners (rounded bezel vs.
    // rectangular) so the overlay outline matches the device on any screen ratio.
    val density = LocalDensity.current
    val deviceCornerShape = remember(density, context) {
        val radii = deviceCornerRadiiPx(context)
        with(density) {
            RoundedCornerShape(
                topStart = radii[0].toDp(),
                topEnd = radii[1].toDp(),
                bottomEnd = radii[2].toDp(),
                bottomStart = radii[3].toDp(),
            )
        }
    }

    // Upload flow: the user can swap the canvas for a gallery image and run Circle to
    // Search on it. Keyed on the capture param so a fresh capture supersedes a pick.
    var uploadedImage by remember(capturedScreenshot) { mutableStateOf<Bitmap?>(null) }
    val screenshot = uploadedImage ?: capturedScreenshot

    // Pixel size of the canvas layer — the image-fit mapping (crop-to-search, chips) needs it.
    var canvasSizePx by remember { mutableStateOf(IntSize.Zero) }

    val pickImageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            // Decode at original proportions (EXIF-rotated, only sampled past a 12 MP budget).
            // The display fits the bitmap to the screen, so nothing is cropped or stretched.
            val maxPixels = 12 * 1000 * 1000
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                val picked = ImageUtils.loadImageUri(context, uri, maxPixels)
                if (picked != null) {
                    uploadedImage = picked
                } else {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        android.widget.Toast.makeText(
                            context,
                            context.getString(R.string.toast_image_load_failed),
                            android.widget.Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
            }
        }
    }
    
    // Initialize preferences
    val uiPreferences = remember { UIPreferences(context) }
    
    // Reactive search method state — observed via flow so it is always in sync
    // with whatever set it (home screen, settings sheet, or accessibility actions).
    // Reading from the flow avoids the SharedPreferences in-memory cache lag
    // that occurs when a write comes from a different activity instance.
    val isGoogleLensOnly by uiPreferences.observeUseGoogleLensOnly()
        .collectAsState(initial = uiPreferences.isUseGoogleLensOnly())
    val visualSearchMode by uiPreferences.observeVisualSearchMode()
        .collectAsState(initial = uiPreferences.getVisualSearchMode())
    
    // Effective state: use override if provided by trigger, else use global preference
    val effectiveLensOnly = searchModeOverride ?: isGoogleLensOnly
    
    
    // New Sheet States
    var showMoreAppsSheet by remember { mutableStateOf(false) }
    var showMoreToolsMenu by remember { mutableStateOf(false) }
    var showDonateSheet by remember { mutableStateOf(false) }

    // Material You logic for colors
    val isDark = isSystemInDarkTheme()
    val dynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = when {
        dynamicColor && isDark -> dynamicDarkColorScheme(context)
        dynamicColor && !isDark -> dynamicLightColorScheme(context)
        else -> MaterialTheme.colorScheme // Fallback standard
    }
    //Colors for dark theme
    val barBgColor = if (isDark) Color(0xFF0D0D0D) else colorScheme.surface
    val bubbleColor = if (isDark) Color(0xFF1F1F1F) else colorScheme.secondaryContainer.copy(alpha = 0.9f)
    val contentColor = if (isDark) Color.White else colorScheme.onSecondaryContainer

    // Publish the exact CTS bottom-bar colors so the translate toolbar matches them
    // pixel-for-pixel (the overlay can't read the Compose theme directly).
    androidx.compose.runtime.SideEffect {
        dev.davidv.translator.overlayChrome.OverlayChromeFactory.appBarContainerColor =
            colorScheme.surfaceContainerLow.toArgb()
        dev.davidv.translator.overlayChrome.OverlayChromeFactory.appPillColor =
            colorScheme.surfaceContainerLowest.toArgb()
    }

    //Haptic feedback
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current

    //Slide-in animation
    var isUIVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        isUIVisible = true // Déclenche l'animation à l'ouverture
    }

    // Smooth Google CTS-style sink-to-bottom exit animation
    var isClosing by remember { mutableStateOf(false) }
    val exitProgress = remember { androidx.compose.animation.core.Animatable(0f) }
    val triggerSmoothClose: () -> Unit = {
        if (!isClosing) {
            isClosing = true
            isUIVisible = false
            scope.launch {
                exitProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 240,
                        easing = androidx.compose.animation.core.CubicBezierEasing(0.2f, 0f, 0f, 1f)
                    )
                )
                onClose()
            }
        }
    }

    // Search Engines Order Logic
    val preferredOrder = remember(uiPreferences.getSearchEngineOrder()) {
        val allEngines = SearchEngine.values()
        val orderString = uiPreferences.getSearchEngineOrder()
        if (orderString == null) allEngines
        else {
            val preferredNames = orderString.split(",")
            val ordered = mutableListOf<SearchEngine>()
            preferredNames.forEach { name ->
                allEngines.find { it.name == name }?.let { ordered.add(it) }
            }
            allEngines.forEach { if (!ordered.contains(it)) ordered.add(it) }
            ordered
        }
    }
    val searchEngines = preferredOrder
    var isTextSearchMode by remember { mutableStateOf(false) }
    // Support Settings Sheet
    var showSettingsScreen by remember { mutableStateOf(false) }

    val customEngineName = remember(showSettingsScreen) { uiPreferences.getCustomTextEngineName() }
    val customEngineUrl = remember(showSettingsScreen) { uiPreferences.getCustomTextEngineUrl() }
    val enabledTextEngines = remember(showSettingsScreen) {
        val ids = uiPreferences.getEnabledTextEngineIds()
        val list = SearchEngine.textEngines().filter { it.id in ids }.toMutableList()
        if (uiPreferences.isCustomTextEngineEnabled() && uiPreferences.getCustomTextEngineUrl().isNotBlank()) {
            list.add(SearchEngine.Custom)
        }
        if (list.isEmpty()) list.add(SearchEngine.Google)
        list.toList()
    }
    val activeEngines = remember(searchEngines, enabledTextEngines, isTextSearchMode) {
        if (isTextSearchMode) enabledTextEngines else searchEngines
    }

    // OCR Language Picker Dialog
    var showOcrLangDialog by remember { mutableStateOf(false) }
    var ocrCheckedLanguages by remember { mutableStateOf(OcrLanguagePreferences.getChecked(context)) }
    var ocrScanGeneration by remember { mutableStateOf(0) }

    // Friendly Message State
    var friendlyMessage by remember { mutableStateOf("") }
    var isMessageVisible by remember { mutableStateOf(false) }
    
    // Resizing state
    var isResizing by remember { mutableStateOf(false) }
    var activeHandle by remember { mutableStateOf<String?>(null) } // "tl", "tr", "bl", "br"
    
    // QR Scanner state
    var showQrSheet by remember { mutableStateOf(false) }
    var qrScanBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var detectedQrCodes by remember { mutableStateOf<List<QrResultWithBounds>>(emptyList()) }
    var selectedQrResult by remember { mutableStateOf<QrResultWithBounds?>(null) }
    
    // Phase 44: Smart Entity Extractor
    var isEntityExtractMode by remember { mutableStateOf(false) }
    var detectedEntities by remember { mutableStateOf<List<SmartEntity>>(emptyList()) }
    var isExtractingEntities by remember { mutableStateOf(false) }
    // Bumped whenever the canvas image changes so an in-flight SmartScan can't deliver
    // entities extracted for the previous image.
    var entityScanGeneration by remember { mutableStateOf(0) }
    
    LaunchedEffect(Unit) {
        if (uiPreferences.isShowFriendlyMessages()) {
            val manager = FriendlyMessageManager(context)
            friendlyMessage = manager.getNextMessage()
            delay(500) // Small delay for smooth entrance
            isMessageVisible = true
            delay(4000) // Show for 4 seconds
            isMessageVisible = false
        }
    }

    // Search State
    var selectedEngine by remember(searchEngines) { mutableStateOf<SearchEngine>(searchEngines.first()) }
    var searchUrl by remember { mutableStateOf<String?>(null) }
    var encodedUploadImage by remember { mutableStateOf<com.ctsnext.app.utils.EncodedImage?>(null) }
    val aiAutopostPending = remember { mutableMapOf<SearchEngine, Pair<com.ctsnext.app.utils.EncodedImage, String>>() }
    var isDarkMode by remember { mutableStateOf(uiPreferences.isDarkMode()) }
    var pageBackgroundColor by remember(isDarkMode) { mutableStateOf(if (isDarkMode) Color(0xFF161616) else Color.White) }
    var refreshingEngine by remember { mutableStateOf<SearchEngine?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val loadedEngines = remember { mutableStateMapOf<SearchEngine, Boolean>() }
    
    // Desktop Mode - Per Tab
    // We use a set to track which engines are in desktop mode
    val initialDesktopMode = uiPreferences.isDesktopMode() // Global default
    var desktopModeEngines by remember { mutableStateOf<Set<SearchEngine>>(if(initialDesktopMode) searchEngines.toSet() else emptySet()) }
    
    
    // Back gesture handler for QR sheet
    // We use a high-priority check or ensure it's at the very top of the hierarchy
    BackHandler(enabled = showQrSheet) {
        showQrSheet = false
        selectedQrResult = null
    }

    // Track initialized engines for Smart Loading
    val initializedEngines = remember { mutableStateListOf<SearchEngine>() }

    // Keep the tab strip background equal to the webpage's own background so
    // the sheet never shows a Material color that clashes with the page.
    fun samplePageBackgroundColor(view: WebView?) {
        if (view == null) return
        if (isDarkMode) {
            pageBackgroundColor = Color(0xFF161616)
            return
        }
        val js = "(function(){var b=getComputedStyle(document.body).backgroundColor;" +
            "if(b==='rgba(0, 0, 0, 0)'||b==='transparent'){b=getComputedStyle(document.documentElement).backgroundColor;}" +
            "return b;})()"
        val parse: (String) -> Unit = { raw ->
            val m = Regex("""rgba?\(\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)(?:\s*,\s*([\d.]+))?\s*\)""").find(raw.trim('"'))
            if (m != null) {
                val a = m.groupValues[4].toFloatOrNull() ?: 1f
                if (a > 0f) {
                    pageBackgroundColor = Color(
                        red = m.groupValues[1].toInt() / 255f,
                        green = m.groupValues[2].toInt() / 255f,
                        blue = m.groupValues[3].toInt() / 255f
                    )
                }
            }
        }
        try {
            view.evaluateJavascript(js) { raw -> parse(raw ?: "") }
            view.postDelayed({
                try { view.evaluateJavascript(js) { raw -> parse(raw ?: "") } } catch (_: Exception) {}
            }, 800L)
        } catch (_: Exception) {}
    }
    
    // Save global preference if user toggles it for the MAIN engine (Google) - Optional choice, 
    // or we just keep it per session. Let's keep it simple: no auto-save of per-tab state to verify complex persistence yet.
    // simpler: If user toggles, we just update the state.
    
    // Helper to check desktop mode
    fun isDesktop(engine: SearchEngine) = desktopModeEngines.contains(engine)
    
    // Removed auto-save of isDesktopMode for now as it is complex with per-tab
    // We could save "If ALL are desktop" or just the active one? 
    // User requested "depending on opened tab", so per-session state is safer.
    
    LaunchedEffect(isDarkMode) {
        uiPreferences.setDarkMode(isDarkMode)
    }
    

    // Cache for preloaded URLs to avoid re-uploading/re-generating
    val preloadedUrls = remember { mutableMapOf<SearchEngine, String>() }
    
    // WebView Cache
    val webViews = remember { mutableMapOf<SearchEngine, WebView>() }

    // Clears the pull-to-refresh spinner once the refreshed tab finishes loading.
    fun clearRefreshIfDone(view: WebView?) {
        val re = refreshingEngine
        if (view != null && re != null && view === webViews[re]) refreshingEngine = null
    }
    
    // Update User Agent dynamically when desktop mode changes for a specific engine
    // This is now handled in the AndroidView update block or individual engine effects
    // BUT we need to force reload if the state changes.
    LaunchedEffect(desktopModeEngines) {
        webViews.forEach { (engine, wv) ->
             val isDesktop = desktopModeEngines.contains(engine)
             val newUserAgent = if (isDesktop) {
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
            } else {
                "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
            }

            if (wv.settings.userAgentString != newUserAgent) {
                wv.settings.userAgentString = newUserAgent
                wv.reload()
                android.util.Log.d("CircleToSearch", "Desktop mode changed for $engine - Reloaded")
            }
        }
    }
    
    // Update WebViews when dark mode changes
    LaunchedEffect(isDarkMode) {
        webViews.values.forEach { wv ->
            try {
                wv.setBackgroundColor(if (isDarkMode) android.graphics.Color.parseColor("#121212") else android.graphics.Color.WHITE)
                if (androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.ALGORITHMIC_DARKENING)) {
                    androidx.webkit.WebSettingsCompat.setAlgorithmicDarkeningAllowed(wv.settings, isDarkMode)
                }
                if (androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.FORCE_DARK)) {
                    @Suppress("DEPRECATION")
                    androidx.webkit.WebSettingsCompat.setForceDark(
                        wv.settings,
                        if (isDarkMode) androidx.webkit.WebSettingsCompat.FORCE_DARK_ON else androidx.webkit.WebSettingsCompat.FORCE_DARK_OFF
                    )
                }
                wv.reload()
                android.util.Log.d("CircleToSearch", "Dark mode changed to: $isDarkMode - Reloaded WebViews")
            } catch (e: Exception) {
                android.util.Log.e("CircleToSearch", "Error updating dark mode", e)
            }
        }
    }
    
    // Bottom Sheet State
    val scaffoldState = androidx.compose.material3.rememberBottomSheetScaffoldState(
        bottomSheetState = androidx.compose.material3.rememberStandardBottomSheetState(
            initialValue = androidx.compose.material3.SheetValue.Hidden,
            skipHiddenState = false
        )
    )

    // Drawing State
    val currentPathPoints = remember { mutableStateListOf<Offset>() }
    
    // Selection State
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isSearching by remember { mutableStateOf(false) }
    var selectionRect by remember { mutableStateOf<Rect?>(null) }
    val selectionAnim = remember { androidx.compose.animation.core.Animatable(0f) }

    // Translator overlay mode: Circle to Search chrome hidden, the frozen screenshot
    // stays visible as the backdrop under the module's scan/result overlays.
    var isTranslatorMode by remember { mutableStateOf(false) }

    // Instant OCR over the screenshot: recognized source words — tap a word to select and copy.
    var instantWords by remember(screenshot) { mutableStateOf<ImageWordSelection?>(null) }
    var pendingWordTap by remember(screenshot) { mutableStateOf<Offset?>(null) }
    var pendingWordSelectRegion by remember(screenshot) { mutableStateOf<android.graphics.Rect?>(null) }
    // A word selection in the instant-OCR overlay hides the bottom bar; tapping outside the
    // text clears the selection and the bar comes back.
    var wordSelected by remember { mutableStateOf(false) }
    // Bumped to force the word overlay to drop its selection — text selection and a drawn
    // circle are mutually exclusive, so completing a circle clears any active selection.
    var wordSelectionClearSignal by remember { mutableStateOf(0) }
    val appPrefs = remember(context) {
        context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
    }
    var smartImageButtonEnabled by remember {
        mutableStateOf(appPrefs.getBoolean("smart_image_tap_crop_enabled", true))
    }
    androidx.compose.runtime.DisposableEffect(appPrefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
            if (key == "smart_image_tap_crop_enabled") {
                smartImageButtonEnabled = prefs.getBoolean("smart_image_tap_crop_enabled", true)
            }
        }
        appPrefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { appPrefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    var isSmartImagePickMode by remember(screenshot) { mutableStateOf(false) }
    var isPickDragActive by remember(screenshot) { mutableStateOf(false) }
    var smartImageTapJob by remember(screenshot) { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    LaunchedEffect(smartImageButtonEnabled) {
        if (!smartImageButtonEnabled) {
            isSmartImagePickMode = false
            smartImageTapJob?.cancel()
        }
    }

    // Circle-draw gesture handlers, shared by the drag-detector wrapper above the drawing
    // layer (see "Circle-draw gestures" below). Plain drags draw; handle grabs and taps are
    // claimed by the word overlay (child, seen first) so text selection keeps priority.
    fun beginCircleDrag(offset: Offset) {
        val rect = selectionRect
        if (rect != null && selectionAnim.value == 1f) {
            val handleSize = 64f // px for hit testing
            val tl = Offset(rect.left.toFloat(), rect.top.toFloat())
            val tr = Offset(rect.right.toFloat(), rect.top.toFloat())
            val bl = Offset(rect.left.toFloat(), rect.bottom.toFloat())
            val br = Offset(rect.right.toFloat(), rect.bottom.toFloat())

            when {
                (offset - tl).getDistance() < handleSize -> { isResizing = true; activeHandle = "tl" }
                (offset - tr).getDistance() < handleSize -> { isResizing = true; activeHandle = "tr" }
                (offset - bl).getDistance() < handleSize -> { isResizing = true; activeHandle = "bl" }
                (offset - br).getDistance() < handleSize -> { isResizing = true; activeHandle = "br" }
                else -> { isResizing = false; activeHandle = null }
            }

            if (isResizing) return
        }

        // Clear previous state if starting new draw
        smartImageTapJob?.cancel()
        isSmartImagePickMode = false
        isTextSearchMode = false
        pendingWordTap = null
        currentPathPoints.clear()
        currentPathPoints.add(offset)
        selectionRect = null
        scope.launch { selectionAnim.snapTo(0f) }
        // Text selection and drawing are exclusive from the first moment of the gesture:
        // drop any active selection as soon as the user starts drawing, not when the
        // circle completes.
        if (wordSelected) wordSelectionClearSignal++
    }

    fun moveCircleDrag(change: PointerInputChange) {
        if (isResizing && activeHandle != null) {
            val rect = selectionRect ?: return
            val pos = change.position
            val newRect = android.graphics.Rect(rect)
            when (activeHandle) {
                "tl" -> { newRect.left = pos.x.toInt(); newRect.top = pos.y.toInt() }
                "tr" -> { newRect.right = pos.x.toInt(); newRect.top = pos.y.toInt() }
                "bl" -> { newRect.left = pos.x.toInt(); newRect.bottom = pos.y.toInt() }
                "br" -> { newRect.right = pos.x.toInt(); newRect.bottom = pos.y.toInt() }
            }
            // Basic validation (min size)
            if (newRect.width() > 20 && newRect.height() > 20) {
                selectionRect = newRect
            }
        } else {
            currentPathPoints.add(change.position)
        }
    }

    fun endCircleDrag() {
        val bmp = screenshot
        val defaultW = context.resources.displayMetrics.widthPixels
        val defaultH = context.resources.displayMetrics.heightPixels
        val viewW = bmp?.let { if (canvasSizePx.width > 0) canvasSizePx.width else it.width } ?: defaultW
        val viewH = bmp?.let { if (canvasSizePx.height > 0) canvasSizePx.height else it.height } ?: defaultH
        if (isResizing) {
            isResizing = false
            activeHandle = null
            // Update cropped bitmap after resize. selectionRect is screen-space; map it into
            // image space first (the Fit display may letterbox/scale the bitmap).
            if (bmp != null && selectionRect != null) {
                val t = fitMapping(viewW.toFloat(), viewH.toFloat(), bmp.width.toFloat(), bmp.height.toFloat())
                selectedBitmap = ImageUtils.cropBitmap(bmp, fitCrop(selectionRect!!, t, bmp.width, bmp.height))
            }
        } else if (currentPathPoints.isNotEmpty()) {
            var minX = Float.MAX_VALUE
            var minY = Float.MAX_VALUE
            var maxX = Float.MIN_VALUE
            var maxY = Float.MIN_VALUE
            currentPathPoints.forEach { p ->
                minX = kotlin.math.min(minX, p.x)
                minY = kotlin.math.min(minY, p.y)
                maxX = kotlin.math.max(maxX, p.x)
                maxY = kotlin.math.max(maxY, p.y)
            }

            val border = 20
            val rect = android.graphics.Rect(
                (minX - border).toInt().coerceAtLeast(0),
                (minY - border).toInt().coerceAtLeast(0),
                (maxX + border).toInt().coerceAtMost(viewW),
                (maxY + border).toInt().coerceAtMost(viewH)
            )

            currentPathPoints.clear() // Clear path points so strokes never linger

            // Degenerate strokes (flat line or long-press drift) select intersecting words instead of cropping
            val rawW = maxX - minX
            val rawH = maxY - minY
            val minDim = with(density) { 16.dp.toPx() }
            val degenerate = bmp != null && instantWords != null && (rawH < minDim || rawW < minDim)
            if (degenerate) {
                val t = fitMapping(viewW.toFloat(), viewH.toFloat(), bmp!!.width.toFloat(), bmp.height.toFloat())
                val pad = with(density) { 8.dp.toPx() }
                pendingWordSelectRegion = android.graphics.Rect(
                    t.unmapX(minX - pad).toInt().coerceIn(0, bmp.width),
                    t.unmapY(minY - pad).toInt().coerceIn(0, bmp.height),
                    t.unmapX(maxX + pad).toInt().coerceIn(0, bmp.width),
                    t.unmapY(maxY + pad).toInt().coerceIn(0, bmp.height),
                )
            } else if (rect.width() > 10 && rect.height() > 10) {
                if (bmp != null) {
                    selectionRect = rect
                    val t = fitMapping(viewW.toFloat(), viewH.toFloat(), bmp.width.toFloat(), bmp.height.toFloat())
                    selectedBitmap = ImageUtils.cropBitmap(bmp, fitCrop(rect, t, bmp.width, bmp.height))
                    scope.launch {
                        selectionAnim.animateTo(1f, tween(180))
                        if (visualSearchMode == VisualSearchMode.INSTANT) {
                            isSearching = true
                        }
                    }
                } else {
                    android.widget.Toast.makeText(
                        context,
                        context.getString(R.string.toast_accessibility_permission_needed),
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                    triggerSmoothClose()
                }
            }
        }
    }

    fun handleSmartImagePickTap(offset: Offset) {
        val bmp = screenshot ?: return
        val defaultW = context.resources.displayMetrics.widthPixels
        val defaultH = context.resources.displayMetrics.heightPixels
        val viewW = if (canvasSizePx.width > 0) canvasSizePx.width else bmp.width.takeIf { it > 0 } ?: defaultW
        val viewH = if (canvasSizePx.height > 0) canvasSizePx.height else bmp.height.takeIf { it > 0 } ?: defaultH
        val t = fitMapping(viewW.toFloat(), viewH.toFloat(), bmp.width.toFloat(), bmp.height.toFloat())
        val bmpX = t.unmapX(offset.x)
        val bmpY = t.unmapY(offset.y)
        if (bmpX < 0f || bmpX >= bmp.width || bmpY < 0f || bmpY >= bmp.height) return

        smartImageTapJob?.cancel()
        smartImageTapJob = scope.launch {
            val detected = withContext(Dispatchers.Default) {
                SmartImageDetector.detectImageAt(bmp, bmpX, bmpY)
            }
            if (detected != null) {
                val screenRect = android.graphics.Rect(
                    (t.offsetX + detected.left * t.scale).toInt().coerceIn(0, viewW),
                    (t.offsetY + detected.top * t.scale).toInt().coerceIn(0, viewH),
                    (t.offsetX + detected.right * t.scale).toInt().coerceIn(0, viewW),
                    (t.offsetY + detected.bottom * t.scale).toInt().coerceIn(0, viewH),
                )
                // Keep isSmartImagePickMode sticky for the session until manually toggled off, Back, or new drag.
                pendingWordTap = null
                isTextSearchMode = false
                if (wordSelected) wordSelectionClearSignal++
                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                selectionRect = screenRect
                selectedBitmap = ImageUtils.cropBitmap(bmp, detected)
                selectionAnim.snapTo(0f)
                selectionAnim.animateTo(1f, tween(180))
                if (visualSearchMode == VisualSearchMode.INSTANT) {
                    isSearching = true
                }
            } else {
                android.widget.Toast.makeText(
                    context,
                    "No image detected there — tap inside a photo",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun activateSmartImagePickAndCrop(offset: Offset) {
        if (!smartImageButtonEnabled || screenshot == null || isTranslatorMode || isEntityExtractMode) return
        isSmartImagePickMode = true
        pendingWordTap = null
        isTextSearchMode = false
        currentPathPoints.clear()
        if (wordSelected) wordSelectionClearSignal++
        handleSmartImagePickTap(offset)
    }

    // Lifecycle reset: When screenshot changes, reset selection and modes
    LaunchedEffect(screenshot) {
        smartImageTapJob?.cancel()
        isSmartImagePickMode = false
        if (screenshot != null) {
            selectionRect = null
            selectedBitmap = null
            isSearching = false
            isTextSearchMode = false
            pendingWordSelectRegion = null
            currentPathPoints.clear()
            selectionAnim.snapTo(0f)
            // The canvas image changed: drop entities extracted for the previous image and
            // invalidate any extraction still in flight.
            detectedEntities = emptyList()
            isExtractingEntities = false
            entityScanGeneration = entityScanGeneration + 1
            if (isTranslatorMode) {
                val a11y = CircleToSearchAccessibilityService.instance
                if (a11y != null) a11y.closeTranslateOverlay()
                else com.ctsnext.app.AssistantTranslateOverlay.close()
            }
        }
    }
    
    
    // searchEngines moved to top
    // val searchEngines = SearchEngine.values()

    // Gradient Animation
    val alphaAnim by animateFloatAsState(
        targetValue = if (screenshot != null) 1f else 0f,
        animationSpec = tween(200), label = "alpha"
    )

    // Auto-scan entire screenshot for QR codes when it arrives
    LaunchedEffect(screenshot) {
        android.util.Log.d("CircleToSearch", "Auto-scan Effect: screenshot=${screenshot != null}")
        if (screenshot != null) {
            delay(200)
            val found = withContext(Dispatchers.Default) {
                android.util.Log.d("CircleToSearch", "Auto-scan starting...")
                val res = QrScanner.scanBitmapAll(screenshot!!)
                android.util.Log.d("CircleToSearch", "Auto-scan finished: found ${res.size} codes")
                res
            }
            detectedQrCodes = found
        } else {
            detectedQrCodes = emptyList()
        }
    }

    // Instant OCR: adopt capture-time pre-scan if available, or run inline on fallback.
    // Re-runs when [ocrScanGeneration] bumps after the user changes OCR languages.
    LaunchedEffect(screenshot, ocrScanGeneration) {
        instantWords = null
        wordSelected = false
        val bmp = screenshot ?: return@LaunchedEffect
        val preScan = InstantOcrStore.stateFor(bmp)
        if (preScan == null) {
            instantWords = InstantOcrScanner.scan(context, bmp) {}?.words
        } else {
            while (!preScan.done) {
                delay(16)
            }
            instantWords = preScan.words
        }
    }

    // The word overlay unmounts in these modes (dropping its selection) - drop ours too so
    // the bottom bar doesn't stay hidden after leaving them.
    LaunchedEffect(isEntityExtractMode, isTranslatorMode) {
        if (isEntityExtractMode || isTranslatorMode) {
            wordSelected = false
            isSmartImagePickMode = false
            smartImageTapJob?.cancel()
        }
    }

    fun copyWebText(text: String) {
        val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager ?: return
        cm.setPrimaryClip(android.content.ClipData.newPlainText("url", text))
    }

    fun openUrlExternally(url: String) {
        runCatching {
            context.startActivity(
                android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(url))
                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
        triggerSmoothClose()
    }

    fun shareWebUrl(url: String) {
        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(android.content.Intent.EXTRA_TEXT, url)
        }
        runCatching {
            context.startActivity(
                android.content.Intent.createChooser(intent, null)
                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }

    fun downloadWebImage(url: String, userAgent: String) {
        val name = url.substringAfterLast('/').substringBefore('?')
            .ifBlank { "image.jpg" }
            .let { if ('.' in it) it else "$it.jpg" }
        val request = android.app.DownloadManager.Request(Uri.parse(url))
            .setTitle(name)
            .setDescription("Circle to Search")
            .setNotificationVisibility(
                android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED,
            )
            .setDestinationInExternalPublicDir(
                android.os.Environment.DIRECTORY_PICTURES,
                "CircleToSearch/$name",
            )
        android.webkit.CookieManager.getInstance().getCookie(url)?.let { request.addRequestHeader("Cookie", it) }
        request.addRequestHeader("User-Agent", userAgent)
        (context.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as? android.app.DownloadManager)
            ?.enqueue(request)
        android.widget.Toast.makeText(
            context,
            context.getString(R.string.web_menu_image_saved),
            android.widget.Toast.LENGTH_SHORT,
        ).show()
    }

    fun showWebViewMenu(
        anchor: android.view.View,
        touchX: Int,
        touchY: Int,
        actions: List<Pair<String, () -> Unit>>,
    ) {
        val popup = android.widget.ListPopupWindow(context)
        popup.anchorView = anchor
        popup.verticalOffset = touchY
        val longest = actions.maxOfOrNull { it.first } ?: ""
        val item = android.view.LayoutInflater.from(context)
            .inflate(android.R.layout.simple_list_item_1, null)
        (item as? android.widget.TextView)?.text = longest
        item.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED),
            android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED),
        )
        val densityPx = context.resources.displayMetrics.density
        val width = item.measuredWidth + (item.measuredWidth * 0.5f).toInt() + (48 * densityPx).toInt()
        popup.setContentWidth(width)
        popup.horizontalOffset =
            (touchX + width)
                .coerceAtMost(context.resources.displayMetrics.widthPixels - width - 8)
                .coerceAtLeast(0)
        popup.setAdapter(
            android.widget.ArrayAdapter(
                context,
                android.R.layout.simple_list_item_1,
                actions.map { it.first },
            )
        )
        popup.setOnItemClickListener { _, _, position, _ ->
            popup.dismiss()
            actions[position].second()
        }
        runCatching { popup.show() }
    }

    fun maybeInjectAiAutopost(webView: WebView, engine: SearchEngine) {
        val pending = aiAutopostPending[engine] ?: return
        val script = com.ctsnext.app.utils.AiChatUploader.autopostScript(
            engine = engine,
            image = pending.first,
            prompt = pending.second,
        )
        if (script.isNotEmpty()) {
            webView.evaluateJavascript(script, null)
        }
    }

    // Helper to create and configure WebView
    fun createWebView(ctx: android.content.Context, engine: SearchEngine): WebView {
        return WebView(ctx).apply {
            if (engine.aiChatUrl != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
            }
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            
            // Caching & Performance - must be set on WebView directly
            setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
            setBackgroundColor(if (isDarkMode) android.graphics.Color.parseColor("#121212") else android.graphics.Color.WHITE)
            if (androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.ALGORITHMIC_DARKENING)) {
                androidx.webkit.WebSettingsCompat.setAlgorithmicDarkeningAllowed(settings, isDarkMode)
            }
            if (androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.FORCE_DARK)) {
                @Suppress("DEPRECATION")
                androidx.webkit.WebSettingsCompat.setForceDark(
                    settings,
                    if (isDarkMode) androidx.webkit.WebSettingsCompat.FORCE_DARK_ON else androidx.webkit.WebSettingsCompat.FORCE_DARK_OFF
                )
            }
            if (androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.FORCE_DARK_STRATEGY)) {
                @Suppress("DEPRECATION")
                androidx.webkit.WebSettingsCompat.setForceDarkStrategy(
                    settings,
                    androidx.webkit.WebSettingsCompat.DARK_STRATEGY_PREFER_WEB_THEME_OVER_USER_AGENT_DARKENING
                )
            }
            
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                allowFileAccess = true
                allowContentAccess = true
                allowFileAccessFromFileURLs = true
                allowUniversalAccessFromFileURLs = true
                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                
                // Performance & UI
                setRenderPriority(WebSettings.RenderPriority.HIGH)
                
                // Caching for Speed
                cacheMode = WebSettings.LOAD_DEFAULT // Was LOAD_CACHE_ELSE_NETWORK - caused refresh issues
                
                // Zoom support
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
                
                useWideViewPort = true
                loadWithOverviewMode = true
                
                userAgentString = if (isDesktop(engine)) {
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                } else {
                    "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
                }

                // Dark Mode - Use CSS injection for universal compatibility
                // Algorithmic darkening alone doesn't work on many websites
                android.util.Log.d("CircleToSearch", "Dark mode enabled: $isDarkMode")
            }

            // UI Tweaks
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false

            // Enable Third-Party Cookies and set dark mode preferences
            val cookieManager = android.webkit.CookieManager.getInstance()
            cookieManager.setAcceptCookie(true)
            cookieManager.setAcceptThirdPartyCookies(this, true)
            if (isDarkMode) {
                cookieManager.setCookie("https://www.google.com", "PREF=f6=400; domain=.google.com; path=/")
                cookieManager.setCookie("https://lens.google.com", "PREF=f6=400; domain=.google.com; path=/")
            } else {
                cookieManager.setCookie("https://www.google.com", "PREF=f6=0; domain=.google.com; path=/")
                cookieManager.setCookie("https://lens.google.com", "PREF=f6=0; domain=.google.com; path=/")
            }
            cookieManager.flush()

            // Instrument fetch/XHR so the Lens results RPC (and its status) is
            // visible even when it fails silently. Injected at page start AND
            // finish (start can race the document commit); per-document guard.
            fun installNetDiag(view: WebView) {
                val netJs = """
                    (function() {
                        if (window.__netDiag) return 'already';
                        window.__netDiag = 1;
                        try {
                            var of = window.fetch;
                            window.fetch = function(u, init) {
                                var m = (init && init.method) || 'GET';
                                var url = (typeof u === 'string') ? u : ((u && u.url) || '');
                                if ($isDarkMode && typeof u === 'string' && u.indexOf('cs=0') >= 0) {
                                    arguments[0] = u.replace('cs=0', 'cs=1');
                                    url = arguments[0];
                                }
                                console.warn('NET fetch ' + m + ' ' + url.slice(0, 200));
                                return of.apply(this, arguments).then(function(r) {
                                    console.warn('NET fetchdone ' + r.status + ' ' + m + ' ' + url.slice(0, 200));
                                    if (/Validate|qfmetadata|sgasync|httpservice|batchexecute|folsrch|bgasy|\/search\?/.test(url)) {
                                        try {
                                            console.warn('NETBODY_CLONE ' + url.split('?')[0].slice(-70));
                                            r.clone().text().then(function(t) {
                                                var i = t.search(/not associated with your account|No image at the URL|Image not found|Something went wrong/);
                                                if (i >= 0) {
                                                    console.warn('NETBODY_HIT @' + i + '/' + t.length + ' >> ' + t.slice(Math.max(0, i - 150), i + 250));
                                                } else {
                                                    console.warn('NETBODY ' + url.split('?')[0].slice(-70) + ' len=' + t.length + ' head=' + t.slice(0, 200));
                                                }
                                            }).catch(function(e) { console.warn('NETBODY_ERR ' + e); });
                                        } catch (e) { console.warn('NETBODY_ERR ' + e); }
                                    }
                                    return r;
                                }, function(e) {
                                    console.warn('NET fetcherr ' + m + ' ' + url.slice(0, 200) + ' ' + e);
                                    throw e;
                                });
                            };
                            var ox = XMLHttpRequest.prototype.open;
                            var os = XMLHttpRequest.prototype.send;
                            XMLHttpRequest.prototype.open = function(m, u) {
                                if ($isDarkMode && typeof u === 'string' && u.indexOf('cs=0') >= 0) {
                                    arguments[1] = u.replace('cs=0', 'cs=1');
                                    u = arguments[1];
                                }
                                this.__dm = m; this.__du = u; return ox.apply(this, arguments);
                            };
                            XMLHttpRequest.prototype.send = function() {
                                var s = this, m = this.__dm, u = this.__du;
                                console.warn('NET xhr ' + m + ' ' + String(u).slice(0, 200));
                                s.addEventListener('loadend', function() {
                                    console.warn('NET xhrdone ' + s.status + ' ' + m + ' ' + String(u).slice(0, 200));
                                    try {
                                        if (/Validate|qfmetadata|sgasync|httpservice|batchexecute|folsrch|bgasy/.test(String(u)) && s.responseText) {
                                            console.warn('NETBODY_XHR ' + String(u).split('?')[0].slice(-70) + ' >> ' + String(s.responseText).slice(0, 400));
                                        }
                                    } catch (e) {}
                                });
                                return os.apply(this, arguments);
                            };
                            return 'installed';
                        } catch (e) { return 'NETDIAG_ERR ' + e; }
                    })()
                """.trimIndent()
                view.evaluateJavascript(netJs) { r ->
                    if (r != null && r != "\"already\"") {
                        android.util.Log.d("LensDiag", "NETDIAG $r")
                    }
                }
            }
            
            webViewClient = object : WebViewClient() {
                
                override fun shouldOverrideUrlLoading(view: WebView?, request: android.webkit.WebResourceRequest?): Boolean {
                    val url = request?.url?.toString()
                    if (isDarkMode && url != null && url.contains("cs=0") && url.contains("google.")) {
                        val darkUrl = url.replace("cs=0", "cs=1")
                        view?.loadUrl(darkUrl)
                        return true
                    }
                    return super.shouldOverrideUrlLoading(view, request)
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    if (url != null && !url.startsWith("about:")) {
                        loadedEngines[engine] = false
                    }
                    if (isDarkMode && url != null && url.contains("cs=0") && url.contains("google.")) {
                        val darkUrl = url.replace("cs=0", "cs=1")
                        view?.stopLoading()
                        view?.loadUrl(darkUrl)
                        return
                    }
                    if (isDarkMode && view != null) {
                        view.setBackgroundColor(android.graphics.Color.parseColor("#121212"))
                    }
                    if (url != null && url.contains("google.") && view != null) {
                        android.util.Log.d("LensDiag", "NAV $url")
                        installNetDiag(view)
                    }
                }
                
                override fun onReceivedError(
                    view: WebView?,
                    request: android.webkit.WebResourceRequest?,
                    error: android.webkit.WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        loadedEngines[engine] = true
                    }
                }

                override fun onReceivedHttpError(
                    view: WebView?,
                    request: android.webkit.WebResourceRequest?,
                    response: android.webkit.WebResourceResponse?
                ) {
                    val host = request?.url?.host ?: ""
                    if (response != null && response.statusCode in 400..599 &&
                        host.contains("google")
                    ) {
                        android.util.Log.e("LensDiag", "HTTP ${response.statusCode} ${response.reasonPhrase} ${request?.url}")
                    }
                }
                
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    samplePageBackgroundColor(view)
                    clearRefreshIfDone(view)

                    val isDirectUploadOrigin = view?.tag == "direct-upload" && (
                        url == "https://lens.google.com/" ||
                            url == "https://www.bing.com/" ||
                            url == "https://yandex.com/" ||
                            url == "https://tineye.com/"
                        )
                    if (isDirectUploadOrigin) {
                        // Upload form HTML just loaded; wait for the form/fetch navigation to results.
                        return
                    }
                    if (view?.tag == "direct-upload") {
                        view.tag = null
                        view.clearHistory()
                    }
                    if (view != null && view.tag == "ai-autopost") {
                        maybeInjectAiAutopost(view, engine)
                    }
                    loadedEngines[engine] = true
                    // When the active engine finishes loading, preload remaining engines in background if enabled
                    if (engine == selectedEngine && uiPreferences.isTabPreloadingEnabled()) {
                        scope.launch {
                            activeEngines.forEach { otherEngine ->
                                if (otherEngine != selectedEngine && !initializedEngines.contains(otherEngine)) {
                                    delay(400)
                                    initializedEngines.add(otherEngine)
                                }
                            }
                        }
                    }
                    // Lens loads its result tabs via async RPCs after page finish.
                    // Snapshot the network + DOM state so silent failures are visible.
                    if (url != null && url.contains("google.") && view != null) {
                        val v = view
                        installNetDiag(v)
                        v.postDelayed({
                            try {
                                val resJs = """
                                    (function() {
                                        try {
                                            var noise = ['xjs', '/log', 'gen_204', 'client_204', 'folsrch', 'sprites', '.css', '.woff', '.ttf'];
                                            var r = performance.getEntriesByType('resource')
                                                .filter(function(e) {
                                                    var n = e.name;
                                                    var host = n.indexOf('google') >= 0 || n.indexOf('gstatic') >= 0;
                                                    var bad = noise.some(function(s) { return n.indexOf(s) >= 0; });
                                                    return host && !bad;
                                                })
                                                .slice(-40)
                                                .map(function(e) { return (e.responseStatus || '?') + ' ' + e.name.split('?')[0].slice(0, 110); })
                                                .join(String.fromCharCode(10));
                                            return r || 'NO_GOOGLE_RESOURCES';
                                        } catch (err) { return 'SNAP_ERR ' + err; }
                                    })()
                                """.trimIndent()
                                v.evaluateJavascript(resJs) { r ->
                                    android.util.Log.d("LensDiag", "GOOGLE_RES $r")
                                }
                                val envJs = """
                                    (function() {
                                        try {
                                            var d = {
                                                ua: (navigator.userAgent || '').slice(0, 110),
                                                brands: navigator.userAgentData ? navigator.userAgentData.brands : 'NO_UADATA',
                                                mobile: navigator.userAgentData ? navigator.userAgentData.mobile : '?',
                                                platform: navigator.userAgentData ? navigator.userAgentData.platform : '?',
                                                chrome: typeof window.chrome === 'undefined' ? 'UNDEFINED' : Object.keys(window.chrome).join(','),
                                                webdriver: navigator.webdriver,
                                                cookies: (document.cookie || '').slice(0, 300)
                                            };
                                            return JSON.stringify(d);
                                        } catch (err) { return 'ENV_ERR ' + err; }
                                    })()
                                """.trimIndent()
                                v.evaluateJavascript(envJs) { r ->
                                    android.util.Log.d("LensDiag", "GOOGLE_ENV $r")
                                }
                                val bodyJs = """
                                    (function() {
                                        try {
                                            var txt = (document.body.innerText || '').replace(/\s+/g, ' ').slice(0, 450);
                                            return location.href.slice(0, 250) + ' >> ' + document.title + ' >> ' + txt;
                                        } catch (err) { return 'SNAP_ERR ' + err; }
                                    })()
                                """.trimIndent()
                                v.postDelayed({
                                    try {
                                        v.evaluateJavascript(bodyJs) { r ->
                                            android.util.Log.d("LensDiag", "GOOGLE_BODY $r")
                                        }
                                        android.util.Log.d("LensDiag", "GOOGLE_COOKIES ${android.webkit.CookieManager.getInstance().getCookie("https://lens.google.com")}")
                                    } catch (e: Exception) { android.util.Log.e("LensDiag", "snap failed", e) }
                                }, 3000)
                            } catch (e: Exception) {
                                android.util.Log.e("LensDiag", "snapshot failed", e)
                            }
                        }, 4000)
                    }
                }
            }
            webChromeClient = object : android.webkit.WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    super.onProgressChanged(view, newProgress)
                    if (newProgress >= 70 && view?.tag != "direct-upload") {
                        loadedEngines[engine] = true
                    }
                }

                override fun onConsoleMessage(consoleMessage: android.webkit.ConsoleMessage?): Boolean {
                    val msg = consoleMessage?.message() ?: return super.onConsoleMessage(consoleMessage)
                    if (msg.contains("AIPOST[")) {
                        android.util.Log.d("AiAutopost", msg)
                        if (msg.endsWith("sent")) {
                            aiAutopostPending.remove(engine)
                        }
                    }
                    if (msg.contains("DIRECT[")) {
                        android.util.Log.d("DirectUpload", msg)
                        loadedEngines[engine] = true
                    }
                    val isNet = msg.contains("NET ") || msg.contains("NETBODY")
                    val isGoogleSrc = consoleMessage.sourceId()?.contains("google") == true
                    when {
                        consoleMessage.messageLevel() == android.webkit.ConsoleMessage.MessageLevel.ERROR ->
                            android.util.Log.e("LensDiag", "JS $msg @${consoleMessage.sourceId()}:${consoleMessage.lineNumber()}")
                        consoleMessage.messageLevel() == android.webkit.ConsoleMessage.MessageLevel.WARNING && (isNet || isGoogleSrc) ->
                            android.util.Log.w("LensDiag", "JSW $msg")
                    }
                    return super.onConsoleMessage(consoleMessage)
                }
            }
            isNestedScrollingEnabled = true
            var menuTouchX = 0f
            var menuTouchY = 0f
            setOnTouchListener { v, event ->
                menuTouchX = event.x
                menuTouchY = event.y
                when (event.action) {
                    android.view.MotionEvent.ACTION_DOWN -> {
                        v.parent.requestDisallowInterceptTouchEvent(true)
                    }
                    android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> {
                        v.parent.requestDisallowInterceptTouchEvent(false)
                    }
                }
                false
            }
            setOnLongClickListener {
                val hit = hitTestResult
                if (hit.type == android.webkit.WebView.HitTestResult.UNKNOWN_TYPE ||
                    hit.type == android.webkit.WebView.HitTestResult.EDIT_TEXT_TYPE
                ) {
                    return@setOnLongClickListener false
                }
                val msg = android.os.Message()
                msg.target = android.os.Handler(android.os.Looper.getMainLooper()) { m ->
                    val b = m.data
                    val linkUrl = b?.getString("url")
                    val imageUrl = b?.getString("src") ?: hit.extra
                    val linkText = b?.getString("title")
                    val actions = mutableListOf<Pair<String, () -> Unit>>()
                    if (!imageUrl.isNullOrBlank() && imageUrl != linkUrl) {
                        val img = imageUrl
                        actions += ctx.getString(R.string.web_menu_open_image) to { loadUrl(img) }
                        actions += ctx.getString(R.string.web_menu_copy_image) to { copyWebText(img) }
                        actions += ctx.getString(R.string.web_menu_save_image) to { downloadWebImage(img, settings.userAgentString) }
                    }
                    if (!linkUrl.isNullOrBlank()) {
                        val lnk = linkUrl
                        actions += ctx.getString(R.string.web_menu_open_link) to { loadUrl(lnk) }
                        actions += ctx.getString(R.string.web_menu_copy_link) to { copyWebText(lnk) }
                        if (!linkText.isNullOrBlank()) {
                            actions += ctx.getString(R.string.web_menu_copy_link_text) to { copyWebText(linkText) }
                        }
                        actions += ctx.getString(R.string.web_menu_share) to { shareWebUrl(lnk) }
                        actions += ctx.getString(R.string.web_menu_open_browser) to { openUrlExternally(lnk) }
                    }
                    if (actions.isNotEmpty()) {
                        showWebViewMenu(this, menuTouchX.toInt(), menuTouchY.toInt(), actions)
                    }
                    true
                }
                requestFocusNodeHref(msg)
                true
            }
        }
    }

    fun executeTextSearch(query: String) {
        if (visualSearchMode == VisualSearchMode.OFFLINE) {
            android.widget.Toast.makeText(
                context,
                context.getString(R.string.toast_offline_search_disabled),
                android.widget.Toast.LENGTH_SHORT
            ).show()
            return
        }
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return

        isTextSearchMode = true

        // 1. Clear any active bitmap/crop search state
        selectedBitmap = null
        selectionRect = null
        encodedUploadImage = null
        aiAutopostPending.clear()
        refreshingEngine = null
        searchUrl = null
        pageBackgroundColor = if (isDarkMode) Color(0xFF161616) else Color.White
        preloadedUrls.clear()
        initializedEngines.clear()
        loadedEngines.clear()

        // Stop in-flight loading on existing WebViews
        webViews.values.forEach {
            it.stopLoading()
        }

        // 2. Ensure selected engine is in enabled text engines
        val textEngines = enabledTextEngines
        if (!textEngines.contains(selectedEngine)) {
            selectedEngine = textEngines.firstOrNull() ?: SearchEngine.Google
        }

        // 3. Generate text search URLs for all enabled text engines
        textEngines.forEach { engine ->
            if (engine is SearchEngine.DuckAI) {
                runCatching {
                    val cm = android.webkit.CookieManager.getInstance()
                    cm.getCookie("https://duck.ai")?.split(";")?.forEach { pair ->
                        val name = pair.substringBefore("=").trim()
                        if (name.isNotEmpty()) cm.setCookie("https://duck.ai", "$name=; Max-Age=0; path=/")
                    }
                    cm.flush()
                }
            }
            preloadedUrls[engine] = engine.textSearchUrl(trimmed, isDarkMode, customEngineUrl)
        }

        // 4. Set current searchUrl and initialize active engine
        val activeUrl = preloadedUrls[selectedEngine]
        searchUrl = activeUrl
        if (!initializedEngines.contains(selectedEngine)) {
            initializedEngines.add(selectedEngine)
        }

        isLoading = false
        isSearching = true

        // 5. Expand bottom sheet to show results
        scope.launch {
            scaffoldState.bottomSheetState.expand()
        }

        // 6. Background preload fallback for remaining text engines (if enabled)
        if (uiPreferences.isTabPreloadingEnabled()) {
            scope.launch {
                delay(2500)
                textEngines.forEach { engine ->
                    if (engine != selectedEngine && !initializedEngines.contains(engine)) {
                        delay(400)
                        initializedEngines.add(engine)
                    }
                }
            }
        }
    }

    // Back Handler Logic
    BackHandler(enabled = true) {
        if (isSmartImagePickMode) {
            isSmartImagePickMode = false
            smartImageTapJob?.cancel()
            return@BackHandler
        }
        if (isTranslatorMode) {
            val service = CircleToSearchAccessibilityService.instance
            if (service != null) {
                service.closeTranslateOverlay()
            } else {
                com.ctsnext.app.AssistantTranslateOverlay.close()
            }
            triggerSmoothClose()
            return@BackHandler
        }
        val currentWebView = webViews[selectedEngine]
        if (currentWebView != null && currentWebView.canGoBack()) {
            currentWebView.goBack()
        } else if (scaffoldState.bottomSheetState.currentValue == androidx.compose.material3.SheetValue.Expanded) {
             scope.launch { scaffoldState.bottomSheetState.partialExpand() }
        } else if (scaffoldState.bottomSheetState.currentValue == androidx.compose.material3.SheetValue.PartiallyExpanded) {
             scope.launch { scaffoldState.bottomSheetState.hide() }
        } else {
            triggerSmoothClose()
        }
    }

    // Predictive back arrow: the system animates the back gesture (edge arrow + progress)
    // only when a prioritized callback receives it. In translator mode back is consumed
    // with no window transition, so a predictive handler keeps the arrow visible — and
    // the overlay windows (drawn above the arrow) fade out while the gesture runs.
    // Only the accessibility path draws its chrome in separate windows it can fade, so
    // assistant mode (activity-hosted chrome) falls back to the plain BackHandler above.
    PredictiveBackHandler(enabled = isTranslatorMode && CircleToSearchAccessibilityService.instance != null) { progress ->
        val service = CircleToSearchAccessibilityService.instance
        try {
            progress.collect { event ->
                val fade = (1f - event.progress * 6f).coerceIn(0f, 1f)
                service?.setTranslatorGestureAlpha(fade)
            }
            service?.closeTranslateOverlay()
            triggerSmoothClose()
        } catch (_: java.util.concurrent.CancellationException) {
            // Gesture cancelled — restore the overlay windows.
            service?.setTranslatorGestureAlpha(1f)
        }
    }

    Surface(
        modifier = Modifier.graphicsLayer {
            val p = exitProgress.value
            if (p > 0f) {
                alpha = (1f - p).coerceIn(0f, 1f)
            }
        },
        color = Color.Transparent,
        tonalElevation = 0.dp
    ) {
        androidx.compose.material3.BottomSheetScaffold(
            scaffoldState = scaffoldState,
            sheetPeekHeight = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp * 0.55f), // Dynamic 55% peek
            containerColor = Color.Transparent,
            sheetContainerColor = Color.Transparent,
            sheetContentColor = MaterialTheme.colorScheme.onSurface,
            sheetDragHandle = null,
            sheetSwipeEnabled = true,
            sheetContent = {
                // Bottom Sheet Content (Results)
                // Dark mode uses dark surface container, light mode tracks page color
                val sheetBgColor = if (isDarkMode) Color(0xFF161616) else pageBackgroundColor
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(800.dp)
                        .background(sheetBgColor, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                ) {
                // Native Material 3 drag handle
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(
                                if (isDarkMode) Color.White.copy(alpha = 0.28f)
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            )
                    )
                }

                // Tabs + Open in Browser action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                ScrollableTabRow(
                    selectedTabIndex = activeEngines.indexOf(selectedEngine).coerceAtLeast(0),
                    modifier = Modifier.weight(1f),
                    edgePadding = 12.dp,
                    containerColor = Color.Transparent,
                    contentColor = if (isDarkMode) Color.White else MaterialTheme.colorScheme.onSurface,
                    divider = {},
                    indicator = {}
                ) {
                    activeEngines.forEach { engine ->
                        val selected = selectedEngine == engine
                        val transition = androidx.compose.animation.core.updateTransition(targetState = selected, label = "TabSelect")
                        val scale by transition.animateFloat(label = "Scale") { if (it) 1.05f else 1f }
                        val alpha by transition.animateFloat(label = "Alpha") { if (it) 1f else 0.7f }

                        Tab(
                            selected = selected,
                            onClick = {
                                selectedEngine = engine
                                if (!initializedEngines.contains(engine)) {
                                    initializedEngines.add(engine)
                                }
                            },
                            modifier = Modifier.graphicsLayer { 
                                scaleX = scale
                                scaleY = scale
                                this.alpha = alpha
                            },
                            text = {
                                Text(
                                    engine.getDisplayName(context, customEngineName),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    modifier = Modifier
                                        .background(
                                            if (selected) {
                                                if (isDarkMode) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                                else MaterialTheme.colorScheme.secondaryContainer
                                            } else {
                                                if (isDarkMode) Color(0xFF222226)
                                                else MaterialTheme.colorScheme.surfaceContainerLow
                                            },
                                            CircleShape
                                        )
                                        .border(
                                             width = 1.dp,
                                             color = if (selected) {
                                                 MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                                             } else {
                                                 if (isDarkMode) Color.White.copy(alpha = 0.08f)
                                                 else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                             },
                                             shape = CircleShape
                                        )
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    color = if (selected) {
                                        if (isDarkMode) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        if (isDarkMode) Color(0xFFAAAAAA) else MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(
                    onClick = {
                        val currentUrl = webViews[selectedEngine]?.url
                        if (!currentUrl.isNullOrBlank() && (currentUrl.startsWith("http://") || currentUrl.startsWith("https://"))) {
                            runCatching {
                                val browserIntent = android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse(currentUrl)
                                ).apply {
                                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(browserIntent)
                            }
                            triggerSmoothClose()
                        }
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            if (isDarkMode) Color(0xFF222226)
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                            CircleShape
                        )
                        .border(
                            width = 1.dp,
                            color = if (isDarkMode) Color.White.copy(alpha = 0.08f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = "Open in browser",
                        tint = if (isDarkMode) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
                }

                // Reset search state when bitmap changes (new area selected)
                LaunchedEffect(selectedBitmap) {
                    encodedUploadImage = null
                    aiAutopostPending.clear()
                    refreshingEngine = null
                    searchUrl = null
                    pageBackgroundColor = if (isDarkMode) Color(0xFF161616) else Color.White
                    preloadedUrls.clear()
                    initializedEngines.clear() // Reset smart loading
                    loadedEngines.clear()
                    // Cancel in-flight network requests on existing WebViews, but keep WebViews and HTTP cache warm
                    webViews.values.forEach { 
                        it.stopLoading()
                    }
                }

                LaunchedEffect(selectedBitmap, isSearching) {
                    if (selectedBitmap != null && isSearching) {
                        isTextSearchMode = false
                        if (!searchEngines.contains(selectedEngine)) {
                            selectedEngine = searchEngines.first()
                        }
                        isLoading = true
                        
                        val effectiveLensOnly = searchModeOverride ?: isGoogleLensOnly
                        
                        // 1. Google Lens Only Mode Check
                        // Use the reactive state (not a direct pref read) so we always
                        // get the value that was last committed, even from another activity.
                        if (effectiveLensOnly) {
                            // Save to cache asynchronously as JPEG on Dispatchers.IO and launch Lens
                            val path = ImageUtils.saveBitmapAsync(context, selectedBitmap!!, "screenshot.jpg")
                            val uri = android.net.Uri.fromFile(java.io.File(path))
                            
                            val result = searchWithGoogleLens(uri, context)
                            when (result) {
                                com.ctsnext.app.ui.components.LensLaunchResult.LAUNCHED_DIRECTLY -> {
                                    // Lens launched directly — safe to dismiss the overlay
                                    triggerSmoothClose()
                                    return@LaunchedEffect
                                }
                                com.ctsnext.app.ui.components.LensLaunchResult.LAUNCHED_VIA_CHOOSER -> {
                                    // Chooser shown — overlay must stay open, user picks the app
                                    isLoading = false
                                    return@LaunchedEffect
                                }
                                com.ctsnext.app.ui.components.LensLaunchResult.FAILED -> {
                                    // Fallback to multi-search
                                    android.util.Log.e("CircleToSearch", "Google Lens launch failed, falling back to multi-search")
                                }
                            }
                        }

                        // 2. Multi-Search Mode (Expanded UI)
                        scope.launch { scaffoldState.bottomSheetState.expand() }

                        // 3. Encode bitmap once on background thread for same-origin direct upload
                        val encoded = withContext(Dispatchers.IO) {
                            ImageSearchUploader.encode(selectedBitmap!!)
                        }
                        encodedUploadImage = encoded

                        // 4. Generate direct-upload markers & AI payloads for ALL image engines
                        searchEngines.forEach { engine ->
                            if (engine.aiChatUrl != null && !aiAutopostPending.containsKey(engine)) {
                                aiAutopostPending[engine] = encoded to uiPreferences.getAiPrompt(engine)
                            }
                            if (!preloadedUrls.containsKey(engine)) {
                                preloadedUrls[engine] = "direct-upload:${engine.name}"
                            }
                        }

                        // 5. Set initial URL
                        if (preloadedUrls.containsKey(selectedEngine)) {
                             searchUrl = preloadedUrls[selectedEngine]
                        }
                        
                        // 6. SMART LOADING SEQUENCE
                        // Prioritize active engine: initialize only the visible tab first
                        if (!initializedEngines.contains(selectedEngine)) {
                            initializedEngines.add(selectedEngine)
                        }
                        
                        isLoading = false
                        
                        // Safety fallback: if onPageFinished does not fire within 2.5s, preload remaining engines if enabled
                        if (uiPreferences.isTabPreloadingEnabled()) {
                            scope.launch {
                                delay(2500)
                                searchEngines.forEach { engine ->
                                    if (engine != selectedEngine && !initializedEngines.contains(engine)) {
                                        delay(400)
                                        initializedEngines.add(engine)
                                    }
                                }
                            }
                        }
                    }
                }
                
                // Update searchUrl and lazily initialize tab when engine changes (essential when tab preloading is OFF)
                LaunchedEffect(selectedEngine, preloadedUrls, isSearching) {
                    if (preloadedUrls.containsKey(selectedEngine)) {
                        searchUrl = preloadedUrls[selectedEngine]
                        if (isSearching && !initializedEngines.contains(selectedEngine)) {
                            initializedEngines.add(selectedEngine)
                        }
                    }
                    if (!isTextSearchMode && selectedEngine.aiChatUrl != null) {
                        webViews[selectedEngine]?.let { maybeInjectAiAutopost(it, selectedEngine) }
                    }
                }

                // Safety fallback: if active engine page takes more than 5s without reporting completion, release loader
                LaunchedEffect(selectedEngine, preloadedUrls[selectedEngine], loadedEngines[selectedEngine]) {
                    if (loadedEngines[selectedEngine] != true && preloadedUrls.containsKey(selectedEngine)) {
                        delay(5000)
                        loadedEngines[selectedEngine] = true
                    }
                }

                PullToRefreshBox(
                    isRefreshing = refreshingEngine != null,
                    onRefresh = {
                        val wv = webViews[selectedEngine]
                        if (wv != null) {
                            loadedEngines[selectedEngine] = false
                            refreshingEngine = selectedEngine
                            val img = encodedUploadImage
                            if (selectedEngine == SearchEngine.TinEye &&
                                img != null &&
                                !wv.url.orEmpty().contains("/search/")
                            ) {
                                wv.tag = "direct-upload"
                                val (base, html) = ImageSearchUploader.uploadPage(
                                    engine = SearchEngine.TinEye,
                                    image = img,
                                    language = java.util.Locale.getDefault().language,
                                )
                                wv.loadDataWithBaseURL(base, html, "text/html", "UTF-8", null)
                            } else {
                                wv.reload()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Dynamic Settings Update (User Agent etc) - Now handled at top level
                    // Cleanup on Dispose
                    DisposableEffect(Unit) {
                        onDispose {
                            webViews.values.forEach { 
                                it.stopLoading()
                                it.clearHistory()
                                it.clearCache(true)
                                it.loadUrl("about:blank")
                                it.destroy() 
                            }
                            webViews.clear()
                        }
                    }

                    // Render WebViews
                    activeEngines.forEach { engine ->
                         // Logic: Render if it's in the initialized set (Smart Loading)
                         // This ensures we don't load everything at once, but once loaded, we keep it.
                         if (initializedEngines.contains(engine) && preloadedUrls.containsKey(engine)) {
                             val url = preloadedUrls[engine]!!
                             val isSelected = (engine == selectedEngine)
                             
                             androidx.compose.runtime.key(engine) {
                                AndroidView(
                                    factory = { ctx ->
                                        val webView = if (webViews.containsKey(engine)) {
                                            val v = webViews[engine]!!
                                            (v.parent as? ViewGroup)?.removeView(v)
                                            v
                                        } else {
                                            createWebView(ctx, engine).also { wv ->
                                                if (isDesktop(engine)) {
                                                    wv.settings.userAgentString = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                                                }
                                                webViews[engine] = wv
                                            }
                                        }
                                        if (!isTextSearchMode && engine.aiChatUrl != null) {
                                            webView.tag = "ai-autopost"
                                            webView.loadUrl(engine.aiChatUrl!!)
                                        } else if (url.startsWith("direct-upload:")) {
                                            encodedUploadImage?.let { img ->
                                                webView.tag = "direct-upload"
                                                val (base, html) = ImageSearchUploader.uploadPage(
                                                    engine = engine,
                                                    image = img,
                                                    language = java.util.Locale.getDefault().language,
                                                )
                                                webView.loadDataWithBaseURL(base, html, "text/html", "UTF-8", null)
                                            }
                                        } else {
                                            webView.tag = url
                                            webView.loadUrl(url)
                                        }
                                        webView
                                    },
                                    update = { webView ->
                                        if (!url.startsWith("direct-upload:") && webView.tag != url && webView.url != url && url != webView.originalUrl) {
                                            webView.tag = url
                                            webView.loadUrl(url)
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .zIndex(if (isSelected) 1f else 0f)
                                        .graphicsLayer { 
                                            alpha = if (isSelected) 1f else 0f 
                                        }
                                )
                             }
                        }
                    }

                    // Seamless Loading Overlay: covers both image upload and web page rendering
                    val isCurrentEngineReady = loadedEngines[selectedEngine] == true
                    val isRefreshing = refreshingEngine != null
                    val showPageLoader = isSearching && !isRefreshing && (isLoading || !isCurrentEngineReady)

                    androidx.compose.animation.AnimatedVisibility(
                        visible = showPageLoader,
                        enter = androidx.compose.animation.EnterTransition.None,
                        exit = fadeOut(animationSpec = tween(250)),
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(10f)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(sheetBgColor),
                            contentAlignment = Alignment.Center
                        ) {
                            ContainedLoadingIndicatorSample()
                        }
                    }
                }
            }
        }
    ) { _ ->
        // Root Box
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent) // Changed from Black to Transparent
        ) {
            // Close button for Copy Mode (Top Left)

            // Friendly Message Overlay (Top Center)
            if (!isTranslatorMode) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(y = 100.dp) // Offset to not cover potential top icons
                        .zIndex(100f), // Ensure on top
                    contentAlignment = Alignment.TopCenter
                ) {
                    FriendlyMessageBubble(
                        message = friendlyMessage,
                        visible = isMessageVisible
                    )
                }
            }

            // 1. Screenshot Layer
            if (screenshot != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        // Letterbox bars behind the Fit image are solid black, not see-through.
                        .background(Color.Black)
                        // View size for the image-fit mapping (crop-to-search, chips).
                        .onSizeChanged { canvasSizePx = it }
                ) {
                    Image(
                        bitmap = screenshot.asImageBitmap(),
                        contentDescription = stringResource(R.string.cd_screenshot),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )


                    // Tint Overlay (Punch-out style) — dimmed during normal CTS use,
                    // hidden in translator mode so the frozen backdrop stays undimmed.
                    // The Canvas renders to its OWN offscreen buffer: BlendMode.Clear then
                    // erases only the tint (the hole), while the image underneath — drawn in
                    // the parent, a separate buffer — stays intact and shows through the hole.
                    // (Offscreen on the parent Box would share one buffer: Clear would erase
                    // the image too and the hole would punch through to the black window.)
                    Canvas(modifier = Modifier.fillMaxSize().graphicsLayer {
                        alpha = if (isTranslatorMode) 0f else 1f
                        compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen
                    }) {
                        // Native Google CTS dynamic scrim: airy when idle, deeper when a crop is punched out
                        val cropProgress = if (selectionRect != null) selectionAnim.value else 0f
                        val dimAlpha = 0.12f + (0.30f * cropProgress)

                        drawRect(Color.Black.copy(alpha = dimAlpha))

                        // Subtle top & bottom edge scrims for icon legibility on bright screens
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.34f), Color.Transparent),
                                startY = 0f,
                                endY = size.height * 0.14f
                            )
                        )
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f)),
                                startY = size.height * 0.84f,
                                endY = size.height
                            )
                        )

                        // Clear selection area cleanly so the cropped image stays 100% vivid
                        if (selectionRect != null && selectionAnim.value > 0f) {
                            val rect = selectionRect!!
                            val holeRect = androidx.compose.ui.geometry.Rect(
                                rect.left.toFloat(),
                                rect.top.toFloat(),
                                rect.right.toFloat(),
                                rect.bottom.toFloat()
                            )
                            drawRoundRect(
                                color = Color.Transparent,
                                topLeft = holeRect.topLeft,
                                size = holeRect.size,
                                cornerRadius = CornerRadius(min(48f, min(holeRect.width, holeRect.height) / 2f)),
                                blendMode = androidx.compose.ui.graphics.BlendMode.Clear
                            )
                        }
                    }

                    // Native Pixel-style physical-corner rim glow
                    if (!isTranslatorMode) {
                        val rimAlpha = if (selectionRect != null) 0.20f else 0.52f
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(
                                    width = 2.dp,
                                    brush = Brush.sweepGradient(
                                        colors = listOf(
                                            Color(0xFF8AB4F8).copy(alpha = rimAlpha),
                                            Color(0xFFC58AF9).copy(alpha = rimAlpha),
                                            Color(0xFF81C995).copy(alpha = rimAlpha),
                                            Color(0xFFFDD663).copy(alpha = rimAlpha),
                                            Color(0xFF8AB4F8).copy(alpha = rimAlpha)
                                        )
                                    ),
                                    shape = deviceCornerShape
                                )
                        )
                    }
                }
            }

            // 3. Drawing Canvas (Interactive Layer)
            if (!isTranslatorMode) {                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Draw current path (Real-time)
                    if (currentPathPoints.size > 1) {
                        val path = Path().apply {
                            moveTo(currentPathPoints.first().x, currentPathPoints.first().y)
                            for (i in 1 until currentPathPoints.size) {
                                lineTo(currentPathPoints[i].x, currentPathPoints[i].y)
                            }
                        }
                        
                        val strokeBrush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF8AB4F8),
                                Color(0xFFC58AF9),
                                Color(0xFF81C995),
                                Color(0xFF8AB4F8)
                            )
                        )
                        // Outer soft bloom
                        drawPath(
                            path = path,
                            brush = strokeBrush,
                            style = Stroke(width = 28f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                            alpha = 0.32f
                        )
                        // Mid luminous halo
                        drawPath(
                            path = path,
                            brush = strokeBrush,
                            style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                            alpha = 0.65f
                        )
                        // Crisp white core
                        drawPath(
                            path = path,
                            color = Color.White,
                            style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }

                    // Draw Lens Animation (Rounded Corner Brackets)
                    if (selectionRect != null && selectionAnim.value > 0f) {
                        val rect = selectionRect!!
                        val progress = selectionAnim.value
                        val left = rect.left.toFloat()
                        val top = rect.top.toFloat()
                        val right = rect.right.toFloat()
                        val bottom = rect.bottom.toFloat()
                        
                        val width = right - left
                        val height = bottom - top
                        // Constant corner look for every frame size: fixed radius and fixed
                        // arm length (what a small square frame used to draw), clamped only
                        // so frames smaller than the radius/arm still render correctly.
                        val maxRadius = min(width, height) / 2f
                        val cornerRadius = min(48f, maxRadius)
                        val armLength = max(cornerRadius, min(64f, maxRadius))

                        // Top Left
                        val tlPath = Path().apply {
                            moveTo(left, top + armLength)
                            lineTo(left, top + cornerRadius)
                            arcTo(
                                rect = androidx.compose.ui.geometry.Rect(left, top, left + 2 * cornerRadius, top + 2 * cornerRadius),
                                startAngleDegrees = 180f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false
                            )
                            lineTo(left + armLength, top)
                        }
                        // Top Right
                        val trPath = Path().apply {
                            moveTo(right - armLength, top)
                            lineTo(right - cornerRadius, top)
                            arcTo(
                                rect = androidx.compose.ui.geometry.Rect(right - 2 * cornerRadius, top, right, top + 2 * cornerRadius),
                                startAngleDegrees = 270f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false
                            )
                            lineTo(right, top + armLength)
                        }
                        // Bottom Right
                        val brPath = Path().apply {
                            moveTo(right, bottom - armLength)
                            lineTo(right, bottom - cornerRadius)
                            arcTo(
                                rect = androidx.compose.ui.geometry.Rect(right - 2 * cornerRadius, bottom - 2 * cornerRadius, right, bottom),
                                startAngleDegrees = 0f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false
                            )
                            lineTo(right - armLength, bottom)
                        }
                        // Bottom Left
                        val blPath = Path().apply {
                            moveTo(left + armLength, bottom)
                            lineTo(left + cornerRadius, bottom)
                            arcTo(
                                rect = androidx.compose.ui.geometry.Rect(left, bottom - 2 * cornerRadius, left + 2 * cornerRadius, bottom),
                                startAngleDegrees = 90f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false
                            )
                            lineTo(left, bottom - armLength)
                        }

                        val bracketAlpha = progress
                        val bracketGlow = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        val bracketStroke = Stroke(width = 9f, cap = StrokeCap.Round, join = StrokeJoin.Round)

                        // Delicate hairline outline around the crystal-clear punched-out crop
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(left, top),
                            size = Size(width, height),
                            cornerRadius = CornerRadius(cornerRadius),
                            style = Stroke(width = 2f),
                            alpha = 0.50f * progress
                        )

                        // Native Google CTS luminous white corner brackets with soft ambient glow
                        listOf(tlPath, trPath, brPath, blPath).forEach { p ->
                            drawPath(p, PixelSelectionBlueLight, style = bracketGlow, alpha = 0.30f * bracketAlpha)
                            drawPath(p, Color.White, style = bracketStroke, alpha = bracketAlpha)
                        }
                    }
                }

            }

            // Circle-draw gestures + instant OCR overlays. The drag detector is the PARENT of
            // the word overlay, not a lower sibling: an ancestor is always in the hit path, the
            // child sees events first (taps and handle-drags stay with text selection, since it
            // consumes them), and plain drags fall through to circle drawing — the same
            // container/overlay split the translator module uses for pan vs. word selection.
            if (!isTranslatorMode) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            val dragSlop = min(viewConfiguration.touchSlop * 0.45f, 6.dp.toPx())
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                var started = false
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!started) {
                                        if (change.isConsumed) break
                                        if (!change.pressed) break
                                        if ((change.position - down.position).getDistance() > dragSlop) {
                                            started = true
                                            beginCircleDrag(down.position)
                                            moveCircleDrag(change)
                                            change.consume()
                                        }
                                    } else {
                                        if (!change.pressed) {
                                            endCircleDrag()
                                            break
                                        }
                                        moveCircleDrag(change)
                                        change.consume()
                                    }
                                }
                            }
                        }
                        .then(
                            if (instantWords == null && screenshot != null && !isEntityExtractMode) {
                                Modifier.pointerInput(screenshot, smartImageButtonEnabled) {
                                    detectTapGestures(
                                        onTap = { offset -> pendingWordTap = offset },
                                        onLongPress = if (smartImageButtonEnabled) {
                                            { offset -> activateSmartImagePickAndCrop(offset) }
                                        } else {
                                            null
                                        },
                                    )
                                }
                            } else {
                                Modifier
                            }
                        )
                ) {
                    if (screenshot != null && !isEntityExtractMode) {
                        // Interactive Word Selection Layer (no unselected OCR boxes — plain overlay until selected)
                        val words = instantWords
                        if (words != null) {
                            WordSelectionOverlay(
                                words = words.sourceWords,
                                imageWidth = words.imageWidth,
                                imageHeight = words.imageHeight,
                                modifier = Modifier.fillMaxSize(),
                                onSelectionChanged = { selected ->
                                    wordSelected = selected
                                    // Mutually exclusive with the drawn circle: selecting
                                    // text drops the frame (and its crop) so only one stays.
                                    if (selected && selectionRect != null) {
                                        selectionRect = null
                                        selectedBitmap = null
                                    }
                                },
                                onSearchText = { query ->
                                    executeTextSearch(query)
                                },
                                clearSelectionSignal = wordSelectionClearSignal,
                                initialTapOffset = pendingWordTap,
                                onInitialTapConsumed = { pendingWordTap = null },
                                longPressDrag = false,
                                pendingSelectRegion = pendingWordSelectRegion,
                                onSelectRegionHandled = { pendingWordSelectRegion = null },
                                onActionCompleted = { triggerSmoothClose() },
                                onLongPress = if (smartImageButtonEnabled) {
                                    { offset -> activateSmartImagePickAndCrop(offset) }
                                } else {
                                    null
                                },
                            )
                        }
                    }
                }
            }

            // 4. Header (Top)
            androidx.compose.animation.AnimatedVisibility(
                visible = isUIVisible && !isEntityExtractMode && !isTranslatorMode,
                enter = androidx.compose.animation.slideInVertically(
                    initialOffsetY = { -it }, // Commence au-dessus de l'écran (-100%)
                    animationSpec = tween(120, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                ),
                exit = fadeOut(animationSpec = tween(200)),
                modifier = Modifier.align(Alignment.TopCenter).zIndex(2000f)
            ) {
                val topButtonBg = Color(0x88141418)
                val topButtonBorder = Color.White.copy(alpha = 0.14f)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 8.dp, start = 16.dp, end = 16.dp)
                        .align(Alignment.TopCenter),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            triggerSmoothClose()
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .background(topButtonBg, CircleShape)
                            .border(1.dp, topButtonBorder, CircleShape)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // OCR language whitelist button
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(topButtonBg, CircleShape)
                            .border(1.dp, topButtonBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(onClick = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            showOcrLangDialog = true
                        }) {
                            Icon(
                                painter = painterResource(id = com.ctsnext.app.R.drawable.ocr),
                                contentDescription = stringResource(R.string.ocr_lang_button_cd),
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        if (ocrCheckedLanguages.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(8.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Action Button (Menu)
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(topButtonBg, CircleShape)
                            .border(1.dp, topButtonBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        var showMenu by remember { mutableStateOf(false) }
                        IconButton(onClick = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            showMenu = true
                        }) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = stringResource(R.string.cd_menu),
                                tint = Color.White
                            )
                        }

                        androidx.compose.material3.DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
                            tonalElevation = 6.dp
                        ) {
                            val isDesktop = isDesktop(selectedEngine)
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(if (isDesktop) stringResource(R.string.menu_mobile_mode) else stringResource(R.string.menu_desktop_mode)) },
                                leadingIcon = {
                                    Icon(
                                        if (isDesktop) Icons.Default.Smartphone else Icons.Default.DesktopWindows,
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    val newSet = desktopModeEngines.toMutableSet()
                                    if (newSet.contains(selectedEngine)) {
                                        newSet.remove(selectedEngine)
                                    } else {
                                        newSet.add(selectedEngine)
                                    }
                                    desktopModeEngines = newSet
                                    showMenu = false
                                }
                            )
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(if (isDarkMode) stringResource(R.string.menu_light_mode) else stringResource(R.string.menu_dark_mode)) },
                                leadingIcon = {
                                    Icon(
                                        if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    isDarkMode = !isDarkMode
                                    showMenu = false
                                }
                            )
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_refresh)) },
                                leadingIcon = {
                                    Icon(Icons.Default.Refresh, contentDescription = null)
                                },
                                onClick = {
                                    webViews[selectedEngine]?.reload()
                                    showMenu = false
                                }
                            )
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_settings)) },
                                leadingIcon = {
                                    Icon(Icons.Default.Settings, contentDescription = null)
                                },
                                onClick = {
                                    showSettingsScreen = true
                                    showMenu = false
                                }
                            )
                        }
                    }
                }
            }
            // Translate the live screen underneath Circle to Search: close CTS and
            // run the overlay on the frozen capture over the interactive screen
            // (tap-through, no tap-to-copy). Shared by the translate button's
            // long-press and the bottom-bar "Screen" button.
            val translateLiveScreen: () -> Unit = {
                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                val bmp = screenshot
                if (bmp != null) {
                    selectionRect = null
                    selectedBitmap = null
                    isSearching = false
                    currentPathPoints.clear()
                    scope.launch { selectionAnim.snapTo(0f) }

                    val translatorService = CircleToSearchAccessibilityService.instance
                    // The live screen stays interactive underneath, so the result
                    // overlay must pass taps through (no tap-to-copy).
                    val started = translatorService?.translateCapturedScreen(bmp, TRANSLATE_TRIGGER_DELAY_MS, tapToCopy = false) ?: false
                    if (started) {
                        triggerSmoothClose()
                    } else {
                        // No accessibility service: assistant permission can't run the
                        // live screen (no current-screen capture, no touch-to-clear),
                        // so fall back to the regular captured translate — what a
                        // short press does — instead of a degraded live mode.
                        isTranslatorMode = true
                        val startedTranslate = com.ctsnext.app.AssistantTranslateOverlay.start(bmp, TRANSLATE_HIDE_DELAY_MS) {
                            isTranslatorMode = false
                        }
                        if (!startedTranslate) {
                            isTranslatorMode = false
                            android.widget.Toast.makeText(context, context.getString(R.string.toast_translate_unavailable), android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    android.widget.Toast.makeText(context, context.getString(R.string.toast_translate_unavailable), android.widget.Toast.LENGTH_SHORT).show()
                }
            }

            // 5. Bottom Bar — Minimalist Material 3 Expressive single-row bar
            // Manual swipe up/down on the bar to dock at top or bottom (zero background detection).
            var dockAtTop by remember { mutableStateOf(false) }
            val topDodgeTravelPx = with(density) {
                (canvasSizePx.height - 184.dp.toPx()).coerceAtLeast(0f)
            }
            val bottomBarDodgeOffsetY by androidx.compose.animation.core.animateFloatAsState(
                targetValue = if (dockAtTop) -topDodgeTravelPx else 0f,
                animationSpec = androidx.compose.animation.core.spring(
                    dampingRatio = 0.85f,
                    stiffness = 420f
                ),
                label = "BottomBarManualDock"
            )
            androidx.compose.animation.AnimatedVisibility(
                visible = isUIVisible && !isEntityExtractMode && !isTranslatorMode && !wordSelected,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = tween(140, easing = androidx.compose.animation.core.CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f))
                ) + fadeIn(animationSpec = tween(120)),
                exit = slideOutVertically(
                    targetOffsetY = { if (dockAtTop) -it else it },
                    animationSpec = tween(240, easing = androidx.compose.animation.core.CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f))
                ) + fadeOut(animationSpec = tween(200)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset { androidx.compose.ui.unit.IntOffset(0, bottomBarDodgeOffsetY.toInt()) }
                    .zIndex(2000f)
            ) {
                androidx.compose.material3.Surface(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 32.dp)
                        .pointerInput(Unit) {
                            var totalDragY = 0f
                            detectVerticalDragGestures(
                                onDragStart = { totalDragY = 0f },
                                onVerticalDrag = { _, dragAmount -> totalDragY += dragAmount },
                                onDragEnd = {
                                    if (totalDragY < -40f) dockAtTop = true
                                    else if (totalDragY > 40f) dockAtTop = false
                                }
                            )
                        },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
                    shadowElevation = 10.dp,
                    tonalElevation = 4.dp,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // ── Translate Button (Circle) ─────────────────────────────────
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .combinedClickable(
                                    onClick = {
                                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                        val bmp = screenshot
                                        if (bmp == null) {
                                            android.widget.Toast.makeText(context, context.getString(R.string.toast_translate_unavailable), android.widget.Toast.LENGTH_SHORT).show()
                                            return@combinedClickable
                                        }
                                        selectionRect = null
                                        selectedBitmap = null
                                        isSearching = false
                                        currentPathPoints.clear()
                                        scope.launch { selectionAnim.snapTo(0f) }

                                        val translatorService = CircleToSearchAccessibilityService.instance
                                        if (translatorService != null) {
                                            isTranslatorMode = true
                                            val started = translatorService.translateCapturedScreen(bmp, TRANSLATE_HIDE_DELAY_MS, onClosed = {
                                                isTranslatorMode = false
                                            })
                                            if (started) return@combinedClickable
                                            isTranslatorMode = false
                                        }
                                        isTranslatorMode = true
                                        val startedTranslate = com.ctsnext.app.AssistantTranslateOverlay.start(bmp, TRANSLATE_HIDE_DELAY_MS) {
                                            isTranslatorMode = false
                                        }
                                        if (!startedTranslate) {
                                            isTranslatorMode = false
                                            android.widget.Toast.makeText(context, context.getString(R.string.toast_translate_unavailable), android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onLongClick = { translateLiveScreen() }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painterResource(id = com.ctsnext.app.R.drawable.translate_indic_24px),
                                contentDescription = stringResource(R.string.cd_translate),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // ── Central Search Pill ───────────────────────────────────────
                        androidx.compose.material3.Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clickable {
                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                    if (selectedBitmap != null) {
                                        scope.launch { scaffoldState.bottomSheetState.expand() }
                                    } else {
                                        val bmp = screenshot
                                        if (bmp != null) {
                                            val defaultW = context.resources.displayMetrics.widthPixels
                                            val defaultH = context.resources.displayMetrics.heightPixels
                                            val viewW = if (canvasSizePx.width > 0) canvasSizePx.width else bmp.width.takeIf { it > 0 } ?: defaultW
                                            val viewH = if (canvasSizePx.height > 0) canvasSizePx.height else bmp.height.takeIf { it > 0 } ?: defaultH
                                            selectionRect = Rect(0, 0, viewW, viewH)
                                            currentPathPoints.clear()
                                            selectedBitmap = bmp
                                            scope.launch {
                                                selectionAnim.snapTo(0f)
                                                selectionAnim.animateTo(1f, tween(180))
                                                isSearching = true
                                            }
                                        } else {
                                            android.widget.Toast.makeText(
                                                context,
                                                context.getString(R.string.toast_accessibility_permission_needed),
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
                                            triggerSmoothClose()
                                        }
                                    }
                                },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                            tonalElevation = 1.dp,
                            border = androidx.compose.foundation.BorderStroke(
                                width = 1.dp,
                                color = if (isSmartImagePickMode) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = com.ctsnext.app.R.drawable.cts_next_logo),
                                    contentDescription = stringResource(R.string.cd_logo),
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isSmartImagePickMode) "Tap photo" else "Search",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.5.sp
                                    ),
                                    color = if (isSmartImagePickMode) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // ── On-Demand Tap-to-Crop Image Button (toggled in Triggers) ─
                        if (smartImageButtonEnabled) {
                            FilledTonalIconButton(
                                onClick = {
                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                    val next = !isSmartImagePickMode
                                    isSmartImagePickMode = next
                                    if (next) {
                                        isEntityExtractMode = false
                                        selectionRect = null
                                        selectedBitmap = null
                                        currentPathPoints.clear()
                                        if (wordSelected) wordSelectionClearSignal++
                                        scope.launch { selectionAnim.snapTo(0f) }
                                    } else {
                                        smartImageTapJob?.cancel()
                                    }
                                },
                                modifier = Modifier.size(44.dp),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = if (isSmartImagePickMode) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainer
                                    },
                                    contentColor = if (isSmartImagePickMode) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            ) {
                                Icon(
                                    Icons.Default.Image,
                                    contentDescription = "Tap an image to crop",
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }

                        // ── SmartScan Button ──────────────────────────────────────────
                        FilledTonalIconButton(
                            onClick = {
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                isEntityExtractMode = true
                                if (detectedEntities.isEmpty() && !isExtractingEntities) {
                                    isExtractingEntities = true
                                    val cachedWords = instantWords?.sourceWords
                                    val scanGeneration = entityScanGeneration
                                    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                        val bmp = screenshot ?: return@launch
                                        val sourceWords = cachedWords ?: InstantOcrScanner.scan(context, bmp)?.words?.sourceWords
                                        if (sourceWords == null) {
                                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                isExtractingEntities = false
                                            }
                                            return@launch
                                        }
                                        val entities = mutableListOf<SmartEntity>()
                                        val urlRegex = android.util.Patterns.WEB_URL.toRegex()
                                        val emailRegex = android.util.Patterns.EMAIL_ADDRESS.toRegex()
                                        val phoneRegexLine = Regex("""(\+?[\d\s\-\(\).]{9,20})""")
                                        val upiRegex = Regex("""[a-zA-Z0-9.\-_]{2,256}@[a-zA-Z]{2,64}""")

                                        sourceWords.groupBy { it.lineIndex }.forEach { (_, lineWords) ->
                                            val lineText = lineWords.joinToString(" ") { it.text }
                                            var left = Float.MAX_VALUE
                                            var top = Float.MAX_VALUE
                                            var right = -Float.MAX_VALUE
                                            var bottom = -Float.MAX_VALUE
                                            lineWords.forEach { w ->
                                                left = min(left, w.bounds.cx - w.bounds.width / 2f)
                                                top = min(top, w.bounds.cy - w.bounds.height / 2f)
                                                right = max(right, w.bounds.cx + w.bounds.width / 2f)
                                                bottom = max(bottom, w.bounds.cy + w.bounds.height / 2f)
                                            }
                                            phoneRegexLine.findAll(lineText).forEach { match ->
                                                val phoneCandidate = match.value.trim()
                                                if (phoneCandidate.count { it.isDigit() } >= 10) {
                                                    val startIdx = match.range.first
                                                    val endIdx = match.range.last + 1
                                                    val ratioStart = startIdx.toFloat() / lineText.length.coerceAtLeast(1)
                                                    val ratioEnd = endIdx.toFloat() / lineText.length.coerceAtLeast(1)
                                                    val entityBounds = android.graphics.RectF(
                                                        left + (ratioStart * (right - left)),
                                                        top,
                                                        left + (ratioEnd * (right - left)),
                                                        bottom
                                                    )
                                                    entities.add(SmartEntity.Phone(phoneCandidate, entityBounds, context.getString(R.string.entity_type_phone)))
                                                }
                                            }
                                        }
                                        sourceWords.forEach { word ->
                                            val txt = word.text.trim()
                                            val wordBounds = android.graphics.RectF(
                                                word.bounds.cx - word.bounds.width / 2f,
                                                word.bounds.cy - word.bounds.height / 2f,
                                                word.bounds.cx + word.bounds.width / 2f,
                                                word.bounds.cy + word.bounds.height / 2f
                                            )
                                            if (emailRegex.matches(txt)) entities.add(SmartEntity.Email(txt, wordBounds, context.getString(R.string.entity_type_email)))
                                            else if (upiRegex.matches(txt)) entities.add(SmartEntity.Upi(txt, wordBounds, context.getString(R.string.entity_type_upi)))
                                            else if (urlRegex.matches(txt)) entities.add(SmartEntity.Url(txt, wordBounds, context.getString(R.string.entity_type_link)))
                                        }
                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                            isExtractingEntities = false
                                            if (scanGeneration == entityScanGeneration) {
                                                detectedEntities = entities
                                            }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.size(44.dp),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = stringResource(R.string.label_smartscan),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // ── More Options Button & Dropdown ────────────────────────────
                        Box(contentAlignment = Alignment.Center) {
                            FilledTonalIconButton(
                                onClick = {
                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                    showMoreToolsMenu = true
                                },
                                modifier = Modifier.size(44.dp),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            ) {
                                Icon(
                                    Icons.Default.MoreVert,
                                    contentDescription = stringResource(R.string.action_more_options),
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            androidx.compose.material3.DropdownMenu(
                                expanded = showMoreToolsMenu,
                                onDismissRequest = { showMoreToolsMenu = false },
                                shape = RoundedCornerShape(20.dp),
                                tonalElevation = 6.dp
                            ) {
                                // QR Scan
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text(stringResource(R.string.label_scan_qr)) },
                                    leadingIcon = { Icon(Icons.Default.QrCode, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        showMoreToolsMenu = false
                                        qrScanBitmap = selectedBitmap ?: screenshot
                                        showQrSheet = true
                                    }
                                )

                                // Fullscreen
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text(stringResource(R.string.label_fullscreen)) },
                                    leadingIcon = { Icon(Icons.Default.Fullscreen, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        showMoreToolsMenu = false
                                        if (screenshot != null) {
                                            val viewW = if (canvasSizePx.width > 0) canvasSizePx.width else screenshot.width
                                            val viewH = if (canvasSizePx.height > 0) canvasSizePx.height else screenshot.height
                                            selectionRect = Rect(0, 0, viewW, viewH)
                                            currentPathPoints.clear()
                                            scope.launch {
                                                selectionAnim.snapTo(0f)
                                                selectionAnim.animateTo(1f, tween(180))
                                                selectedBitmap = screenshot
                                                if (visualSearchMode == VisualSearchMode.INSTANT) {
                                                    isSearching = true
                                                }
                                            }
                                        }
                                    }
                                )

                                // Gallery
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text(stringResource(R.string.label_gallery)) },
                                    leadingIcon = { Icon(painterResource(id = com.ctsnext.app.R.drawable.ic_gallery), contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        showMoreToolsMenu = false
                                        pickImageLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                )

                                // Camera
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text(stringResource(R.string.label_camera)) },
                                    leadingIcon = { Icon(painterResource(id = dev.davidv.translator.R.drawable.camera), contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        showMoreToolsMenu = false
                                        CircleToSearchAccessibilityService.instance?.closeTranslateOverlay()
                                        val cameraIntent = android.content.Intent(context, dev.davidv.translator.MainActivity::class.java)
                                            .putExtra(dev.davidv.translator.MainActivity.EXTRA_OPEN_LIVE_CAMERA, true)
                                            .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                        runCatching {
                                            context.startActivity(cameraIntent)
                                        }.onFailure {
                                            android.widget.Toast.makeText(context, context.getString(R.string.toast_translate_unavailable), android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )

                                // Translate Screen (if a11y)
                                if (CircleToSearchAccessibilityService.instance != null) {
                                    androidx.compose.material3.DropdownMenuItem(
                                        text = { Text(stringResource(R.string.label_translate_screen)) },
                                        leadingIcon = { Icon(painterResource(id = com.ctsnext.app.R.drawable.translate_screen), contentDescription = null, modifier = Modifier.size(20.dp)) },
                                        onClick = {
                                            showMoreToolsMenu = false
                                            translateLiveScreen()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // On-Demand Tap-to-Crop Image capture layer (active ONLY when user arms the image button).
            // Sits above WordSelectionOverlay (0f) so tapping text inside a thumbnail still crops the image,
            // and below Top/Bottom bars (2000f) so tapping the button again or Close exits cleanly.
            if ((isSmartImagePickMode || isPickDragActive) && screenshot != null && !isTranslatorMode && !isEntityExtractMode) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(1900f)
                        .pointerInput(screenshot) {
                            val dragSlop = min(viewConfiguration.touchSlop * 0.45f, 6.dp.toPx())
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                var dragging = false
                                try {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!dragging) {
                                            if (!change.pressed) {
                                                // Clean tap in Image Picker mode -> crop tapped image
                                                handleSmartImagePickTap(down.position)
                                                break
                                            }
                                            if ((change.position - down.position).getDistance() > dragSlop) {
                                                dragging = true
                                                isPickDragActive = true
                                                // Start from exact down.position so zero early scribble pixels are lost
                                                beginCircleDrag(down.position)
                                                moveCircleDrag(change)
                                                change.consume()
                                            }
                                        } else {
                                            if (!change.pressed) {
                                                endCircleDrag()
                                                break
                                            }
                                            moveCircleDrag(change)
                                            change.consume()
                                        }
                                    }
                                } finally {
                                    isPickDragActive = false
                                }
                            }
                        }
                )
            }

            // Phase 44: Smart Entity Extractor Exit Overlay (Full Screen tap capture)
            if (isEntityExtractMode) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(2550f)
                        .pointerInput(Unit) {
                            detectTapGestures {
                                isEntityExtractMode = false
                            }
                        }
                )
            }

            // 4. Selection Actions — Option 2A Labeled Mini-Dock (single adaptive pill, Pin removed).
            // Drawn inside the scaffold content so the bottom sheet always covers it (lower z than the sheet).
            if (selectionRect != null && selectionAnim.value == 1f && !isTranslatorMode) {
                val rect = selectionRect!!
                val density = androidx.compose.ui.platform.LocalDensity.current
                val leftPx = rect.left.toFloat()
                val topPx = rect.top.toFloat()
                val rightPx = rect.right.toFloat()
                val bottomPx = rect.bottom.toFloat()

                val leftDp = with(density) { leftPx.toDp() }
                val topDp = with(density) { topPx.toDp() }
                val rightDp = with(density) { rightPx.toDp() }
                val bottomDp = with(density) { bottomPx.toDp() }

                val selectionBitmapRect = remember(rect, screenshot, canvasSizePx) {
                    val bmp = screenshot ?: return@remember null
                    val viewW = if (canvasSizePx.width > 0) canvasSizePx.width else bmp.width
                    val viewH = if (canvasSizePx.height > 0) canvasSizePx.height else bmp.height
                    val t = fitMapping(viewW.toFloat(), viewH.toFloat(), bmp.width.toFloat(), bmp.height.toFloat())
                    fitCrop(rect, t, bmp.width, bmp.height)
                }

                val selectedRegionText = remember(selectionBitmapRect, instantWords) {
                    val region = selectionBitmapRect ?: return@remember ""
                    val words = instantWords?.sourceWords ?: return@remember ""
                    if (words.isEmpty()) return@remember ""
                    var matched = words.filter { w ->
                        val b = w.bounds
                        b.cx >= region.left && b.cx <= region.right &&
                            b.cy >= region.top && b.cy <= region.bottom
                    }
                    if (matched.isEmpty()) {
                        matched = words.filter { w ->
                            val b = w.bounds
                            val l = b.cx - b.width / 2f
                            val r = b.cx + b.width / 2f
                            val tp = b.cy - b.height / 2f
                            val btm = b.cy + b.height / 2f
                            r >= region.left && l <= region.right && btm >= region.top && tp <= region.bottom
                        }
                    }
                    if (matched.isEmpty()) ""
                    else matched
                        .groupBy { it.lineIndex }
                        .values
                        .joinToString("\n") { lineWords -> lineWords.joinToString(" ") { it.text } }
                        .trim()
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(2000f)
                ) {
                    val screenWidth = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp
                    val screenHeight = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp
                    val centerX = (leftDp + rightDp) / 2
                    val hasSelectionText = selectedRegionText.isNotEmpty() && selectionBitmapRect != null
                    val showSearchCta = visualSearchMode == VisualSearchMode.ASK && !isSearching
                    val maxToolbarWidth = (screenWidth - 16.dp).coerceAtLeast(220.dp)
                    val estimatedWidth = when {
                        hasSelectionText && showSearchCta -> 312.dp
                        hasSelectionText -> 264.dp
                        showSearchCta -> 200.dp
                        else -> 152.dp
                    }.coerceAtMost(maxToolbarWidth)

                    var measuredWidthPx by remember(hasSelectionText, showSearchCta) { mutableStateOf(0) }
                    val effectiveWidthDp = if (measuredWidthPx > 0) {
                        with(density) { measuredWidthPx.toDp() }.coerceAtMost(maxToolbarWidth)
                    } else {
                        estimatedWidth
                    }

                    val pillHeight = 56.dp
                    val aboveY = topDp - pillHeight - 12.dp
                    val belowY = bottomDp + 12.dp
                    val toolbarY = when {
                        aboveY >= 24.dp -> aboveY
                        belowY + pillHeight <= screenHeight - 88.dp -> belowY
                        else -> aboveY.coerceIn(16.dp, (screenHeight - pillHeight - 88.dp).coerceAtLeast(16.dp))
                    }

                    Box(
                        modifier = Modifier
                            .offset(
                                x = (centerX - effectiveWidthDp / 2).coerceIn(
                                    8.dp,
                                    (screenWidth - effectiveWidthDp - 8.dp).coerceAtLeast(8.dp)
                                ),
                                y = toolbarY
                            )
                            .widthIn(max = maxToolbarWidth)
                            .onSizeChanged { measuredWidthPx = it.width },
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.material3.Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.97f),
                            shape = CircleShape,
                            tonalElevation = 6.dp,
                            shadowElevation = 10.dp,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                // Text actions (shown automatically only when OCR detects text inside the drawn shape)
                                if (hasSelectionText && selectionBitmapRect != null) {
                                    // COPY TEXT
                                    SelectionMiniDockAction(
                                        icon = Icons.Default.ContentCopy,
                                        label = "Text",
                                        onClick = {
                                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Selection", selectedRegionText))
                                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                                                android.widget.Toast.makeText(context, "Text copied", android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                            triggerSmoothClose()
                                        }
                                    )

                                    // SELECT TEXT (switches drawn box to interactive word-selection handles)
                                    SelectionMiniDockAction(
                                        icon = Icons.Default.TextFields,
                                        label = "Select",
                                        onClick = {
                                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                            selectionRect = null
                                            selectedBitmap = null
                                            pendingWordSelectRegion = selectionBitmapRect
                                        }
                                    )

                                    // REGION-ONLY TRANSLATE (translates only the selected crop at its exact screen position)
                                    SelectionMiniDockAction(
                                        icon = Icons.Default.Translate,
                                        label = "Translate",
                                        onClick = {
                                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                            val fullBmp = screenshot
                                            val cropBmp = selectedBitmap
                                            val regionRect = selectionBitmapRect
                                            if (fullBmp == null || cropBmp == null || regionRect == null) {
                                                android.widget.Toast.makeText(
                                                    context,
                                                    context.getString(R.string.toast_translate_unavailable),
                                                    android.widget.Toast.LENGTH_SHORT
                                                ).show()
                                                return@SelectionMiniDockAction
                                            }
                                            selectionRect = null
                                            selectedBitmap = null
                                            isSearching = false
                                            isSmartImagePickMode = false
                                            currentPathPoints.clear()
                                            scope.launch {
                                                selectionAnim.snapTo(0f)
                                                val maskedBmp = withContext(Dispatchers.Default) {
                                                    android.graphics.Bitmap.createBitmap(
                                                        fullBmp.width,
                                                        fullBmp.height,
                                                        android.graphics.Bitmap.Config.ARGB_8888
                                                    ).apply {
                                                        val c = android.graphics.Canvas(this)
                                                        c.drawColor(android.graphics.Color.BLACK)
                                                        c.drawBitmap(cropBmp, null, regionRect, null)
                                                    }
                                                }
                                                val translatorService = CircleToSearchAccessibilityService.instance
                                                if (translatorService != null) {
                                                    isTranslatorMode = true
                                                    val started = translatorService.translateCapturedScreen(
                                                        maskedBmp,
                                                        TRANSLATE_HIDE_DELAY_MS,
                                                        onClosed = { isTranslatorMode = false }
                                                    )
                                                    if (started) return@launch
                                                    isTranslatorMode = false
                                                }
                                                isTranslatorMode = true
                                                val startedTranslate = com.ctsnext.app.AssistantTranslateOverlay.start(
                                                    maskedBmp,
                                                    TRANSLATE_HIDE_DELAY_MS
                                                ) {
                                                    isTranslatorMode = false
                                                }
                                                if (!startedTranslate) {
                                                    isTranslatorMode = false
                                                    android.widget.Toast.makeText(
                                                        context,
                                                        context.getString(R.string.toast_translate_unavailable),
                                                        android.widget.Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                        }
                                    )

                                    VerticalDivider(
                                        modifier = Modifier
                                            .height(26.dp)
                                            .padding(horizontal = 2.dp),
                                        thickness = 1.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                    )
                                }

                                // COPY IMAGE
                                SelectionMiniDockAction(
                                    icon = Icons.Default.Image,
                                    label = "Image",
                                    onClick = {
                                        val bmpToCopy = selectedBitmap
                                        if (bmpToCopy != null) {
                                            scope.launch {
                                                try {
                                                    val uri = withContext(Dispatchers.IO) {
                                                        val fileName = "clipboard_selection_${System.currentTimeMillis()}.png"
                                                        val path = ImageUtils.saveBitmap(context, bmpToCopy, fileName)
                                                        val file = java.io.File(path)
                                                        file.parentFile?.listFiles()?.forEach { sibling ->
                                                            if (sibling.name.startsWith("clipboard_selection_") && sibling.name != file.name) {
                                                                runCatching { sibling.delete() }
                                                            }
                                                        }
                                                        androidx.core.content.FileProvider.getUriForFile(
                                                            context,
                                                            "${context.packageName}.fileprovider",
                                                            file
                                                        )
                                                    }
                                                    com.ctsnext.app.OverlayActivity.skipNextCacheClear = true
                                                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                    val clip = android.content.ClipData.newUri(context.contentResolver, "Image", uri)
                                                    clipboard.setPrimaryClip(clip)
                                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                                                        android.widget.Toast.makeText(context, "Image copied", android.widget.Toast.LENGTH_SHORT).show()
                                                    }
                                                    triggerSmoothClose()
                                                } catch (e: Exception) {
                                                    android.util.Log.e("CircleToSearch", "Failed to copy image", e)
                                                    android.widget.Toast.makeText(context, "Failed to copy image", android.widget.Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                    }
                                )

                                // SHARE
                                SelectionMiniDockAction(
                                    icon = Icons.Default.Share,
                                    label = stringResource(R.string.label_share),
                                    onClick = {
                                        val bmpToShare = selectedBitmap
                                        if (bmpToShare != null) {
                                            scope.launch {
                                                try {
                                                    val uri = withContext(Dispatchers.IO) {
                                                        val fileName = "selection_${java.util.UUID.randomUUID()}.png"
                                                        val path = ImageUtils.saveBitmap(context, bmpToShare, fileName)
                                                        val file = java.io.File(path)
                                                        file.parentFile?.listFiles()?.forEach { sibling ->
                                                            if (sibling.name.startsWith("selection_") && sibling.name != file.name) {
                                                                runCatching { sibling.delete() }
                                                            }
                                                        }
                                                        androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                                    }
                                                    com.ctsnext.app.OverlayActivity.skipNextCacheClear = true
                                                    val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                                        type = "image/png"
                                                        putExtra(android.content.Intent.EXTRA_STREAM, uri)
                                                        clipData = android.content.ClipData.newRawUri("Selection", uri)
                                                        addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                        addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    }
                                                    context.startActivity(android.content.Intent.createChooser(shareIntent, context.getString(R.string.share_chooser_title)).apply {
                                                        addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    })
                                                    triggerSmoothClose()
                                                } catch (e: Exception) {
                                                    android.util.Log.e("CircleToSearch", "Failed to share selection", e)
                                                }
                                            }
                                        }
                                    }
                                )

                                // SAVE
                                SelectionMiniDockAction(
                                    icon = Icons.Default.Download,
                                    label = stringResource(R.string.save),
                                    onClick = {
                                        if (selectedBitmap != null) {
                                            val success = ImageUtils.saveToGallery(context, selectedBitmap!!)
                                            if (success) {
                                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                                android.widget.Toast.makeText(context, context.getString(R.string.toast_saved_to_gallery), android.widget.Toast.LENGTH_SHORT).show()
                                                triggerSmoothClose()
                                            } else {
                                                android.widget.Toast.makeText(context, context.getString(R.string.toast_failed_to_save), android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                )

                                // SEARCH (compact circular magnifying lens — explicit tap only in Ask mode)
                                if (showSearchCta) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    androidx.compose.material3.FilledIconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                            isSearching = true
                                        },
                                        modifier = Modifier
                                            .size(42.dp)
                                            .padding(end = 2.dp),
                                        shape = CircleShape,
                                        colors = IconButtonDefaults.filledIconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = stringResource(R.string.action_search_selection),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

        // --- NEW: QR Overlay Chips (High Layer) ---
        if (screenshot != null && !isTranslatorMode) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize().zIndex(2500f)) {
                val screenWidth = maxWidth
                val screenHeight = maxHeight
                val bitmapWidth = screenshot.width.toFloat()
                val bitmapHeight = screenshot.height.toFloat()
                // ContentScale.Fit mapping — chips sit over the letterboxed image, in dp.
                val t = fitMapping(screenWidth.value, screenHeight.value, bitmapWidth, bitmapHeight)

                android.util.Log.d("CircleToSearch", "Rendering QR Chips: count=${detectedQrCodes.size}")
                detectedQrCodes.forEach { qr ->
                    qr.bounds?.let { bounds ->
                        val chipX = t.offsetX + bounds.centerX() * t.scale
                        val chipY = t.offsetY + bounds.centerY() * t.scale
                        val isUrl = qr.result is QrResult.Url

                        // Using a Box with pointerInput to consume taps and prevent circling
                        Box(
                            modifier = Modifier
                                .offset(x = chipX.dp - 22.dp, y = chipY.dp - 22.dp)
                                .size(44.dp)
                                .shadow(8.dp, CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f), CircleShape)
                                .border(1.5.dp, if(isUrl) PixelSelectionBlueLight else MaterialTheme.colorScheme.primary.copy(alpha = 0.65f), CircleShape)
                                .pointerInput(qr) {
                                    detectTapGestures {
                                        selectedQrResult = qr
                                        qrScanBitmap = null 
                                        showQrSheet = true
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.QrCode, 
                                null, 
                                tint = if(isUrl) Color(0xFF1A73E8) else MaterialTheme.colorScheme.primary, 
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        
                        val label = qrResultShortLabel(qr.result, context)
                        if (label.isNotEmpty()) {
                            Surface(
                                modifier = Modifier
                                    .offset(x = chipX.dp + 28.dp, y = chipY.dp - 12.dp)
                                    .pointerInput(qr) {
                                        detectTapGestures {
                                            selectedQrResult = qr
                                            qrScanBitmap = null 
                                            showQrSheet = true
                                        }
                                    },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
                                tonalElevation = 6.dp,
                                shadowElevation = 6.dp,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isUrl) PixelSelectionBlueLight.copy(alpha = 0.55f)
                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                )
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- Phase 44: Smart Entity Extractor Overlay Chips ---
        if (isEntityExtractMode && screenshot != null) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize().zIndex(2600f)) {
                val screenWidth = maxWidth
                val screenHeight = maxHeight
                val bitmapWidth = screenshot.width.toFloat()
                val bitmapHeight = screenshot.height.toFloat()
                // ContentScale.Fit mapping — chips sit over the letterboxed image, in dp.
                val t = fitMapping(screenWidth.value, screenHeight.value, bitmapWidth, bitmapHeight)

                if (isExtractingEntities) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            androidx.compose.material3.CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(16.dp))
                            Text(stringResource(R.string.label_extracting_entities), color = Color.White)
                        }
                    }
                }

                detectedEntities.forEach { entity ->
                    val chipX = t.offsetX + entity.bounds.centerX() * t.scale
                    val chipY = t.offsetY + entity.bounds.centerY() * t.scale

                    // Main Chip Icon
                    Box(
                        modifier = Modifier
                            .offset(x = chipX.dp - 22.dp, y = chipY.dp - 22.dp)
                            .size(44.dp)
                            .shadow(8.dp, CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f), CircleShape)
                            .border(1.5.dp, entity.sourceColor.copy(alpha = 0.85f), CircleShape)
                            .clickable {
                                try {
                                    // Auto-copy clicked content to clipboard
                                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                    val clip = android.content.ClipData.newPlainText(entity.typeName, entity.text)
                                    clipboard.setPrimaryClip(clip)

                                    val intent = when(entity) {
                                        is SmartEntity.Url -> android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(if (!entity.text.startsWith("http")) "http://${entity.text}" else entity.text))
                                        is SmartEntity.Email -> android.content.Intent(android.content.Intent.ACTION_SENDTO, android.net.Uri.parse("mailto:${entity.text}"))
                                        is SmartEntity.Phone -> android.content.Intent(android.content.Intent.ACTION_DIAL, android.net.Uri.parse("tel:${entity.text}"))
                                        is SmartEntity.Upi -> android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("upi://pay?pa=${entity.text}"))
                                    }
                                    intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                    context.startActivity(intent)
                                    isEntityExtractMode = false
                                    triggerSmoothClose()
                                } catch (e: Exception) {}
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(entity.icon, null, tint = entity.sourceColor, modifier = Modifier.size(24.dp))
                    }
                    
                    // Label Chip
                    Surface(
                        modifier = Modifier
                            .offset(x = chipX.dp + 28.dp, y = chipY.dp - 12.dp)
                            .clickable {
                                try {
                                    val intent = when(entity) {
                                        is SmartEntity.Url -> android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(if (!entity.text.startsWith("http")) "http://${entity.text}" else entity.text))
                                        is SmartEntity.Email -> android.content.Intent(android.content.Intent.ACTION_SENDTO, android.net.Uri.parse("mailto:${entity.text}"))
                                        is SmartEntity.Phone -> android.content.Intent(android.content.Intent.ACTION_DIAL, android.net.Uri.parse("tel:${entity.text}"))
                                        is SmartEntity.Upi -> android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("upi://pay?pa=${entity.text}"))
                                    }
                                    intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                    context.startActivity(intent)
                                    isEntityExtractMode = false
                                    triggerSmoothClose()
                                } catch (e: Exception) {}
                            },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
                        tonalElevation = 6.dp,
                        shadowElevation = 6.dp,
                        border = androidx.compose.foundation.BorderStroke(1.dp, entity.sourceColor.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = entity.text,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Input shield while the translator overlay owns the screen: consumes touches so
        // the hidden chrome underneath can't be tapped (module windows sit above this).
        if (isTranslatorMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(4000f)
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            while (true) {
                                val event = awaitPointerEvent()
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
            )
        }

        // QR Code Result Sheet
        if (showQrSheet) {
            // Full-screen invisible overlay to catch "click outside"
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(2500f)
                    .background(Color.Black.copy(alpha = 0.01f)) // Almost invisible but catches taps
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { 
                        showQrSheet = false
                        selectedQrResult = null
                    }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp)
                    .zIndex(3000f),
                contentAlignment = Alignment.BottomCenter
            ) {
                // Ensure BackHandler is active when sheet is shown
                androidx.activity.compose.BackHandler {
                    showQrSheet = false
                    selectedQrResult = null
                }

                QrCodeResultSheet(
                    context = context,
                    bitmap = qrScanBitmap,
                    onDismiss = {
                        showQrSheet = false
                        selectedQrResult = null
                        triggerSmoothClose()
                    },
                    initialResults = detectedQrCodes,
                    initialPage = if (selectedQrResult != null) detectedQrCodes.indexOf(selectedQrResult!!) else 0
                )
            }
        }

        if (showMoreAppsSheet) {
            MoreAppsBottomSheet(
                onDismiss = { showMoreAppsSheet = false },
                onAppSelected = { url ->
                    try {
                        context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(url)).apply { addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK) })
                    } catch (e: Exception) {}
                    showMoreAppsSheet = false
                }
            )
        }

        if (showDonateSheet) {
            DonateBottomSheet(
                onDismiss = { showDonateSheet = false },
                onDonateOptionSelected = { url ->
                    try {
                        context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(url)).apply { addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK) })
                    } catch (e: Exception) {}
                    showDonateSheet = false
                }
            )
        }

        if (showSettingsScreen) {
            SettingsScreen(
                uiPreferences = uiPreferences,
                onDismissRequest = {
                    showSettingsScreen = false
                }
            )
        }

        if (showOcrLangDialog) {
            OcrLanguageDialog(
                onDismiss = {
                    showOcrLangDialog = false
                    val applied = OcrLanguagePreferences.getChecked(context)
                    if (applied != ocrCheckedLanguages) {
                        ocrCheckedLanguages = applied
                        InstantOcrStore.invalidateScansForLanguageChange()
                        ocrScanGeneration++
                        detectedEntities = emptyList()
                        entityScanGeneration++
                    }
                },
                onCheckedChange = { codes ->
                    OcrLanguagePreferences.setChecked(context, codes)
                }
            )
        }
    }
}
}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OcrLanguageDialog(
    onDismiss: () -> Unit,
    onCheckedChange: (Set<String>) -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val checked = remember { mutableStateListOf(*OcrLanguagePreferences.getChecked(context).toTypedArray()) }
    var query by remember { mutableStateOf("") }
    val isAuto = checked.isEmpty()

    val availableLanguages = remember {
        val app = context.applicationContext as? TranslatorApplication
        val catalog = runCatching { app?.languageCatalog }.getOrNull()
        if (catalog == null) {
            emptyList()
        } else {
            catalog.languageRows
                .filter { it.availability.ocrFiles || catalog.installedOcrEngines(it.language.code).isNotEmpty() }
                .map { it.language }
                .sortedWith(compareBy(languageNameComparator()) { it.localizedName() })
        }
    }
    val filtered = remember(availableLanguages, query) {
        val q = query.trim()
        if (q.isEmpty()) availableLanguages
        else availableLanguages.filter {
            it.localizedName().contains(q, ignoreCase = true) ||
                it.code.contains(q, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val dialogView = LocalView.current
        SideEffect {
            val dialogWindow = (dialogView.parent as? DialogWindowProvider)?.window
            if (dialogWindow != null) {
                dialogWindow.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                dialogWindow.attributes = dialogWindow.attributes.apply { dimAmount = 0.32f }
            }
        }
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 32.dp)
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = com.ctsnext.app.R.drawable.ocr),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(modifier = Modifier.size(12.dp))
                    Text(
                        text = stringResource(R.string.ocr_lang_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Text(
                    text = stringResource(R.string.ocr_lang_hint),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp),
                )

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.ocr_lang_search)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Close, contentDescription = null)
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                )

                val selectAuto: () -> Unit = {
                    checked.clear()
                    onCheckedChange(emptySet())
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = selectAuto)
                        .padding(vertical = 6.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.ocr_lang_auto),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = stringResource(R.string.ocr_lang_auto_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                    Checkbox(
                        checked = isAuto,
                        onCheckedChange = { selectAuto() },
                    )
                }

                Text(
                    text = stringResource(R.string.ocr_lang_section),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
                )

                val displayed = filtered.sortedWith(
                    compareBy { if (checked.contains(it.code)) 0 else 1 },
                )
                if (filtered.isEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp),
                        )
                        Spacer(modifier = Modifier.size(12.dp))
                        Text(
                            text = stringResource(R.string.ocr_lang_no_results, query),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp),
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .heightIn(max = minOf(displayed.size * 48 + 8, 200).dp),
                    ) {
                        items(displayed, key = { it.code }) { language ->
                            val isChecked = language.code in checked
                            val toggle: () -> Unit = {
                                if (isChecked) checked.remove(language.code)
                                else checked.add(language.code)
                                onCheckedChange(checked.toSet())
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = toggle)
                                    .padding(vertical = 6.dp)
                                    .animateItem(),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = language.localizedName(),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = language.code.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { toggle() },
                                )
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                ) {
                    if (isAuto) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        TextButton(onClick = selectAuto) {
                            Text(stringResource(R.string.ocr_lang_reset))
                        }
                    }
                    Button(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = stringResource(R.string.ocr_lang_done),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

// --- Phase 44: Smart Entity Extractor Models ---
sealed class SmartEntity(val text: String, val bounds: android.graphics.RectF, val typeName: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val sourceColor: Color) {
    class Url(text: String, bounds: android.graphics.RectF, typeName: String) : SmartEntity(text, bounds, typeName, Icons.Default.Link, Color(0xFF1A73E8))
    class Email(text: String, bounds: android.graphics.RectF, typeName: String) : SmartEntity(text, bounds, typeName, Icons.Default.Email, Color(0xFF1A73E8))
    class Phone(text: String, bounds: android.graphics.RectF, typeName: String) : SmartEntity(text, bounds, typeName, Icons.Default.Phone, Color(0xFF43A047))
    class Upi(text: String, bounds: android.graphics.RectF, typeName: String) : SmartEntity(text, bounds, typeName, Icons.Default.Person, Color(0xFF8E24AA))
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
fun ContainedLoadingIndicatorSample() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        androidx.compose.material3.ContainedLoadingIndicator()
    }
}

@Composable
private fun SelectionMiniDockAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .height(48.dp)
            .widthIn(min = 42.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            maxLines = 1,
            softWrap = false,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
    }
}
