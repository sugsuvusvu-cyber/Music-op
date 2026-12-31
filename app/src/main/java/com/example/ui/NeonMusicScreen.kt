package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.components.AddSongDialog
import com.example.ui.components.LiquidTouchRippleOverlay
import com.example.ui.components.NeonBackground
import com.example.ui.components.NeonHeader
import com.example.ui.components.NeonPlaylist
import com.example.ui.components.NeonSearchBar
import com.example.ui.components.NeonVinylPlayer
import com.example.viewmodel.MusicPlayerViewModel

@Composable
fun NeonMusicScreen(
    viewModel: MusicPlayerViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    // Filter playlist based on search query and favorites filter
    val filteredSongs = remember(state.playlist, state.searchQuery, state.showFavoritesOnly) {
        val query = state.searchQuery.trim().lowercase()
        state.playlist.filter { song ->
            val matchesQuery = query.isEmpty() ||
                    song.title.lowercase().contains(query) ||
                    song.artist.lowercase().contains(query) ||
                    song.genre.lowercase().contains(query)

            val matchesFavorite = !state.showFavoritesOnly || song.isFavorite

            matchesQuery && matchesFavorite
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        LiquidTouchRippleOverlay(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                // 1. Dynamic Animated Neon + Liquid Water Caustics Background & Bubbles
                NeonBackground(
                    floatingParticles = state.floatingParticles,
                    isPlaying = state.isPlaying
                )

                // 2. Main Scrollable Content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 500.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Header: Neon Music 💧 + Liquid Glass ONLINE Status
                            NeonHeader()

                            Spacer(modifier = Modifier.height(10.dp))

                            // Liquid Glass Search Bar
                            NeonSearchBar(
                                query = state.searchQuery,
                                onQueryChange = viewModel::setSearchQuery
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Main Liquid Water Glass Vinyl Player Card
                            NeonVinylPlayer(
                                song = state.currentSong,
                                isPlaying = state.isPlaying,
                                progressFraction = state.progressFraction,
                                currentSec = state.currentPositionSec,
                                totalSec = state.totalDurationSec,
                                spectrumLevels = state.spectrumLevels,
                                isShuffle = state.isShuffle,
                                repeatMode = state.repeatMode,
                                volume = state.volume,
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onNext = viewModel::nextSong,
                                onPrevious = viewModel::previousSong,
                                onSeek = viewModel::seekTo,
                                onVolumeChange = viewModel::setVolume,
                                onToggleShuffle = viewModel::toggleShuffle,
                                onToggleRepeat = viewModel::toggleRepeat
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            // Liquid Water Glass Playlist Section
                            NeonPlaylist(
                                songs = filteredSongs,
                                currentSong = state.currentSong,
                                isPlaying = state.isPlaying,
                                showFavoritesOnly = state.showFavoritesOnly,
                                onSongClick = viewModel::playSong,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleFavoritesFilter = viewModel::toggleFavoritesFilter,
                                onOpenAddDialog = { viewModel.setAddSongDialogVisible(true) }
                            )

                            Spacer(modifier = Modifier.height(32.dp))
                        }
                    }
                }

                // 3. Synthesize New Track Liquid Glass Dialog
                if (state.showAddSongDialog) {
                    AddSongDialog(
                        onDismiss = { viewModel.setAddSongDialogVisible(false) },
                        onAddSong = { title, artist, genre, bpm, preset, emoji ->
                            viewModel.addNewSynthesizedTrack(title, artist, genre, bpm, preset, emoji)
                        }
                    )
                }
            }
        }
    }
}
