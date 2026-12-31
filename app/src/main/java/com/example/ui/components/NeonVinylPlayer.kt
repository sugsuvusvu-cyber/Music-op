package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Song
import com.example.ui.theme.GradientCyberTri
import com.example.ui.theme.GradientCyanPink
import com.example.ui.theme.GradientGreenCyan
import com.example.ui.theme.GradientOrangePink
import com.example.ui.theme.GradientPinkPurple
import com.example.ui.theme.GradientPurpleCyan
import com.example.ui.theme.LiquidAqua
import com.example.ui.theme.LiquidIce
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.RepeatMode as AppRepeatMode
import kotlinx.coroutines.isActive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeonVinylPlayer(
    song: Song?,
    isPlaying: Boolean,
    progressFraction: Float,
    currentSec: Int,
    totalSec: Int,
    spectrumLevels: List<Float>,
    isShuffle: Boolean,
    repeatMode: AppRepeatMode,
    volume: Float,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Rotating Vinyl Angle
    val vinylRotation = remember { Animatable(0f) }
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (isActive) {
                vinylRotation.animateTo(
                    targetValue = vinylRotation.value + 360f,
                    animationSpec = tween(9000, easing = LinearEasing)
                )
            }
        }
    }

    // Average audio energy drives the liquid water wave amplitude inside the card
    val waveEnergy by remember(spectrumLevels) {
        derivedStateOf {
            if (spectrumLevels.isEmpty()) 0.15f else spectrumLevels.average().toFloat()
        }
    }

    // Outer glow halo rotation
    val infiniteTransition = rememberInfiniteTransition(label = "GlowHalo")
    val haloRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "haloRotation"
    )

    // Main Player Card: Multi-layer Liquid Water Glass slab with internal audio-reactive wave
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 24.dp,
                shape = RoundedCornerShape(34.dp),
                spotColor = NeonCyan.copy(alpha = 0.28f),
                ambientColor = NeonPurple.copy(alpha = 0.30f)
            )
            .liquidWaterGlass(
                shape = RoundedCornerShape(34.dp),
                cornerRadius = 34.dp,
                tintColor = if (isPlaying) NeonCyan.copy(alpha = 0.08f) else LiquidAqua.copy(alpha = 0.04f),
                borderWidth = 1.6.dp,
                accentRimColor = LiquidAqua.copy(alpha = 0.72f),
                warmRimColor = NeonPink.copy(alpha = 0.44f),
                sheenSpeedMs = 6800,
                surfaceAlphaScale = 1.15f,
                glossIntensity = 1.15f
            ),
        contentAlignment = Alignment.Center
    ) {
        // Audio-reactive Liquid Water Wave pooling at the bottom inside the glass slab
        LiquidWaterWaveSurface(
            isPlaying = isPlaying,
            energyLevel = waveEnergy,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(145.dp)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp)
        ) {
            // ================= 1. VINYL ALBUM UNDER CURVED LIQUID GLASS DOME =================
            Box(
                modifier = Modifier
                    .size(234.dp)
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                // Spinning Conic Neon & Aqua Halo Glow
                Canvas(
                    modifier = Modifier
                        .size(226.dp)
                        .rotate(haloRotation)
                ) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(
                                NeonPink.copy(alpha = 0.58f),
                                NeonPurple.copy(alpha = 0.52f),
                                LiquidAqua.copy(alpha = 0.72f),
                                NeonCyan.copy(alpha = 0.62f),
                                NeonPink.copy(alpha = 0.58f)
                            )
                        ),
                        radius = size.width / 2f,
                        center = center
                    )
                }

                // Water meniscus cushion ring
                Box(
                    modifier = Modifier
                        .size(214.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF060E1C), Color(0xFF0A1628))
                            )
                        )
                        .border(1.2.dp, LiquidIce.copy(alpha = 0.4f), CircleShape)
                )

                // The Vinyl Record (Spins smoothly beneath the curved glass lens)
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .rotate(vinylRotation.value % 360f)
                        .clip(CircleShape)
                        .background(Color(0xFF0B0E1D))
                        .border(5.dp, Color(0x2E9BEFFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(200.dp)) {
                        val centerOffset = Offset(size.width / 2f, size.height / 2f)
                        val grooves = listOf(0.88f, 0.76f, 0.65f, 0.54f, 0.44f)
                        grooves.forEach { factor ->
                            drawCircle(
                                color = LiquidIce.copy(alpha = 0.08f),
                                radius = (size.width / 2f) * factor,
                                center = centerOffset,
                                style = Stroke(width = 1.2f)
                            )
                        }
                    }

                    // Center Album Art Badge with Dynamic Gradient
                    val albumGradient = when (song?.gradientType ?: 0) {
                        1 -> GradientPurpleCyan
                        2 -> GradientCyanPink
                        3 -> GradientOrangePink
                        4 -> GradientGreenCyan
                        5 -> GradientCyberTri
                        else -> GradientPinkPurple
                    }

                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(albumGradient))
                            .border(2.5.dp, Color(0x66E6FAFF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = song?.visualEmoji ?: "🎧",
                            fontSize = 32.sp
                        )
                    }

                    // Center Spindle Hole
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF080C18))
                            .border(3.dp, LiquidIce.copy(alpha = 0.88f), CircleShape)
                    )
                }

                // Stationary Curved Liquid Water Glass Dome Reflection over the spinning vinyl
                LiquidGlassOrbHighlight(
                    modifier = Modifier.size(202.dp),
                    intensity = 0.85f
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ================= 2. SONG TITLE & ARTIST =================
            Text(
                text = song?.title ?: "Select a Song",
                style = TextStyle(
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 0.2.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("song_title")
            )

            Spacer(modifier = Modifier.height(5.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = song?.artist ?: "Neon Audio Lab",
                    style = TextStyle(
                        fontSize = 13.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (song != null) {
                    Box(
                        modifier = Modifier
                            .liquidWaterGlass(
                                shape = RoundedCornerShape(10.dp),
                                cornerRadius = 10.dp,
                                tintColor = NeonCyan.copy(alpha = 0.16f),
                                borderWidth = 0.9.dp,
                                enableAnimatedSheen = false,
                                glossIntensity = 0.9f
                            )
                            .padding(horizontal = 8.dp, vertical = 2.5.dp)
                    ) {
                        Text(
                            text = "${song.bpm} BPM",
                            style = TextStyle(
                                fontSize = 10.sp,
                                color = LiquidIce,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ================= 3. LIQUID GLASS EQUALIZER BARS =================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Bottom
            ) {
                val bands = if (isPlaying) spectrumLevels else List(8) { 0.16f }
                bands.take(8).forEach { level ->
                    val barHeight = (10 + level * 34).dp
                    val barBrush = Brush.verticalGradient(
                        colors = listOf(LiquidIce, NeonCyan, NeonPurple, NeonPink)
                    )

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.5.dp)
                            .width(6.dp)
                            .height(barHeight)
                            .shadow(
                                elevation = if (isPlaying) 8.dp else 0.dp,
                                shape = RoundedCornerShape(6.dp),
                                spotColor = NeonCyan
                            )
                            .clip(RoundedCornerShape(6.dp))
                            .background(barBrush)
                            .border(0.6.dp, LiquidIce.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                    ) {
                        // Crisp meniscus highlight cap on top of each liquid bar
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .height(4.dp)
                                .background(Color.White.copy(alpha = if (isPlaying) 0.72f else 0.35f))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ================= 4. TIME & PROGRESS =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDuration(currentSec),
                    style = TextStyle(
                        fontSize = 11.sp,
                        color = LiquidIce.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.testTag("current_time")
                )
                Text(
                    text = formatDuration(totalSec),
                    style = TextStyle(
                        fontSize = 11.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.testTag("total_duration")
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Slider(
                value = progressFraction,
                onValueChange = onSeek,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .testTag("progress_slider"),
                colors = SliderDefaults.colors(
                    thumbColor = LiquidIce,
                    activeTrackColor = NeonCyan,
                    inactiveTrackColor = Color(0x2EAEEFFF)
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // ================= 5. LIQUID WATER DROPLET CONTROLS =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Shuffle Droplet Button (48.dp touch target via unsized IconButton)
                IconButton(
                    onClick = onToggleShuffle,
                    modifier = Modifier.testTag("shuffle_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .liquidWaterGlass(
                                shape = CircleShape,
                                cornerRadius = 20.dp,
                                tintColor = if (isShuffle) NeonPink.copy(alpha = 0.32f) else LiquidAqua.copy(alpha = 0.06f),
                                borderWidth = 1.1.dp,
                                accentRimColor = if (isShuffle) NeonPink else LiquidAqua.copy(alpha = 0.55f),
                                enableAnimatedSheen = false,
                                glossIntensity = 1.0f
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shuffle,
                            contentDescription = "Shuffle mode",
                            tint = if (isShuffle) LiquidIce else Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                // Previous Droplet Button
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier.testTag("previous_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .liquidWaterGlass(
                                shape = CircleShape,
                                cornerRadius = 22.dp,
                                tintColor = LiquidAqua.copy(alpha = 0.09f),
                                borderWidth = 1.2.dp,
                                enableAnimatedSheen = false,
                                glossIntensity = 1.1f
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = "Previous song",
                            tint = LiquidIce,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Play / Pause Master Liquid Crystal Orb
                val playButtonBrush = Brush.radialGradient(
                    colors = listOf(
                        NeonCyan.copy(alpha = 0.95f),
                        NeonPurple,
                        NeonPink
                    ),
                    center = Offset(30f, 30f),
                    radius = 160f
                )
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .shadow(
                            elevation = 20.dp,
                            shape = CircleShape,
                            spotColor = NeonCyan,
                            ambientColor = NeonPink
                        )
                        .clip(CircleShape)
                        .background(playButtonBrush)
                        .clickable(onClick = onTogglePlayPause)
                        .testTag("play_pause_button"),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassOrbHighlight(
                        modifier = Modifier.size(72.dp),
                        intensity = 1.15f
                    )
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Next Droplet Button
                IconButton(
                    onClick = onNext,
                    modifier = Modifier.testTag("next_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .liquidWaterGlass(
                                shape = CircleShape,
                                cornerRadius = 22.dp,
                                tintColor = LiquidAqua.copy(alpha = 0.09f),
                                borderWidth = 1.2.dp,
                                enableAnimatedSheen = false,
                                glossIntensity = 1.1f
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Next song",
                            tint = LiquidIce,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Repeat Droplet Button
                val isRepeatActive = repeatMode != AppRepeatMode.OFF
                IconButton(
                    onClick = onToggleRepeat,
                    modifier = Modifier.testTag("repeat_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .liquidWaterGlass(
                                shape = CircleShape,
                                cornerRadius = 20.dp,
                                tintColor = if (isRepeatActive) NeonPink.copy(alpha = 0.32f) else LiquidAqua.copy(alpha = 0.06f),
                                borderWidth = 1.1.dp,
                                accentRimColor = if (isRepeatActive) NeonPink else LiquidAqua.copy(alpha = 0.55f),
                                enableAnimatedSheen = false,
                                glossIntensity = 1.0f
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (repeatMode == AppRepeatMode.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                            contentDescription = "Repeat mode",
                            tint = if (isRepeatActive) LiquidIce else Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ================= 6. VOLUME GLASS BAR =================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidWaterGlass(
                        shape = RoundedCornerShape(18.dp),
                        cornerRadius = 18.dp,
                        tintColor = Color(0x100A2844),
                        borderWidth = 0.9.dp,
                        enableAnimatedSheen = false,
                        surfaceAlphaScale = 0.7f,
                        glossIntensity = 0.75f
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeDown,
                    contentDescription = "Volume down",
                    tint = LiquidAqua.copy(alpha = 0.8f),
                    modifier = Modifier.size(18.dp)
                )

                Slider(
                    value = volume,
                    onValueChange = onVolumeChange,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .height(22.dp)
                        .testTag("volume_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = LiquidIce,
                        activeTrackColor = LiquidAqua,
                        inactiveTrackColor = Color(0x28AEEFFF)
                    )
                )

                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Volume up",
                    tint = LiquidAqua.copy(alpha = 0.8f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun formatDuration(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%d:%02d".format(m, s)
}
