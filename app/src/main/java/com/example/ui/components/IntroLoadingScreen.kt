package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.model.AppLanguage
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Beta 3 Intro First Loading Screen displayed on cold start while Darkroom LUTs,
 * sample assets, and Room project workspace warm up. Adapts cleanly across portrait,
 * landscape, and Android 17 multi-window resize bounds.
 */
@Composable
fun IntroLoadingScreen(
    isWorkspaceReady: Boolean,
    lang: AppLanguage = AppLanguage.SYSTEM,
    durationMs: Long = 1400L,
    autoDismiss: Boolean = true,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val latestOnFinished by rememberUpdatedState(onFinished)
    val latestReady by rememberUpdatedState(isWorkspaceReady)

    var targetProgress by rememberSaveable { mutableFloatStateOf(0.14f) }
    var entranceTriggered by rememberSaveable { mutableStateOf(false) }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "intro_loading_progress"
    )
    val emblemScale by animateFloatAsState(
        targetValue = if (entranceTriggered) 1f else 0.84f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
        label = "intro_emblem_scale"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (entranceTriggered) 1f else 0f,
        animationSpec = tween(durationMillis = 340),
        label = "intro_content_alpha"
    )

    LaunchedEffect(autoDismiss, durationMs) {
        entranceTriggered = true
        if (!autoDismiss) {
            if (targetProgress < 0.68f) {
                targetProgress = 0.68f
            }
            return@LaunchedEffect
        }
        val step1Ms = (durationMs * 0.30f).toLong().coerceAtLeast(160L)
        val step2Ms = (durationMs * 0.42f).toLong().coerceAtLeast(220L)
        if (targetProgress < 0.52f) {
            delay(step1Ms)
            targetProgress = 0.52f
        }
        if (targetProgress < 0.86f) {
            delay(step2Ms)
            targetProgress = 0.86f
        }

        var waitedMs = 0L
        while (!latestReady && waitedMs < 900L) {
            delay(80L)
            waitedMs += 80L
        }
        targetProgress = 1.0f
        delay(300L)
        latestOnFinished()
    }

    val statusText = when {
        animatedProgress < 0.48f -> AppStrings.introLoadingPresets(lang)
        animatedProgress < 0.84f -> AppStrings.introWarmingEngine(lang)
        else -> AppStrings.introWorkspaceReady(lang)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBackground)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentCyan.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.25f, size.height * 0.22f),
                        radius = size.maxDimension * 0.58f
                    ),
                    center = Offset(size.width * 0.25f, size.height * 0.22f),
                    radius = size.maxDimension * 0.58f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentPurple.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.82f, size.height * 0.78f),
                        radius = size.maxDimension * 0.54f
                    ),
                    center = Offset(size.width * 0.82f, size.height * 0.78f),
                    radius = size.maxDimension * 0.54f
                )
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("intro_loading_screen")
    ) {
        val isLandscape = maxWidth > maxHeight

        if (isLandscape) {
            val adaptiveEmblemSize = (maxHeight * 0.42f).coerceIn(96.dp, 136.dp)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .graphicsLayer { alpha = contentAlpha },
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IntroLensEmblem(
                        emblemSize = adaptiveEmblemSize,
                        modifier = Modifier.graphicsLayer {
                            scaleX = emblemScale
                            scaleY = emblemScale
                        }
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IntroBrandHeader(lang = lang, centered = false)
                        IntroProgressSection(
                            progress = animatedProgress,
                            statusText = statusText,
                            lang = lang,
                            onSkip = onFinished
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp)
                    .graphicsLayer { alpha = contentAlpha },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IntroBeta3Chip(lang = lang)
                    IntroSkipAction(lang = lang, onSkip = onFinished)
                }

                Column(
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    IntroLensEmblem(
                        emblemSize = 152.dp,
                        modifier = Modifier.graphicsLayer {
                            scaleX = emblemScale
                            scaleY = emblemScale
                        }
                    )
                    IntroBrandHeader(lang = lang, centered = true)
                }

                IntroProgressSection(
                    progress = animatedProgress,
                    statusText = statusText,
                    lang = lang,
                    onSkip = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .padding(bottom = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun IntroBeta3Chip(lang: AppLanguage) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(StudioSurface.copy(alpha = 0.85f))
            .border(1.dp, AccentCyan.copy(alpha = 0.40f), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("intro_beta3_badge"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = AccentCyan,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = AppStrings.introBeta3Badge(lang),
            color = AccentCyan,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun IntroSkipAction(
    lang: AppLanguage,
    onSkip: () -> Unit
) {
    val skipInteraction = remember { MutableInteractionSource() }
    TextButton(
        onClick = onSkip,
        interactionSource = skipInteraction,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .pressBounce(skipInteraction, pressedScale = 0.94f)
            .testTag("intro_skip_button")
    ) {
        Text(
            text = AppStrings.introSkipButton(lang),
            color = TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = AppStrings.introSkipButton(lang),
            tint = TextSecondary,
            modifier = Modifier.size(15.dp)
        )
    }
}

@Composable
private fun IntroBrandHeader(
    lang: AppLanguage,
    centered: Boolean
) {
    Column(
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (!centered) {
            IntroBeta3Chip(lang = lang)
            Spacer(modifier = Modifier.height(2.dp))
        }
        Text(
            text = "LUMINA",
            color = TextPrimary,
            fontSize = if (centered) 34.sp else 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 5.sp,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
            modifier = Modifier.testTag("intro_brand_title")
        )
        Text(
            text = AppStrings.introBrandSubtitle(lang),
            color = TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "v${BuildConfig.VERSION_NAME} • Build ${BuildConfig.VERSION_CODE}",
            color = AccentAmber.copy(alpha = 0.92f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun IntroLensEmblem(
    emblemSize: Dp,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "intro_lens_anim")
    val outerAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "intro_outer_orbit"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "intro_pulse"
    )

    Box(
        modifier = modifier.size(emblemSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AccentCyan.copy(alpha = 0.24f), Color.Transparent),
                    center = center,
                    radius = radius * pulse
                ),
                radius = radius * pulse,
                center = center
            )

            rotate(degrees = outerAngle, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            AccentCyan,
                            AccentPurple,
                            AccentCyan.copy(alpha = 0.12f),
                            AccentAmber,
                            AccentCyan
                        )
                    ),
                    startAngle = 0f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius * 0.88f, center.y - radius * 0.88f),
                    size = Size(radius * 1.76f, radius * 1.76f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            rotate(degrees = -outerAngle * 0.65f, pivot = center) {
                drawArc(
                    color = AccentPurple.copy(alpha = 0.55f),
                    startAngle = 40f,
                    sweepAngle = 200f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius * 0.72f, center.y - radius * 0.72f),
                    size = Size(radius * 1.44f, radius * 1.44f),
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        Box(
            modifier = Modifier
                .size(emblemSize * 0.48f)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(StudioCard, StudioSurface)
                    )
                )
                .border(1.5.dp, AccentCyan.copy(alpha = 0.65f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Camera,
                contentDescription = AppStrings.introBrandSubtitle(AppLanguage.ENGLISH),
                tint = AccentCyan,
                modifier = Modifier.size(emblemSize * 0.25f)
            )
        }
    }
}

@Composable
private fun IntroProgressSection(
    progress: Float,
    statusText: String,
    lang: AppLanguage,
    onSkip: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    val percent = (clamped * 100f).roundToInt().coerceIn(0, 100)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(StudioCard.copy(alpha = 0.86f))
            .border(1.dp, StudioBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedContent(
                targetState = statusText,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                modifier = Modifier.weight(1f),
                label = "intro_status_anim"
            ) { label ->
                Text(
                    text = label,
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("intro_status_text")
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "$percent%",
                color = AccentCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(StudioSurface)
                .testTag("intro_progress_bar")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped.coerceAtLeast(0.04f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(AccentCyan, AccentPurple)
                        )
                    )
            )
        }

        if (onSkip != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IntroSkipAction(lang = lang, onSkip = onSkip)
            }
        }
    }
}
