package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppSettings
import com.example.data.LocalStorage
import com.example.ui.theme.AppThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `party accessibility settings persist locally`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.getSharedPreferences("patoogh_local_storage", Context.MODE_PRIVATE)
      .edit()
      .clear()
      .commit()

    val expected = AppSettings(
      themeMode = AppThemeMode.PARTY,
      animationsEnabled = false,
      textScale = 1.2f,
    )
    val storage = LocalStorage(context)
    storage.saveSettings(expected)

    assertEquals(expected, storage.loadSettings())
  }
}
