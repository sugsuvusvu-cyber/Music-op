package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LiquidAqua
import com.example.ui.theme.LiquidDeepWater
import com.example.ui.theme.LiquidIce
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonDarkBg
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.viewmodel.FloatingParticle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class Star(
    val xRatio: Float,
    val yRatio: Float,
    val radius: Float,
    val phaseOffset: Float
)

private data class WaterBubble(
    val xRatio: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val phaseOffset: Float,
    val swayAmp: Float
)

@Composable
fun NeonBackground(
    floatingParticles: List<FloatingParticle>,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "NeonBgTransition")

    // Ambient floating light 1 (Pink)
    val light1X by infiniteTransition.animateFloat(
        initialValue = -0.1f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "light1X"
    )
    val light1Y by infiniteTransition.animateFloat(
        initialValue = -0.04f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "light1Y"
    )

    // Ambient floating light 2 (Purple)
    val light2X by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 0.48f,
        animationSpec = infiniteRepeatable(
            animation = tween(11000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "light2X"
    )
    val light2Y by infiniteTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "light2Y"
    )

    // Ambient floating light 3 (Cyan / Aqua)
    val light3X by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.82f,
        animationSpec = infiniteRepeatable(
            animation = tween(13000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "light3X"
    )
    val light3Y by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 0.52f,
        animationSpec = infiniteRepeatable(
            animation = tween(10500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "light3Y"
    )

    // Underwater caustic light phase
    val causticPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(if (isPlaying) 7000 else 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "causticPhase"
    )

    // Rising crystal water droplet/bubble cycle
    val bubbleCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bubbleCycle"
    )

    // Star twinkle phase
    val starPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "starPhase"
    )

    val stars = remember {
        listOf(
            Star(0.08f, 0.15f, 2.5f, 0.2f),
            Star(0.25f, 0.35f, 3.0f, 1.4f),
            Star(0.75f, 0.15f, 2.0f, 2.8f),
            Star(0.90f, 0.45f, 3.2f, 0.9f),
            Star(0.55f, 0.08f, 2.4f, 3.5f),
            Star(0.40f, 0.70f, 3.5f, 2.1f),
            Star(0.15f, 0.80f, 2.2f, 4.2f),
            Star(0.82f, 0.78f, 2.8f, 1.1f),
            Star(0.65f, 0.52f, 2.0f, 5.0f),
            Star(0.32f, 0.92f, 2.6f, 3.0f)
        )
    }

    val waterBubbles = remember {
        listOf(
            WaterBubble(0.12f, 11f, 1f, 0.05f, 22f),
            WaterBubble(0.24f, 6.5f, 2f, 0.38f, 16f),
            WaterBubble(0.38f, 14f, 1f, 0.62f, 26f),
            WaterBubble(0.56f, 8f, 2f, 0.18f, 18f),
            WaterBubble(0.71f, 16f, 1f, 0.75f, 28f),
            WaterBubble(0.84f, 9.5f, 2f, 0.49f, 20f),
            WaterBubble(0.91f, 6f, 3f, 0.88f, 14f),
            WaterBubble(0.06f, 7.5f, 2f, 0.27f, 15f),
            WaterBubble(0.46f, 10.5f, 1f, 0.92f, 24f)
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val screenWidthPx = with(density) { maxWidth.toPx() }
        val screenHeightPx = with(density) { maxHeight.toPx() }

        // Deep aquatic neon canvas with radial orbs, caustic ribbons, stars & 3D water bubbles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Deep aquatic dark gradient base
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        NeonDarkBg,
                        LiquidDeepWater,
                        Color(0xFF040B16)
                    )
                )
            )

            // Neon Radial Glow 1 (Pink)
            val orb1 = Offset(w * light1X, h * light1Y)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonPink.copy(alpha = 0.34f), Color.Transparent),
                    center = orb1,
                    radius = w * 0.78f
                ),
                radius = w * 0.78f,
                center = orb1
            )

            // Neon Radial Glow 2 (Purple)
            val orb2 = Offset(w * light2X, h * light2Y)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonPurple.copy(alpha = 0.38f), Color.Transparent),
                    center = orb2,
                    radius = w * 0.82f
                ),
                radius = w * 0.82f,
                center = orb2
            )

            // Neon Radial Glow 3 (Cyan / Liquid Aqua)
            val orb3 = Offset(w * light3X, h * light3Y)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonCyan.copy(alpha = 0.36f), Color.Transparent),
                    center = orb3,
                    radius = w * 0.76f
                ),
                radius = w * 0.76f,
                center = orb3
            )

            // Flowing translucent liquid water caustic ribbons
            val ribbonConfigs = listOf(
                Triple(0.24f, 0.035f, 0f),
                Triple(0.54f, 0.045f, 2.1f),
                Triple(0.80f, 0.038f, 4.2f)
            )
            ribbonConfigs.forEach { (yFactor, ampFactor, phaseShift) ->
                val causticPath = Path()
                val baseY = h * yFactor
                val steps = 36
                for (i in 0..steps) {
                    val x = (w / steps) * i
                    val nx = x / w
                    val y = baseY +
                        sin(nx * 2f * PI.toFloat() * 1.4f + causticPhase + phaseShift) * (h * ampFactor) +
                        cos(nx * 2f * PI.toFloat() * 2.5f - causticPhase * 0.8f) * (h * ampFactor * 0.4f)
                    if (i == 0) causticPath.moveTo(x, y) else causticPath.lineTo(x, y)
                }

                // Soft glowing caustic band
                drawPath(
                    path = causticPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            LiquidAqua.copy(alpha = 0.08f),
                            LiquidIce.copy(alpha = 0.14f),
                            NeonCyan.copy(alpha = 0.10f),
                            Color.Transparent
                        )
                    ),
                    style = Stroke(width = 18.dp.toPx())
                )

                // Crisp bright caustic filament core
                drawPath(
                    path = causticPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            LiquidIce.copy(alpha = 0.18f),
                            LiquidAqua.copy(alpha = 0.24f),
                            Color.Transparent
                        )
                    ),
                    style = Stroke(width = 2.dp.toPx())
                )
            }

            // Twinkling Stars
            stars.forEach { star ->
                val twinkle = ((sin(starPhase + star.phaseOffset) + 1f) / 2f).coerceIn(0.2f, 1f)
                drawCircle(
                    color = LiquidIce.copy(alpha = 0.26f + 0.56f * twinkle),
                    radius = star.radius * (0.8f + 0.4f * twinkle),
                    center = Offset(w * star.xRatio, h * star.yRatio)
                )
            }

            // Rising 3D Crystal Water Droplets / Bubbles with specular refraction
            waterBubbles.forEach { bubble ->
                val p = (bubbleCycle * bubble.speedFactor + bubble.phaseOffset) % 1f
                val by = h * (1.08f - p * 1.18f)
                val bx = w * bubble.xRatio + sin(p * 2f * PI.toFloat() * 1.6f + bubble.phaseOffset * 6f) * bubble.swayAmp
                val r = bubble.radiusDp.dp.toPx()
                val edgeFade = when {
                    p < 0.12f -> p / 0.12f
                    p > 0.88f -> (1f - p) / 0.12f
                    else -> 1f
                }.coerceIn(0f, 1f)
                val center = Offset(bx, by)

                // Translucent spherical glass body
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            LiquidAqua.copy(alpha = 0.12f * edgeFade),
                            LiquidIce.copy(alpha = 0.28f * edgeFade)
                        ),
                        center = Offset(bx - r * 0.2f, by - r * 0.2f),
                        radius = r * 1.15f
                    ),
                    radius = r,
                    center = center
                )

                // Meniscus rim with prismatic aqua tint
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            LiquidIce.copy(alpha = 0.65f * edgeFade),
                            LiquidAqua.copy(alpha = 0.28f * edgeFade),
                            NeonPink.copy(alpha = 0.18f * edgeFade),
                            LiquidAqua.copy(alpha = 0.42f * edgeFade)
                        ),
                        start = Offset(bx - r, by - r),
                        end = Offset(bx + r, by + r)
                    ),
                    radius = r,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )

                // Sharp crescent specular highlight on top-left
                drawOval(
                    color = Color.White.copy(alpha = 0.72f * edgeFade),
                    topLeft = Offset(bx - r * 0.56f, by - r * 0.62f),
                    size = Size(r * 0.48f, r * 0.28f)
                )

                // Tiny bounce glint on bottom-right
                drawCircle(
                    color = LiquidAqua.copy(alpha = 0.52f * edgeFade),
                    radius = r * 0.13f,
                    center = Offset(bx + r * 0.42f, by + r * 0.42f)
                )
            }
        }

        // Floating Animated Musical Notes
        floatingParticles.forEach { particle ->
            FloatingNoteItem(
                particle = particle,
                screenWidthPx = screenWidthPx,
                screenHeightPx = screenHeightPx
            )
        }
    }
}

@Composable
private fun FloatingNoteItem(
    particle: FloatingParticle,
    screenWidthPx: Float,
    screenHeightPx: Float
) {
    val infiniteTransition = rememberInfiniteTransition(label = "particle_${particle.id}")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(particle.durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress_${particle.id}"
    )

    val yPos = screenHeightPx * (1.05f - progress * 1.15f)
    val xOffset = sin(progress * 6.28f * 2f) * 45f
    val xPos = (screenWidthPx * particle.startXFraction) + xOffset

    val alpha = when {
        progress < 0.15f -> progress / 0.15f
        progress > 0.85f -> (1f - progress) / 0.15f
        else -> 1f
    }

    val rotation = progress * 360f

    Text(
        text = particle.icon,
        fontSize = (18 * particle.scale).sp,
        modifier = Modifier
            .offset { IntOffset(xPos.toInt(), yPos.toInt()) }
            .rotate(rotation)
            .scale(particle.scale)
            .alpha(alpha.coerceIn(0f, 0.85f))
    )
}
