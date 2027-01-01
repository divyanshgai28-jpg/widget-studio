package com.widgetstudio.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class NebulaVariant {
    AURORA,
    INDIGO_MINT,
    SUNSET_PLUM
}

/**
 * Tactile spring-scale click modifier inspired by Pixel & iOS physics.
 */
fun Modifier.bounceClick(
    enabled: Boolean = true,
    pressedScale: Float = 0.965f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "BounceScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

/**
 * Helper to draw a volumetric Gaussian-soft ellipse using GPU-fast stretched radial gradient.
 * Works identically at 120fps on all Android GPUs (including Samsung Exynos Xclipse / Mali).
 */
private fun DrawScope.drawGlowEllipse(
    centerX: Float,
    centerY: Float,
    radiusX: Float,
    radiusY: Float,
    colors: List<Color>,
    stops: List<Float>? = null
) {
    if (radiusX <= 0f || radiusY <= 0f) return
    withTransform({
        translate(left = centerX, top = centerY)
        scale(scaleX = radiusX, scaleY = radiusY, pivot = Offset.Zero)
    }) {
        val brush = if (stops != null && stops.size == colors.size) {
            val pairs = stops.zip(colors).toTypedArray()
            Brush.radialGradient(*pairs, center = Offset.Zero, radius = 1f)
        } else {
            Brush.radialGradient(colors = colors, center = Offset.Zero, radius = 1f)
        }
        drawCircle(
            brush = brush,
            radius = 1f,
            center = Offset.Zero
        )
    }
}

/**
 * Draws a crisp, curved 4-point Gemini-style astroid star path.
 */
private fun buildFourPointStarPath(
    cx: Float,
    cy: Float,
    outerRadius: Float,
    innerCurveFactor: Float = 0.2f
): Path {
    val c = outerRadius * innerCurveFactor
    return Path().apply {
        moveTo(cx, cy - outerRadius)
        quadraticTo(cx + c, cy - c, cx + outerRadius, cy)
        quadraticTo(cx + c, cy + c, cx, cy + outerRadius)
        quadraticTo(cx - c, cy + c, cx - outerRadius, cy)
        quadraticTo(cx - c, cy - c, cx, cy - outerRadius)
        close()
    }
}

/**
 * Screen 1 Hero Animation: Sculpted vertical stack of volumetric coral-magenta-violet aurora ribbons
 * matching the exact organic glowing silhouette of the Ronas IT design.
 */
@Composable
fun AuroraWaveStack(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "AuroraWaveTransition")

    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "AuroraPhase"
    )

    val breath by infiniteTransition.animateFloat(
        initialValue = 0.93f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "AuroraBreath"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val stackCenterY = h * 0.54f
        val maxStackHalfW = minOf(w * 0.44f, 340.dp.toPx() * 0.48f)

        // 1. Deep atmospheric halo enveloping the aurora stack
        drawGlowEllipse(
            centerX = cx,
            centerY = stackCenterY + h * 0.04f,
            radiusX = maxStackHalfW * 1.48f * breath,
            radiusY = h * 0.52f * breath,
            colors = listOf(
                Color(0x99E93B81),
                Color(0x667C3AED),
                Color(0x2843235C),
                Color.Transparent
            ),
            stops = listOf(0f, 0.46f, 0.78f, 1f)
        )

        // Upper plum-violet bloom
        drawGlowEllipse(
            centerX = cx,
            centerY = stackCenterY - h * 0.2f,
            radiusX = maxStackHalfW * 1.1f,
            radiusY = h * 0.28f,
            colors = listOf(
                Color(0x668B5CF6),
                Color(0x26C026D3),
                Color.Transparent
            )
        )

        // Lower violet-peach glow pool near the slider
        drawGlowEllipse(
            centerX = cx,
            centerY = h * 0.88f,
            radiusX = maxStackHalfW * 1.4f,
            radiusY = h * 0.26f,
            colors = listOf(
                Color(0x66D9468F),
                Color(0x448B5CF6),
                Color.Transparent
            )
        )

        // 2. Sculpted organic ribbon stack (11 horizontal volumetric layers)
        // Profile widths trace the iconic tapered voice/flame silhouette from the reference
        data class RibbonLayer(
            val yFrac: Float,      // Vertical fraction inside canvas
            val widthFrac: Float,  // Relative half-width
            val heightFrac: Float, // Vertical thickness
            val driftFreq: Float,
            val phaseOffset: Float,
            val lobeAsymmetry: Float
        )

        val layers = listOf(
            RibbonLayer(0.11f, 0.13f, 0.032f, 1f, 0.0f, 0.0f),
            RibbonLayer(0.20f, 0.30f, 0.044f, 1f, 0.6f, 0.05f),
            RibbonLayer(0.27f, 0.50f, 0.056f, 1f, 1.2f, -0.06f),
            RibbonLayer(0.35f, 0.62f, 0.072f, 1f, 1.9f, 0.07f),
            RibbonLayer(0.43f, 0.90f, 0.088f, 1f, 2.5f, -0.08f),
            RibbonLayer(0.51f, 0.72f, 0.095f, 1f, 3.1f, 0.06f),
            RibbonLayer(0.59f, 0.96f, 0.105f, 1f, 3.8f, -0.05f),
            RibbonLayer(0.67f, 0.88f, 0.112f, 1f, 4.4f, 0.07f),
            RibbonLayer(0.75f, 0.76f, 0.100f, 1f, 5.0f, -0.04f),
            RibbonLayer(0.83f, 0.60f, 0.090f, 1f, 5.6f, 0.03f),
            RibbonLayer(0.91f, 0.42f, 0.080f, 1f, 6.1f, 0.0f)
        )

        layers.forEachIndexed { idx, layer ->
            val wave1 = sin(phase * layer.driftFreq + layer.phaseOffset)
            val wave2 = cos(phase + layer.phaseOffset * 1.4f)
            val swayX = wave1 * maxStackHalfW * (0.045f + (idx % 3) * 0.015f)
            val pulseW = 1f + wave2 * 0.11f
            val pulseH = 1f + wave1 * 0.12f

            val ly = h * layer.yFrac + wave2 * h * 0.008f
            val rx = maxStackHalfW * layer.widthFrac * pulseW * breath
            val ry = h * layer.heightFrac * pulseH

            // Outer magenta-violet atmospheric bleed
            drawGlowEllipse(
                centerX = cx + swayX,
                centerY = ly,
                radiusX = rx * 1.24f,
                radiusY = ry * 1.65f,
                colors = listOf(
                    Color(0xBBFF3E88),
                    Color(0x70A855F7),
                    Color.Transparent
                ),
                stops = listOf(0f, 0.56f, 1f)
            )

            // Main sculpted coral-peach-rose luminous ribbon
            val coreColor = if (idx in 4..8) Color(0xFFFF6E5C) else Color(0xFFFF5F83)
            val midColor = if (idx in 3..7) Color(0xFFFF3F7A) else Color(0xFFE93B81)
            val edgeColor = Color(0xFF9333EA)

            drawGlowEllipse(
                centerX = cx + swayX,
                centerY = ly,
                radiusX = rx,
                radiusY = ry,
                colors = listOf(
                    coreColor.copy(alpha = 0.96f),
                    midColor.copy(alpha = 0.88f),
                    edgeColor.copy(alpha = 0.25f),
                    Color.Transparent
                ),
                stops = listOf(0f, 0.55f, 0.84f, 1f)
            )

            // Organic secondary offset sub-lobes for natural rippling contours
            if (layer.widthFrac >= 0.45f) {
                val lobeOffset = rx * (0.38f + layer.lobeAsymmetry)
                drawGlowEllipse(
                    centerX = cx + swayX - lobeOffset,
                    centerY = ly + ry * 0.08f * wave1,
                    radiusX = rx * 0.54f,
                    radiusY = ry * 0.84f,
                    colors = listOf(
                        Color(0xEEFF5386),
                        Color(0x88E93B81),
                        Color.Transparent
                    ),
                    stops = listOf(0f, 0.58f, 1f)
                )
                drawGlowEllipse(
                    centerX = cx + swayX + lobeOffset,
                    centerY = ly - ry * 0.08f * wave2,
                    radiusX = rx * 0.52f,
                    radiusY = ry * 0.82f,
                    colors = listOf(
                        Color(0xEEFF6B72),
                        Color(0x88C026D3),
                        Color.Transparent
                    ),
                    stops = listOf(0f, 0.58f, 1f)
                )
            }

            // Bright incandescent seam in the heart of the central stack
            if (idx in 4..8) {
                drawGlowEllipse(
                    centerX = cx + swayX * 0.6f,
                    centerY = ly,
                    radiusX = rx * 0.42f,
                    radiusY = ry * 0.46f,
                    colors = listOf(
                        Color(0xCCFFAEA1),
                        Color(0x66FF5B6E),
                        Color.Transparent
                    )
                )
            }
        }
    }
}

/**
 * Interactive "Swipe to start" control matching Screen 1 with luminous trail,
 * subtle label shimmer, spring physics, haptic tick, and tap-to-auto-slide fallback.
 */
@Composable
fun SwipeToStartControl(
    modifier: Modifier = Modifier,
    label: String = "Swipe to start",
    onUnlocked: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val dragOffset = remember { Animatable(0f) }
    var isUnlocked by remember { mutableStateOf(false) }
    var crossedThreshold by remember { mutableStateOf(false) }

    val shimmerTransition = rememberInfiniteTransition(label = "SwipeShimmer")
    val shimmerX by shimmerTransition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ShimmerX"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp)
            .clip(CircleShape)
            .background(Color(0xFF171426).copy(alpha = 0.88f))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.06f))
                ),
                shape = CircleShape
            )
    ) {
        val density = LocalDensity.current
        val trackWidthPx = with(density) { maxWidth.toPx() }
        val thumbSize = 50.dp
        val thumbSizePx = with(density) { thumbSize.toPx() }
        val insetPx = with(density) { 6.dp.toPx() }
        val maxDragPx = (trackWidthPx - thumbSizePx - insetPx * 2f).coerceAtLeast(1f)
        val progress = (dragOffset.value / maxDragPx).coerceIn(0f, 1f)

        // Luminous gradient progress trail
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(with(density) { (dragOffset.value + thumbSizePx + insetPx * 2f).toDp() })
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF8B5CF6).copy(alpha = 0.30f * progress),
                            Color(0xFFE93B81).copy(alpha = 0.50f * progress),
                            Color(0xFFFF7A68).copy(alpha = 0.65f * progress)
                        )
                    )
                )
        )

        // Center text with animated shimmer sweep
        val labelBrush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.62f),
                Color.White,
                Color.White.copy(alpha = 0.62f)
            ),
            start = Offset(trackWidthPx * (shimmerX - 0.25f), 0f),
            end = Offset(trackWidthPx * (shimmerX + 0.25f), 0f)
        )
        Text(
            text = if (isUnlocked) "Opening Studio…" else label,
            style = MaterialTheme.typography.titleSmall.copy(
                brush = labelBrush,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.2.sp
            ),
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer { alpha = (1f - progress * 0.9f).coerceIn(0.15f, 1f) }
        )

        // Draggable white circular thumb (also supports single tap for accessibility)
        Box(
            modifier = Modifier
                .padding(start = 6.dp)
                .align(Alignment.CenterStart)
                .offset { IntOffset(dragOffset.value.roundToInt(), 0) }
                .size(thumbSize)
                .shadow(elevation = 6.dp, shape = CircleShape, clip = false)
                .clip(CircleShape)
                .background(Color.White)
                .clickable(enabled = !isUnlocked) {
                    isUnlocked = true
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    coroutineScope.launch {
                        dragOffset.animateTo(
                            targetValue = maxDragPx,
                            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
                        )
                        delay(120L)
                        onUnlocked()
                    }
                }
                .pointerInput(maxDragPx, isUnlocked) {
                    if (isUnlocked) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            coroutineScope.launch {
                                if (dragOffset.value >= maxDragPx * 0.68f) {
                                    isUnlocked = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    dragOffset.animateTo(
                                        targetValue = maxDragPx,
                                        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)
                                    )
                                    delay(120L)
                                    onUnlocked()
                                } else {
                                    crossedThreshold = false
                                    dragOffset.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)
                                    )
                                }
                            }
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            val target = (dragOffset.value + dragAmount).coerceIn(0f, maxDragPx)
                            if (target >= maxDragPx * 0.68f && !crossedThreshold) {
                                crossedThreshold = true
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            } else if (target < maxDragPx * 0.64f) {
                                crossedThreshold = false
                            }
                            coroutineScope.launch {
                                dragOffset.snapTo(target)
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = label,
                tint = Color(0xFF171426),
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

/**
 * Screen 2 Hero Banner Background: Deep atmospheric nebula mesh with a glowing curved
 * 4-point astroid star gently breathing on the right side (matching the Dribbble hero card).
 */
@Composable
fun NebulaSparkleCardBackground(
    variant: NebulaVariant = NebulaVariant.AURORA,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "NebulaCardTransition")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "NebulaDrift"
    )
    val starBreath by infiniteTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "StarBreath"
    )

    val palette = when (variant) {
        NebulaVariant.AURORA -> listOf(
            Color(0xFF1A1533), // Base deep indigo
            Color(0xFF7B4DFF), // Violet cloud
            Color(0xFFE93B81), // Magenta cloud
            Color(0xFFFF7A68), // Warm coral star bloom
            Color(0xFFFFD8CC)  // Star incandescent center
        )
        NebulaVariant.INDIGO_MINT -> listOf(
            Color(0xFF111D2C),
            Color(0xFF4F46E5),
            Color(0xFF0EA5A4),
            Color(0xFF5EEAD4),
            Color(0xFFE6FFFA)
        )
        NebulaVariant.SUNSET_PLUM -> listOf(
            Color(0xFF231325),
            Color(0xFF9333EA),
            Color(0xFFF43F5E),
            Color(0xFFFB923C),
            Color(0xFFFFEDD5)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Base deep gradient
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(palette[0], palette[0].copy(red = palette[0].red * 1.25f, blue = palette[0].blue * 1.15f)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        // Drifting violet/indigo upper-right cloud
        drawGlowEllipse(
            centerX = w * (0.58f + drift * 0.08f),
            centerY = h * (0.28f + drift * 0.06f),
            radiusX = w * 0.45f,
            radiusY = h * 0.72f,
            colors = listOf(palette[1].copy(alpha = 0.72f), palette[1].copy(alpha = 0.18f), Color.Transparent)
        )

        // Drifting magenta lower-middle wave cloud
        drawGlowEllipse(
            centerX = w * (0.48f - drift * 0.06f),
            centerY = h * (0.95f - drift * 0.08f),
            radiusX = w * 0.48f,
            radiusY = h * 0.68f,
            colors = listOf(palette[2].copy(alpha = 0.78f), palette[2].copy(alpha = 0.15f), Color.Transparent)
        )

        // Soft lavender/highlight sheen top-left
        drawGlowEllipse(
            centerX = w * 0.15f,
            centerY = h * 0.1f,
            radiusX = w * 0.35f,
            radiusY = h * 0.55f,
            colors = listOf(palette[1].copy(alpha = 0.25f), Color.Transparent)
        )

        // Curved 4-point Gemini astroid star on the right
        val starX = w * 0.80f
        val starY = h * 0.56f
        val starRadius = minOf(w * 0.17f, h * 0.40f) * starBreath

        // Star ambient coral halo
        drawGlowEllipse(
            centerX = starX,
            centerY = starY,
            radiusX = starRadius * 1.9f,
            radiusY = starRadius * 1.9f,
            colors = listOf(
                palette[3].copy(alpha = 0.68f),
                palette[2].copy(alpha = 0.42f),
                Color.Transparent
            )
        )

        withTransform({
            rotate(degrees = (drift - 0.5f) * 10f, pivot = Offset(starX, starY))
        }) {
            val outerStar = buildFourPointStarPath(starX, starY, starRadius * 1.05f, 0.22f)
            drawPath(
                path = outerStar,
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette[4].copy(alpha = 0.96f),
                        palette[3].copy(alpha = 0.88f),
                        palette[2].copy(alpha = 0.65f),
                        palette[1].copy(alpha = 0.15f)
                    ),
                    center = Offset(starX, starY),
                    radius = starRadius * 1.1f
                )
            )
        }
    }
}

/**
 * Header gradient emblem with crisp 4-point curved star (matching Screen 2's top-left avatar badge).
 */
@Composable
fun GradientSparkleEmblem(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "EmblemTransition")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "EmblemPulse"
    )

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFCBB6FF),
                        Color(0xFFE7B6F5),
                        Color(0xFFFFC1B0)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(120f, 120f)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize(0.54f)
                .graphicsLayer {
                    scaleX = glowPulse
                    scaleY = glowPulse
                }
        ) {
            val r = minOf(this.size.width, this.size.height) * 0.5f
            val path = buildFourPointStarPath(this.size.width / 2f, this.size.height / 2f, r, 0.22f)
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF6D28D9), Color(0xFFB83280))
                )
            )
        }
    }
}

/**
 * Screen 3 Thinking Entity: Smooth glowing vertical hourglass / capsule metaball
 * that morphs fluidly while Gemini synthesizes a widget blueprint.
 */
@Composable
fun GeminiMorphCore(
    modifier: Modifier = Modifier,
    customStatusText: String? = null
) {
    val transition = rememberInfiniteTransition(label = "MorphCore")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "MorphPhase"
    )
    val breathe by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "MorphBreathe"
    )

    val stages = remember {
        listOf(
            "Understanding your prompt…",
            "Designing layout & colors…",
            "Crafting widget blueprint…"
        )
    }
    var stageIdx by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1800L)
            stageIdx = (stageIdx + 1) % stages.size
        }
    }

    val statusText = customStatusText ?: stages[stageIdx]

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(modifier = Modifier.size(width = 76.dp, height = 84.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val separation = 10.dp.toPx() + sin(phase) * 3.5.dp.toPx()
            val topR = (13.dp.toPx() + cos(phase) * 1.8.dp.toPx()) * breathe
            val botR = (14.dp.toPx() - cos(phase) * 1.8.dp.toPx()) * breathe

            // Soft diffused outer aura halo
            drawGlowEllipse(
                centerX = cx,
                centerY = cy,
                radiusX = 34.dp.toPx() * breathe,
                radiusY = 40.dp.toPx() * breathe,
                colors = listOf(
                    Color(0x88E93B81),
                    Color(0x558B5CF6),
                    Color.Transparent
                )
            )

            // Smooth vertical pinched capsule / peanut silhouette via bezier path
            val topY = cy - separation
            val botY = cy + separation
            val waistX = 8.dp.toPx() + sin(phase) * 2.dp.toPx()

            val bodyPath = Path().apply {
                moveTo(cx, topY - topR)
                cubicTo(cx + topR * 1.1f, topY - topR, cx + topR, topY + topR * 0.4f, cx + waistX, cy)
                cubicTo(cx + botR, botY - botR * 0.4f, cx + botR * 1.1f, botY + botR, cx, botY + botR)
                cubicTo(cx - botR * 1.1f, botY + botR, cx - botR, botY - botR * 0.4f, cx - waistX, cy)
                cubicTo(cx - topR, topY + topR * 0.4f, cx - topR * 1.1f, topY - topR, cx, topY - topR)
                close()
            }

            // Outer violet-magenta glow shell
            drawPath(
                path = bodyPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF9B6BFF),
                        Color(0xFFD946EF),
                        Color(0xFFFF4D7D),
                        Color(0xFF8B5CF6)
                    ),
                    startY = topY - topR,
                    endY = botY + botR
                )
            )

            // Warm coral inner glowing cores
            drawGlowEllipse(
                centerX = cx,
                centerY = topY + 2.dp.toPx(),
                radiusX = topR * 0.78f,
                radiusY = topR * 0.72f,
                colors = listOf(Color(0xEEFF9A76), Color(0x99FF5D7A), Color.Transparent)
            )
            drawGlowEllipse(
                centerX = cx,
                centerY = botY - 2.dp.toPx(),
                radiusX = botR * 0.75f,
                radiusY = botR * 0.68f,
                colors = listOf(Color(0xEEFF7A6B), Color(0x99E93B81), Color.Transparent)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        AnimatedContent(
            targetState = statusText,
            transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(200)) },
            label = "MorphStatus"
        ) { text ->
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Crisp animated 4-point sparkle icon vector drawable in Compose.
 */
@Composable
fun FourPointSparkleIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(16.dp)
) {
    Canvas(modifier = modifier) {
        val r = minOf(size.width, size.height) * 0.5f
        val path = buildFourPointStarPath(size.width / 2f, size.height / 2f, r, 0.2f)
        drawPath(path = path, color = tint)
    }
}
