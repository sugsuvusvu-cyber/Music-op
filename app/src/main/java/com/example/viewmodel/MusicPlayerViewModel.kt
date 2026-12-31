package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.NeonAudioEngine
import com.example.model.Song
import com.example.model.SongCatalog
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

enum class RepeatMode {
    OFF, ALL, ONE
}

data class FloatingParticle(
    val id: String = UUID.randomUUID().toString(),
    val icon: String,
    val startXFraction: Float, // 0.1 to 0.9
    val scale: Float,
    val durationMillis: Int,
    val colorIndex: Int
)

data class PlayerUiState(
    val playlist: List<Song> = SongCatalog.defaultSongs,
    val currentSongIndex: Int = 0,
    val isPlaying: Boolean = false,
    val currentPositionSec: Int = 0,
    val totalDurationSec: Int = 195,
    val isShuffle: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val volume: Float = 0.85f,
    val searchQuery: String = "",
    val showFavoritesOnly: Boolean = false,
    val spectrumLevels: List<Float> = List(8) { 0.2f },
    val floatingParticles: List<FloatingParticle> = emptyList(),
    val showAddSongDialog: Boolean = false
) {
    val currentSong: Song?
        get() = if (playlist.isNotEmpty() && currentSongIndex in playlist.indices) playlist[currentSongIndex] else null

    val progressFraction: Float
        get() = if (totalDurationSec > 0) (currentPositionSec.toFloat() / totalDurationSec).coerceIn(0f, 1f) else 0f
}

class MusicPlayerViewModel(application: Application) : AndroidViewModel(application) {

    private val audioEngine = NeonAudioEngine(application.applicationContext)
    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private var particleJob: Job? = null

    init {
        // Setup initial song
        val firstSong = _uiState.value.playlist.firstOrNull()
        if (firstSong != null) {
            _uiState.update {
                it.copy(
                    currentSongIndex = 0,
                    totalDurationSec = firstSong.durationSeconds
                )
            }
        }

        // Setup audio engine listeners
        audioEngine.onProgressUpdate = { currentSec, totalSec ->
            _uiState.update {
                it.copy(
                    currentPositionSec = currentSec,
                    totalDurationSec = totalSec
                )
            }
        }

        audioEngine.onSpectrumUpdate = { bands ->
            _uiState.update {
                it.copy(spectrumLevels = bands.toList())
            }
        }

        audioEngine.onTrackCompleted = {
            handleTrackCompletion()
        }

        audioEngine.volume = _uiState.value.volume
    }

    fun togglePlayPause() {
        val currentState = _uiState.value
        val song = currentState.currentSong ?: return

        if (currentState.isPlaying) {
            audioEngine.pause()
            stopParticleEmission()
            _uiState.update { it.copy(isPlaying = false) }
        } else {
            audioEngine.play(song, currentState.currentPositionSec * 1000L, viewModelScope)
            startParticleEmission()
            _uiState.update { it.copy(isPlaying = true) }
        }
    }

    fun playSongAtIndex(index: Int) {
        val songs = _uiState.value.playlist
        if (index !in songs.indices) return

        val song = songs[index]
        _uiState.update {
            it.copy(
                currentSongIndex = index,
                currentPositionSec = 0,
                totalDurationSec = song.durationSeconds,
                isPlaying = true
            )
        }
        audioEngine.play(song, 0L, viewModelScope)
        startParticleEmission()
    }

    fun playSong(song: Song) {
        val index = _uiState.value.playlist.indexOfFirst { it.id == song.id }
        if (index != -1) {
            playSongAtIndex(index)
        }
    }

    fun nextSong() {
        val state = _uiState.value
        val songs = state.playlist
        if (songs.isEmpty()) return

        val nextIndex = if (state.isShuffle) {
            var randomIndex = (songs.indices).random()
            if (songs.size > 1 && randomIndex == state.currentSongIndex) {
                randomIndex = (randomIndex + 1) % songs.size
            }
            randomIndex
        } else {
            (state.currentSongIndex + 1) % songs.size
        }

        playSongAtIndex(nextIndex)
    }

    fun previousSong() {
        val state = _uiState.value
        val songs = state.playlist
        if (songs.isEmpty()) return

        // If played more than 3 seconds, replay track from beginning
        if (state.currentPositionSec > 3) {
            seekTo(0f)
            return
        }

        val prevIndex = if (state.currentSongIndex - 1 < 0) songs.size - 1 else state.currentSongIndex - 1
        playSongAtIndex(prevIndex)
    }

    fun seekTo(fraction: Float) {
        val state = _uiState.value
        val targetSec = (fraction * state.totalDurationSec).toInt()
        _uiState.update { it.copy(currentPositionSec = targetSec) }
        audioEngine.seekTo(targetSec, viewModelScope)
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _uiState.update { it.copy(volume = clamped) }
        audioEngine.volume = clamped
    }

    fun toggleShuffle() {
        _uiState.update { it.copy(isShuffle = !it.isShuffle) }
    }

    fun toggleRepeat() {
        _uiState.update {
            val nextRepeat = when (it.repeatMode) {
                RepeatMode.OFF -> RepeatMode.ALL
                RepeatMode.ALL -> RepeatMode.ONE
                RepeatMode.ONE -> RepeatMode.OFF
            }
            it.copy(repeatMode = nextRepeat)
        }
    }

    fun toggleFavorite(songId: String) {
        _uiState.update { state ->
            val updated = state.playlist.map { song ->
                if (song.id == songId) song.copy(isFavorite = !song.isFavorite) else song
            }
            state.copy(playlist = updated)
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleFavoritesFilter() {
        _uiState.update { it.copy(showFavoritesOnly = !it.showFavoritesOnly) }
    }

    fun setAddSongDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showAddSongDialog = visible) }
    }

    fun addNewSynthesizedTrack(
        title: String,
        artist: String,
        genre: String,
        bpm: Int,
        preset: String,
        emoji: String
    ) {
        val newSong = Song(
            id = "synth_" + UUID.randomUUID().toString().take(6),
            title = title.ifBlank { "Neon Synthesis #" + (_uiState.value.playlist.size + 1) },
            artist = artist.ifBlank { "Cyber AI" },
            durationSeconds = 180 + (bpm % 40) * 2,
            genre = genre.ifBlank { "Synthwave" },
            bpm = bpm.coerceIn(80, 160),
            gradientType = (_uiState.value.playlist.size) % 6,
            synthPreset = preset,
            visualEmoji = emoji
        )

        _uiState.update {
            it.copy(
                playlist = it.playlist + newSong,
                showAddSongDialog = false
            )
        }

        // Play the newly generated song
        playSongAtIndex(_uiState.value.playlist.lastIndex)
    }

    fun addCustomAudioTrack(
        uri: String,
        title: String,
        artist: String,
        durationSeconds: Int
    ) {
        val newSong = Song(
            id = "custom_" + UUID.randomUUID().toString().take(6),
            title = title.ifBlank { "Custom Track" },
            artist = artist.ifBlank { "Local Audio" },
            durationSeconds = if (durationSeconds > 0) durationSeconds else 180,
            genre = "User Audio",
            bpm = 120,
            gradientType = (_uiState.value.playlist.size) % 6,
            audioUri = uri,
            visualEmoji = "🎵"
        )

        _uiState.update {
            it.copy(
                playlist = it.playlist + newSong,
                showAddSongDialog = false
            )
        }
        playSongAtIndex(_uiState.value.playlist.lastIndex)
    }

    private fun handleTrackCompletion() {
        val state = _uiState.value
        when (state.repeatMode) {
            RepeatMode.ONE -> {
                seekTo(0f)
                state.currentSong?.let { audioEngine.play(it, 0L, viewModelScope) }
            }
            RepeatMode.ALL -> {
                nextSong()
            }
            RepeatMode.OFF -> {
                if (state.currentSongIndex < state.playlist.size - 1) {
                    nextSong()
                } else {
                    _uiState.update { it.copy(isPlaying = false, currentPositionSec = 0) }
                    stopParticleEmission()
                }
            }
        }
    }

    private fun startParticleEmission() {
        particleJob?.cancel()
        particleJob = viewModelScope.launch {
            val icons = listOf("🎵", "🎶", "✨", "💜", "💖", "🎧", "⭐", "⚡", "🔮")
            while (isActive && _uiState.value.isPlaying) {
                val newParticle = FloatingParticle(
                    icon = icons.random(),
                    startXFraction = (10..90).random() / 100f,
                    scale = (7..14).random() / 10f,
                    durationMillis = (3200..4800).random(),
                    colorIndex = (0..2).random()
                )

                _uiState.update { state ->
                    val currentList = state.floatingParticles.takeLast(14)
                    state.copy(floatingParticles = currentList + newParticle)
                }

                delay((350..700).random().toLong())
            }
        }
    }

    private fun stopParticleEmission() {
        particleJob?.cancel()
        particleJob = null
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
        particleJob?.cancel()
    }
}
