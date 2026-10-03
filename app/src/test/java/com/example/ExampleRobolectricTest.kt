package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.VideoExtractorRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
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
    assertEquals("Video Downloader", appName)
  }

  @Test
  fun `verify platform detection for tiktok, vk, rutube and youtube`() {
    val extractor = VideoExtractorRepository()
    assertEquals("TIKTOK", extractor.detectPlatform("https://www.tiktok.com/@user/video/123"))
    assertEquals("INSTAGRAM", extractor.detectPlatform("https://www.instagram.com/reel/abc"))
    assertEquals("VK", extractor.detectPlatform("https://vk.com/video-123_456"))
    assertEquals("OK_RU", extractor.detectPlatform("https://ok.ru/video/789"))
    assertEquals("RUTUBE", extractor.detectPlatform("https://rutube.ru/video/xyz/"))
    assertEquals("YOUTUBE", extractor.detectPlatform("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
  }

  @Test
  fun `verify 8k and mp3 formats exist in extractor`() = runBlocking {
    val extractor = VideoExtractorRepository()
    val result = extractor.analyzeUrl("https://rutube.ru/video/123")
    assertNotNull(result)
    assertTrue("Should include 8K format option", result.formatOptions.any { it.label.contains("8K") })
    assertTrue("Should include Only MP3 format option", result.formatOptions.any { it.isAudioOnly })
  }

  @Test
  fun `verify playlist extraction works`() = runBlocking {
    val extractor = VideoExtractorRepository()
    assertTrue(extractor.isPlaylistUrl("https://www.youtube.com/playlist?list=PL12345"))
    val playlist = extractor.extractPlaylist("https://www.youtube.com/playlist?list=PL12345")
    assertNotNull(playlist)
    assertTrue("Playlist should have items", playlist.items.isNotEmpty())
    assertEquals("YOUTUBE", playlist.platform)
  }
}

