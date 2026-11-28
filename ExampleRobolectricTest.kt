package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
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
    assertEquals("DWIVEDI SSC", appName)
  }

  @Test
  fun `extract youtube video id from unlisted links`() {
    assertEquals(
      "M7lc1UVf-VE",
      com.example.util.LinkUtils.extractYoutubeVideoId("https://www.youtube.com/watch?v=M7lc1UVf-VE")
    )
    assertEquals(
      "aqz-KE-bpKQ",
      com.example.util.LinkUtils.extractYoutubeVideoId("https://youtu.be/aqz-KE-bpKQ")
    )
  }
}
