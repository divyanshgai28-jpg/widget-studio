package com.widgetstudio.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

// -----------------------------------------------------------------------------
// 1. LUMINOUS WAVEFORM ANIMATION (Screen 1 Dribbble Hero)
// Multi-layered harmonic fluid waveform with radiant peach-magenta bloom
// -----------------------------------------------------------------------------
@Composable
fun LuminousWaveform(
    modifier: Modifier = Modifier,
    baseColor: Color = Color(0xFFFF6E6A),      // Radiant Peach
    secondaryColor: Color = Color(0xFFE93B81), // Hot Magenta
    accentColor: Color = Color(0xFF8B5CF6),    // Electric Violet
    deepColor: Color = Color(0xFF140F2D)       // Midnight Atmosphere
) {
    val infiniteTransition = rememberInfiniteTransition(label = "WaveformTransition")

    // Phase oscillation
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "WaveformPhase"
    )

    // Breathing pulse scale
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "WaveformPulse"
    )

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val centerX = width / 2f
        val centerY = height * 0.58f

        // 1. Background Ambient Radial Bloom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    secondaryColor.copy(alpha = 0.35f * pulse),
                    baseColor.copy(alpha = 0.22f * pulse),
                    accentColor.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = Offset(centerX, centerY),
                radius = width * 0.65f * pulse
            )
        )

        // 2. Stacked Harmonic Waveform Ribbons (5 Distinct Fluid Layers)
        val layerCount = 6
        for (layer in 0 until layerCount) {
            val layerFraction = layer.toFloat() / (layerCount - 1)
            val layerPhase = phase + layerFraction * PI.toFloat() * 0.8f
            val baseWaveY = centerY + (layerFraction - 0.5f) * height * 0.45f
            val maxAmplitude = (32f + layer * 7f) * pulse

            val path = Path()
            val step = 4f
            var isFirst = true

            var x = 0f
            while (x <= width) {
                // Gaussian envelope to taper off at the screen edges
                val normalizedX = (x - centerX) / (width * 0.38f)
                val envelope = exp(-(normalizedX * normalizedX).toDouble()).toFloat()

                // Harmonic sum of 2 frequencies for organic fluid ripple
                val harmonic1 = sin((x * 0.014f + layerPhase).toDouble()).toFloat()
                val harmonic2 = sin((x * 0.028f - layerPhase * 0.6f).toDouble()).toFloat() * 0.45f
                val y = baseWaveY + (harmonic1 + harmonic2) * maxAmplitude * envelope

                if (isFirst) {
                    path.moveTo(x, y)
                    isFirst = false
                } else {
                    path.lineTo(x, y)
                }
                x += step
            }

            // Layer gradient matching Ronas IT screenshot
            val ribbonColor = when (layer % 3) {
                0 -> baseColor
                1 -> secondaryColor
                else -> accentColor
            }

            drawPath(
                path = path,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        ribbonColor.copy(alpha = 0.65f + 0.3f * (1f - layerFraction)),
                        Color.White.copy(alpha = 0.85f),
                        ribbonColor.copy(alpha = 0.65f + 0.3f * (1f - layerFraction)),
                        Color.Transparent
                    )
                ),
                style = Stroke(
                    width = 4.5f + (layerCount - layer) * 0.8f,
                    cap = StrokeCap.Round
                )
            )
        }

        // 3. Central Luminous Core Orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.75f * pulse),
                    baseColor.copy(alpha = 0.6f * pulse),
                    secondaryColor.copy(alpha = 0.25f),
                    Color.Transparent
                ),
                center = Offset(centerX, centerY),
                radius = width * 0.22f * pulse
            )
        )
    }
}

// -----------------------------------------------------------------------------
// 2. SWIPE TO START INTERACTIVE SLIDER (Screen 1 Dribbble Action Button)
// -----------------------------------------------------------------------------
@Composable
fun SwipeToStartSlider(
    modifier: Modifier = Modifier,
    label: String = "Swipe to start",
    onUnlocked: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val dragOffset = remember { Animatable(0f) }
    var isUnlocked by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(CircleShape)
            .background(Color(0xFF1B1A28)) // Sleek dark pill container
    ) {
        val density = LocalDensity.current
        val trackWidthPx = with(density) { maxWidth.toPx() }
        val buttonSize = 48.dp
        val buttonSizePx = with(density) { buttonSize.toPx() }
        val paddingPx = with(density) { 5.dp.toPx() }
        val maxDragPx = (trackWidthPx - buttonSizePx - paddingPx * 2).coerceAtLeast(0f)

        // 1. Animated Glow Fill Behind the Draggable Button
        val progress = if (maxDragPx > 0f) (dragOffset.value / maxDragPx).coerceIn(0f, 1f) else 0f
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(with(density) { (dragOffset.value + buttonSizePx + paddingPx).toDp() })
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFE93B81).copy(alpha = 0.35f),
                            Color(0xFFFF6E6A).copy(alpha = 0.55f * progress)
                        )
                    )
                )
        )

        // 2. Centered "Swipe to start" Label
        Text(
            text = if (isUnlocked) "Opening Studio..." else label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = (1f - progress * 0.8f).coerceIn(0.2f, 0.95f)),
            letterSpacing = 0.5.sp,
            modifier = Modifier.align(Alignment.Center)
        )

        // 3. Draggable Pill Arrow Circle
        Box(
            modifier = Modifier
                .padding(start = 5.dp)
                .align(Alignment.CenterStart)
                .offset { IntOffset(dragOffset.value.roundToInt(), 0) }
                .size(buttonSize)
                .clip(CircleShape)
                .background(Color.White)
                .pointerInput(maxDragPx, isUnlocked) {
                    if (isUnlocked) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            coroutineScope.launch {
                                if (dragOffset.value >= maxDragPx * 0.72f) {
                                    // Unlock Triggered
                                    isUnlocked = true
                                    dragOffset.animateTo(
                                        targetValue = maxDragPx,
                                        animationSpec = spring(stiffness = 500f)
                                    )
                                    delay(150L)
                                    onUnlocked()
                                } else {
                                    // Snap back
                                    dragOffset.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(dampingRatio = 0.75f, stiffness = 600f)
                                    )
                                }
                            }
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            val newTarget = (dragOffset.value + dragAmount).coerceIn(0f, maxDragPx)
                            coroutineScope.launch {
                                dragOffset.snapTo(newTarget)
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Swipe to start",
                tint = Color(0xFF1B1A28),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// -----------------------------------------------------------------------------
// 3. AUDIO EQUALIZER SOUNDWAVE PLAYER (Screen 3 Dribbble Voice Note)
// -----------------------------------------------------------------------------
@Composable
fun AudioEqualizerPlayer(
    modifier: Modifier = Modifier,
    initialPlaying: Boolean = true
) {
    var isPlaying by remember { mutableStateOf(initialPlaying) }
    var secondsPlayed by remember { mutableIntStateOf(0) }

    val infiniteTransition = rememberInfiniteTransition(label = "EqualizerTransition")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "EqualizerOffset"
    )

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(1000L)
            secondsPlayed = (secondsPlayed + 1) % 31
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF1F1D32),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Play / Pause Circle
            Surface(
                shape = CircleShape,
                color = Color.White,
                modifier = Modifier
                    .size(34.dp)
                    .clickable { isPlaying = !isPlaying }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color(0xFF1F1D32),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // 18 Animated Soundwave Frequency Bars
            val barCount = 18
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                for (i in 0 until barCount) {
                    val baseHeight = 6f
                    val waveAmp = if (isPlaying) {
                        sin((i.toFloat() * 0.5f + waveOffset * 2f * PI.toFloat()).toDouble()).toFloat().let {
                            abs(it) * 16f
                        }
                    } else {
                        ((i % 4) * 3f)
                    }
                    val barHeight = (baseHeight + waveAmp).dp

                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(barHeight)
                            .clip(CircleShape)
                            .background(
                                if (i < (secondsPlayed * barCount / 30)) {
                                    Brush.verticalGradient(listOf(Color(0xFFFF6E6A), Color(0xFFE93B81)))
                                } else {
                                    Brush.verticalGradient(listOf(Color(0xFF6E688A), Color(0xFF4C4765)))
                                }
                            )
                    )
                }
            }

            // Duration 0:30
            val formattedSeconds = String.format("%02d", secondsPlayed)
            Text(
                text = "0:$formattedSeconds",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFB4B0C7)
            )
        }
    }
}

// -----------------------------------------------------------------------------
// 4. FLOATING ANIMATED GEMINI ORB (Screen 3 Dribbble Thinking Entity)
// -----------------------------------------------------------------------------
@Composable
fun GeminiFloatingOrb(
    modifier: Modifier = Modifier,
    statusText: String = "Preparing questions..."
) {
    val infiniteTransition = rememberInfiniteTransition(label = "OrbTransition")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "OrbScale"
    )

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "OrbRotation"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(54.dp),
            contentAlignment = Alignment.Center
        ) {
            // Concentric Glowing Bloom
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                        rotationZ = rotation
                    }
            ) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFF6E6A).copy(alpha = 0.6f),
                            Color(0xFFE93B81).copy(alpha = 0.45f),
                            Color(0xFF8B5CF6).copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    )
                )
            }

            // Inner Capsule Core
            Box(
                modifier = Modifier
                    .size(26.dp, 36.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFFFF9472),
                                Color(0xFFE93B81),
                                Color(0xFF7045E6)
                            )
                        )
                    )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = statusText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFB4B0C7)
        )
    }
}

// -----------------------------------------------------------------------------
// 5. STARBURST NEBULA BACKGROUND (Screen 2 Dribbble "Next Level" Card)
// -----------------------------------------------------------------------------
@Composable
fun StarburstNebulaBackground(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "NebulaTransition")
    val glowPhase by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "NebulaGlow"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Radial glowing gradient placed on the right side of the card
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFF6E6A).copy(alpha = 0.65f * glowPhase),
                    Color(0xFFE93B81).copy(alpha = 0.5f * glowPhase),
                    Color(0xFF8B5CF6).copy(alpha = 0.35f),
                    Color(0xFF1E1738).copy(alpha = 0.1f),
                    Color.Transparent
                ),
                center = Offset(width * 0.85f, height * 0.5f),
                radius = width * 0.7f * glowPhase
            )
        )

        // Starburst Cross Rays
        val starCenterX = width * 0.82f
        val starCenterY = height * 0.5f
        val rayLength = 32f * glowPhase

        drawLine(
            color = Color.White.copy(alpha = 0.75f * glowPhase),
            start = Offset(starCenterX - rayLength, starCenterY),
            end = Offset(starCenterX + rayLength, starCenterY),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round
        )

        drawLine(
            color = Color.White.copy(alpha = 0.75f * glowPhase),
            start = Offset(starCenterX, starCenterY - rayLength),
            end = Offset(starCenterX, starCenterY + rayLength),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round
        )
    }
}
