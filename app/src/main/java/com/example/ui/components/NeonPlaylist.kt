package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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

@Composable
fun NeonPlaylist(
    songs: List<Song>,
    currentSong: Song?,
    isPlaying: Boolean,
    showFavoritesOnly: Boolean,
    onSongClick: (Song) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    onOpenAddDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // ================= PLAYLIST HEADER =================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Your Playlist 🎵",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 18.sp
                    )
                )

                // Song count liquid glass badge
                Box(
                    modifier = Modifier
                        .liquidWaterGlass(
                            shape = RoundedCornerShape(14.dp),
                            cornerRadius = 14.dp,
                            tintColor = NeonCyan.copy(alpha = 0.14f),
                            borderWidth = 1.dp,
                            enableAnimatedSheen = false,
                            glossIntensity = 0.9f
                        )
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${songs.size} Songs",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = LiquidIce,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Filter Favorites droplet button (48.dp touch target)
                IconButton(
                    onClick = onToggleFavoritesFilter,
                    modifier = Modifier.testTag("filter_favorites_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .liquidWaterGlass(
                                shape = CircleShape,
                                cornerRadius = 19.dp,
                                tintColor = if (showFavoritesOnly) NeonPink.copy(alpha = 0.32f) else LiquidAqua.copy(alpha = 0.08f),
                                borderWidth = 1.1.dp,
                                accentRimColor = if (showFavoritesOnly) NeonPink else LiquidAqua.copy(alpha = 0.55f),
                                enableAnimatedSheen = false
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (showFavoritesOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorites filter",
                            tint = if (showFavoritesOnly) LiquidIce else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Add / Synthesize New Track droplet button (48.dp touch target)
                IconButton(
                    onClick = onOpenAddDialog,
                    modifier = Modifier.testTag("add_song_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .liquidWaterGlass(
                                shape = CircleShape,
                                cornerRadius = 19.dp,
                                tintColor = NeonPurple.copy(alpha = 0.36f),
                                borderWidth = 1.2.dp,
                                accentRimColor = NeonCyan.copy(alpha = 0.72f),
                                warmRimColor = NeonPink.copy(alpha = 0.52f),
                                enableAnimatedSheen = false,
                                glossIntensity = 1.1f
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add custom song",
                            tint = LiquidIce,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        if (songs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidWaterGlass(
                        shape = RoundedCornerShape(22.dp),
                        cornerRadius = 22.dp,
                        tintColor = LiquidAqua.copy(alpha = 0.06f),
                        borderWidth = 1.dp,
                        enableAnimatedSheen = false
                    )
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = LiquidAqua.copy(alpha = 0.65f),
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = if (showFavoritesOnly) "No favorite tracks yet" else "No songs matching search",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            songs.forEachIndexed { index, song ->
                val isActive = currentSong?.id == song.id
                SongItemRow(
                    song = song,
                    index = index + 1,
                    isActive = isActive,
                    isPlaying = isActive && isPlaying,
                    onClick = { onSongClick(song) },
                    onToggleFavorite = { onToggleFavorite(song.id) }
                )
                Spacer(modifier = Modifier.height(9.dp))
            }
        }
    }
}

@Composable
private fun SongItemRow(
    song: Song,
    index: Int,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val albumGradient = when (song.gradientType) {
        1 -> GradientPurpleCyan
        2 -> GradientCyanPink
        3 -> GradientOrangePink
        4 -> GradientGreenCyan
        5 -> GradientCyberTri
        else -> GradientPinkPurple
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isActive) 12.dp else 0.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = NeonCyan.copy(alpha = 0.35f),
                ambientColor = NeonPink.copy(alpha = 0.25f)
            )
            .liquidWaterGlass(
                shape = RoundedCornerShape(20.dp),
                cornerRadius = 20.dp,
                tintColor = if (isActive) NeonCyan.copy(alpha = 0.16f) else LiquidAqua.copy(alpha = 0.04f),
                borderWidth = if (isActive) 1.5.dp else 1.dp,
                accentRimColor = if (isActive) NeonCyan.copy(alpha = 0.85f) else LiquidAqua.copy(alpha = 0.38f),
                warmRimColor = if (isActive) NeonPink.copy(alpha = 0.65f) else NeonPink.copy(alpha = 0.18f),
                enableAnimatedSheen = isActive,
                sheenSpeedMs = 4600,
                surfaceAlphaScale = if (isActive) 1.15f else 0.85f,
                glossIntensity = if (isActive) 1.15f else 0.82f
            )
            .clickable(onClick = onClick)
            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
            .testTag("song_item_${song.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Album Art Liquid Droplet Tile
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .shadow(
                        elevation = if (isActive) 10.dp else 0.dp,
                        shape = RoundedCornerShape(14.dp),
                        spotColor = NeonCyan
                    )
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(albumGradient))
                    .border(1.2.dp, LiquidIce.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Top curved specular sheen across the thumbnail tile
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(18.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.38f), Color.Transparent)
                            )
                        )
                )
                Text(
                    text = song.visualEmoji,
                    fontSize = 20.sp
                )
            }

            // Song Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isActive) Color.White else Color(0xFFEAF6FA),
                        fontSize = 14.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${song.artist} • ${song.genre}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (isActive) LiquidAqua else TextMuted,
                        fontSize = 11.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Mini Equalizer or Track Number
            if (isPlaying) {
                MiniEqualizer()
            } else {
                Text(
                    text = "%02d".format(index),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isActive) LiquidIce else Color(0xFF7B8CA0),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                )
            }

            // Favorite Button (48.dp touch target)
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("favorite_button_${song.id}")
            ) {
                Icon(
                    imageVector = if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (song.isFavorite) NeonPink else Color(0x88CCF4FF),
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniEqualizer() {
    val infiniteTransition = rememberInfiniteTransition(label = "MiniEqualizer")
    val b1 by infiniteTransition.animateFloat(
        initialValue = 4f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(tween(400, easing = LinearEasing), RepeatMode.Reverse),
        label = "b1"
    )
    val b2 by infiniteTransition.animateFloat(
        initialValue = 16f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(350, easing = LinearEasing), RepeatMode.Reverse),
        label = "b2"
    )
    val b3 by infiniteTransition.animateFloat(
        initialValue = 8f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(tween(450, easing = LinearEasing), RepeatMode.Reverse),
        label = "b3"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.height(20.dp)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(b1.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(LiquidIce, NeonPink)))
        )
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(b2.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(LiquidIce, NeonPurple)))
        )
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(b3.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(LiquidIce, NeonCyan)))
        )
    }
}
