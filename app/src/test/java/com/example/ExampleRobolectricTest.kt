package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.viewmodel.MusicPlayerViewModel
import com.example.viewmodel.RepeatMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Neon Music", appName)
  }

  @Test
  fun `initial viewModel state loads playlist`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = MusicPlayerViewModel(app)

    val state = viewModel.uiState.value
    assertTrue(state.playlist.isNotEmpty())
    assertEquals(0, state.currentSongIndex)
    assertNotNull(state.currentSong)
    assertFalse(state.isPlaying)
  }

  @Test
  fun `next and previous song navigation`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = MusicPlayerViewModel(app)

    val initialIndex = viewModel.uiState.value.currentSongIndex
    viewModel.nextSong()
    assertEquals((initialIndex + 1) % viewModel.uiState.value.playlist.size, viewModel.uiState.value.currentSongIndex)

    viewModel.previousSong()
    assertEquals(initialIndex, viewModel.uiState.value.currentSongIndex)
  }

  @Test
  fun `toggle favorite updates song state`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = MusicPlayerViewModel(app)

    val songId = viewModel.uiState.value.playlist.first().id
    val initialFav = viewModel.uiState.value.playlist.first().isFavorite
    viewModel.toggleFavorite(songId)

    val updatedFav = viewModel.uiState.value.playlist.first().isFavorite
    assertEquals(!initialFav, updatedFav)
  }

  @Test
  fun `repeat mode cycles correctly`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = MusicPlayerViewModel(app)

    assertEquals(RepeatMode.OFF, viewModel.uiState.value.repeatMode)
    viewModel.toggleRepeat()
    assertEquals(RepeatMode.ALL, viewModel.uiState.value.repeatMode)
    viewModel.toggleRepeat()
    assertEquals(RepeatMode.ONE, viewModel.uiState.value.repeatMode)
    viewModel.toggleRepeat()
    assertEquals(RepeatMode.OFF, viewModel.uiState.value.repeatMode)
  }

  @Test
  fun `add synthesized track prepends or appends to playlist`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = MusicPlayerViewModel(app)

    val initialCount = viewModel.uiState.value.playlist.size
    viewModel.addNewSynthesizedTrack(
      title = "Cyber Storm",
      artist = "Vektor",
      genre = "Synthwave",
      bpm = 135,
      preset = "SYNTHWAVE",
      emoji = "⚡"
    )

    val newCount = viewModel.uiState.value.playlist.size
    assertEquals(initialCount + 1, newCount)
    assertEquals("Cyber Storm", viewModel.uiState.value.playlist.last().title)
  }
}
