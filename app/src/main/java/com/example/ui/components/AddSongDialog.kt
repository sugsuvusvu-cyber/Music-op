package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.LiquidAqua
import com.example.ui.theme.LiquidIce
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddSongDialog(
    onDismiss: () -> Unit,
    onAddSong: (title: String, artist: String, genre: String, bpm: Int, preset: String, emoji: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var selectedPreset by remember { mutableStateOf("SYNTHWAVE") }
    var selectedEmoji by remember { mutableStateOf("⚡") }
    var bpmSlider by remember { mutableFloatStateOf(128f) }

    val presets = listOf(
        Triple("SYNTHWAVE", "Synthwave 80s", "🏎️"),
        Triple("CHILLWAVE", "Chillwave Ambient", "🌆"),
        Triple("TOKYO_DRIFT", "Tokyo Electro", "⚡"),
        Triple("AMBIENT", "Deep Space Pad", "🌌"),
        Triple("PIXEL", "Pixel 8-Bit Chiptune", "👾"),
        Triple("ELECTRO", "Cyberpunk D&B", "🚀")
    )

    val emojis = listOf("🎧", "⚡", "🏎️", "🌆", "🌌", "👾", "🚀", "🔮", "💖", "🎵")

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(28.dp, RoundedCornerShape(30.dp), spotColor = NeonCyan.copy(alpha = 0.45f))
                .background(Color(0xD6081322), RoundedCornerShape(30.dp))
                .liquidWaterGlass(
                    shape = RoundedCornerShape(30.dp),
                    cornerRadius = 30.dp,
                    tintColor = NeonCyan.copy(alpha = 0.08f),
                    borderWidth = 1.6.dp,
                    accentRimColor = LiquidAqua.copy(alpha = 0.85f),
                    warmRimColor = NeonPink.copy(alpha = 0.52f),
                    sheenSpeedMs = 6400,
                    surfaceAlphaScale = 1.2f,
                    glossIntensity = 1.15f
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ElectricBolt,
                            contentDescription = null,
                            tint = LiquidAqua,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Synthesize New Track",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = LiquidIce.copy(alpha = 0.78f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Track Title", color = TextSecondary) },
                    placeholder = { Text("e.g. Cybernetic Odyssey", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = LiquidAqua.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_track_title_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Artist Input
                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text("Artist / Producer", color = TextSecondary) },
                    placeholder = { Text("e.g. Neon Horizon", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = LiquidAqua.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_track_artist_input")
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Synth Preset Selector
                Text(
                    text = "Select Audio Synthesis Engine",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = LiquidAqua,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    presets.forEach { (presetKey, label, emoji) ->
                        val isSelected = selectedPreset == presetKey
                        Box(
                            modifier = Modifier
                                .liquidWaterGlass(
                                    shape = RoundedCornerShape(14.dp),
                                    cornerRadius = 14.dp,
                                    tintColor = if (isSelected) NeonCyan.copy(alpha = 0.28f) else LiquidAqua.copy(alpha = 0.06f),
                                    borderWidth = 1.dp,
                                    accentRimColor = if (isSelected) NeonCyan else LiquidAqua.copy(alpha = 0.35f),
                                    warmRimColor = if (isSelected) NeonPink.copy(alpha = 0.65f) else NeonPink.copy(alpha = 0.12f),
                                    enableAnimatedSheen = false
                                )
                                .clickable {
                                    selectedPreset = presetKey
                                    selectedEmoji = emoji
                                }
                                .padding(horizontal = 11.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "$emoji $label",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSelected) Color.White else TextSecondary,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // BPM Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Tempo (BPM)",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Text(
                        text = "${bpmSlider.toInt()} BPM",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = LiquidIce,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Slider(
                    value = bpmSlider,
                    onValueChange = { bpmSlider = it },
                    valueRange = 80f..160f,
                    colors = SliderDefaults.colors(
                        thumbColor = LiquidIce,
                        activeTrackColor = NeonCyan,
                        inactiveTrackColor = Color(0x2EAEEFFF)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Visual Icon Selector
                Text(
                    text = "Cover Icon",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    emojis.take(6).forEach { emoji ->
                        val isSelected = selectedEmoji == emoji
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .liquidWaterGlass(
                                    shape = CircleShape,
                                    cornerRadius = 19.dp,
                                    tintColor = if (isSelected) NeonCyan.copy(alpha = 0.34f) else LiquidAqua.copy(alpha = 0.06f),
                                    borderWidth = 1.dp,
                                    accentRimColor = if (isSelected) LiquidIce else LiquidAqua.copy(alpha = 0.38f),
                                    enableAnimatedSheen = false
                                )
                                .clickable { selectedEmoji = emoji },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 18.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Generate & Synthesize Liquid Glass Action Button
                Button(
                    onClick = {
                        val chosenPreset = presets.find { it.first == selectedPreset }
                        onAddSong(
                            title,
                            artist,
                            chosenPreset?.second ?: "Synthwave",
                            bpmSlider.toInt(),
                            selectedPreset,
                            selectedEmoji
                        )
                    },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("confirm_create_song_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.horizontalGradient(listOf(NeonCyan, NeonPurple, NeonPink)))
                            .border(1.2.dp, LiquidIce.copy(alpha = 0.65f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .height(22.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.White.copy(alpha = 0.34f), Color.Transparent)
                                    )
                                )
                        )
                        Text(
                            text = "⚡ Generate & Play Track",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                }
            }
        }
    }
}
