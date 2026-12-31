package com.example.model

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val durationSeconds: Int,
    val genre: String,
    val bpm: Int,
    val gradientType: Int = 0,
    val synthPreset: String = "SYNTHWAVE",
    val isFavorite: Boolean = false,
    val audioUri: String? = null,
    val visualEmoji: String = "🎧"
) {
    fun getFormattedDuration(): String {
        val min = durationSeconds / 60
        val sec = durationSeconds % 60
        return "%d:%02d".format(min, sec)
    }
}

object SongCatalog {
    val defaultSongs = listOf(
        Song(
            id = "neon_1",
            title = "Midnight Neon Runner",
            artist = "Cyber Pulse",
            durationSeconds = 195,
            genre = "Synthwave / Outrun",
            bpm = 124,
            gradientType = 0,
            synthPreset = "SYNTHWAVE",
            visualEmoji = "🏎️"
        ),
        Song(
            id = "neon_2",
            title = "Cyber Horizon 2099",
            artist = "Aura Violet",
            durationSeconds = 210,
            genre = "Chillwave",
            bpm = 110,
            gradientType = 1,
            synthPreset = "CHILLWAVE",
            visualEmoji = "🌆"
        ),
        Song(
            id = "neon_3",
            title = "Tokyo Laser Drift",
            artist = "Neon Dynasty",
            durationSeconds = 180,
            genre = "Electro Dance",
            bpm = 130,
            gradientType = 2,
            synthPreset = "TOKYO_DRIFT",
            visualEmoji = "⚡"
        ),
        Song(
            id = "neon_4",
            title = "Starlight Echoes",
            artist = "Cosmic Dreams",
            durationSeconds = 240,
            genre = "Ambient Space",
            bpm = 96,
            gradientType = 3,
            synthPreset = "AMBIENT",
            visualEmoji = "🌌"
        ),
        Song(
            id = "neon_5",
            title = "Pixel Sunset Drive",
            artist = "Retro Byte",
            durationSeconds = 168,
            genre = "Chiptune / 8-Bit",
            bpm = 136,
            gradientType = 4,
            synthPreset = "PIXEL",
            visualEmoji = "👾"
        ),
        Song(
            id = "neon_6",
            title = "Hyperdrive Overload",
            artist = "Vektor Bass",
            durationSeconds = 202,
            genre = "Cyberpunk D&B",
            bpm = 145,
            gradientType = 5,
            synthPreset = "ELECTRO",
            visualEmoji = "🚀"
        )
    )
}
