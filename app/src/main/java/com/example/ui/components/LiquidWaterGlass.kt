package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LiquidAqua
import com.example.ui.theme.LiquidGlassCaustic
import com.example.ui.theme.LiquidGlassInnerBevel
import com.example.ui.theme.LiquidGlassRimAqua
import com.example.ui.theme.LiquidGlassRimBright
import com.example.ui.theme.LiquidGlassRimWarm
import com.example.ui.theme.LiquidGlassSurfaceBottom
import com.example.ui.theme.LiquidGlassSurfaceMid
import com.example.ui.theme.LiquidGlassSurfaceTop
import com.example.ui.theme.LiquidIce
import com.example.ui.theme.LiquidWaveCrest
import com.example.ui.theme.LiquidWaveDeep
import com.example.ui.theme.LiquidWaveMid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Multi-layer Liquid Water Glass modifier providing:
 * - Translucent refractive aquatic gradient body
 * - Drifting caustic light sheen band
 * - Arched upper meniscus glass reflection
 * - Chromatic/prismatic dual-bevel rim highlight
 */
fun Modifier.liquidWaterGlass(
    shape: Shape,
    cornerRadius: Dp = 24.dp,
    tintColor: Color = Color.Transparent,
    borderWidth: Dp = 1.4.dp,
    accentRimColor: Color = LiquidGlassRimAqua,
    warmRimColor: Color = LiquidGlassRimWarm,
    sheenSpeedMs: Int = 6500,
    enableAnimatedSheen: Boolean = true,
    surfaceAlphaScale: Float = 1f,
    glossIntensity: Float = 1f
): Modifier = composed {
    val sheenProgress = if (enableAnimatedSheen) {
        val transition = rememberInfiniteTransition(label = "LiquidGlassSheen")
        val anim by transition.animateFloat(
            initialValue = -0.6f,
            targetValue = 1.6f,
            animationSpec = infiniteRepeatable(
                animation = tween(sheenSpeedMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sheenOffset"
        )
        anim
    } else {
        0.28f
    }

    this
        .clip(shape)
        .drawWithContent {
            val w = size.width
            val h = size.height
            val rPx = cornerRadius.toPx().coerceAtMost(minOf(w, h) / 2f)
            val strokePx = borderWidth.toPx()

            val glassPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(Offset.Zero, size),
                        cornerRadius = CornerRadius(rPx, rPx)
                    )
                )
            }

            // 1. Translucent aquatic glass fill
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        LiquidGlassSurfaceTop.copy(alpha = (0.20f * surfaceAlphaScale).coerceIn(0f, 1f)),
                        LiquidGlassSurfaceMid.copy(alpha = (0.09f * surfaceAlphaScale).coerceIn(0f, 1f)),
                        LiquidGlassSurfaceBottom.copy(alpha = (0.26f * surfaceAlphaScale).coerceIn(0f, 1f))
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                cornerRadius = CornerRadius(rPx, rPx)
            )

            // Optional active/accent tint wash
            if (tintColor.alpha > 0f) {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            tintColor,
                            tintColor.copy(alpha = tintColor.alpha * 0.35f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.2f, h * 0.1f),
                        radius = maxOf(w, h) * 0.95f
                    ),
                    cornerRadius = CornerRadius(rPx, rPx)
                )
            }

            // 2. Curved top liquid meniscus lens reflection
            clipPath(glassPath) {
                val glossHeight = h * 0.48f
                drawOval(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            LiquidIce.copy(alpha = (0.24f * glossIntensity).coerceIn(0f, 1f)),
                            LiquidAqua.copy(alpha = (0.08f * glossIntensity).coerceIn(0f, 1f)),
                            Color.Transparent
                        ),
                        startY = -glossHeight * 0.3f,
                        endY = glossHeight
                    ),
                    topLeft = Offset(-w * 0.15f, -glossHeight * 0.42f),
                    size = Size(w * 1.3f, glossHeight * 1.15f)
                )

                // 3. Drifting liquid specular caustic sheen band
                val bandCenterX = w * sheenProgress
                val bandWidth = w * 0.42f
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            LiquidGlassCaustic.copy(alpha = 0.08f * glossIntensity),
                            Color.White.copy(alpha = 0.17f * glossIntensity),
                            LiquidAqua.copy(alpha = 0.09f * glossIntensity),
                            Color.Transparent
                        ),
                        start = Offset(bandCenterX - bandWidth, 0f),
                        end = Offset(bandCenterX + bandWidth * 0.65f, h * 0.85f)
                    )
                )

                // 4. Bottom subtle aquatic caustic bounce glow
                drawOval(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            LiquidAqua.copy(alpha = 0.10f * glossIntensity)
                        ),
                        startY = h * 0.62f,
                        endY = h * 1.05f
                    ),
                    topLeft = Offset(w * 0.06f, h * 0.68f),
                    size = Size(w * 0.88f, h * 0.45f)
                )
            }

            // 5. Render actual child content sharply on top of the glass body
            drawContent()

            // 6. Outer prismatic liquid rim (top-left bright specular -> aqua -> warm dispersion)
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        LiquidGlassRimBright,
                        accentRimColor,
                        LiquidGlassInnerBevel.copy(alpha = 0.18f),
                        warmRimColor,
                        LiquidGlassRimAqua.copy(alpha = 0.55f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                topLeft = Offset(strokePx / 2f, strokePx / 2f),
                size = Size((w - strokePx).coerceAtLeast(0f), (h - strokePx).coerceAtLeast(0f)),
                cornerRadius = CornerRadius((rPx - strokePx / 2f).coerceAtLeast(0f)),
                style = Stroke(width = strokePx)
            )

            // 7. Crisp inner glass edge highlight on upper-left lip
            val inset = strokePx + 1.2.dp.toPx()
            if (w > inset * 2.5f && h > inset * 2.5f) {
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.32f * glossIntensity),
                            LiquidAqua.copy(alpha = 0.10f * glossIntensity),
                            Color.Transparent,
                            Color.Transparent
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(w * 0.85f, h * 0.7f)
                    ),
                    topLeft = Offset(inset, inset),
                    size = Size(w - inset * 2f, h - inset * 2f),
                    cornerRadius = CornerRadius((rPx - inset).coerceAtLeast(0f)),
                    style = Stroke(width = 0.8.dp.toPx())
                )
            }
        }
}

/**
 * Audio-reactive dual-sine liquid water surface wave rendered inside cards (e.g., player bottom).
 */
@Composable
fun LiquidWaterWaveSurface(
    isPlaying: Boolean,
    energyLevel: Float,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "LiquidWavePhase")
    val wavePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isPlaying) 3200 else 6800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    val secondaryPhase by transition.animateFloat(
        initialValue = (2 * PI).toFloat(),
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isPlaying) 4400 else 8600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "secondaryWavePhase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val ampBoost = if (isPlaying) (0.7f + energyLevel.coerceIn(0f, 1f) * 1.15f) else 0.42f

        // Back deeper wave
        val backPath = Path().apply {
            val baseY = h * 0.56f
            moveTo(0f, h)
            val steps = 40
            for (i in 0..steps) {
                val x = (w / steps) * i
                val normX = x / w
                val y = baseY +
                    sin(normX * 2f * PI.toFloat() * 1.35f + secondaryPhase) * (h * 0.16f * ampBoost) +
                    cos(normX * 2f * PI.toFloat() * 2.1f + wavePhase * 0.7f) * (h * 0.06f * ampBoost)
                lineTo(x, y)
            }
            lineTo(w, h)
            close()
        }

        drawPath(
            path = backPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    NeonPurple.copy(alpha = if (isPlaying) 0.22f else 0.12f),
                    LiquidWaveDeep,
                    Color.Transparent
                ),
                startY = h * 0.2f,
                endY = h
            )
        )

        // Front translucent cyan wave + shimmering caustic crest
        val frontCrestPath = Path()
        val frontFillPath = Path().apply {
            val baseY = h * 0.66f
            moveTo(0f, h)
            val steps = 48
            for (i in 0..steps) {
                val x = (w / steps) * i
                val normX = x / w
                val y = baseY +
                    sin(normX * 2f * PI.toFloat() * 1.7f + wavePhase) * (h * 0.14f * ampBoost) +
                    sin(normX * 2f * PI.toFloat() * 3.1f + secondaryPhase * 0.6f) * (h * 0.045f * ampBoost)
                if (i == 0) {
                    frontCrestPath.moveTo(x, y)
                } else {
                    frontCrestPath.lineTo(x, y)
                }
                lineTo(x, y)
            }
            lineTo(w, h)
            close()
        }

        drawPath(
            path = frontFillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    LiquidWaveMid.copy(alpha = if (isPlaying) 0.30f else 0.16f),
                    LiquidAqua.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                startY = h * 0.32f,
                endY = h
            )
        )

        drawPath(
            path = frontCrestPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    LiquidWaveCrest.copy(alpha = if (isPlaying) 0.55f else 0.30f),
                    NeonCyan.copy(alpha = if (isPlaying) 0.62f else 0.34f),
                    NeonPink.copy(alpha = if (isPlaying) 0.42f else 0.18f),
                    LiquidWaveCrest.copy(alpha = if (isPlaying) 0.50f else 0.25f),
                    Color.Transparent
                )
            ),
            style = Stroke(width = 1.6.dp.toPx())
        )
    }
}

/**
 * Curved crystal water-glass dome highlight overlay for circular discs, album covers, and play orbs.
 */
@Composable
fun LiquidGlassOrbHighlight(
    modifier: Modifier = Modifier,
    intensity: Float = 1f
) {
    Canvas(modifier = modifier) {
        val r = minOf(size.width, size.height) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Outer glass lens rim
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.72f * intensity),
                    LiquidAqua.copy(alpha = 0.32f * intensity),
                    Color.Transparent,
                    NeonPink.copy(alpha = 0.25f * intensity),
                    LiquidAqua.copy(alpha = 0.45f * intensity)
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            ),
            radius = r - 1.dp.toPx(),
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )

        // Upper-left crescent specular lens flare
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.42f * intensity),
                    LiquidAqua.copy(alpha = 0.10f * intensity),
                    Color.Transparent
                )
            ),
            topLeft = Offset(center.x - r * 0.68f, center.y - r * 0.86f),
            size = Size(r * 1.36f, r * 0.78f)
        )

        // Crisp specular droplet dot
        drawCircle(
            color = Color.White.copy(alpha = 0.55f * intensity),
            radius = r * 0.11f,
            center = Offset(center.x - r * 0.38f, center.y - r * 0.42f)
        )

        // Subtle lower caustic bounce arc
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    LiquidAqua.copy(alpha = 0.22f * intensity)
                )
            ),
            topLeft = Offset(center.x - r * 0.55f, center.y + r * 0.36f),
            size = Size(r * 1.1f, r * 0.46f)
        )
    }
}

private data class WaterTouchRipple(
    val id: Long,
    val origin: Offset,
    val createdAtNanos: Long = 0L
)

/**
 * Non-blocking full-screen overlay that emits shimmering concentric liquid water ripples
 * whenever the user taps anywhere on the screen, without intercepting clicks or scrolling.
 */
@Composable
fun LiquidTouchRippleOverlay(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val ripples = remember { mutableStateListOf<WaterTouchRipple>() }
    var currentFrameNanos by remember { mutableLongStateOf(0L) }
    var nextId by remember { mutableLongStateOf(0L) }

    val rippleDurationNanos = 1_100_000_000L // 1.1 seconds

    LaunchedEffect(ripples.isNotEmpty()) {
        while (ripples.isNotEmpty()) {
            withFrameNanos { frameNanos ->
                currentFrameNanos = frameNanos
                for (i in ripples.indices) {
                    if (ripples[i].createdAtNanos == 0L) {
                        ripples[i] = ripples[i].copy(createdAtNanos = frameNanos)
                    }
                }
                ripples.removeAll { it.createdAtNanos != 0L && (frameNanos - it.createdAtNanos) >= rippleDurationNanos }
            }
        }
    }

    Box(
        modifier = modifier.pointerInput(Unit) {
            awaitEachGesture {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val firstDown = event.changes.firstOrNull { it.pressed && !it.previousPressed }
                if (firstDown != null) {
                    ripples.add(
                        WaterTouchRipple(
                            id = nextId++,
                            origin = firstDown.position
                        )
                    )
                    if (ripples.size > 6) {
                        ripples.removeAt(0)
                    }
                }
            }
        }
    ) {
        content()

        if (ripples.isNotEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val frame = currentFrameNanos
                val maxRadius = 115.dp.toPx()

                ripples.forEach { ripple ->
                    if (ripple.createdAtNanos == 0L) return@forEach
                    val elapsed = (frame - ripple.createdAtNanos).coerceAtLeast(0L)
                    val progress = (elapsed.toFloat() / rippleDurationNanos.toFloat()).coerceIn(0f, 1f)
                    val eased = 1f - (1f - progress) * (1f - progress) * (1f - progress)
                    val alpha = (1f - progress) * (1f - progress)

                    val r1 = maxRadius * eased
                    if (r1 > 2f) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    LiquidAqua.copy(alpha = 0.08f * alpha),
                                    Color.Transparent
                                ),
                                center = ripple.origin,
                                radius = r1
                            ),
                            radius = r1,
                            center = ripple.origin
                        )

                        // Outer shimmering meniscus ring
                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    LiquidIce.copy(alpha = 0.62f * alpha),
                                    LiquidAqua.copy(alpha = 0.36f * alpha),
                                    NeonPink.copy(alpha = 0.22f * alpha),
                                    LiquidIce.copy(alpha = 0.62f * alpha)
                                ),
                                center = ripple.origin
                            ),
                            radius = r1,
                            center = ripple.origin,
                            style = Stroke(width = (2.2f * (1f - progress * 0.5f)).dp.toPx())
                        )
                    }

                    // Secondary trailing ripple ring
                    val r2 = (maxRadius * 0.62f) * ((progress - 0.12f).coerceAtLeast(0f) / 0.88f)
                    if (r2 > 3f) {
                        drawCircle(
                            color = LiquidAqua.copy(alpha = 0.38f * alpha),
                            radius = r2,
                            center = ripple.origin,
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }
                }
            }
        }
    }
}
